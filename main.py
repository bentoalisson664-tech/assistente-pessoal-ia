# ASSISTENTE PESSOAL IA

class Assistente:

    def __init__(self):
        self.nome = "Meu Assistente"
        self.usuario = "Alisson"

    def conversar(self, mensagem):
        mensagem = mensagem.lower()

        if "olá" in mensagem or "oi" in mensagem:
            return "E aí, Alisson! Como estamos hoje? 😎"

        elif "seu nome" in mensagem:
            return f"Sou o {self.nome}!"

        elif "quem sou eu" in mensagem:
            return "Você é o Alisson, meu parceiro!"

        elif "sair" in mensagem:
            return "Até mais, parceiro!"

        else:
            return "Ainda estou aprendendo. Me ensine!"

assistente = Assistente()

print("🤖 Assistente pessoal iniciado!")

while True:
    mensagem = input("Você: ")

    resposta = assistente.conversar(mensagem)

    print("Assistente:", resposta)

    if mensagem.lower() == "sair":
        break
