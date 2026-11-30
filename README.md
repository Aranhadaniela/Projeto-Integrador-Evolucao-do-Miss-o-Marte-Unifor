# Missão Marte — UNIFOR

## Sprint 1 — Refatoração e organização do projeto

### Objetivo
Organizar o código do jogo Missão Marte, separar responsabilidades, configurar o Gradle e implementar testes automatizados, mantendo a execução em modo texto pelo terminal.

### Arquitetura

O código principal foi organizado em três camadas:

- `com.marte.domain`: entidades e regras do domínio, como Nave, Passageiro, Asteroide, Inimigo e Dificuldade.
- `com.marte.application`: lógica de aplicação e gerenciamento da missão e do ranking.
- `com.marte.ui.console`: interação com o jogador, entrada de comandos e apresentação do jogo no terminal.

### Comparação da estrutura

**Antes da refatoração:**
- Classes concentradas no diretório `src`.
- Classes no pacote padrão, sem separação clara de responsabilidades.
- Entrada, apresentação e regras do jogo mais acopladas.

**Depois da refatoração:**
- Código organizado no módulo `core`.
- Separação entre domínio, aplicação e interface de console.
- Build e execução gerenciados pelo Gradle Wrapper.
- Testes automatizados com JUnit 5.

### Funcionalidades do console

- Menu principal.
- Identificação do piloto.
- Escolha de dificuldade e tamanho do mapa.
- Movimentação da nave.
- Resgate de passageiros.
- Obstáculos e inimigos.
- Pontuação, vidas e estatísticas da partida.
- Ranking Top 5 com persistência em arquivo JSON.

### Testes

Os testes automatizados cobrem comportamentos do domínio e persistência do ranking.

### Como executar

No Windows, abra o terminal na raiz do projeto e execute:

```powershell
.\gradlew.bat :core:test
```

Para iniciar o jogo de console:

```powershell
.\gradlew.bat :run
```

### Observação

O módulo `lwjgl3` está relacionado à interface gráfica e não é necessário para executar a entrega de console da Sprint 1.
