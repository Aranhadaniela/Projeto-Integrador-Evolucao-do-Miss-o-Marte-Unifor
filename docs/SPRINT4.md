# Sprint 4 — Estabilização e entrega

Entrega fora do prazo (29/11). Foi aplicado o **corte de emergência**: T0, T1, T2, T5, T8 e T9.

## O que foi feito

| Tarefa | Estado | Evidência |
|---|---|---|
| T0 Diagnóstico | feito | seção "Diagnóstico" abaixo |
| T1 Linha de base desktop | feito | `./gradlew test build` OK (core, lwjgl3); `server`: `./gradlew test` OK |
| T2 Endereço do servidor | feito | `ConfigServidor` + `ConfigServidorTest` (4 testes) |
| T3 Módulo Android | feito (APK gerado e executado no emulador `Medium_Phone_API_36.1`) | `./gradlew :android:assembleDebug` → `android/build/outputs/apk/debug/android-debug.apk` (~1,8 MB) |
| T4 Controles por toque | feito | `MapeadorToque` (puro) + `MapeadorToqueTest`; botões virtuais só no Android |
| T5 Servidor para publicação | feito | `/actuator/health`, variáveis de ambiente, `HealthEndpointTest` |
| T6 Melhoria | feito | inimigos com comportamentos (patrulheiro, perseguidor); `ComportamentoInimigoTest` |
| T7 Regressão | parcial | testes automatizados; partida manual no desktop não foi exercitada neste ambiente |
| T8 Documentação | feito | README e este arquivo |
| T9 Verificação final | feito | seção "Verificação final" |

## Diagnóstico (T0)

- Desktop: compila e os testes do core passam. A execução gráfica (`./gradlew run`) não foi aberta nesta verificação (ambiente sem sessão gráfica interativa).
- Sprint 3: o servidor sobe, cadastra/loga e responde; `server` com testes passando.
- Android SDK: o `ANDROID_HOME` só está definido no `~/.bashrc` (não no zsh): SDK em `~/Android/Sdk` (platforms 35/36). No zsh use `export ANDROID_HOME=$HOME/Android/Sdk` ou `sdk.dir` em `local.properties` (ignorado pelo Git). O diagnóstico inicial dizia "ausente" por esse motivo.
- Ausente: módulo `android`, entrada por toque, configuração de produção, health check (agora existem os dois últimos).
- Havia alterações **não commitadas** de terceiros em `GameScreen.java` e `MissaoMarteGame.java` (seleção de nível 1/2/3 e correção de ESC). Não foram incluídas nos commits da Sprint 4.

## Decisões

- Endereço do servidor: ordem `MARTE_SERVER_URL` → `marte-client.properties` (ignorado pelo Git) → `http://localhost:8080`. Só `marte-client.properties.example` é versionado. A classe é pura (sem libGDX) e testada.
- Alteração em código da Sprint 3: `MissaoMarteGame` passou a chamar `ConfigServidor` em vez de ler a variável diretamente. Motivo: requisito T2. Comportamento anterior preservado (variável de ambiente continua valendo e padrão idêntico).
- Actuator expõe **somente** `health`, sem detalhes; `/actuator/env` etc. retornam 404.

## Configuração do servidor

| Variável | Obrigatória | Padrão | Uso |
|---|---|---|---|
| `MARTE_TOKEN_SECRET` | sim | — | chave do token (mín. 32 caracteres) |
| `MARTE_PORT` | não | `8080` | porta |
| `MARTE_H2_PATH` | não | `./data/marte` | caminho do arquivo H2 (sem extensão) |
| `MARTE_DB_URL` | não | `jdbc:h2:file:${MARTE_H2_PATH}` | URL JDBC completa (sobrepõe a anterior) |
| `MARTE_DB_USER` / `MARTE_DB_PASSWORD` | não | `sa` / vazio | credenciais |

```bash
cd server
export MARTE_TOKEN_SECRET="$(openssl rand -base64 48)"
export MARTE_PORT=8080 MARTE_H2_PATH=/var/lib/marte/marte
./gradlew bootRun
curl http://localhost:8080/actuator/health   # {"status":"UP"}
```

Verificado: o jar subiu com `MARTE_PORT=18081` e `MARTE_H2_PATH` em diretório temporário, `health` respondeu `UP`, o arquivo `marte.mv.db` foi criado ali e o log não contém o segredo.

