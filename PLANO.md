# JARVIS — plano do projeto

## Objetivo
Desenvolver um assistente pessoal para Android, em português brasileiro, com recursos de voz, inteligência artificial e automação gradual do dispositivo.

## Estado atual — protótipo Android
Implementado:
- Aplicativo nativo Kotlin com tela inicial.
- Reconhecimento de voz acionado pelo usuário.
- Resposta por síntese de voz, quando disponível no aparelho.
- Consulta de horário.
- Abertura de YouTube, Chrome, WhatsApp e configurações.
- Anotações locais persistentes, consulta e exclusão.

Ainda não implementado:
- Integração com um modelo de IA.
- Palavra de ativação e escuta contínua.
- Serviço de assistente digital padrão do Android.
- Automação geral de aplicativos e tela.
- Lembretes agendados e notificações.
- Memória semântica ou sincronizada.

## Próximas etapas
1. Confirmar compilação e instalação em aparelho Android real.
2. Testar reconhecimento e síntese de voz no Infinix com Android 15.
3. Implementar camada de IA com chave protegida fora do APK.
4. Criar sistema de lembretes e notificações.
5. Planejar automação Android com permissões mínimas e consentimento explícito.
6. Adicionar testes automatizados e validações de segurança.

## Princípios
- Não declarar como pronto um recurso que ainda não foi testado.
- Não embutir chaves secretas no aplicativo.
- Solicitar apenas permissões necessárias.
- Pedir confirmação antes de ações sensíveis.
