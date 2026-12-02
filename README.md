# Sistema de Biblioteca · Java, PostgreSQL e análise de dados

Um sistema de biblioteca em três camadas: as **regras de empréstimo em Java 21**, um **banco PostgreSQL** com quase dois anos de movimento e uma **análise de dados em Python** que responde perguntas que a equipe da biblioteca faria.

![Empréstimos por mês, com quedas nas férias](docs/graficos/movimento_mensal.png)

## O que tem aqui

| Parte | Tecnologias | O que faz |
| --- | --- | --- |
| Regras | Java 21 (records, enums, sealed interfaces, streams), `LocalDate` e `BigDecimal` | Empréstimo, devolução, limite por tipo de usuário, multa por dia de atraso e bloqueio de quem tem multa pendente. 14 testes |
| Banco | PostgreSQL 16, Docker Compose | Estrutura com restrições e views, dados de exemplo e 9 consultas analíticas com CTE, window functions e `FILTER` |
| Dados | Python, pandas, matplotlib, seaborn, scikit-learn, Jupyter | Notebook com análise exploratória, gráficos e um modelo que estima a chance de atraso |
| Qualidade | GitHub Actions | Roda os testes Java, carrega o banco, executa todas as consultas e confere que os dados de exemplo são reproduzíveis |

## O que os dados mostram

A análise completa está em [analise/analise_biblioteca.ipynb](analise/analise_biblioteca.ipynb), que o GitHub mostra com os gráficos.

| Descoberta | O que a biblioteca pode fazer |
| --- | --- |
| Nas férias, o movimento cai para menos da metade | Inventário, compras e manutenção em janeiro e julho |
| Cada curso tem um gênero dominante (Letras: literatura brasileira; Pedagogia: infantojuvenil) | Comprar exemplares e organizar vitrines por curso |
| Revistas, alunos e época de provas concentram atrasos | Lembrete 2 dias antes do vencimento nesses casos |
| 20% dos leitores fazem 37% dos empréstimos | Programa de fidelidade e campanha para quem lê pouco |
| Dá para estimar o risco de atraso na retirada (AUC 0,58; nos 20% de maior risco, 46% atrasam contra 37% na média) | Lembretes direcionados para os empréstimos de maior risco |

![Gêneros mais lidos por curso](docs/graficos/generos_por_curso.png)

![Taxa de atraso por tipo de item, de usuário e mês](docs/graficos/atrasos.png)

> Os dados são **fictícios**. Eles vêm de uma simulação ([dados/gerar_dados.py](dados/gerar_dados.py)) que anda dia a dia e respeita as mesmas regras do código Java: só empresta o que está disponível, respeita o limite de cada usuário e cobra multa por dia de atraso. Alguns padrões foram colocados de propósito para a análise ter o que encontrar. A semente é fixa, então os dados saem sempre iguais.

## Regras de negócio

| Regra | Livro | Revista |
| --- | --- | --- |
| Prazo | 14 dias | 7 dias |
| Multa por dia de atraso | R$ 0,50 | R$ 1,00 |

- Alunos levam até 3 itens ao mesmo tempo, professores até 5.
- Quem tem multa pendente só pega outro item depois de pagar.
- Um item só tem um empréstimo em aberto por vez. O Java confere, e o banco também garante, com um índice único parcial.
- A disponibilidade não fica numa coluna: ela é calculada a partir dos empréstimos em aberto, então nunca fica desatualizada.

## Como rodar

**Regras em Java** (precisa do JDK 21 ou mais novo):

```bash
./testes.sh     # 14 testes
./executar.sh   # demonstração no terminal
```

No Windows, use o Git Bash, ou rode os comandos de dentro dos scripts.

**Banco** (precisa do Docker):

```bash
docker compose up -d
docker compose exec -T banco psql -U biblioteca -d biblioteca < sql/consultas.sql
```

**Análise:**

```bash
python -m venv .venv && source .venv/bin/activate   # no Windows: .venv\Scripts\activate
pip install -r analise/requirements.txt
cd analise && jupyter notebook analise_biblioteca.ipynb
```

## Estrutura

```
src/main/java/biblioteca   regras: Biblioteca, Emprestimo, Item (Livro, Revista), Usuario, TipoUsuario
src/test/java/biblioteca   testes das regras, sem dependências externas
sql/init                   estrutura do banco e dados de exemplo (carregados pelo Docker)
sql/consultas.sql          consultas analíticas
dados/gerar_dados.py       simulação que gera os dados de exemplo
analise/                   notebook, conexão com o banco e dependências
docs/graficos              gráficos gerados pelo notebook
```

## Próximos passos

- API REST com Spring Boot e JPA usando o mesmo banco
- Painel interativo com Plotly Dash
- Lembretes automáticos para os empréstimos de maior risco

## Autora

Camila Satie · [GitHub](https://github.com/camilasatie99) · [LinkedIn](https://www.linkedin.com/in/camila-satie-44247493/) · camilasatie99@gmail.com
