"""Interface de terminal do protótipo Python (não faz parte do APK Android)."""

from memory import adicionar_memoria, consultar_memoria


def executar() -> None:
    print("JARVIS - protótipo de terminal")
    print("Comandos: lembrar: texto | memoria | sair")

    while True:
        try:
            mensagem = input("Você: ").strip()
        except (EOFError, KeyboardInterrupt):
            print("\nJARVIS: Até mais!")
            break

        comando = mensagem.casefold()

        if comando in {"sair", "exit", "quit"}:
            print("JARVIS: Até mais!")
            break

        if comando.startswith("lembrar:"):
            informacao = mensagem.split(":", 1)[1].strip()
            if not informacao:
                print("JARVIS: Escreva a informação depois de 'lembrar:'.")
                continue
            try:
                adicionar_memoria(informacao)
            except (RuntimeError, ValueError) as erro:
                print(f"JARVIS: {erro}")
            else:
                print("JARVIS: Informação guardada.")
            continue

        if comando in {"memoria", "memória"}:
            try:
                anotacoes = consultar_memoria()
            except RuntimeError as erro:
                print(f"JARVIS: {erro}")
                continue

            if not anotacoes:
                print("JARVIS: Ainda não há anotações.")
            else:
                for indice, anotacao in enumerate(anotacoes, start=1):
                    print(f"JARVIS {indice}: {anotacao}")
            continue

        print("JARVIS: Ainda não tenho esse comando no protótipo de terminal.")


if __name__ == "__main__":
    executar()
