# JARVIS para Android

Aplicativo Android nativo em desenvolvimento, com interface em português brasileiro, comandos de voz básicos, síntese de fala e anotações locais.

## Estado atual

O APK atual é um protótipo funcional limitado. Ele **não é ainda um assistente de IA completo**, não fica escutando uma palavra de ativação em segundo plano e não controla livremente todo o celular.

### Recursos implementados no aplicativo Android

- Interface inicial JARVIS.
- Reconhecimento de fala por meio do serviço de voz instalado no Android.
- Resposta falada com Android Text-to-Speech, quando há voz pt-BR instalada.
- Consulta da hora.
- Abrir YouTube, Chrome e WhatsApp quando instalados.
- Abrir as configurações do Android.
- Guardar várias anotações localmente e consultar as cinco mais recentes.
- Apagar as anotações locais por comando explícito.

### Limitações conhecidas

- Comandos não listados ainda não são interpretados por um modelo de IA.
- A memória é local ao aplicativo; não é memória inteligente nem sincronizada.
- Não há palavra de ativação, escuta contínua ou execução automática em segundo plano.
- O aplicativo ainda não implementa o papel de assistente digital padrão do Android.
- Não há automação geral de tela, leitura de notificações ou controle irrestrito de configurações.

## Compilar

O workflow do GitHub Actions instala Java 17, Android SDK Platform 35 e Gradle 8.9, e executa:

```bash
gradle --no-daemon clean assembleDebug
```

O APK de depuração é publicado como artefato `jarvis-infinix-debug` quando a compilação termina com sucesso.

## Privacidade e permissões

O aplicativo solicita somente acesso ao microfone para reconhecimento de fala. As anotações ficam no armazenamento privado do aplicativo. Nenhum serviço de acessibilidade é ativado nesta versão.

## Estrutura

- `app/`: aplicativo Android Kotlin.
- `.github/workflows/android.yml`: compilação automatizada.
- `main.py` e `memory.py`: experimento Python independente; não fazem parte do APK Android.
- `PLANO.md`, `comandos.md`, `personalidade.md`: planejamento do projeto.