### Persistência e backup

Os dados (usuários e partidas) ficam em um único arquivo H2: `<MARTE_H2_PATH>.mv.db` (padrão até a Sprint 4: `server/data/marte.mv.db`; desde a Sprint 5: `~/.marte/marte.mv.db`). Backup: **pare o servidor** e copie o arquivo (`cp marte.mv.db marte-AAAA-MM-DD.mv.db`); restaurar é copiar de volta com o servidor parado. Copiar com o servidor ligado pode gerar cópia inconsistente.

## Alteração em código da Sprint 3 (justificada)

`HttpMarteApi` usava `java.net.http.HttpClient`, que não existe no Android: o app fechava ao abrir (`NoClassDefFoundError`, achado no emulador). O transporte foi trocado por `HttpURLConnection` (assíncrono via `CompletableFuture`), mantendo a interface `MarteApi`, as mensagens de erro e os testes de `HttpMarteApiTest`, que continuam passando. Também em `MissaoMarteGame`: no Android o ranking local e o arquivo de configuração ficam no armazenamento do app, e o servidor padrão é `10.0.2.2:8080`.

## Refatoração de usabilidade (desktop e celular)

Antes: no celular só havia botões de movimento; não dava para trocar o nível nem voltar ao menu, e no fim da partida o botão R por toque não funcionava. Depois:
- `GameScreen.handleInput` passou a ter um único vocabulário de ações (`w a s d c q r 1 2 3 g m`) alimentado por teclado **ou** por botões, sem lógica duplicada.
- Novos botões na lateral esquerda: níveis 1/2/3 (o atual fica destacado), `G Ranking` e `MENU`. A tecla Voltar do Android também abre o menu.
- Os botões aparecem e respondem a clique do mouse também no **desktop** (mudança intencional; o teclado continua igual).
- `MapeadorToque` ganhou os novos botões e testes (posições, sem sobreposição, sem invadir o tabuleiro).
- Esta mudança também incorpora a seleção de nível por teclas 1/2/3 e a correção do ESC no primeiro frame, que estavam sem commit.

## Arquitetura multiplataforma (desktop e celular)

O `core` não pergunta em qual plataforma está; o que muda entre desktop e Android é injetado pelo launcher.

| Padrão | Classe | Papel |
|---|---|---|
| Strategy | `FonteDeAcoes` | de onde vem a ação do jogador; a tela só chama `proximaAcao()` |
| Adapter | `TecladoAcoes`, `ToqueAcoes` | traduzem teclas e toque/clique do libGDX para o vocabulário de ações |
| Composite | `AcoesComposta` | combina as fontes (teclado primeiro, depois toque) |
| Strategy | `EntradaDeTexto` | como o texto do login é pedido (teclado virtual no Android) |
| Injeção de dependência | `Plataforma` | diretório de dados, URL padrão do servidor, botões virtuais, teclado virtual e `EntradaDeTexto` |

`PlataformaDesktop` (módulo lwjgl3) e `PlataformaAndroid` (módulo android) implementam `Plataforma`. Para uma nova plataforma basta outra implementação e um launcher. Não há mais `Gdx.app.getType()` no `core`. Teste: `AcoesCompostaTest`.

Correção junto: `Path.of` exige Android API 34 (o `minSdk` é 26); foi trocado por `Paths.get`, apontado pelo lint do Android.

## Melhoria de evolução livre (T6): inimigos com comportamentos

Antes, todo inimigo andava aleatoriamente. Agora o movimento é uma Strategy (`ComportamentoInimigo`) e o tipo é criado por `TipoInimigo` (Factory Method):

| Tipo | Comportamento | Cor |
|---|---|---|
| COMUM | aleatório (idêntico ao da versão-base, mesma trajetória com a mesma semente) | vermelho |
| PATRULHEIRO | vai e volta na horizontal | roxo |
| PERSEGUIDOR | aproxima-se da nave, mas só a cada 2 turnos (dá para fugir) | rosa |

Por nível (a própria `Dificuldade` guarda os tipos: `Dificuldade.tipoInimigo(i)`; ver a seção de refatoração abaixo): **Fácil** só comuns (comportamento anterior preservado); **Médio** o 2º inimigo é patrulheiro; **Difícil** comum, patrulheiro e perseguidor. Alteração intencional: Médio e Difícil ficam mais variados.

