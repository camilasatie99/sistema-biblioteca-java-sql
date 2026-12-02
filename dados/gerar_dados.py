"""Gera dados FICTÍCIOS para a biblioteca: acervo, usuários e quase dois anos de empréstimos.

A simulação anda dia a dia e respeita as mesmas regras do código Java:
um item só sai se estiver disponível, cada usuário tem limite de itens e o atraso gera multa por dia.

Alguns padrões foram colocados de propósito, para a análise ter o que descobrir:
- mais movimento em períodos de aula e de provas, menos nas férias;
- cada curso prefere certos gêneros;
- revistas (prazo de 7 dias) atrasam mais que livros, e alunos atrasam mais que professores;
- atrasos aumentam em época de provas e no fim do ano.

Uso: python dados/gerar_dados.py  ->  escreve sql/init/02_dados.sql
"""
from __future__ import annotations

import random
from datetime import date, timedelta
from pathlib import Path

SEMENTE = 2026
INICIO, FIM = date(2025, 1, 6), date(2026, 11, 30)  # FIM é o "hoje" dos dados
DESTINO = Path(__file__).resolve().parents[1] / "sql" / "init" / "02_dados.sql"

LIVROS = {
    "Computação": [
        ("Clean Code", "Robert C. Martin", 2008), ("O Programador Pragmático", "Andrew Hunt e David Thomas", 1999),
        ("Entendendo Algoritmos", "Aditya Bhargava", 2016), ("Python Fluente", "Luciano Ramalho", 2015),
        ("Estruturas de Dados e Algoritmos", "Jayme Szwarcfiter", 1994), ("Use a Cabeça! Java", "Kathy Sierra", 2005),
        ("Arquitetura Limpa", "Robert C. Martin", 2017), ("Domain-Driven Design", "Eric Evans", 2003),
        ("Introdução à Ciência de Dados", "Joel Grus", 2015), ("Sistemas de Banco de Dados", "Elmasri e Navathe", 1989),
    ],
    "Literatura brasileira": [
        ("Dom Casmurro", "Machado de Assis", 1899), ("Memórias Póstumas de Brás Cubas", "Machado de Assis", 1881),
        ("Vidas Secas", "Graciliano Ramos", 1938), ("O Cortiço", "Aluísio Azevedo", 1890),
        ("Capitães da Areia", "Jorge Amado", 1937), ("A Hora da Estrela", "Clarice Lispector", 1977),
        ("Grande Sertão: Veredas", "Guimarães Rosa", 1956), ("Quarto de Despejo", "Carolina Maria de Jesus", 1960),
        ("Torto Arado", "Itamar Vieira Junior", 2019),
    ],
    "Ficção científica": [
        ("1984", "George Orwell", 1949), ("Admirável Mundo Novo", "Aldous Huxley", 1932),
        ("Fahrenheit 451", "Ray Bradbury", 1953), ("Duna", "Frank Herbert", 1965),
        ("Neuromancer", "William Gibson", 1984), ("Fundação", "Isaac Asimov", 1951),
        ("Eu, Robô", "Isaac Asimov", 1950),
    ],
    "Infantojuvenil": [
        ("O Pequeno Príncipe", "Antoine de Saint-Exupéry", 1943), ("Extraordinário", "R. J. Palacio", 2012),
        ("O Menino Maluquinho", "Ziraldo", 1980), ("A Bolsa Amarela", "Lygia Bojunga", 1976),
        ("Reinações de Narizinho", "Monteiro Lobato", 1931), ("Diário de um Banana", "Jeff Kinney", 2007),
    ],
    "Matemática": [
        ("O Homem que Calculava", "Malba Tahan", 1938), ("Cálculo, volume 1", "James Stewart", 1987),
        ("Estatística Básica", "Bussab e Morettin", 1981), ("O Último Teorema de Fermat", "Simon Singh", 1997),
    ],
    "História": [
        ("Sapiens", "Yuval Noah Harari", 2011), ("1808", "Laurentino Gomes", 2007),
        ("Brasil: Uma Biografia", "Lilia Schwarcz e Heloisa Starling", 2015), ("Os Sertões", "Euclides da Cunha", 1902),
    ],
    "Gestão": [
        ("Rápido e Devagar", "Daniel Kahneman", 2011), ("Hábitos Atômicos", "James Clear", 2018),
        ("A Startup Enxuta", "Eric Ries", 2011), ("Essencialismo", "Greg McKeown", 2014),
    ],
}
REVISTAS = [("Tech Monthly", "Tecnologia"), ("Ciência Hoje", "Ciências"), ("Superinteressante", "Ciências"),
            ("Revista de Educação", "Educação"), ("Exame", "Negócios")]

