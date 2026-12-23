package by.bsuir.finexchange.client;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Оконный клиент JavaFX 21 для ПК «FinExchange» (розовая современная тема). */
public class FinExchangeClientApp extends Application {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8085;

    private TextArea logArea;
    private Label statusBadge;
    private Label roleBadge;

    private static final String CARD_STYLE =
            "-fx-background-color: #FFFFFF;" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: #F8BBD0;" +
            "-fx-border-width: 1.2;" +
            "-fx-border-radius: 14;" +
            "-fx-effect: dropshadow(gaussian, rgba(216,27,96,0.10), 14, 0, 0, 4);";

    private static final String BTN_PRIMARY =
            "-fx-background-color: linear-gradient(to right, #EC407A, #D81B60);" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 9 20 9 20;" +
            "-fx-cursor: hand;";

    private static final String BTN_SECONDARY =
            "-fx-background-color: #FCE4EC;" +
            "-fx-text-fill: #AD1457;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-border-color: #F48FB1;" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 8 18 8 18;" +
            "-fx-cursor: hand;";

    private static final String INPUT_STYLE =
            "-fx-background-color: #FFF7FA;" +
            "-fx-border-color: #F48FB1;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 7 10 7 10;" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #3D1C2E;";

    private static final String LABEL_STYLE =
            "-fx-text-fill: #4A1C35; -fx-font-size: 13px; -fx-font-weight: bold;";

    private static final String TITLE_STYLE =
            "-fx-text-fill: #880E4F; -fx-font-size: 16px; -fx-font-weight: bold;";

    private static final String SUBTITLE_STYLE =
            "-fx-text-fill: #7B4B61; -fx-font-size: 12.5px;";

