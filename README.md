# JARVIS para Android

Assistente de voz experimental em Kotlin e português brasileiro.

## Modo de voz contínuo experimental

- O botão ATIVAR JARVIS — SEMPRE OUVINDO inicia um serviço Android em primeiro plano.
- Uma notificação persistente informa quando o microfone está ativo.
- O reconhecimento de fala é rearmado após cada resultado, silêncio ou erro, enquanto o Android permitir.
- O assistente só executa um comando quando reconhece a palavra “Jarvis”.
- Exemplos: “Jarvis, que horas são”, “Jarvis, abrir WhatsApp”, “Jarvis, lembrar comprar leite”.
- Para desligar, use DESATIVAR JARVIS ou a ação Parar na notificação.

## Voz

A resposta usa o mecanismo Text-to-Speech instalado no Android, configurado para português brasileiro, ritmo mais lento e pitch mais baixo. O timbre depende do mecanismo e das vozes instaladas. Não é uma cópia da gravação do ator do filme nem garante uma voz britânica idêntica.

## Limitações reais

Este modo não é uma palavra de ativação nativa de baixo consumo. Ele usa sessões repetidas do SpeechRecognizer, pode depender de rede e pode ser interrompido por economia de bateria, fabricante, permissões ou políticas do Android. O usuário precisa ativá-lo com o aplicativo visível. Não há garantia de reinício após reinicialização do telefone.

IA conversacional, voz neural personalizada, botão flutuante e automação ampla do sistema ainda não estão implementados. Os comandos atuais são locais e limitados.

## Compilação

O GitHub Actions compila o aplicativo Android e publica o artefato jarvis-infinix-debug quando o APK é gerado.

## Privacidade

O microfone é usado durante o serviço explicitamente iniciado pelo usuário. Uma notificação contínua informa que o JARVIS está ativo. As anotações ficam no armazenamento privado do aplicativo.
