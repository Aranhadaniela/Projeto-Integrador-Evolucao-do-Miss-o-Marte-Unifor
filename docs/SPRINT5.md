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
| Mover | `WASD` ou setas | cruz W / A / S / D, canto inferior esquerdo |
| Embarcar passageiro | `C` | C (botão grande), canto inferior direito |
| Reiniciar | `R` | R, canto inferior direito |
| Encerrar missão | `Q` | Q, canto inferior direito |
| Nível | `1` `2` `3` | 1 Facil / 2 Medio / 3 Dificil (alto da direita) |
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

## Atualização: níveis, naves atiradoras, controles e ranking (issues #39–#42)

![Modo Difícil: disparo a caminho e explosão do acerto anterior](imagens/dificil.png)

### Níveis (#39, #40)

| Nível | Passageiros | Asteroides | Inimigos | Pontos iniciais |
|---|---|---|---|---|
| Fácil | 5 | 2 | marciano, OVNI | 20 |
| Médio | 5 | 3 | marciano, OVNI, **2 drones perseguidores** | 45 |
| Difícil | 5 | 3 | marciano, OVNI, **3 naves atiradoras** | 50 |

Antes: Fácil = 4 passageiros, 1 asteroide, 1 marciano; Médio = o atual Fácil; Difícil = o atual Médio com um perseguidor só. Mudança intencional (o jogo estava fácil demais), coberta por `GeradorMissaoTest`. A quantidade de inimigos agora vem da lista de tipos do nível (antes era igual à de asteroides) e inimigos nascem a pelo menos 3 casas da base.

**Naves atiradoras (Difícil):** perseguem como o drone e disparam uma bolinha na direção em que a nave do jogador está no momento do tiro. A bolinha anda em tempo real (a tela atualiza a cada quadro): quem fica parado é atingido; quem se move desvia. Cada acerto tira **meio coração** (as vidas passaram a ter metades; colisão continua tirando um inteiro). Para sempre haver chance de vencer: primeiro tiro depois de 2,5–4,5 s, a nave inimiga **pisca em vermelho 0,7 s antes de atirar**, recarga de 3–4,5 s, não atira a menos de 2 casas, no máximo 3 bolinhas na tela, 1,2 s de invulnerabilidade após um acerto e **asteroides bloqueiam as bolinhas** (servem de escudo). O tempo para quando o painel de ranking está aberto.

Arquitetura: a regra de tempo real fica em `application/Artilharia` (sem libGDX) e entra por `Partida.avancarTempo(segundos)`, chamada pela `GameScreen` a cada quadro; os testes (`ArtilhariaTest`) simulam o tempo. O console é por turnos e não chama esse método, então lá as naves atiradoras só perseguem.

### Controles (#41)

Um único layout para PC (clique) e celular (toque), definido em `MapeadorToque`: setas em cruz no **canto inferior esquerdo**, C (grande), R e Q no **canto inferior direito**, níveis/ranking/menu no alto da direita. O teclado do PC não mudou.

### Login e ranking global simplificados (#42)

- **Tela inicial:** botão grande **JOGAR** (convidado, sem servidor). A conta é opcional e fica no painel "Ranking global".
- **Servidor online/offline** mostrado na tela inicial (consulta `/actuator/health` a cada 5 s, sem travar a tela).
- **Endereço do servidor editável na tela** (clique/toque em "Servidor ... alterar"); fica salvo em `marte-client.properties`. No celular não precisa mais de `adb`.
- **Ranking global público:** convidados também o veem (`GET /api/ranking` sem token); só aparece nele quem joga logado. Enviar partida e histórico continuam exigindo token.
- **Servidor sobe sem configurar nada:** sem `MARTE_TOKEN_SECRET`, gera um segredo aleatório por execução e avisa no log. Em produção a variável continua recomendada.

### Verificação desta atualização

- `./gradlew test`: **107 testes** no `core`, 0 falhas. `server/gradlew test`: **36 testes**, 0 falhas.
- Desktop: modo Difícil com disparos, meio coração e explosão (`imagens/dificil.png`); tela inicial online e offline; cadastro contra o servidor subindo **sem** `MARTE_TOKEN_SECRET`; convidado vendo o ranking global (`imagens/ranking.png`).
- Android (emulador `Pixel_2`): JOGAR por toque, nível Difícil pelo botão, movimento pela cruz inferior esquerda, acertos com meio coração e aviso vermelho da nave atiradora (`imagens/android.png`).
