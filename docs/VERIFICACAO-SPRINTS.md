# Verificação das Sprints 1 a 4 (feita na Sprint 5, 02/12/2026)

Conferência de cada item do enunciado contra o que existe no repositório. Legenda: ✅ atendido · ⚠️ parcial · ❌ não atendido.

## Sprint 1 — Compreensão, arquitetura e Gradle

| Item do enunciado | Situação | Evidência |
|---|---|---|
| Executar o projeto inicial em modo texto e registrar como funciona | ✅ | `src/` (versão-base preservada) e [`ANALISE_SISTEMA_ORIGINAL.md`](../ANALISE_SISTEMA_ORIGINAL.md) |
| Identificar classes, responsabilidades e fluxos | ✅ | `ANALISE_SISTEMA_ORIGINAL.md`, seções 2–4 |
| Analisar acoplamento e propor organização | ✅ | `ANALISE_SISTEMA_ORIGINAL.md` (GRASP/SOLID) |
| Refatorar preservando regras | ✅ | `core/.../domain`, `application`, `ui/console`; testes `MissaoTest`, `PartidaTest` |
| Separar domínio, aplicação, entrada e apresentação | ✅ | pacotes `domain`, `application`, `input`, `ui.console`, `gdx` |
| Gradle Wrapper + JUnit 5 | ✅ | `gradlew`, `build.gradle` (`useJUnitPlatform`) |
| Comparar estrutura antes/depois | ✅ | `ANALISE_SISTEMA_ORIGINAL.md` e README |

Conferido nesta sprint: o console continua executando (`./gradlew run`, menu "MISSAO MARTE").

## Sprint 2 — libGDX e interface gráfica

| Item | Situação | Evidência |
|---|---|---|
| Adaptar para libGDX sem levar regras às telas | ✅ | `GameScreen` só traduz entrada e desenha; regras em `Partida`/`Missao` |
| Explicar ciclo de vida e módulos de plataforma | ✅ | [`SPRINT2.md`](SPRINT2.md) |
| Versão gráfica jogável no desktop | ⚠️→✅ | era jogável com quadrados coloridos; na Sprint 5 ganhou arte, animações, HUD e painéis (#32–#35) |
| Recursos gráficos e de áudio respeitando o ciclo de vida | ⚠️→✅ | texturas eram criadas por tela; o áudio **bloqueava a thread de render**. Corrigido: `RecursosVisuais` (#32) e `EfeitosSonoros` em thread própria (#36) |
| Entrada, estado visual e HUD | ⚠️→✅ | HUD era uma linha de texto; agora corações, compartimentos, legenda, fim de partida (#34) |
| Domínio testável sem janela/OpenGL | ✅ | 82 testes no `core`, nenhum abre janela |

## Sprint 3 — Servidor e ranking global

| Item | Situação | Evidência |
|---|---|---|
| Servidor Spring Boot independente com API REST | ✅ | `server/` (build próprio, não depende do cliente) |
| JPA + H2 para usuários e partidas | ✅ | `server/.../domain/User`, `Match`, repositórios |
| Senha como hash | ✅ | `BCryptPasswordHasher` |
| Token e validação | ✅ | `JwtTokenService`, `AuthInterceptor`, `@Valid` nos DTOs |
| Registro de partidas, histórico e ranking global | ✅ | `POST /api/matches`, `GET /api/matches/me`, `GET /api/ranking` ([`API.md`](API.md)) |
| DTOs e erros padronizados | ✅ | `server/.../dto`, `GlobalExceptionHandler`, `ApiError` |
| Cliente integrado sem bloquear a UI | ✅ | `HttpMarteApi` com `CompletableFuture` + `Gdx.app.postRunnable` |
| Modo convidado e ranking local | ✅ | `ESC`/botão "Jogar como convidado"; `ranking.json` |
| Limitações registradas | ✅ | [`LIMITACOES-SPRINT3.md`](LIMITACOES-SPRINT3.md) |

## Sprint 4 — Android e evolução

| Item | Situação | Evidência |
|---|---|---|
| Módulo Android reutilizando o `core` | ✅ | `android/` (APK de debug gerado; testado em emulador) |
| Controles por toque | ✅ | `MapeadorToque`, `ToqueAcoes`, `MapeadorToqueLogin` + testes |
| Endereço do servidor configurável, sem segredos | ✅ | `ConfigServidor` (`MARTE_SERVER_URL` → `marte-client.properties` → padrão) |
| Melhoria de escopo | ✅ | inimigos patrulheiro e perseguidor (Strategy + Factory Method) |
| Testes e regressão | ⚠️ | issue #26 (T7) ficou aberta: partida manual não havia sido exercitada. Na Sprint 5 o jogo foi executado no desktop e no emulador Android, com capturas (ver [`SPRINT5.md`](SPRINT5.md)) |
| Servidor preparado para publicação | ✅ | `/actuator/health`, variáveis `MARTE_*` ([`SPRINT4.md`](SPRINT4.md)) |

## Gestão (GitHub)

| Item | Situação | Observação |
|---|---|---|
| Issues por tarefa | ⚠️ | Sprints 3 e 4 têm issues (#3–#28); **Sprints 1 e 2 não têm issues** |
| Milestones por sprint | ⚠️ | não existiam; criado o milestone **Sprint 5** com as issues #31–#37 |
| Responsáveis nas issues | ⚠️ | issues antigas sem responsável; as da Sprint 5 têm |
| Build reproduzível | ⚠️→✅ | falhava sem JDK 17 instalado; corrigido com o resolvedor de toolchain (#31) |

## Resumo

O código das Sprints 1–4 estava implementado e testado. As pendências reais eram: interface gráfica muito simples (quadrados), áudio travando a renderização, build dependente de um JDK 17 instalado, regressão manual não feita e lacunas de gestão (issues das Sprints 1–2, milestones). As de código foram resolvidas na Sprint 5; as de gestão estão listadas acima para a equipe decidir.
