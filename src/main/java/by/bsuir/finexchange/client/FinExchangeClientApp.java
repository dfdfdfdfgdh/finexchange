package by.bsuir.finexchange.client;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.net.Socket;

/** Оконный клиент JavaFX 21 для ПК «FinExchange» (авторизация, счета, биржевой терминал, портфель, аудит). */
public class FinExchangeClientApp extends Application {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8085;
    private TextArea logArea;
    private Label statusLabel;

    @Override
    public void start(Stage stage) {
        stage.setTitle("FinExchange — Банковские операции и биржевые сделки (БГУИР)");
        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(
                buildAuthTab(),
                buildAccountsTab(),
                buildTradingTab(),
                buildPortfolioTab(),
                buildAdminTab()
        );
        tabs.getTabs().forEach(t -> t.setClosable(false));

        statusLabel = new Label("Статус: не подключено к серверу " + HOST + ":" + PORT);
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(5);
        logArea.setPromptText("Журнал ответов сервера...");

        VBox root = new VBox(8, tabs, new Separator(), statusLabel, logArea);
        root.setPadding(new Insets(10));
        stage.setScene(new Scene(root, 960, 620));
        stage.show();
    }

    private Tab buildAuthTab() {
        TextField user = new TextField("client1");
        PasswordField pass = new PasswordField();
        Button loginBtn = new Button("Войти");
        Button pingBtn = new Button("Проверить сервер (PING)");
        pingBtn.setOnAction(e -> send("PING"));
        loginBtn.setOnAction(e -> send("AUTH|" + user.getText().trim() + "|" + pass.getText()));

        GridPane gp = new GridPane();
        gp.setHgap(10); gp.setVgap(10); gp.setPadding(new Insets(16));
        gp.addRow(0, new Label("Логин:"), user);
        gp.addRow(1, new Label("Пароль:"), pass);
        gp.addRow(2, loginBtn, pingBtn);
        return new Tab("Авторизация", gp);
    }

    private Tab buildAccountsTab() {
        TextField accId = new TextField("1");
        TextField amount = new TextField("500.00");
        Button dep = new Button("Пополнить");
        Button wd = new Button("Снять");
        dep.setOnAction(e -> send("DEPOSIT|" + accId.getText().trim() + "|" + amount.getText().trim()));
        wd.setOnAction(e -> send("WITHDRAW|" + accId.getText().trim() + "|" + amount.getText().trim()));

        VBox box = new VBox(10,
                new Label("Операции с банковским счётом (PostgreSQL / JDBC):"),
                new HBox(10, new Label("ID счёта:"), accId, new Label("Сумма:"), amount, dep, wd));
        box.setPadding(new Insets(16));
        return new Tab("Банковские счета", box);
    }

    private Tab buildTradingTab() {
        ComboBox<String> ticker = new ComboBox<>();
        ticker.getItems().addAll("AAPL", "MSFT", "NVDA", "BYB26", "SPYETF");
        ticker.setValue("AAPL");
        ComboBox<String> side = new ComboBox<>();
        side.getItems().addAll("BUY", "SELL");
        side.setValue("BUY");
        TextField price = new TextField("199.00");
        TextField qty = new TextField("6");
        Button submit = new Button("Отправить заявку");
        submit.setOnAction(e -> send("PLACE_ORDER|3|1|" + ticker.getValue() + "|" + side.getValue()
                + "|LIMIT|" + price.getText().trim() + "|" + qty.getText().trim()));

        GridPane gp = new GridPane();
        gp.setHgap(10); gp.setVgap(10); gp.setPadding(new Insets(16));
        gp.addRow(0, new Label("Тикер:"), ticker);
        gp.addRow(1, new Label("Направление:"), side);
        gp.addRow(2, new Label("Цена:"), price);
        gp.addRow(3, new Label("Количество:"), qty);
        gp.addRow(4, submit);
        return new Tab("Биржевой терминал", gp);
    }

    private Tab buildPortfolioTab() {
        TableView<String> tv = new TableView<>();
        tv.setPlaceholder(new Label("Подключитесь к серверу и выполните GET_PORTFOLIO для загрузки позиций."));
        VBox box = new VBox(10, new Label("Инвестиционный портфель и расчёт P&L:"), tv);
        box.setPadding(new Insets(16));
        return new Tab("Портфель", box);
    }

    private Tab buildAdminTab() {
        Label info = new Label("Ролевые панели: управление пользователями, тарифами комиссий (Flat/Tiered) и журналом audit_logs.");
        VBox box = new VBox(10, info);
        box.setPadding(new Insets(16));
        return new Tab("Администрирование", box);
    }

    private void send(String command) {
        try (Socket s = new Socket(HOST, PORT);
             PrintWriter out = new PrintWriter(s.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
            out.println(command);
            String resp = in.readLine();
            statusLabel.setText("Статус: ответ получен от " + HOST + ":" + PORT);
            logArea.appendText("> " + command + "\n< " + resp + "\n");
        } catch (IOException ex) {
            statusLabel.setText("Статус: сервер недоступен");
            logArea.appendText("[ERROR] " + ex.getMessage() + "\n");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