    @Override
    public void start(Stage stage) {
        stage.setTitle("FinExchange — Банковские операции и биржевые сделки (БГУИР)");

        // Верхняя шапка приложения
        Label brand = new Label("FinExchange");
        brand.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        Label desc = new Label("Банковские операции и биржевые сделки на фондовом рынке");
        desc.setStyle("-fx-text-fill: #FCE4EC; -fx-font-size: 12.5px;");
        VBox brandBox = new VBox(2, brand, desc);

        roleBadge = new Label("Роль: гость");
        roleBadge.setStyle(
                "-fx-background-color: rgba(255,255,255,0.22);" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 12px;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 5 14 5 14;");

        statusBadge = new Label("● Ожидание подключения");
        statusBadge.setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-text-fill: #AD1457;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 12px;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 5 14 5 14;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, brandBox, spacer, roleBadge, statusBadge);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 22, 16, 22));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, #D81B60, #EC407A, #F48FB1);" +
                "-fx-background-radius: 14;" +
                "-fx-effect: dropshadow(gaussian, rgba(136,14,79,0.20), 14, 0, 0, 4);");

        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(
                buildAuthTab(),
                buildAccountsTab(),
                buildTradingTab(),
                buildPortfolioTab(),
                buildAdminTab()
        );
        tabs.getTabs().forEach(t -> t.setClosable(false));
        VBox.setVgrow(tabs, Priority.ALWAYS);

        // Панель журнала ответов сервера
        Label logTitle = new Label("Журнал ответов сервера (" + HOST + ":" + PORT + ")");
        logTitle.setStyle("-fx-text-fill: #880E4F; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(4);
        logArea.setPromptText("Здесь появятся ответы сервера после нажатия кнопок...");
        logArea.setStyle(
                "-fx-control-inner-background: #FFF9FB;" +
                "-fx-background-color: #FFF9FB;" +
                "-fx-border-color: #F8BBD0;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-font-family: 'Consolas';" +
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #4A1C35;");

        VBox logCard = new VBox(6, logTitle, logArea);
        logCard.setPadding(new Insets(12, 16, 12, 16));
        logCard.setStyle(CARD_STYLE);

        VBox root = new VBox(14, header, tabs, logCard);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #FFF0F5, #FCE4EC);");

        Scene scene = new Scene(root, 980, 680);
        applyPinkCss(scene);
        stage.setScene(scene);
        stage.show();
    }

    private void applyPinkCss(Scene scene) {
        String css =
                ".tab-pane > .tab-header-area > .tab-header-background {" +
                "  -fx-background-color: transparent;" +
                "}" +
                ".tab-pane > .tab-header-area {" +
                "  -fx-padding: 0 0 6 0;" +
                "}" +
                ".tab-pane .tab {" +
                "  -fx-background-color: #FCE4EC;" +
                "  -fx-background-radius: 10 10 0 0;" +
                "  -fx-padding: 7 18 7 18;" +
                "  -fx-border-color: #F8BBD0;" +
                "  -fx-border-radius: 10 10 0 0;" +
                "  -fx-border-width: 1 1 0 1;" +
                "}" +
                ".tab-pane .tab:selected {" +
                "  -fx-background-color: #FFFFFF;" +
                "  -fx-border-color: #EC407A #EC407A #FFFFFF #EC407A;" +
                "  -fx-border-width: 2 1 0 1;" +
                "}" +
                ".tab-pane .tab .tab-label {" +
                "  -fx-text-fill: #AD1457;" +
                "  -fx-font-weight: bold;" +
                "  -fx-font-size: 13px;" +
                "}" +
                ".tab-pane .tab:selected .tab-label {" +
                "  -fx-text-fill: #880E4F;" +
                "}" +
                ".table-view {" +
                "  -fx-background-color: #FFFFFF;" +
                "  -fx-border-color: #F8BBD0;" +
                "  -fx-border-radius: 10;" +
                "  -fx-background-radius: 10;" +
                "}" +
                ".table-view .column-header-background {" +
                "  -fx-background-color: #FCE4EC;" +
                "  -fx-background-radius: 10 10 0 0;" +
                "}" +
                ".table-view .column-header .label {" +
                "  -fx-text-fill: #880E4F;" +
                "  -fx-font-weight: bold;" +
                "}" +
                ".table-row-cell:odd {" +
                "  -fx-background-color: #FFF7FA;" +
                "}" +
                ".table-row-cell:selected {" +
                "  -fx-background-color: #F8BBD0;" +
                "  -fx-text-fill: #3D1C2E;" +
                "}";
        try {
            Path tmp = Files.createTempFile("finexchange-pink-", ".css");
            tmp.toFile().deleteOnExit();
            Files.writeString(tmp, css, StandardCharsets.UTF_8);
            scene.getStylesheets().add(tmp.toUri().toString());
        } catch (IOException ignored) {
        }
    }

    private Tab buildAuthTab() {
        Label title = new Label("Вход в систему FinExchange");
        title.setStyle(TITLE_STYLE);
        Label sub = new Label("Доступные роли для демонстрации: client1, broker1, admin");
        sub.setStyle(SUBTITLE_STYLE);

        TextField user = new TextField("client1");
        user.setStyle(INPUT_STYLE);
        user.setPrefWidth(260);

        PasswordField pass = new PasswordField();
        pass.setPromptText("Введите пароль");
        pass.setStyle(INPUT_STYLE);
        pass.setPrefWidth(260);

        Button loginBtn = new Button("Войти в кабинет");
        loginBtn.setStyle(BTN_PRIMARY);
        Button pingBtn = new Button("Проверить сервер (PING)");
        pingBtn.setStyle(BTN_SECONDARY);

        pingBtn.setOnAction(e -> send("PING"));
        loginBtn.setOnAction(e -> {
            String resp = send("AUTH|" + user.getText().trim() + "|" + pass.getText());
            if (resp != null && resp.startsWith("OK|ROLE=")) {
                roleBadge.setText("Роль: " + resp.substring("OK|ROLE=".length()));
            }
        });

        GridPane gp = new GridPane();
        gp.setHgap(14);
        gp.setVgap(14);
        Label lUser = new Label("Логин:");
        lUser.setStyle(LABEL_STYLE);
        Label lPass = new Label("Пароль:");
        lPass.setStyle(LABEL_STYLE);
        gp.addRow(0, lUser, user);
        gp.addRow(1, lPass, pass);

        HBox buttons = new HBox(12, loginBtn, pingBtn);
        buttons.setPadding(new Insets(8, 0, 0, 0));

        VBox card = new VBox(14, title, sub, new Separator(), gp, buttons);
        card.setPadding(new Insets(24));
        card.setMaxWidth(520);
        card.setStyle(CARD_STYLE);

        StackPane wrap = new StackPane(card);
        wrap.setPadding(new Insets(18));
        return new Tab("Авторизация", wrap);
    }

    private Tab buildAccountsTab() {
        Label title = new Label("Операции с банковским счётом");
        title.setStyle(TITLE_STYLE);
        Label sub = new Label("Пополнение, снятие и переводы через сервер и PostgreSQL (JDBC)");
        sub.setStyle(SUBTITLE_STYLE);

        TextField accId = new TextField("1");
        accId.setStyle(INPUT_STYLE);
        accId.setPrefWidth(120);

        TextField amount = new TextField("500.00");
        amount.setStyle(INPUT_STYLE);
        amount.setPrefWidth(160);

        Button dep = new Button("Пополнить счёт");
        dep.setStyle(BTN_PRIMARY);
        Button wd = new Button("Снять средства");
        wd.setStyle(BTN_SECONDARY);

        dep.setOnAction(e -> send("DEPOSIT|" + accId.getText().trim() + "|" + amount.getText().trim()));
        wd.setOnAction(e -> send("WITHDRAW|" + accId.getText().trim() + "|" + amount.getText().trim()));

        Label lAcc = new Label("ID счёта:");
        lAcc.setStyle(LABEL_STYLE);
        Label lAmt = new Label("Сумма (USD):");
        lAmt.setStyle(LABEL_STYLE);

        GridPane gp = new GridPane();
        gp.setHgap(14);
        gp.setVgap(14);
        gp.addRow(0, lAcc, accId, lAmt, amount);

        HBox btns = new HBox(12, dep, wd);
        btns.setPadding(new Insets(6, 0, 0, 0));

        VBox card = new VBox(14, title, sub, new Separator(), gp, btns);
        card.setPadding(new Insets(24));
        card.setStyle(CARD_STYLE);

        // Информационная мини-карточка счетов
        TableView<String[]> tv = new TableView<>();
        tv.setPrefHeight(160);
        addCol(tv, "№ счёта", 0, 180);
        addCol(tv, "Валюта", 1, 90);
        addCol(tv, "Тип", 2, 160);
        addCol(tv, "Баланс", 3, 140);
        tv.setItems(FXCollections.observableArrayList(
                new String[]{"BY01FINX000100001", "USD", "Брокерский", "12 450.00"},
                new String[]{"BY01FINX000100002", "BYN", "Расчётный", "8 900.50"},
                new String[]{"BY01FINX000100003", "EUR", "Сберегательный", "3 200.00"}
        ));

        VBox listCard = new VBox(10, labelStyled("Счета клиента (демо-снимок):"), tv);
        listCard.setPadding(new Insets(18));
        listCard.setStyle(CARD_STYLE);

        VBox wrap = new VBox(14, card, listCard);
        wrap.setPadding(new Insets(16));
        return new Tab("Банковские счета", wrap);
    }

    private Tab buildTradingTab() {
        Label title = new Label("Биржевой терминал (Order Book)");
        title.setStyle(TITLE_STYLE);
        Label sub = new Label("Автоматическое сведение лимитных заявок по алгоритму Price-Time Priority");
        sub.setStyle(SUBTITLE_STYLE);

        ComboBox<String> ticker = new ComboBox<>();
        ticker.getItems().addAll("AAPL", "MSFT", "NVDA", "BYB26", "SPYETF");
        ticker.setValue("AAPL");
        ticker.setStyle(INPUT_STYLE);
        ticker.setPrefWidth(180);

        ComboBox<String> side = new ComboBox<>();
        side.getItems().addAll("BUY", "SELL");
        side.setValue("BUY");
        side.setStyle(INPUT_STYLE);
        side.setPrefWidth(180);

        TextField price = new TextField("199.00");
        price.setStyle(INPUT_STYLE);
        price.setPrefWidth(180);

        TextField qty = new TextField("6");
        qty.setStyle(INPUT_STYLE);
        qty.setPrefWidth(180);

        Button submit = new Button("Отправить заявку");
        submit.setStyle(BTN_PRIMARY);
        submit.setOnAction(e -> send("PLACE_ORDER|3|1|" + ticker.getValue() + "|" + side.getValue()
                + "|LIMIT|" + price.getText().trim() + "|" + qty.getText().trim()));

        GridPane gp = new GridPane();
        gp.setHgap(14);
        gp.setVgap(14);
        gp.addRow(0, labelStyled("Тикер:"), ticker, labelStyled("Направление:"), side);
        gp.addRow(1, labelStyled("Цена (USD):"), price, labelStyled("Количество:"), qty);

        VBox card = new VBox(14, title, sub, new Separator(), gp, submit);
        card.setPadding(new Insets(24));
        card.setStyle(CARD_STYLE);

        VBox wrap = new VBox(14, card);
        wrap.setPadding(new Insets(16));
        return new Tab("Биржевой терминал", wrap);
    }

    private Tab buildPortfolioTab() {
        Label title = new Label("Инвестиционный портфель и расчёт P&L");
        title.setStyle(TITLE_STYLE);
        Label sub = new Label("Открытые позиции, средняя цена входа и текущая оценка");
        sub.setStyle(SUBTITLE_STYLE);

        TableView<String[]> tv = new TableView<>();
        tv.setPrefHeight(220);
        addCol(tv, "Тикер", 0, 110);
        addCol(tv, "Инструмент", 1, 210);
        addCol(tv, "Кол-во", 2, 90);
        addCol(tv, "Ср. цена", 3, 120);
        addCol(tv, "Тек. цена", 4, 120);
        addCol(tv, "P&L", 5, 120);
        tv.setItems(FXCollections.observableArrayList(
                new String[]{"AAPL", "Apple Inc.", "25", "184.50", "199.00", "+362.50"},
                new String[]{"MSFT", "Microsoft Corp.", "10", "402.00", "418.20", "+162.00"},
                new String[]{"BYB26", "Облигации BYB 2026", "15", "98.00", "99.40", "+21.00"},
                new String[]{"SPYETF", "SPDR S&P 500 ETF", "8", "510.00", "524.80", "+118.40"}
        ));

        HBox kpis = new HBox(12,
                kpiCard("Стоимость портфеля", "$17 224.20"),
                kpiCard("Свободный остаток", "$12 450.00"),
                kpiCard("Итоговый P&L", "+$663.90")
        );

        VBox card = new VBox(14, title, sub, kpis, tv);
        card.setPadding(new Insets(22));
        card.setStyle(CARD_STYLE);

        VBox wrap = new VBox(14, card);
        wrap.setPadding(new Insets(16));
        return new Tab("Портфель", wrap);
    }

    private Tab buildAdminTab() {
        Label title = new Label("Администрирование и аудит");
        title.setStyle(TITLE_STYLE);
        Label sub = new Label("Управление пользователями, тарифами комиссий (Flat / Tiered) и журналом audit_logs");
        sub.setStyle(SUBTITLE_STYLE);

        HBox cards = new HBox(14,
                infoCard("Стратегия комиссий", "TieredCommissionStrategy\nБазовая ставка: 0.15%"),
                infoCard("Паттерны GoF", "Singleton, Factory Method,\nStrategy, Observer"),
                infoCard("База данных", "PostgreSQL 16 (3НФ)\n9 связанных таблиц")
        );

        VBox mainCard = new VBox(16, title, sub, new Separator(), cards);
        mainCard.setPadding(new Insets(24));
        mainCard.setStyle(CARD_STYLE);

        VBox wrap = new VBox(14, mainCard);
        wrap.setPadding(new Insets(16));
        return new Tab("Администрирование", wrap);
    }

    private VBox kpiCard(String caption, String value) {
        Label c = new Label(caption);
        c.setStyle("-fx-text-fill: #AD1457; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label v = new Label(value);
        v.setStyle("-fx-text-fill: #880E4F; -fx-font-size: 20px; -fx-font-weight: bold;");
        VBox box = new VBox(4, c, v);
        box.setPadding(new Insets(12, 18, 12, 18));
        box.setStyle(
                "-fx-background-color: #FFF0F5;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #F48FB1;" +
                "-fx-border-radius: 12;");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private VBox infoCard(String heading, String bodyText) {
        Label h = new Label(heading);
        h.setStyle("-fx-text-fill: #880E4F; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label b = new Label(bodyText);
        b.setStyle("-fx-text-fill: #4A1C35; -fx-font-size: 12.5px;");
        VBox box = new VBox(6, h, b);
        box.setPadding(new Insets(16));
        box.setStyle(
                "-fx-background-color: #FFF7FA;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #F8BBD0;" +
                "-fx-border-radius: 12;");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private Label labelStyled(String text) {
        Label l = new Label(text);
        l.setStyle(LABEL_STYLE);
        return l;
    }

    private void addCol(TableView<String[]> tv, String title, int idx, double width) {
        TableColumn<String[], String> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(data -> new SimpleStringProperty(
                idx < data.getValue().length ? data.getValue()[idx] : ""));
        tv.getColumns().add(col);
    }

    private String send(String command) {
        try (Socket s = new Socket(HOST, PORT);
             PrintWriter out = new PrintWriter(s.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
            out.println(command);
            String resp = in.readLine();
            statusBadge.setText("● Подключено");
            statusBadge.setStyle(
                    "-fx-background-color: #FFFFFF;" +
                    "-fx-text-fill: #2E7D32;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 12px;" +
                    "-fx-background-radius: 20;" +
                    "-fx-padding: 5 14 5 14;");
            logArea.appendText("> " + command + "\n< " + resp + "\n");
            return resp;
        } catch (IOException ex) {
            statusBadge.setText("● Сервер недоступен");
            statusBadge.setStyle(
                    "-fx-background-color: #FFFFFF;" +
                    "-fx-text-fill: #C62828;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 12px;" +
                    "-fx-background-radius: 20;" +
                    "-fx-padding: 5 14 5 14;");
            logArea.appendText("[ERROR] " + ex.getMessage() + "\n");
            return null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
