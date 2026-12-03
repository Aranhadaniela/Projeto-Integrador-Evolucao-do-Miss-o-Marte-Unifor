# Missão Marte — UNIFOR

Resgate a tripulação perdida em Marte (astronautas, engenheiros e professores), desvie de asteroides, marcianos, OVNIs e drones caçadores, e volte à base de pouso. Jogo em Java + libGDX (desktop e Android) com servidor Spring Boot de ranking.

![Partida em Marte](docs/imagens/jogo.png)

> **Quer executar?** Veja o guia completo em [`docs/COMO-EXECUTAR.md`](docs/COMO-EXECUTAR.md): servidor, cliente desktop, Android (emulador e celular), demonstração e problemas comuns.

## Sprint 1 — Arquitetura, Gradle e Testes

O projeto está organizado em três camadas:

- `com.marte.domain`: entidades e regras puras do domínio.
- `com.marte.application`: lógica da missão, da partida e do ranking.
- `com.marte.ui.console`: entrada de comandos e apresentação no terminal.

O build é gerenciado pelo Gradle Wrapper e os testes usam JUnit 5. A análise das responsabilidades, fluxo original e princípios GRASP/SOLID está registrada em [`ANALISE_SISTEMA_ORIGINAL.md`](ANALISE_SISTEMA_ORIGINAL.md).

## Sprint 2 — libGDX Desktop

- Módulos `core` (lógica e tela) e `lwjgl3` (`DesktopLauncher`).
- Controles: `WASD`/setas para mover, `C` para embarcar, `R` para reiniciar e `Q` para encerrar a partida.
- Ciclo de vida do libGDX, recursos, HUD e validação: [`docs/SPRINT2.md`](docs/SPRINT2.md).

## Como executar

Windows:

```powershell
.\gradlew.bat test
.\gradlew.bat run
.\gradlew.bat :lwjgl3:run
```

Linux/macOS:

```bash
./gradlew test
./gradlew run
./gradlew :lwjgl3:run
```

`test` roda os testes, `run` abre a versão de console e `:lwjgl3:run` abre o jogo com interface gráfica. Não é preciso ter o Android SDK para esses comandos: sem ele, o módulo `android` fica fora do build. Com o Android Studio instalado na pasta padrão, o SDK é encontrado sozinho, sem configurar `ANDROID_HOME`. Passo a passo completo, com servidor e Android: [`docs/COMO-EXECUTAR.md`](docs/COMO-EXECUTAR.md).

## Sprint 3 — Servidor e ranking global

- Servidor Spring Boot independente em `server/` (cadastro/login, partidas, histórico, ranking). Como subir: veja [`docs/API.md`](docs/API.md).
- Documentação: [`docs/API.md`](docs/API.md), [`docs/ARQUITETURA-SPRINT3.md`](docs/ARQUITETURA-SPRINT3.md), [`docs/LIMITACOES-SPRINT3.md`](docs/LIMITACOES-SPRINT3.md), [`docs/RELATORIO-TESTES-SERVIDOR.md`](docs/RELATORIO-TESTES-SERVIDOR.md).
- Cliente: camada de API em `com.marte.api` (`MarteApi`, `HttpMarteApi`, `Session`) e telas libGDX de login/registro (`LoginScreen`), jogo com envio da partida ao final e ranking local/global (tecla `G`).
- **Modo convidado** (`ESC` na tela de login): joga sem servidor e grava no ranking local (`ranking.json`), como na versão-base. Logado, a partida vai também ao ranking global; se o servidor cair, o resultado local é mantido.
- Para demonstrar: suba o servidor (veja `docs/API.md`) e rode `./gradlew :lwjgl3:run`. O cliente usa `http://localhost:8080` ou a variável `MARTE_SERVER_URL`.

## Sprint 4 — Estabilização (versão candidata à apresentação)

Detalhes, decisões e limitações em [`docs/SPRINT4.md`](docs/SPRINT4.md).

