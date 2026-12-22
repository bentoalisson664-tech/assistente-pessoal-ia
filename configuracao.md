# Configuração do JARVIS

## Aplicativo Android
- Linguagem: Kotlin.
- Android SDK: compileSdk 35.
- Java: 17.
- Gradle: 8.9.
- Android Gradle Plugin: 8.7.3.
- Kotlin Gradle Plugin: 2.0.21.
- Identificador: com.alisson.jarvis.
- Min SDK: 26.
- Target SDK: 35.

## Permissões
O protótipo solicita permissão de microfone para reconhecimento de voz. Não utiliza serviço de acessibilidade nesta versão.

## Compilação
O GitHub Actions executa `gradle --no-daemon clean assembleDebug` e publica o APK de depuração como artefato quando a compilação tem sucesso.

## Protótipo Python
`main.py` e `memory.py` formam um experimento de terminal independente. Não são incorporados ao aplicativo Android.
