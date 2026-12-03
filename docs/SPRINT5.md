# Sprint 5 — Interface final, estabilização e documentação

Issues: #31 a #37 (milestone **Sprint 5**). Verificação das sprints anteriores: [`VERIFICACAO-SPRINTS.md`](VERIFICACAO-SPRINTS.md).

![Tela de login](imagens/login.png)
![Partida](imagens/jogo.png)
![Fim de partida](imagens/fim.png)
![Ranking local e global](imagens/ranking.png)
![Android (emulador)](imagens/android.png)

## O que mudou

| Issue | Mudança | Onde |
|---|---|---|
| #31 | O Gradle baixa o JDK 17 automaticamente (plugin `foojay-resolver-convention`) | `settings.gradle`, `server/settings.gradle` |
| #32 | Arte pixel-art marciana: nave, astronauta, engenheiro, professor, marciano, OVNI, drone, asteroide, base, corações; solo de Marte e céu com Fobos | `visual/SpriteMarte`, `visual/SpritesDoJogo`, `gdx/RecursosVisuais` |
| #33 | Movimento suave, nave orientada e com propulsor, explosão com tremor de câmera, `+pontos` flutuante, brilho de resgate, indicador `C!` | `visual/PosicaoSuave`, `visual/EfeitosVisuais`, `gdx/GameScreen` |
| #34 | HUD com corações e compartimentos da nave, legenda com sprites, painel de fim de partida e painel de ranking | `gdx/GameScreen`, `application/MensagensPartida`, `Partida.isAbortada()` |
| #35 | Tela de login com tema de Marte | `gdx/LoginScreen` |
| #36 | Áudio em thread própria (antes travava a animação) e sons retrô | `gdx/EfeitosSonoros` |
| #37 | Esta documentação, relatório e verificação | `docs/` |

## Decisões

- **Arte como texto, sem arquivos binários.** Cada sprite é uma grade 16x16 de caracteres com uma paleta (`SpriteMarte`). Vantagens: classe pura (testável sem OpenGL), diffs legíveis no Git, nada a carregar do disco (funciona igual no desktop e no Android) e nenhum problema de licença de imagens de terceiros. As texturas são geradas com `Pixmap` e filtro `Nearest` (visual pixelado nítido).
- **Recursos com um único dono.** `RecursosVisuais` é criado em `MissaoMarteGame.create()` e liberado em `dispose()`. As telas só usam; antes cada tela criava e destruía suas texturas a cada troca.
- **Animação só na apresentação.** O domínio continua discreto (casas inteiras). `PosicaoSuave` interpola a posição desenhada; `EfeitosVisuais` guarda tempo de vida de efeitos. Ambas sem libGDX, com testes.
- **Mapeamento domínio → sprite fora da tela** (`SpritesDoJogo`): um novo tipo de inimigo exige só uma linha ali e um sprite, sem mexer na `GameScreen` (OCP).
- **Som fora da thread de render.** `AudioDevice.writeSamples` bloqueia até o som acabar; agora roda em um executor de uma thread, com fila limitada a 3 sons.
- **Sem mudança de regra.** Pontuação, colisões, geração e níveis são os mesmos. A única adição no domínio é `Partida.isAbortada()` (consulta), para o painel diferenciar "abortada" de "fracassada".

## Controles

| Ação | Teclado | Botão (clique ou toque) |
|---|---|---|
| Mover | `WASD` ou setas | W / A / S / D |
| Embarcar passageiro | `C` | C |
| Reiniciar | `R` | R |
| Encerrar missão | `Q` | Q |
| Nível | `1` `2` `3` | 1 Facil / 2 Medio / 3 Dificil |
| Ranking local e global | `G` | G Ranking |
| Voltar ao login | `ESC` (Voltar no Android) | MENU |

## Verificação

- `./gradlew test` (raiz): **82 testes** no `core`, 0 falhas (eram 64; novos: `SpriteMarteTest`, `SpritesDoJogoTest`, `PosicaoSuaveTest`, `EfeitosVisuaisTest`, `FimDePartidaTest`).
- `server/gradlew test`: 34 testes, 0 falhas.
- `./gradlew :lwjgl3:run`: executado no Windows 11 (JDK 17 baixado pelo toolchain). As imagens foram capturadas do framebuffer do jogo em execução (roteiro automático de teclas): login, partida como convidado com um engenheiro resgatado e duas colisões, e painel de fim após `Q`, com o resultado salvo no ranking local.
- Integração com o servidor: `server` subiu com `bootRun` (segredo gerado na hora, banco H2 temporário); o cliente cadastrou um piloto de teste, jogou, o painel final mostrou "Resultado enviado ao ranking global" e o painel de ranking listou o piloto no ranking global (`imagens/ranking.png`).
- `./gradlew :android:assembleDebug`: APK gerado com a nova interface (mesmo `core`), instalado e executado no emulador `Pixel_2` (headless, 1920x1080): login temático, entrada como convidado por toque, movimentos pelos botões e colisão ("Colisao! Vidas restantes: 2"), ver `imagens/android.png`.

## Limitações

- Android testado só em emulador, não em aparelho físico.
- O Android 15+ mostra o aviso "This app isn't 16 KB compatible" porque as bibliotecas nativas do libGDX 1.12.1 (`libgdx.so`) não são alinhadas a 16 KB; o app roda em modo de compatibilidade. A correção é atualizar o libGDX para 1.13.5+, deixada para depois para não mudar dependências na semana da apresentação.
- A fonte é a `BitmapFont` padrão do libGDX (sem fonte pixelada própria).
- Sem música de fundo; só efeitos sintetizados.