**Desktop**: `./gradlew test` e `./gradlew :lwjgl3:run`.

**Endereço do servidor** (sem recompilar): variável `MARTE_SERVER_URL` ou arquivo `marte-client.properties` (copie de `marte-client.properties.example`; não é versionado). Padrão: `http://localhost:8080`.

**Servidor** (`server/`):

```bash
cd server
export MARTE_TOKEN_SECRET="$(openssl rand -base64 48)"
./gradlew test
./gradlew bootRun
curl http://localhost:8080/actuator/health
```

Variáveis opcionais: `MARTE_PORT`, `MARTE_H2_PATH`, `MARTE_DB_URL`, `MARTE_DB_USER`, `MARTE_DB_PASSWORD`. Persistência e backup do H2: veja `docs/SPRINT4.md`.

**Android** (requer Android SDK; no zsh defina `export ANDROID_HOME=$HOME/Android/Sdk`):

```bash
./gradlew :android:assembleDebug
# APK: android/build/outputs/apk/debug/android-debug.apk
adb install -r android/build/outputs/apk/debug/android-debug.apk
```

No Android: login e cadastro por toque (teclado virtual) ou modo convidado; botões virtuais (W/A/S/D, C, R, Q), níveis, ranking e menu. Servidor padrão no emulador: `http://10.0.2.2:8080`. Testado no emulador; não em aparelho físico.

## Sprint 5 — Interface final e estabilização

- Arte pixel-art marciana (nave, tripulação, inimigos, asteroides, solo e céu), animações, efeitos, HUD com vidas e compartimentos, painel de fim de partida e tela de login temática. Detalhes: [`docs/SPRINT5.md`](docs/SPRINT5.md).
- O Gradle baixa o JDK 17 sozinho se ele não estiver instalado (basta ter algum Java para rodar o wrapper).
- Verificação de tudo o que o enunciado pede nas Sprints 1–4: [`docs/VERIFICACAO-SPRINTS.md`](docs/VERIFICACAO-SPRINTS.md).
- Relatório técnico (arquitetura, SOLID/GRASP, testes, participação): [`docs/RELATORIO-TECNICO.md`](docs/RELATORIO-TECNICO.md).
- Retrospectiva: [`docs/RETROSPECTIVA.md`](docs/RETROSPECTIVA.md). Limitações, dívida técnica e desvios de SOLID/GRASP: [`docs/LIMITACOES-SPRINT5.md`](docs/LIMITACOES-SPRINT5.md).

| Ação | Teclado | Botão (clique ou toque) |
|---|---|---|
| Mover | `WASD` / setas | cruz W A S D, canto inferior esquerdo |
| Embarcar | `C` | C (grande), canto inferior direito |
| Reiniciar / encerrar | `R` / `Q` | R / Q, canto inferior direito |
| Nível | `1` `2` `3` `4` | 1, 2, 3, 4 (alto da direita) |
| Ranking | `G` | G Ranking |
| Menu (tela inicial) | `ESC` | MENU |

**Níveis:** Fácil (marciano e OVNI, base no centro), Médio (+2 drones perseguidores), Difícil (+3 naves atiradoras que disparam em tempo real; cada acerto tira meio coração, então não fique parado) e **Muito Difícil** (mapa 15x15, 6 tripulantes, 4 naves atiradoras mais rápidas e asteroides que soltam gás nas casas vizinhas). Do Médio para cima a base de pouso é sorteada a cada partida.

**Jogar sozinho ou no ranking global:** na tela inicial, **JOGAR** entra direto, sem servidor (ranking local). Para o ranking global, suba o servidor (`cd server` e `./gradlew bootRun`, sem configurar nada) e entre ou crie uma conta na mesma tela; ela mostra se o servidor está online e deixa trocar o endereço dele. Detalhes em [`docs/SPRINT5.md`](docs/SPRINT5.md).
