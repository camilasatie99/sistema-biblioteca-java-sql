"""Conexão com o banco da biblioteca para as análises.

Usa SQLAlchemy + psycopg quando estão instalados (requirements.txt). Se não estiverem, cai no cliente `psql`
exportando CSV, o que basta para ler os dados.
"""
from __future__ import annotations

import io
import os
import shutil
import subprocess

import pandas as pd

URL = os.environ.get("BIBLIOTECA_URL", "postgresql://biblioteca:biblioteca@localhost:5432/biblioteca")


def consultar(sql: str) -> pd.DataFrame:
    try:
        from sqlalchemy import create_engine, text
        motor = create_engine(URL.replace("postgresql://", "postgresql+psycopg://", 1))
        with motor.connect() as conexao:
            return pd.read_sql(text(sql), conexao)
    except ModuleNotFoundError:
        if not shutil.which("psql"):
            raise RuntimeError("Instale as dependências (pip install -r analise/requirements.txt) ou o cliente psql.")
        saida = subprocess.run(["psql", URL, "--csv", "-c", sql], check=True, capture_output=True, text=True).stdout
        return pd.read_csv(io.StringIO(saida))