CURSOS = {  # curso -> pesos de preferência por gênero
    "Análise e Desenvolvimento de Sistemas": {"Computação": 8, "Ficção científica": 3, "Matemática": 2, "Tecnologia": 3},
    "Engenharia": {"Matemática": 7, "Computação": 3, "Ficção científica": 2, "Ciências": 3},
    "Letras": {"Literatura brasileira": 9, "Ficção científica": 2, "História": 2, "Infantojuvenil": 2},
    "Pedagogia": {"Infantojuvenil": 8, "Literatura brasileira": 3, "Educação": 4, "História": 1},
    "Administração": {"Gestão": 8, "História": 2, "Negócios": 4, "Matemática": 1},
}
NOMES = ["Ana", "Bruno", "Camila", "Diego", "Eduarda", "Felipe", "Gabriela", "Heitor", "Isabela", "João", "Larissa",
         "Lucas", "Mariana", "Matheus", "Natália", "Otávio", "Paula", "Rafael", "Sofia", "Thiago", "Valentina", "Vinícius",
         "Yasmin", "Pedro", "Beatriz", "Gustavo", "Júlia", "Leonardo", "Manuela", "Enzo"]
SOBRENOMES = ["Silva", "Santos", "Oliveira", "Souza", "Lima", "Pereira", "Costa", "Ferreira", "Almeida", "Nakamura",
              "Rodrigues", "Carvalho", "Gomes", "Ribeiro", "Martins", "Araújo", "Barbosa", "Rocha", "Dias", "Tanaka"]

# Fator de movimento por mês: férias em jan, jul e dez; picos em provas (jun e nov).
MOVIMENTO = {1: 0.35, 2: 0.8, 3: 1.1, 4: 1.1, 5: 1.25, 6: 1.35, 7: 0.45, 8: 1.0, 9: 1.1, 10: 1.2, 11: 1.35, 12: 0.5}


def acervo(r: random.Random) -> list[dict]:
    itens, n = [], 1
    for genero, livros in LIVROS.items():
        for titulo, autor, ano in livros:
            copias = r.choices([1, 2, 3], weights=[5, 4, 2])[0]
            for _ in range(copias):
                itens.append({"codigo": f"L{n:03d}", "titulo": titulo, "tipo": "LIVRO", "autor": autor,
                              "genero": genero, "ano": ano, "edicao": None})
                n += 1
    m = 1
    for titulo, genero in REVISTAS:
        for numero in r.sample(range(100, 300), 3):
            itens.append({"codigo": f"R{m:03d}", "titulo": titulo, "tipo": "REVISTA", "autor": None,
                          "genero": genero, "ano": r.choice([2025, 2026]), "edicao": f"nº {numero}"})
            m += 1
    return itens


def usuarios(r: random.Random) -> list[dict]:
    lista, vistos = [], set()
    while len(lista) < 160:
        nome = f"{r.choice(NOMES)} {r.choice(SOBRENOMES)}"
        if nome in vistos:
            continue
        vistos.add(nome)
        professor = len(lista) >= 140
        lista.append({
            "id": len(lista) + 1, "nome": nome, "tipo": "PROFESSOR" if professor else "ALUNO",
            "curso": r.choice(list(CURSOS)), "limite": 5 if professor else 3,
            "cadastro": INICIO - timedelta(days=r.randint(0, 900)),
            "ritmo": r.uniform(0.4, 1.0) if professor else r.lognormvariate(-0.3, 0.6),  # alguns leem muito
            "pontual": r.uniform(0.75, 0.95) if professor else r.uniform(0.45, 0.9),
        })
    return lista


