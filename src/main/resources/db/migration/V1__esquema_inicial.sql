-- Esquema inicial da API de Estoque da William Modas

CREATE TABLE categoria (
    id   BIGSERIAL PRIMARY KEY,
    nome VARCHAR(60) NOT NULL
);
CREATE UNIQUE INDEX uk_categoria_nome ON categoria (LOWER(nome));

CREATE TABLE fornecedor (
    id       BIGSERIAL PRIMARY KEY,
    nome     VARCHAR(120) NOT NULL,
    cnpj     VARCHAR(14),
    telefone VARCHAR(20),
    email    VARCHAR(120)
);

CREATE TABLE produto (
    id            BIGSERIAL PRIMARY KEY,
    nome          VARCHAR(120)   NOT NULL,
    descricao     VARCHAR(500),
    categoria_id  BIGINT         NOT NULL REFERENCES categoria (id),
    fornecedor_id BIGINT REFERENCES fornecedor (id),
    preco_custo   NUMERIC(10, 2) NOT NULL CHECK (preco_custo >= 0),
    preco_venda   NUMERIC(10, 2) NOT NULL CHECK (preco_venda > 0),
    ativo         BOOLEAN        NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_produto_categoria ON produto (categoria_id);

CREATE TABLE variacao (
    id             BIGSERIAL PRIMARY KEY,
    produto_id     BIGINT      NOT NULL REFERENCES produto (id),
    sku            VARCHAR(60) NOT NULL UNIQUE,
    tamanho        VARCHAR(10) NOT NULL,
    cor            VARCHAR(30) NOT NULL,
    quantidade     INTEGER     NOT NULL CHECK (quantidade >= 0),
    estoque_minimo INTEGER     NOT NULL CHECK (estoque_minimo >= 0)
);
-- RN05: mesma grade (tamanho + cor) não se repete no produto
CREATE UNIQUE INDEX uk_variacao_grade ON variacao (produto_id, LOWER(tamanho), LOWER(cor));

CREATE TABLE movimentacao (
    id              BIGSERIAL PRIMARY KEY,
    variacao_id     BIGINT      NOT NULL REFERENCES variacao (id),
    tipo            VARCHAR(30) NOT NULL,
    quantidade      INTEGER     NOT NULL CHECK (quantidade >= 0),
    saldo_anterior  INTEGER     NOT NULL,
    saldo_posterior INTEGER     NOT NULL,
    motivo          VARCHAR(255),
    responsavel     VARCHAR(80),
    data_hora       TIMESTAMP   NOT NULL
);
CREATE INDEX idx_movimentacao_variacao ON movimentacao (variacao_id, data_hora DESC);
CREATE INDEX idx_movimentacao_tipo_data ON movimentacao (tipo, data_hora);
