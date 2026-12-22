"""Armazenamento simples e local de anotações para o protótipo Python."""

import json
from pathlib import Path
from typing import Any

ARQUIVO = Path(__file__).resolve().with_name("memoria.json")


def carregar_memoria() -> list[str]:
    """Carrega anotações; retorna lista vazia se o arquivo ainda não existir."""
    if not ARQUIVO.exists():
        return []

    try:
        with ARQUIVO.open("r", encoding="utf-8") as arquivo:
            dados: Any = json.load(arquivo)
    except (OSError, json.JSONDecodeError) as erro:
        raise RuntimeError(f"Não foi possível ler a memória: {erro}") from erro

    if not isinstance(dados, list) or not all(isinstance(item, str) for item in dados):
        raise RuntimeError("O arquivo de memória contém um formato inválido.")

    return dados


def salvar_memoria(memoria: list[str]) -> None:
    """Salva a lista de anotações em UTF-8."""
    if not all(isinstance(item, str) for item in memoria):
        raise TypeError("Todas as anotações precisam ser textos.")

    temporario = ARQUIVO.with_suffix(".json.tmp")
    try:
        with temporario.open("w", encoding="utf-8") as arquivo:
            json.dump(memoria, arquivo, ensure_ascii=False, indent=2)
        temporario.replace(ARQUIVO)
    except OSError as erro:
        try:
            temporario.unlink(missing_ok=True)
        except OSError:
            pass
        raise RuntimeError(f"Não foi possível salvar a memória: {erro}") from erro


def adicionar_memoria(informacao: str) -> None:
    """Adiciona uma anotação não vazia."""
    texto = informacao.strip()
    if not texto:
        raise ValueError("A anotação não pode estar vazia.")

    memoria = carregar_memoria()
    memoria.append(texto)
    salvar_memoria(memoria)


def consultar_memoria() -> list[str]:
    """Retorna todas as anotações salvas."""
    return carregar_memoria()
