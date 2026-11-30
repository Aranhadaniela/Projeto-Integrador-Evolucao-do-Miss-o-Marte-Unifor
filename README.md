# Missão Marte — UNIFOR

## Sprint 1 — Arquitetura, Gradle e Testes

O projeto está organizado em três camadas:

- `com.marte.domain`: entidades e regras puras do domínio.
- `com.marte.application`: lógica da missão, da partida e do ranking.
- `com.marte.ui.console`: entrada de comandos e apresentação no terminal.

O build é gerenciado pelo Gradle Wrapper e os testes usam JUnit 5.

## Sprint 2 — libGDX Desktop

- Módulos `core` (lógica e tela) e `lwjgl3` (`DesktopLauncher`).
- Controles: `WASD`/setas para mover, `C` para embarcar e `R` para reiniciar.

## Como executar

```powershell
.\gradlew.bat test
.\gradlew.bat run
.\gradlew.bat :lwjgl3:run
```
