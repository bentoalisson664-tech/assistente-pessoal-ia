# Cérebro generativo local do JARVIS

O JARVIS integra o runtime oficial LiteRT-LM para executar um modelo de linguagem no próprio Android.

## Instalar o modelo

1. Obtenha um modelo já convertido e empacotado no formato LiteRT-LM (arquivo `.litertlm`) compatível com o runtime.
2. Não selecione um checkpoint bruto do Hugging Face, um arquivo GGUF ou um modelo TFLite comum: esses formatos não são intercambiáveis com `.litertlm`.
3. Abra o JARVIS e toque em **INSTALAR CÉREBRO GENERATIVO OFFLINE (.LITERTLM)**.
4. Selecione o arquivo `.litertlm`. O JARVIS copia o arquivo para o armazenamento privado do aplicativo e tenta inicializá-lo usando o backend CPU.
5. Quando a tela informar que o cérebro local foi carregado, perguntas podem ser respondidas sem rede e sem chaves de API. Se houver provedores online configurados, eles continuam sendo tentados primeiro; o modelo local é o fallback.

## Limitações e segurança

- O modelo não é embutido no APK: o usuário precisa fornecer o arquivo. Isso evita gerar um APK gigantesco e permite trocar o modelo.
- O tamanho do modelo e o desempenho dependem da RAM, armazenamento, chipset e quantização. A integração não presume compatibilidade com todos os aparelhos ou modelos.
- A primeira inicialização pode demorar e exige espaço livre para o arquivo e cache.
- O app usa CPU para priorizar compatibilidade; não promete aceleração por GPU/NPU.
- O serviço de voz do Android e o reconhecimento de fala podem continuar dependendo do serviço de reconhecimento instalado no aparelho. O cérebro generativo local, por si só, não torna todo o pipeline de voz offline.
- A escuta contínua permanece experimental e sujeita às políticas de microfone, bateria e execução em segundo plano do Android.

## Referências técnicas

- [LiteRT-LM oficial](https://github.com/google-ai-edge/LiteRT-LM)
- [Guia de modelos LiteRT-LM](https://github.com/google-ai-edge/LiteRT-LM/tree/main/models)
- [Modelos Liquid AI LFM no ecossistema LiteRT-LM](https://github.com/google-ai-edge/LiteRT-LM/tree/main/models/lfm2)
