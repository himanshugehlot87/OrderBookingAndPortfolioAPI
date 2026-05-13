CREATE TABLE orders (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        trader_id VARCHAR(50) NOT NULL,
                        stock VARCHAR(50) NOT NULL,
                        sector VARCHAR(50) NOT NULL,
                        quantity INT NOT NULL,
                        side VARCHAR(10) NOT NULL,
                        status VARCHAR(20) NOT NULL,
                        create_on TIMESTAMP
);

CREATE TABLE portfolio (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           trader_id VARCHAR(50) NOT NULL,
                           stock VARCHAR(50) NOT NULL,
                           sector VARCHAR(50) NOT NULL,
                           quantity INT NOT NULL,
                           version BIGINT,

                           CONSTRAINT unique_trader_stock
                               UNIQUE (trader_id, stock)
);