Também: o `GameScreen` duplicava a geração de elementos da `GeradorMissao`; passou a usar o gerador (uma só regra, testada). Testes: `ComportamentoInimigoTest` (perseguição, patrulha, limites do tabuleiro, equivalência com a versão-base) e um caso novo em `GeradorMissaoTest`.

## Refatoracao SOLID/GRASP e remocao de codigo morto

Sem mudanca de comportamento (50 -> 64 testes no core, servidor com 34, todos verdes):

| Problema | Correcao |
|---|---|
| `GameScreen` com varias responsabilidades (SRP) | `EfeitosSonoros` (som), `MensagensPartida` (textos), `RankingGlobal` (busca do ranking), `EnvioDaPartida` (envio unico por partida); a tela so desenha e traduz entrada |
| `switch`/`if` por tipo e por nivel (OCP) | `TipoInimigo` cria via fabrica por constante; `Dificuldade` carrega passageiros, perigos, pontuacao e tipos de inimigo; `EnumMap` de texturas |
| Verificacao de celula ocupada duplicada | `Missao.posicaoOcupada` (Especialista na Informacao) |
| Regra de validacao e texto de erro na tela de login | `Credenciais.completa()` e `MensagensPartida.erroDeLogin` |
| `Partida` chamava `System.nanoTime()` (DIP) | relogio injetavel (`LongSupplier`); o construtor antigo continua valendo |
| `service` importava a camada `web` | DTOs em `server.dto`, excecoes em `server.exception`; `ApiException` guarda o codigo como `int`, e so o `GlobalExceptionHandler` conhece `HttpStatus` |
| Codigo morto | `Nave.moveUp/Down/Left/Right`, `Dificuldade.deString`, `Partida.getMissao`, `User.getCreatedAt` e imports sem uso |

## Limitações

- **Android**: APK de debug gerado e testado **só no emulador** (abre, entra como convidado, desenha os botões e o toque em D moveu a nave uma casa); não foi testado em aparelho físico. Cadastro e login funcionam por toque: a `LoginScreen` tem campos e botões (`MapeadorToqueLogin`, testado) e o texto vem do teclado virtual via `EntradaDeTexto` (Strategy; `EntradaTextoAndroid` no módulo android, com `IME_FLAG_NO_EXTRACT_UI` para o teclado não cobrir o diálogo em paisagem). Verificado no emulador: cadastro de `mobile01` contra o servidor local (confirmado por login via API), jogo com "Jogador: mobile01"; o modo convidado continua disponível. No teclado de tela cheia, a confirmação é pela tecla ✓/Enter. No Android o servidor padrão é `http://10.0.2.2:8080` (host do emulador); `usesCleartextTraffic` está ligado porque o servidor local é HTTP. `minSdk 26`, `compileSdk 35`, AGP 8.5.2.
- **Toque**: botões W/A/S/D, C, R e Q no canto direito (mais os de nível, ranking e menu à esquerda), mapeados por `MapeadorToque`; o desktop não os desenha nem os usa (continua só com teclado).
- Quadro Kanban: issues e cartões ficam no GitHub Project "Projeto-Integrador-Unifor" (o estado atual de cada tarefa está lá).
- Servidor não foi publicado em nuvem (fora do escopo).

## Verificação final

Ver "Resultados" ao final deste arquivo.

## Resultados (2026-12-01)

- Raiz (`core`, `lwjgl3`): `./gradlew clean test build` → BUILD SUCCESSFUL (64 testes no core, 0 falhas, após a refatoração SOLID/GRASP; eram 50 antes dela).
- `server/`: `./gradlew clean test build` → BUILD SUCCESSFUL (inclui `HealthEndpointTest`).
- Android: `./gradlew :android:assembleDebug` → BUILD SUCCESSFUL (APK em `android/build/outputs/apk/debug/`).
- Segredos: `git grep` e busca no histórico por `secret`/`password` com valor literal não encontraram nada; o segredo do token só vem do ambiente.
- Alterações intencionais: apenas a leitura do endereço do servidor (antes: só variável de ambiente; depois: ambiente → arquivo → padrão, mesmo padrão `localhost:8080`).
