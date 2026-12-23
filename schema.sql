-- =====================================================================
-- SQL-скрипт генерации базы данных (PostgreSQL 16+)
-- Тема: Программный комплекс поддержки банковских операций
--       и биржевых сделок на фондовом рынке (FinExchange)
-- Нормализация: третья нормальная форма (3НФ)
-- Кафедра экономической информатики БГУИР, СТП 01-2024
-- =====================================================================

DROP TABLE IF EXISTS audit_logs CASCADE;
DROP TABLE IF EXISTS trades CASCADE;
DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS market_quotes CASCADE;
DROP TABLE IF EXISTS portfolios CASCADE;
DROP TABLE IF EXISTS transactions CASCADE;
DROP TABLE IF EXISTS bank_accounts CASCADE;
DROP TABLE IF EXISTS securities CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 1. Пользователи системы (3 роли: CLIENT, BROKER, ADMIN)
CREATE TABLE users (
    user_id        BIGSERIAL PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(120) NOT NULL,
    full_name      VARCHAR(120) NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    role           VARCHAR(20)  NOT NULL CHECK (role IN ('CLIENT', 'BROKER', 'ADMIN')),
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Банковские счета клиентов
CREATE TABLE bank_accounts (
    account_id      BIGSERIAL PRIMARY KEY,
    user_id         BIGINT         NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
    account_number  CHAR(28)       NOT NULL UNIQUE,
    currency        CHAR(3)        NOT NULL CHECK (currency IN ('BYN', 'USD', 'EUR', 'RUB')),
    balance         NUMERIC(18, 2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
    reserved_amount NUMERIC(18, 2) NOT NULL DEFAULT 0.00 CHECK (reserved_amount >= 0 AND reserved_amount <= balance),
    status          VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    created_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Банковские транзакции (пополнение, снятие, перевод, комиссия, расчёт по сделке)
CREATE TABLE transactions (
    tx_id        BIGSERIAL PRIMARY KEY,
    account_id   BIGINT         NOT NULL REFERENCES bank_accounts(account_id) ON DELETE RESTRICT,
    tx_type      VARCHAR(20)    NOT NULL CHECK (tx_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT', 'TRADE_DEBIT', 'TRADE_CREDIT', 'COMMISSION')),
    amount       NUMERIC(18, 2) NOT NULL CHECK (amount > 0),
    fee_amount   NUMERIC(18, 2) NOT NULL DEFAULT 0.00 CHECK (fee_amount >= 0),
    description  VARCHAR(255)   NOT NULL,
    status       VARCHAR(20)    NOT NULL DEFAULT 'COMPLETED' CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED')),
    created_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 4. Справочник ценных бумаг (фондовый рынок)
CREATE TABLE securities (
    security_id  BIGSERIAL PRIMARY KEY,
    ticker       VARCHAR(16)    NOT NULL UNIQUE,
    name         VARCHAR(150)   NOT NULL,
    asset_type   VARCHAR(20)    NOT NULL CHECK (asset_type IN ('STOCK', 'BOND', 'ETF')),
    currency     CHAR(3)        NOT NULL CHECK (currency IN ('BYN', 'USD', 'EUR', 'RUB')),
    lot_size     INTEGER        NOT NULL DEFAULT 1 CHECK (lot_size > 0),
    last_price   NUMERIC(18, 4) NOT NULL CHECK (last_price > 0),
    is_tradable  BOOLEAN        NOT NULL DEFAULT TRUE
);

-- 5. История рыночных котировок
CREATE TABLE market_quotes (
    quote_id     BIGSERIAL PRIMARY KEY,
    security_id  BIGINT         NOT NULL REFERENCES securities(security_id) ON DELETE CASCADE,
    bid_price    NUMERIC(18, 4) NOT NULL CHECK (bid_price > 0),
    ask_price    NUMERIC(18, 4) NOT NULL CHECK (ask_price >= bid_price),
    last_price   NUMERIC(18, 4) NOT NULL CHECK (last_price > 0),
    volume       BIGINT         NOT NULL DEFAULT 0 CHECK (volume >= 0),
    quoted_at    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 6. Инвестиционные портфели (идентифицирующая связь user_id + security_id)
CREATE TABLE portfolios (
    portfolio_id  BIGSERIAL PRIMARY KEY,
    user_id       BIGINT         NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
    security_id   BIGINT         NOT NULL REFERENCES securities(security_id) ON DELETE RESTRICT,
    quantity      INTEGER        NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    reserved_qty  INTEGER        NOT NULL DEFAULT 0 CHECK (reserved_qty >= 0 AND reserved_qty <= quantity),
    avg_price     NUMERIC(18, 4) NOT NULL DEFAULT 0.0000 CHECK (avg_price >= 0),
    updated_at    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, security_id)
);

-- 7. Биржевые заявки (Order Book)
CREATE TABLE orders (
    order_id     BIGSERIAL PRIMARY KEY,
    user_id      BIGINT         NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
    account_id   BIGINT         NOT NULL REFERENCES bank_accounts(account_id) ON DELETE RESTRICT,
    security_id  BIGINT         NOT NULL REFERENCES securities(security_id) ON DELETE RESTRICT,
    side         VARCHAR(4)     NOT NULL CHECK (side IN ('BUY', 'SELL')),
    order_type   VARCHAR(10)    NOT NULL CHECK (order_type IN ('LIMIT', 'MARKET')),
    price        NUMERIC(18, 4) CHECK (price IS NULL OR price > 0),
    quantity     INTEGER        NOT NULL CHECK (quantity > 0),
    filled_qty   INTEGER        NOT NULL DEFAULT 0 CHECK (filled_qty >= 0 AND filled_qty <= quantity),
    status       VARCHAR(20)    NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'PARTIAL', 'FILLED', 'CANCELLED', 'REJECTED')),
    created_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 8. Исполненные биржевые сделки
CREATE TABLE trades (
    trade_id       BIGSERIAL PRIMARY KEY,
    buy_order_id   BIGINT         NOT NULL REFERENCES orders(order_id) ON DELETE RESTRICT,
    sell_order_id  BIGINT         NOT NULL REFERENCES orders(order_id) ON DELETE RESTRICT,
    security_id    BIGINT         NOT NULL REFERENCES securities(security_id) ON DELETE RESTRICT,
    price          NUMERIC(18, 4) NOT NULL CHECK (price > 0),
    quantity       INTEGER        NOT NULL CHECK (quantity > 0),
    commission     NUMERIC(18, 2) NOT NULL DEFAULT 0.00 CHECK (commission >= 0),
    executed_at    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 9. Журнал аудита безопасности и операций
CREATE TABLE audit_logs (
    log_id       BIGSERIAL PRIMARY KEY,
    user_id      BIGINT       REFERENCES users(user_id) ON DELETE SET NULL,
    action       VARCHAR(60)  NOT NULL,
    entity_type  VARCHAR(40)  NOT NULL,
    entity_id    BIGINT,
    details      TEXT,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Индексы для ускорения выборки стакана заявок и истории
CREATE INDEX idx_orders_book ON orders (security_id, side, status, price, created_at);
CREATE INDEX idx_orders_user ON orders (user_id, created_at DESC);
CREATE INDEX idx_transactions_account ON transactions (account_id, created_at DESC);
CREATE INDEX idx_trades_security ON trades (security_id, executed_at DESC);
CREATE INDEX idx_quotes_security ON market_quotes (security_id, quoted_at DESC);
CREATE INDEX idx_audit_user ON audit_logs (user_id, created_at DESC);

-- Триггер автоматического обновления времени позиции портфеля
CREATE OR REPLACE FUNCTION touch_portfolio_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_portfolio_updated_at
BEFORE UPDATE ON portfolios
FOR EACH ROW EXECUTE FUNCTION touch_portfolio_updated_at();

-- Начальные тестовые данные (пароли хранятся в виде SHA-256/PBKDF2 хешей; ниже демонстрационные заглушки)
INSERT INTO users (username, password_hash, full_name, email, role) VALUES
('admin',   'pbkdf2$100000$demo_salt_admin$hash_admin',   'Администратор Системы',     'admin@finexchange.by',   'ADMIN'),
('broker1', 'pbkdf2$100000$demo_salt_broker$hash_broker', 'Соколов Алексей Петрович',  'broker1@finexchange.by', 'BROKER'),
('client1', 'pbkdf2$100000$demo_salt_c1$hash_client1',    'Иванов Иван Иванович',      'client1@finexchange.by', 'CLIENT'),
('client2', 'pbkdf2$100000$demo_salt_c2$hash_client2',    'Петрова Анна Сергеевна',    'client2@finexchange.by', 'CLIENT');

INSERT INTO bank_accounts (user_id, account_number, currency, balance, reserved_amount) VALUES
(3, 'BY04ALFA30120000000010000001', 'USD', 25000.00, 0.00),
(3, 'BY04ALFA30120000000010000002', 'BYN', 45000.00, 0.00),
(4, 'BY04ALFA30120000000020000001', 'USD', 40000.00, 0.00);

INSERT INTO securities (ticker, name, asset_type, currency, lot_size, last_price) VALUES
('AAPL',   'Apple Inc. (Common Stock)',              'STOCK', 'USD', 1, 198.5000),
('MSFT',   'Microsoft Corp. (Common Stock)',         'STOCK', 'USD', 1, 415.2000),
('NVDA',   'NVIDIA Corp. (Common Stock)',            'STOCK', 'USD', 1, 134.8000),
('BYB26',  'Гособлигация РБ (выпуск 2026)',          'BOND',  'BYN', 1, 1000.0000),
('SPYETF', 'SPDR S&P 500 ETF Trust',                 'ETF',   'USD', 1, 560.4000);

INSERT INTO market_quotes (security_id, bid_price, ask_price, last_price, volume) VALUES
(1, 198.4000, 198.6000, 198.5000, 12450),
(2, 415.0000, 415.4000, 415.2000, 8320),
(3, 134.6000, 135.0000, 134.8000, 19200),
(4, 999.5000, 1000.5000, 1000.0000, 450),
(5, 560.2000, 560.6000, 560.4000, 5600);

INSERT INTO portfolios (user_id, security_id, quantity, reserved_qty, avg_price) VALUES
(4, 1, 100, 0, 192.0000),
(4, 2, 20,  0, 405.0000);