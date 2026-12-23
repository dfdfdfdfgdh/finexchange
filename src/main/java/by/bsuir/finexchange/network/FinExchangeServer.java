package by.bsuir.finexchange.network;

import by.bsuir.finexchange.dao.BankRepository;
import by.bsuir.finexchange.exceptions.InsufficientFundsException;
import by.bsuir.finexchange.exceptions.ValidationException;
import by.bsuir.finexchange.model.Order;
import by.bsuir.finexchange.model.Trade;
import by.bsuir.finexchange.patterns.DatabaseConfig;
import by.bsuir.finexchange.patterns.OperationFactory;
import by.bsuir.finexchange.service.MatchingEngine;

import java.io.*;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/** Многопоточный TCP-сервер FinExchange с поддержкой банковских и биржевых команд. */
public class FinExchangeServer {
    private static final AtomicLong ORDER_SEQ = new AtomicLong(100);
    private static MatchingEngine engine;
    private static BankRepository bankRepo;

    public static void main(String[] args) throws IOException {
        DatabaseConfig cfg = DatabaseConfig.getInstance();
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : cfg.getServerPort();
        String mode = cfg.getProperty("commission.strategy", "TIERED");
        BigDecimal param = new BigDecimal(cfg.getProperty("commission.baseRate", "0.0015"));
        engine = new MatchingEngine(OperationFactory.createCommissionStrategy(mode, param));
        engine.addObserver(trade -> System.out.println("[TRADE] " + trade));
        bankRepo = new BankRepository();

        ExecutorService pool = Executors.newFixedThreadPool(cfg.getThreadPoolSize());
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("[FinExchange] Server started on port " + port + " (strategy=" + mode + ")");
            while (true) {
                Socket client = server.accept();
                pool.submit(() -> handleClient(client));
            }
        }
    }

    private static void handleClient(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            String line;
            while ((line = in.readLine()) != null) {
                out.println(processCommand(line.trim()));
            }
        } catch (IOException e) {
            System.err.println("[FinExchange] Client disconnected: " + e.getMessage());
        }
    }

    private static String processCommand(String raw) {
        if (raw.isEmpty()) return "ERROR|EMPTY_COMMAND";
        String[] parts = raw.split("\\|");
        String cmd = parts[0].toUpperCase();
        try {
            return switch (cmd) {
                case "PING" -> "PONG";
                case "AUTH" -> "OK|ROLE=" + (parts.length > 1 && parts[1].equals("admin") ? "ADMIN" :
                        parts.length > 1 && parts[1].equals("broker1") ? "BROKER" : "CLIENT");
                case "GET_ACCOUNTS" -> "OK|" + String.join(";", bankRepo.findAccountsByUsername(parts[1]));
                case "DEPOSIT" -> "OK|BALANCE=" + bankRepo.deposit(Long.parseLong(parts[1]), new BigDecimal(parts[2]), "Пополнение через клиент");
                case "WITHDRAW" -> "OK|BALANCE=" + bankRepo.withdraw(Long.parseLong(parts[1]), new BigDecimal(parts[2]), "Снятие через клиент");
                case "TRANSFER" -> {
                    bankRepo.transfer(Long.parseLong(parts[1]), Long.parseLong(parts[2]), new BigDecimal(parts[3]));
                    yield "OK|TRANSFER_COMPLETED";
                }
                case "PLACE_ORDER" -> {
                    Order order = new Order(
                            ORDER_SEQ.getAndIncrement(),
                            Long.parseLong(parts[1]), Long.parseLong(parts[2]), parts[3],
                            Order.Side.valueOf(parts[4]), Order.Type.valueOf(parts[5]),
                            new BigDecimal(parts[6]), Integer.parseInt(parts[7]));
                    List<Trade> trades = engine.submitOrder(order);
                    yield "OK|ORDER=" + order.getOrderId() + "|STATUS=" + order.getStatus() + "|TRADES=" + trades.size();
                }
                default -> "ERROR|UNKNOWN_COMMAND:" + cmd;
            };
        } catch (ValidationException | InsufficientFundsException e) {
            return "ERROR|" + e.getMessage();
        } catch (Exception e) {
            return "ERROR|SERVER_ERROR:" + e.getMessage();
        }
    }
}
