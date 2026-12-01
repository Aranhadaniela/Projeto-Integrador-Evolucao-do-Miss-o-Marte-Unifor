# Missão Marte — UNIFOR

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
