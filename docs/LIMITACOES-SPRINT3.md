# Limitacoes e registros da Sprint 3

## Limitacoes conhecidas
1. **Pontuacao nao verificavel.** O servidor nao executa a logica do jogo; so recebe `score` e `durationSeconds` do cliente. Um cliente modificado (ou qualquer pessoa com um token) pode enviar pontuacoes falsas. Os limites de validacao (0..1e9, duracao ate 24 h) apenas barram valores absurdos. Mitigar de verdade exigiria simular a partida no servidor ou enviar replays/eventos para verificacao.
2. **Ranking exige login.** Por leitura literal da T6, `/api/ranking` tambem devolve 401 sem token. Se o ranking global precisar ser publico (ex.: convidado), basta tirar `/api/ranking/**` de `WebConfig`.
3. **Sem logout/revogacao no servidor.** Tokens sao JWT sem estado; valem ate expirar (padrao 60 min). Sem refresh token.
4. **Sem limite de tentativas de login** (rate limiting) e sem HTTPS embutido; em producao use proxy reverso com TLS.
5. **H2 em arquivo** por padrao (adequado ao projeto academico). `ddl-auto=update` cria/atualiza o esquema; nao ha migracoes versionadas.
6. Ranking calculado a cada consulta (agregacao `max/group by`); suficiente para o volume esperado, sem cache.

## O que foi verificado
- `./gradlew test` e `./gradlew build` no `server/` e na raiz (cliente): passam. Ver `RELATORIO-TESTES-SERVIDOR.md`.
- Fluxo manual real (bootRun + curl): cadastro, duplicado (409), login, 2 partidas, historico, ranking e 401 sem token.

## O que NAO foi verificado / feito, e por que
- **Quadro do GitHub Project e issues (T0):** a ferramenta `gh` nao esta instalada neste ambiente e nao ha acesso autenticado ao GitHub. As issues estao redigidas em `ISSUES-SPRINT3.md` para serem criadas manualmente; o quadro **nao** foi atualizado.
- **T10 (integracao do cliente) implementada na Sprint 3**, sobre a Sprint 2 ja integrada ao `main`: `LoginScreen` (entrar, cadastrar, convidado), envio da partida ao terminar (`PublicadorDePartida`) e ranking local/global na `GameScreen` (tecla G). Verificado: compilacao, 29 testes do cliente, abertura da janela por 20 s sem erro e fluxo HTTP real (cadastro, duplicado 409, login, partida 201, 401 sem token). **Nao verificado:** o fluxo completo pela interface (digitar na tela de login e jogar ate o fim) nao foi exercitado por uma pessoa; precisa de teste manual.
- Teste de responsividade medido (FPS) durante chamadas lentas nao foi feito. Por projeto, nenhuma chamada espera a rede na thread de render: `HttpMarteApi` usa `sendAsync` e a UI so le o resultado por `Gdx.app.postRunnable` (teste `chamadaNaoBloqueiaAThreadQueChama` na camada de API).
- As telas libGDX (`LoginScreen`, `GameScreen`) nao tem teste automatizado; a logica de integracao fica em `PublicadorDePartida`, testada sem janela (5 testes).
- Teste de carga/concorrencia do servidor nao foi feito.
