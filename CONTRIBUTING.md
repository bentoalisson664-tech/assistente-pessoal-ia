# Como contribuir

Obrigado por ajudar a melhorar o JARVIS.

## Antes de enviar alterações

1. Abra uma issue descrevendo o problema ou a melhoria.
2. Faça uma alteração pequena e focada.
3. Não inclua chaves de API, tokens, senhas, dados pessoais ou arquivos de configuração locais.
4. Preserve as permissões e confirmações exigidas pelo Android para ações sensíveis.
5. Atualize a documentação quando mudar comandos, permissões ou comportamento.

## Testes do protótipo Python

O protótipo usa apenas a biblioteca padrão do Python. Na raiz do repositório, execute:

```bash
python -m unittest discover -s tests -v
```

## Android

Compile pelo workflow **Build JARVIS Android** na aba Actions. Antes de instalar no aparelho principal, valide permissões, microfone, notificações e consumo de bateria em um dispositivo de teste.

## Segurança e privacidade

- Nunca faça commit de segredos.
- Não tente contornar permissões, telas protegidas ou confirmações do Android.
- Explique claramente quando uma função depende de internet, acessibilidade ou serviços do fabricante.
- Relate vulnerabilidades de forma responsável, sem publicar dados de terceiros.
