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
- **T10 parcial (depende da Sprint 2).** O cliente atual compila e abre (executou 25 s sem falha), mas e apenas uma `GameScreen`: nao ha menu, telas de login/registro, evento de fim de partida com envio, nem ranking local ou modo convidado a "preservar". Como as Sprints 1 e 2 nao podem ser alteradas, foi entregue somente a camada de API (`com.marte.api`: `MarteApi`, `HttpMarteApi` assincrono, `Session`) com 7 testes. **Pendente:** telas de login/registro, chamada a `submitMatch` ao fim da partida (via `Gdx.app.postRunnable` para voltar a thread de render) e testes de UI. Isso so deve ser feito apos a Sprint 2 ser concluida pelo responsavel.
- Teste de responsividade do jogo durante chamadas nao foi feito (nao ha integracao na UI); o teste `chamadaNaoBloqueiaAThreadQueChama` garante apenas que a camada de API nao bloqueia a thread chamadora.
- Teste de carga/concorrencia do servidor nao foi feito.
