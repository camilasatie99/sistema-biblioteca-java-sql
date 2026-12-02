-- Estrutura do banco da biblioteca (PostgreSQL 16).
-- A disponibilidade de um item não é guardada em coluna: ela vem dos empréstimos em aberto (veja a view).

CREATE TABLE item (
    id               INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo           VARCHAR(10)  NOT NULL UNIQUE,
    titulo           VARCHAR(200) NOT NULL,
    tipo             VARCHAR(10)  NOT NULL CHECK (tipo IN ('LIVRO', 'REVISTA')),
    autor            VARCHAR(150),
    genero           VARCHAR(40)  NOT NULL,
    ano_publicacao   SMALLINT     CHECK (ano_publicacao BETWEEN 1800 AND 2100),
    edicao           VARCHAR(30),
    CHECK (tipo = 'REVISTA' OR autor IS NOT NULL)
);

CREATE TABLE usuario (
    id               INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome             VARCHAR(150) NOT NULL,
    tipo             VARCHAR(10)  NOT NULL CHECK (tipo IN ('ALUNO', 'PROFESSOR')),
    curso            VARCHAR(60)  NOT NULL,
    limite_itens     SMALLINT     NOT NULL CHECK (limite_itens > 0),
    data_cadastro    DATE         NOT NULL
);

CREATE TABLE emprestimo (
    id                       INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_id                  INTEGER NOT NULL REFERENCES item (id),
    usuario_id               INTEGER NOT NULL REFERENCES usuario (id),
    data_retirada            DATE    NOT NULL,
    data_devolucao_prevista  DATE    NOT NULL,
    data_devolucao           DATE,
    valor_multa              NUMERIC(8, 2) NOT NULL DEFAULT 0 CHECK (valor_multa >= 0),
    CHECK (data_devolucao_prevista > data_retirada),
    CHECK (data_devolucao IS NULL OR data_devolucao >= data_retirada)
);

-- Um item só pode ter um empréstimo em aberto por vez: o próprio banco garante.
CREATE UNIQUE INDEX uq_emprestimo_aberto ON emprestimo (item_id) WHERE data_devolucao IS NULL;
CREATE INDEX idx_emprestimo_usuario ON emprestimo (usuario_id);
CREATE INDEX idx_emprestimo_retirada ON emprestimo (data_retirada);

-- Empréstimos com tudo o que as análises precisam, já calculado.
-- "Hoje" é a data de referência dos dados de exemplo, para as consultas darem sempre o mesmo resultado.
CREATE VIEW vw_emprestimo AS
SELECT e.id,
       e.data_retirada,
       e.data_devolucao_prevista,
       e.data_devolucao,
       e.valor_multa,
       date_trunc('month', e.data_retirada)::date            AS mes,
       i.codigo, i.titulo, i.tipo AS tipo_item, i.genero,
       u.id AS usuario_id, u.nome, u.tipo AS tipo_usuario, u.curso,
       e.data_devolucao IS NULL                               AS em_aberto,
       GREATEST(COALESCE(e.data_devolucao, DATE '2026-11-30') - e.data_devolucao_prevista, 0) AS dias_atraso
FROM emprestimo e
JOIN item i    ON i.id = e.item_id
JOIN usuario u ON u.id = e.usuario_id;

CREATE VIEW vw_disponibilidade AS
SELECT i.codigo, i.titulo, i.tipo, i.genero,
       NOT EXISTS (SELECT 1 FROM emprestimo e WHERE e.item_id = i.id AND e.data_devolucao IS NULL) AS disponivel
FROM item i;