def simular(r: random.Random, itens: list[dict], pessoas: list[dict]) -> list[dict]:
    emprestimos, abertos = [], {}  # codigo -> emprestimo aberto
    por_usuario = {p["id"]: 0 for p in pessoas}
    dia = INICIO
    while dia <= FIM:
        # devoluções do dia
        for codigo, e in list(abertos.items()):
            if e["devolve_em"] == dia:
                e["data_devolucao"] = dia
                del abertos[codigo]
                por_usuario[e["usuario"]["id"]] -= 1
        if dia.weekday() < 6:  # biblioteca fecha aos domingos
            procura = 4.5 * MOVIMENTO[dia.month] * (0.6 if dia.weekday() == 5 else 1)
            for _ in range(int(procura) + (r.random() < procura % 1)):
                pessoa = r.choices(pessoas, weights=[p["ritmo"] for p in pessoas])[0]
                if por_usuario[pessoa["id"]] >= pessoa["limite"]:
                    continue
                gostos = CURSOS[pessoa["curso"]]
                livres = [i for i in itens if i["codigo"] not in abertos]
                if not livres:
                    continue
                pesos = [gostos.get(i["genero"], 0.4) * (1.6 if i["tipo"] == "LIVRO" else 1) for i in livres]
                item = r.choices(livres, weights=pesos)[0]
                prazo = 14 if item["tipo"] == "LIVRO" else 7
                previsto = dia + timedelta(days=prazo)
                chance_pontual = pessoa["pontual"] - (0.18 if item["tipo"] == "REVISTA" else 0) \
                    - (0.12 if previsto.month in (6, 11, 12) else 0)
                if r.random() < chance_pontual:
                    devolve = dia + timedelta(days=r.randint(max(1, prazo // 3), prazo))
                else:
                    devolve = previsto + timedelta(days=max(1, int(r.expovariate(1 / 5))))
                e = {"item": item, "usuario": pessoa, "data_retirada": dia, "previsto": previsto,
                     "devolve_em": devolve, "data_devolucao": None}
                emprestimos.append(e)
                abertos[item["codigo"]] = e
                por_usuario[pessoa["id"]] += 1
        dia += timedelta(days=1)
    for e in emprestimos:
        fim = e["data_devolucao"] or FIM
        atraso = max(0, (fim - e["previsto"]).days)
        multa = 0.5 if e["item"]["tipo"] == "LIVRO" else 1.0
        e["multa"] = atraso * multa if e["data_devolucao"] else 0  # multa só é lançada na devolução
    return emprestimos


def sql_texto(v) -> str:
    if v is None:
        return "NULL"
    if isinstance(v, (int, float)):
        return f"{v:.2f}" if isinstance(v, float) else str(v)
    if isinstance(v, date):
        return f"DATE '{v.isoformat()}'"
    return "'" + str(v).replace("'", "''") + "'"


def linhas(valores: list[list]) -> str:
    return ",\n".join("(" + ", ".join(sql_texto(v) for v in linha) + ")" for linha in valores)


def main() -> None:
    r = random.Random(SEMENTE)
    itens, pessoas = acervo(r), usuarios(r)
    emprestimos = simular(r, itens, pessoas)
    indice = {i["codigo"]: n for n, i in enumerate(itens, start=1)}
    partes = [
        "-- Dados FICTÍCIOS gerados por dados/gerar_dados.py (semente fixa). Não edite à mão.",
        "INSERT INTO item (codigo, titulo, tipo, autor, genero, ano_publicacao, edicao) VALUES\n" + linhas(
            [[i["codigo"], i["titulo"], i["tipo"], i["autor"], i["genero"], i["ano"], i["edicao"]] for i in itens]) + ";",
        "INSERT INTO usuario (nome, tipo, curso, limite_itens, data_cadastro) VALUES\n" + linhas(
            [[p["nome"], p["tipo"], p["curso"], p["limite"], p["cadastro"]] for p in pessoas]) + ";",
    ]
    for inicio in range(0, len(emprestimos), 500):
        bloco = emprestimos[inicio:inicio + 500]
        partes.append(
            "INSERT INTO emprestimo (item_id, usuario_id, data_retirada, data_devolucao_prevista, data_devolucao, "
            "valor_multa) VALUES\n" + linhas([[indice[e["item"]["codigo"]], e["usuario"]["id"], e["data_retirada"],
                                              e["previsto"], e["data_devolucao"], float(e["multa"])] for e in bloco]) + ";")
    DESTINO.write_text("\n\n".join(partes) + "\n", encoding="utf-8")
    abertos = sum(1 for e in emprestimos if e["data_devolucao"] is None)
    print(f"{len(itens)} itens, {len(pessoas)} usuários, {len(emprestimos)} empréstimos ({abertos} em aberto) -> {DESTINO}")


if __name__ == "__main__":
    main()
