# Sprint 2 - Adaptacao para libGDX

## 1. Objetivo
Adaptar o jogo Missao Marte para uma versao grafica desktop utilizando libGDX, mantendo as regras de negocio separadas da interface.

## 2. Arquitetura

### Modulo core
Contem as entidades, regras de negocio e implementacao grafica do jogo.

- domain: entidades como Nave, Passageiro, Asteroide e Inimigo.
- application: regras e controle da partida, incluindo Missao e Partida.
- gdx: aplicacao grafica e tela do jogo.

A classe Partida controla movimentacao, pontuacao, resgate de passageiros, colisao, vidas e condicoes de vitoria ou derrota. GameScreen recebe os comandos do jogador e encaminha as acoes para Partida.

### Modulo lwjgl3
Contem o ponto de entrada desktop. DesktopLauncher configura a janela e inicializa a aplicacao usando LWJGL3.

## 3. Ciclo de vida do libGDX
MissaoMarteGame estende Game e inicializa a tela em create(). GameScreen estende ScreenAdapter.

- create(): inicializacao da aplicacao.
- render(): processamento de entrada e desenho.
- resize(): atualizacao do viewport.
- dispose(): liberacao dos recursos.

O ciclo de vida de Screen tambem oferece show(), hide(), pause() e resume().

## 4. Recursos graficos e audio
SpriteBatch desenha elementos e BitmapFont exibe textos. Texturas sao geradas em tempo de execucao com Pixmap. AudioDevice gera efeitos sonoros. O metodo dispose() libera os recursos utilizados.

## 5. Entrada e interface
- W/A/S/D ou setas: movimentar.
- C: embarcar passageiro.
- R: reiniciar.
- Q: encerrar partida.

O HUD mostra dificuldade, pontuacao, vidas, passageiros embarcados, capacidade e passageiros restantes.

## 6. Testabilidade
As regras permanecem em Partida e Missao no modulo core e podem ser testadas sem abrir a janela grafica ou inicializar OpenGL.

## 7. Validacao
Comando executado: ./gradlew clean :core:test :lwjgl3:build

Resultado: BUILD SUCCESSFUL.

A compilacao e os testes automatizados foram aprovados. A execucao visual da janela desktop ainda depende da resolucao da incompatibilidade de OpenGL no ambiente de desenvolvimento.
