-- Consultas analíticas da biblioteca. Rode depois de subir o banco (veja o README).
-- A data de referência dos dados de exemplo é 30/11/2026.

-- 1. Acervo e disponibilidade agora
SELECT codigo, titulo, tipo, genero, disponivel
FROM vw_disponibilidade
ORDER BY disponivel, titulo;

-- 2. Empréstimos atrasados em aberto, do mais atrasado para o menos
SELECT nome, tipo_usuario, titulo, data_devolucao_prevista, dias_atraso
FROM vw_emprestimo
WHERE em_aberto AND dias_atraso > 0
ORDER BY dias_atraso DESC;

-- 3. Total de multas por usuário (inclui quem nunca pagou multa)
SELECT u.nome, u.tipo, COALESCE(SUM(e.valor_multa), 0) AS total_multas
FROM usuario u
LEFT JOIN emprestimo e ON e.usuario_id = u.id
GROUP BY u.id, u.nome, u.tipo
ORDER BY total_multas DESC
LIMIT 10;

-- 4. Itens que nunca foram emprestados
SELECT i.codigo, i.titulo, i.genero
FROM item i
LEFT JOIN emprestimo e ON e.item_id = i.id
WHERE e.id IS NULL;

-- 5. Os 3 títulos mais emprestados de cada gênero (window function com RANK)
WITH por_titulo AS (
    SELECT genero, titulo, COUNT(*) AS emprestimos
    FROM vw_emprestimo
    GROUP BY genero, titulo
)
SELECT genero, titulo, emprestimos, posicao
FROM (
    SELECT *, RANK() OVER (PARTITION BY genero ORDER BY emprestimos DESC) AS posicao
    FROM por_titulo
) ranking
WHERE posicao <= 3
ORDER BY genero, posicao;

-- 6. Empréstimos por mês, com média móvel de 3 meses
SELECT mes,
       COUNT(*) AS emprestimos,
       ROUND(AVG(COUNT(*)) OVER (ORDER BY mes ROWS BETWEEN 2 PRECEDING AND CURRENT ROW), 1) AS media_movel_3m
FROM vw_emprestimo
GROUP BY mes
ORDER BY mes;

-- 7. Taxa de atraso por tipo de item e de usuário (FILTER)
SELECT tipo_item, tipo_usuario,
       COUNT(*) AS emprestimos,
       COUNT(*) FILTER (WHERE dias_atraso > 0) AS atrasados,
       ROUND(100.0 * COUNT(*) FILTER (WHERE dias_atraso > 0) / COUNT(*), 1) AS pct_atraso
FROM vw_emprestimo
GROUP BY tipo_item, tipo_usuario
ORDER BY pct_atraso DESC;

-- 8. Gênero preferido de cada curso (CTE + ROW_NUMBER)
WITH gosto AS (
    SELECT curso, genero, COUNT(*) AS emprestimos,
           ROW_NUMBER() OVER (PARTITION BY curso ORDER BY COUNT(*) DESC) AS ordem,
           ROUND(100.0 * COUNT(*) / SUM(COUNT(*)) OVER (PARTITION BY curso), 1) AS pct_do_curso
    FROM vw_emprestimo
    GROUP BY curso, genero
)
SELECT curso, genero AS genero_preferido, emprestimos, pct_do_curso
FROM gosto
WHERE ordem = 1
ORDER BY curso;

-- 9. Leitores assíduos: mais de 30 empréstimos e quase nenhum atraso
SELECT nome, tipo_usuario, curso, COUNT(*) AS emprestimos,
       ROUND(100.0 * COUNT(*) FILTER (WHERE dias_atraso > 0) / COUNT(*), 1) AS pct_atraso
FROM vw_emprestimo
GROUP BY usuario_id, nome, tipo_usuario, curso
HAVING COUNT(*) > 30
ORDER BY pct_atraso, emprestimos DESC
LIMIT 10;
