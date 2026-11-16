CREATE TABLE item (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    titulo VARCHAR(255) NOT NULL,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('LIVRO', 'REVISTA')),
    autor VARCHAR(150),
    edicao VARCHAR(50),
    disponivel BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE usuario (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('ALUNO', 'PROFESSOR')),
    limite_itens INTEGER NOT NULL
);

CREATE TABLE emprestimo (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_id INTEGER NOT NULL REFERENCES item(id),
    usuario_id INTEGER NOT NULL REFERENCES usuario(id),
    data_retirada DATE NOT NULL,
    data_devolucao_prevista DATE NOT NULL,
    data_devolucao DATE,
    valor_multa NUMERIC(10,2) DEFAULT 0.00
);

INSERT INTO item (codigo, titulo, tipo, autor, disponivel) VALUES
('L01', 'Estruturas de Dados', 'LIVRO', 'Szwarcfiter', FALSE),
('L02', 'Clean Code', 'LIVRO', 'Robert C. Martin', TRUE),
('L03', 'O Programador Pragmático', 'LIVRO', 'Andrew Hunt', TRUE),
('R01', 'Tech Monthly', 'REVISTA', NULL, FALSE);

INSERT INTO usuario (nome, tipo, limite_itens) VALUES
('Carlos', 'ALUNO', 3),
('Mariana', 'PROFESSOR', 5);

INSERT INTO emprestimo (item_id, usuario_id, data_retirada, data_devolucao_prevista, data_devolucao, valor_multa) VALUES
(1, 1, '2026-10-01', '2026-10-15', '2026-10-18', 1.50),
(4, 2, '2026-11-10', '2026-11-17', NULL, 0.00);