-- =============================================================
-- Schema RAW: dados brutos vindos da api-vendas
-- =============================================================
CREATE SCHEMA IF NOT EXISTS raw;

CREATE TABLE IF NOT EXISTS raw.vendas (
    id          SERIAL PRIMARY KEY,
    produto     VARCHAR(255) NOT NULL,
    valor       NUMERIC(10, 2) NOT NULL,
    quantidade  INT NOT NULL,
    criado_em   TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =============================================================
-- Schema DATAMART_VENDAS: Data Mart de Performance de Vendas
-- =============================================================
CREATE SCHEMA IF NOT EXISTS datamart_vendas;

CREATE TABLE IF NOT EXISTS datamart_vendas.dim_produto (
    id      SERIAL PRIMARY KEY,
    nome    VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS datamart_vendas.dim_tempo (
    id       SERIAL PRIMARY KEY,
    data     DATE NOT NULL UNIQUE,
    ano      INT NOT NULL,
    mes      INT NOT NULL,
    dia      INT NOT NULL
);

CREATE TABLE IF NOT EXISTS datamart_vendas.fato_vendas (
    id              SERIAL PRIMARY KEY,
    id_produto      INT NOT NULL REFERENCES datamart_vendas.dim_produto(id),
    id_tempo        INT NOT NULL REFERENCES datamart_vendas.dim_tempo(id),
    total_vendas    INT NOT NULL,
    receita_total   NUMERIC(12, 2) NOT NULL
);
