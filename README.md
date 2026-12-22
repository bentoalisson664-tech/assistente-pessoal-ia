# JARVIS para Android

Assistente de voz experimental em Kotlin e português brasileiro.

## Integração com o assistente padrão do Android

O aplicativo declara um `VoiceInteractionService` e uma sessão de voz para que o Android possa oferecer o JARVIS na seleção de assistente padrão. Na tela inicial, toque em **DEFINIR JARVIS COMO ASSISTENTE DO ANDROID** e aceite a escolha do sistema. Depois, use o gesto ou botão de assistente configurado no aparelho.

Quando a sessão é aberta pelo Android, o JARVIS solicita iniciar seu serviço de voz. A disponibilidade do microfone depende das permissões e das restrições da versão do Android e do fabricante.

## Escuta contínua experimental

O botão **ATIVAR ESCUTA CONTÍNUA EXPERIMENTAL** inicia um serviço Android em primeiro plano. Uma notificação persistente informa quando o microfone está ativo. O reconhecimento de fala é rearmado após cada resultado, silêncio ou erro, enquanto o Android permitir. O assistente executa comandos após reconhecer “Jarvis”. Exemplos: “Jarvis, que horas são”, “Jarvis, abrir WhatsApp”, “Jarvis, lembrar comprar leite”.

## Limitações importantes

Ser o assistente padrão permite invocação pelo mecanismo/gesto do Android; isso **não** fornece automaticamente uma palavra de ativação “Jarvis” sempre ativa. O modo contínuo usa sessões repetidas do `SpeechRecognizer`, não um detector de palavra-chave de baixo consumo. Pode depender de rede, consumir bateria e ser interrompido pelas políticas do Android ou da Infinix. Hotword nativa em hardware exige suporte específico do fabricante/serviço de reconhecimento e não é garantida por um aplicativo comum.

IA conversacional, voz neural personalizada e automação ampla do sistema ainda não estão implementadas. Os comandos atuais são locais e limitados.

## Voz e privacidade

A resposta usa o mecanismo Text-to-Speech instalado no Android, configurado para português brasileiro, ritmo mais lento e pitch mais baixo. O timbre depende das vozes instaladas. As anotações ficam no armazenamento privado do aplicativo. O microfone só é usado quando um modo de voz é iniciado e permitido pelo Android.

## Compilação

O GitHub Actions compila o projeto Android e publica o artefato `jarvis-infinix-debug` quando o APK é gerado.

## Conversa por texto

Na tela inicial, toque em **ABRIR CONVERSA POR TEXTO COM JARVIS** para conversar sem ativar o microfone. A tela reutiliza a cadeia de provedores configurados, as chaves protegidas pelo Android Keystore, o modelo LiteRT-LM instalado (quando disponível), as respostas locais e o histórico recente de conversa. Sem um provedor ou modelo generativo, o modo offline responde apenas a comandos e perguntas locais conhecidos.

## Novos comandos de voz offline

Com a escuta de voz ativa, também é possível dizer: “Jarvis, que dia é hoje”, “Jarvis, quanto tem de bateria”, “Jarvis, qual é meu celular”, “Jarvis, aumentar volume”, “Jarvis, diminuir volume”, “Jarvis, silenciar” e “Jarvis, reativar som”. Os comandos de volume atuam no áudio de mídia e exibem o controle do Android. A disponibilidade depende das permissões e políticas do aparelho.

## Melhorias de segurança e confiabilidade

- O comando **“Jarvis, ajuda”** apresenta as funções disponíveis mesmo sem internet.
- As anotações por voz são limitadas a 500 caracteres cada e o aplicativo mantém as 100 mais recentes.
- A leitura de tela evita incluir o conteúdo digitado em campos editáveis e campos de senha.
- O comando de toque tenta localizar o elemento e seus contêineres clicáveis próximos, reduzindo falhas em botões cujo texto fica dentro de outro elemento.
- O tratamento das respostas dos provedores aceita múltiplos blocos de texto e lida com respostas de erro sem corpo HTTP.

Essas melhorias não removem as permissões do Android nem permitem controlar telas protegidas. A automação depende do serviço de acessibilidade ativado pelo usuário.

## Novos atalhos por voz

Com a escuta do JARVIS ativa, você também pode dizer:
- **“Jarvis, pesquisar previsão do tempo”** para abrir a pesquisa web.
- **“Jarvis, ligar para 11999999999”** para abrir o discador com o número preenchido; a ligação ainda precisa ser confirmada por você.
- **“Jarvis, abrir site exemplo.com”** ou **“Jarvis, acesse exemplo.com”** para abrir um endereço no navegador.
- **“Jarvis, definir alarme para 07:30”** para abrir o relógio com o horário preparado; confirme e salve o alarme no aplicativo do relógio.
- **“Jarvis, temporizador de 10 minutos”** para abrir o relógio com a duração preparada; confirme o início no aplicativo do relógio.

Esses atalhos usam intents públicos do Android e não recebem permissões para realizar chamadas ou ações sensíveis sem confirmação do usuário.

## Instalação no Infinix (Android 15)

1. Aguarde o workflow **Build JARVIS Android** terminar com status **Success** na aba Actions do GitHub.
2. Abra a execução mais recente e baixe o artefato **jarvis-infinix-debug**.
3. Extraia o ZIP e instale o arquivo `app-debug.apk`. Se o Android solicitar, permita a instalação desta fonte.
4. Abra o JARVIS e conceda microfone e notificações. Para comandos que interagem com a interface, ative manualmente **JARVIS - Controle por voz** em Acessibilidade.
5. Opcionalmente, escolha JARVIS como assistente padrão nas configurações do Android.

O APK debug não é uma versão publicada na Play Store. A instalação não concede controle irrestrito do sistema: chamadas, alarmes, permissões, telas protegidas e várias ações continuam sujeitas às confirmações e limites do Android. A compatibilidade final precisa ser validada no aparelho Infinix.
