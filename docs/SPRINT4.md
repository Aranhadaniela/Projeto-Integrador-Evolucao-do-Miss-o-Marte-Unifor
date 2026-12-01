# Sprint 4 — Estabilização e entrega

Entrega fora do prazo (29/11). Foi aplicado o **corte de emergência**: T0, T1, T2, T5, T8 e T9.

## O que foi feito

| Tarefa | Estado | Evidência |
|---|---|---|
| T0 Diagnóstico | feito | seção "Diagnóstico" abaixo |
| T1 Linha de base desktop | feito | `./gradlew test build` OK (core, lwjgl3); `server`: `./gradlew test` OK |
| T2 Endereço do servidor | feito | `ConfigServidor` + `ConfigServidorTest` (4 testes) |
| T3 Módulo Android | **não feito** | sem Android SDK (ver limitações) |
| T4 Controles por toque | **não feito** | depende do T3 |
| T5 Servidor para publicação | feito | `/actuator/health`, variáveis de ambiente, `HealthEndpointTest` |
| T6 Melhoria | **não implementada** | sem tempo |
| T7 Regressão | parcial | testes automatizados; partida manual no desktop não foi exercitada neste ambiente |
| T8 Documentação | feito | README e este arquivo |
| T9 Verificação final | feito | seção "Verificação final" |

## Diagnóstico (T0)

- Desktop: compila e os testes do core passam. A execução gráfica (`./gradlew run`) não foi aberta nesta verificação (ambiente sem sessão gráfica interativa).
- Sprint 3: o servidor sobe, cadastra/loga e responde; `server` com testes passando.
- Android SDK: `ANDROID_HOME` vazio, `sdkmanager` e `adb` ausentes.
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

Os dados (usuários e partidas) ficam em um único arquivo H2: `<MARTE_H2_PATH>.mv.db` (padrão `server/data/marte.mv.db`, ignorado pelo Git). Backup: **pare o servidor** e copie o arquivo (`cp marte.mv.db marte-AAAA-MM-DD.mv.db`); restaurar é copiar de volta com o servidor parado. Copiar com o servidor ligado pode gerar cópia inconsistente.

## Limitações

- **APK não gerado**: sem Android SDK (`ANDROID_HOME` vazio, `sdkmanager` ausente), e o módulo `android` não foi criado — criá-lo sem poder compilar geraria configuração não verificada, contra a regra de verificar antes de concluir. Próximo passo: instalar o SDK, criar `android/` reutilizando `core`.
- **Toque**: não implementado (depende do módulo Android). Proposta: classe pura `MapeadorToque` no `core`, com testes.
- **Melhoria (T6)**: não implementada.
- Quadro Kanban: atualizado por issues; cartões do GitHub Project dependem de permissão de `gh` (escopo `project`).
- Servidor não foi publicado em nuvem (fora do escopo).

## Verificação final

Ver "Resultados" ao final deste arquivo.

## Resultados (2026-12-01)

- Raiz (`core`, `lwjgl3`): `./gradlew clean test build` → BUILD SUCCESSFUL.
- `server/`: `./gradlew clean test build` → BUILD SUCCESSFUL (inclui `HealthEndpointTest`).
- Android: não executado (sem SDK).
- Segredos: `git grep` e busca no histórico por `secret`/`password` com valor literal não encontraram nada; o segredo do token só vem do ambiente.
- Alterações intencionais: apenas a leitura do endereço do servidor (antes: só variável de ambiente; depois: ambiente → arquivo → padrão, mesmo padrão `localhost:8080`).
