import json
import os

ARQUIVO = "memoria.json"

def carregar_memoria():
    if os.path.exists(ARQUIVO):
        with open(ARQUIVO, "r", encoding="utf-8") as arquivo:
            return json.load(arquivo)
    return []

def salvar_memoria(memoria):
    with open(ARQUIVO, "w", encoding="utf-8") as arquivo:
        json.dump(memoria, arquivo, ensure_ascii=False, indent=4)

def adicionar_memoria(informacao):
    memoria = carregar_memoria()
    memoria.append(informacao)
    salvar_memoria(memoria)

def consultar_memoria():
    return carregar_memoria()
