from memory import adicionar_memoria, consultar_memoria

print("🤖 Assistente pessoal iniciado!")
print("Digite 'sair' para encerrar.")
print("Digite 'lembrar:' para guardar uma informação.")
print("Digite 'memoria' para consultar.")

while True:
    mensagem = input("Você: ")

    if mensagem.lower() == "sair":
        print("Até mais, parceiro! 😎")
        break

    elif mensagem.lower().startswith("lembrar:"):
        informacao = mensagem[8:].strip()
        adicionar_memoria(informacao)
        print("Assistente: Informação guardada!")

    elif mensagem.lower() == "memoria":
        print("Assistente:", consultar_memoria())

    else:
        print("Assistente: Estou aprendendo, Alisson!")
