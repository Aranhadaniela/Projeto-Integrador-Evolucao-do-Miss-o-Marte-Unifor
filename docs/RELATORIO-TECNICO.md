# Relatório técnico: Missão Marte UNIFOR

Projeto Integrador de Projeto e Arquitetura de Sistemas, 2026.2. O trabalho evoluiu o jogo Missão Marte de uma aplicação Java de console para um jogo gráfico multiplataforma: desktop e Android com libGDX, mais um servidor Spring Boot de contas e ranking global. Nas cinco sprints, a regra foi a mesma: **as regras do jogo não dependem de tela, de plataforma nem de rede**, e todo desvio de SOLID/GRASP fica registrado.

![Modo Muito Difícil: gás saindo de dois asteroides, naves atiradoras avisando o disparo e bolinhas a caminho](imagens/muito-dificil.png)

## 1. Arquitetura e principais decisões

```
core/                   código compartilhado por desktop, Android e console
  domain/               Nave, Passageiro (Astronauta, Engenheiro, Professor), Asteroide, Inimigo, Projetil,
                        ComportamentoInimigo (+3 estratégias), TipoInimigo, Dificuldade, Tabuleiro, RitmoDeTiro
  application/          Missao, Partida, GeradorMissao, Artilharia, ErupcoesDeGas, Escudo, PerigoEmTempoReal,
                        PerigosDoNivel, SimuladorTempoReal, Sorteio,
                        Ranking, RankingGlobal, PublicadorDePartida, EnvioDaPartida, MonitorServidor, MensagensPartida
  input/                FonteDeAcoes, AcoesComposta, MapeadorToque, MapeadorToqueLogin, FormularioLogin
  visual/               SpriteMarte, SpritesDoJogo, PosicaoSuave, EfeitosVisuais, CenaDaPartida, GeometriaTabuleiro
  api/                  MarteApi, HttpMarteApi, Session, ConfigServidor
  plataforma/           Plataforma (interface implementada por cada launcher)
  gdx/                  telas (MissaoMarteGame, LoginScreen, GameScreen), renderizadores, adaptadores de entrada
lwjgl3/  android/       só o launcher e a implementação de Plataforma de cada plataforma
server/                 Spring Boot: web → service → repository; dto, security, ratelimit
```

**Regra de dependência.** `domain` não depende de nada. `application` depende só de `domain`, e `input`, `visual` e `api` não conhecem libGDX. `gdx` depende de todos, mas nada depende de `gdx`. Por isso os **143 testes do `core` rodam sem abrir janela nem inicializar OpenGL**. Cliente e servidor compartilham apenas o contrato JSON de `docs/API.md`.

**Decisão 1: a regra fica na `Partida`, a tela só repassa.** Teclado e toque viram um caractere de ação (`'w'`, `'c'`, `'4'`...). A tela entrega esse caractere à `Partida` e reage ao resultado com mensagem, som e efeito:

```java
// GameScreen (controladora): não decide regra nenhuma
Partida.ResultadoComando resultado = partida.executarComando(comando, random);
switch (resultado) {
    case PASSAGEIRO_RESGATADO: cena.efeitos().brilho(nave.getX(), nave.getY()); sons.resgate(); break;
    ...
}
```

**Decisão 2: tempo real sem perder testabilidade.** O domínio é por turnos (casas inteiras). Os perigos dos níveis altos (disparos e gás) são de tempo real e ficam na camada de aplicação, atrás de uma interface. A tela só informa quanto tempo passou, e os testes simulam esse tempo:

```java
public interface PerigoEmTempoReal {
    EventosTempoReal passo(float segundos, Random random);
}
// SimuladorTempoReal.avancar (usado pela Partida): todos os perigos, em passos de 0,05 s,
// com um único escudo de invulnerabilidade
for (PerigoEmTempoReal p : perigos) eventos = eventos.mais(p.passo(passo, random));
```

A `Partida` só conhece a interface: quem cria os perigos concretos do nível é `PerigosDoNivel`, e a tela que precisa desenhar um perigo específico pede por ele com `partida.perigo(ErupcoesDeGas.class)`.

**Decisão 3: cada nível é um objeto com todos os seus parâmetros.** O modo Muito Difícil entrou como uma constante nova, sem `if` de nível no gerador, na partida ou na tela:

```java
MUITO_DIFICIL("Muito Difícil", '4', 7, 6, 6, 80, true, RitmoDeTiro.RAPIDO, true,
        COMUM, PATRULHEIRO, ATIRADOR, ATIRADOR, ATIRADOR, ATIRADOR);
//            tecla, raio (15x15), tripulantes, asteroides, pontos, base sorteada, ritmo, gás, inimigos
```

**Decisão 4: arte como texto.** Cada sprite é uma grade 16x16 de caracteres com uma paleta (`SpriteMarte`). Assim a arte é testável sem OpenGL, os diffs ficam legíveis, nada é carregado do disco (funciona igual no Android) e não há imagem de terceiros.

**Decisão 5: cliente assíncrono.** `HttpMarteApi` usa `HttpURLConnection` dentro de `CompletableFuture`, e a resposta volta à thread do jogo por `Gdx.app.postRunnable`: a renderização nunca espera a rede. Se o servidor recusa o token (401), `HttpMarteApi` chama `Session.expirar()` e quem se inscreveu é avisado. A `GameScreen` mostra "sessão expirada" e a partida segue como convidado.

**Servidor.** Senhas com BCrypt e token JWT assinado com `MARTE_TOKEN_SECRET`, validado no `AuthInterceptor`. Entradas validadas com Bean Validation, respostas sempre por DTO e erros no formato único `ApiError`. Persistência com JPA + H2 em `~/.marte/marte`. O ranking é público e tem limite de requisições por IP (`LimitadorDeRequisicoes`, resposta 429).

## 2. Padrões e princípios aplicados

### SOLID

| Princípio | Onde aparece (sprint) | Por que foi útil |
|---|---|---|
| **S**: responsabilidade única | `Partida` (regras) separada das telas (S1–S3); `EfeitosSonoros`, `MensagensPartida`, `RankingGlobal`, `EnvioDaPartida` saíram da `GameScreen` (S4); a `GameScreen` de 702 linhas virou controladora de ~270, com `TabuleiroRenderer`, `HudRenderer`, `EfeitosRenderer`, `BotoesRenderer`, `PainelFimRenderer` e `PainelRankingRenderer` (S5); a `LoginScreen` (441 → 241 linhas) delegou para `FormularioLogin`, `MonitorServidor` e `TelaInicialRenderer` (S5); no servidor, controller / service / repository / mapper (S3) | cada mudança visual mexe em um renderizador só; a lógica de login e do servidor online ganhou testes que antes eram impossíveis |
| **O**: aberto/fechado | `Dificuldade` carrega seus parâmetros (S4; o Muito Difícil entrou sem editar o gerador, S5); `TipoInimigo.criar` (S4); `SpritesDoJogo` e `EfeitosRenderer` mapeiam tipo → desenho sem `switch` (S5); `PerigoEmTempoReal` (o gás entrou sem tocar na `Artilharia`, S5); `RankingStrategy` (S3) | as funcionalidades novas das Sprints 4 e 5 foram, na maior parte, classes novas, não edições espalhadas |
| **L**: substituição de Liskov | `Astronauta`, `Engenheiro` e `Professor` usados como `Passageiro` (S1); as três estratégias de `ComportamentoInimigo` são intercambiáveis no `Inimigo` (S4); `TecladoAcoes`, `ToqueAcoes` e `AcoesComposta` como `FonteDeAcoes`; nos testes, `MarteApi` falsas no lugar da HTTP | os testes provam a substituição: as mesmas classes rodam com dublês |
| **I**: segregação de interfaces | interfaces de um método: `ComportamentoInimigo`, `FonteDeAcoes`, `EntradaDeTexto`, `PerigoEmTempoReal`; no servidor, `PasswordHasher` e `TokenService` separados | cada cliente depende só do que usa; um dublê de teste tem um método |
| **D**: inversão de dependência | `Plataforma` (o `core` não sabe se é desktop ou Android, S4); relógio injetado (`LongSupplier` na `Partida`, `Clock` no servidor); `Random` injetado no `GeradorMissao`; `Executor` da thread do jogo injetado em `RankingGlobal`, `EnvioDaPartida` e `MonitorServidor`; serviços do servidor dependem de interfaces | tempo, sorteio, rede e plataforma viram dublês nos testes, e o resultado é determinístico |

### GRASP

| Padrão | Onde | Efeito |
|---|---|---|
| Especialista na informação | `Missao.posicaoOcupada`/`vitoriaAlcancada`/`distanciaDaBase`, `Nave.embarcar`, `Projetil.atinge`, `Tabuleiro.contem`, `Escudo.atingir` | a regra fica com quem tem os dados; a base sorteada exigiu mudar só `Missao` e o gerador |
| Criador | `GeradorMissao.criar` (nave, base e elementos da missão), `TipoInimigo.criar`, `PerigosDoNivel` cria `Artilharia`/`ErupcoesDeGas` a partir da `Dificuldade` | quem cria é quem tem os dados de inicialização |
| Controlador | `Partida` (caso de uso "jogar"), `GameScreen`/`LoginScreen` (eventos de interface), controllers REST | console, desktop e Android usam o mesmo ponto de entrada das regras |
| Baixo acoplamento / alta coesão | camadas sem libGDX; um renderizador por parte da tela; `Pincel` concentra o uso do `SpriteBatch` | dá para testar e trocar partes isoladamente |
| Polimorfismo | `PerigoEmTempoReal`, `ComportamentoInimigo`, `FonteDeAcoes`, `RankingStrategy` | nada de `if (tipo == ...)` para escolher comportamento |
| Invenção pura | `GeometriaTabuleiro`, `CenaDaPartida`, `MapeadorToque`, `MensagensPartida`, `LimitadorDeRequisicoes`, `RecursosVisuais` | classes que não são do domínio, criadas para manter o domínio limpo e coeso |
| Indireção / variações protegidas | `MarteApi` (na Sprint 4 o transporte trocou de `java.net.http` para `HttpURLConnection` sem mexer nas telas), `Plataforma`, `Session` como Observer (a API não conhece a interface) | pontos de variação conhecidos ficam atrás de interfaces estáveis |

**Padrões GoF:** Strategy (`ComportamentoInimigo`, `FonteDeAcoes`, `RankingStrategy`), Factory Method (`TipoInimigo`), Adapter (`TecladoAcoes`, `ToqueAcoes`), Composite (`AcoesComposta`), Observer (`Session.aoExpirar`) e DTO no servidor.

**Desvios conscientes** (detalhados em [`LIMITACOES-SPRINT5.md`](LIMITACOES-SPRINT5.md)):
- `MissaoMarteGame` funciona como localizador de serviços para as telas.
- `SpritesDoJogo.passageiro` ainda decide o sprite pelo nome do tipo.
- `MarteApi` tem 7 métodos, e os dublês implementam todos.
- O console mantém a versão por turnos, sem os perigos em tempo real.

## 3. Testes realizados e resultados

| Área | Classes de teste (quantidade) | O que garantem |
|---|---|---|
| Regras da partida | `PartidaTest` 6, `MissaoTest` 4, `FimDePartidaTest` 4, `MissaoPosicaoOcupadaTest` 1, `InimigosNaoSeSobrepoemTest` 2 | movimento, resgate, nave cheia, colisão, vitória/derrota/abortar, duração com relógio falso, dois inimigos nunca na mesma casa |
| Níveis e geração | `GeradorMissaoTest` 7, `ModoMuitoDificilEBaseTest` 7, `ComportamentoInimigoTest` 5 | quantidades por nível, mapa 15x15, base sorteada longe da borda (Fácil no centro), inimigos e asteroides longe da base, equivalência com a versão-base |
| Tempo real | `ArtilhariaTest` 15, `ErupcoesDeGasTest` 6 | primeiro tiro só após alguns segundos, aviso antes do tiro, desviar funciona, asteroide bloqueia, meio coração, invulnerabilidade, ciclo do gás (aviso → erupção), só vizinhos atingidos, gás só no Muito Difícil |
| Cliente/servidor | `HttpMarteApiTest` 12, `SessionTest` 2, `PublicadorDePartidaTest` 5, `EnvioDaPartidaTest` 3, `RankingGlobalTest` 3, `MonitorServidorTest` 3, `ConfigServidorTest` 7, `RankingTest` 4 | JSON, token, 401 encerra a sessão uma única vez, chamada não bloqueia, envio único por partida, online/offline, endereço salvo |
| Entrada e tela (sem janela) | `MapeadorToqueTest` 9, `MapeadorToqueLoginTest` 5, `FormularioLoginTest` 5, `AcoesCompostaTest` 3, `GeometriaTabuleiroTest` 4, `CenaDaPartidaTest` 3, `SpriteMarteTest` 5, `SpritesDoJogoTest` 5, `PosicaoSuaveTest` 3, `EfeitosVisuaisTest` 3, `MensagensPartidaTest` 2 | botões não invadem o tabuleiro nem se sobrepõem, todos os mapas cabem entre os controles, arte válida, animação |
| Servidor | `ApiFlowIntegrationTest` 10, `JwtTokenServiceTest` 7, `DefaultAuthServiceTest` 5, `LimitadorDeRequisicoesTest` 4, `RepositoryTest` 4, `DefaultMatchServiceTest` 3, outros 9 | fluxo HTTP completo, 401/409/400/429, token expirado com relógio falso, BCrypt, ranking público com limite, banco no caminho fixo, health sem detalhes |

**Resultado:** `./gradlew test` com **143 testes no `core`, 0 falhas**; `cd server && ./gradlew test` com **42 testes, 0 falhas**.

**Verificação manual:**
- desktop pelo `:lwjgl3:run`, com capturas do framebuffer em `docs/imagens/`, por um roteiro automático de teclas;
- APK de debug no emulador Android (Pixel 2);
- servidor real com cadastro, login, envio de partida e ranking público.

## 4. Dificuldades, limitações e melhorias futuras

**Dificuldades** (comuns a quem faz a primeira interface gráfica de jogo):
- **Pensar em quadros, não em turnos.** No console tudo acontecia após um comando; no libGDX o `render()` roda 60 vezes por segundo. Foi preciso separar o que é regra (discreta, na `Partida`) do que é animação (`PosicaoSuave`, `CenaDaPartida`) e limitar o `delta` para uma travada não virar vários acertos.
- **Tela "Deus".** Com o tempo, a `GameScreen` concentrou entrada, regra, som, rede e desenho (702 linhas) e qualquer mudança quebrava outra parte. A solução veio em etapas: primeiro tirar som, texto e rede (Sprint 4), depois o desenho (Sprint 5).
- **Coordenadas e tamanhos.** Origem embaixo à esquerda, `FitViewport`, toque em pixels da tela convertido para o mundo e casas que precisam caber entre os controles. Ter `MapeadorToque` e `GeometriaTabuleiro` puros e testados evitou acertar posição "no olho".
- **Bloqueios invisíveis.** `AudioDevice.writeSamples` travava a animação a cada som, e a rede não pode rodar na thread de render; as duas coisas foram para threads próprias.
- **Ciclo de vida de recursos.** Texturas e fontes precisam de `dispose()`; criar por tela gerava vazamento e lentidão, e a solução foi ter um único dono (`RecursosVisuais`).
- **Ambiente.** `java.net.http` não existe no Android; JDK 17 ausente em algumas máquinas (resolvido com o toolchain automático); no Windows, o daemon do Gradle precisou de `jdk.net.unixdomain.tmpdir`.
- **Processo.** Mudanças de regra entraram na semana da apresentação, durante o congelamento (ver `RETROSPECTIVA.md`).

**Limitações:**
- o servidor não reexecuta a partida, então a pontuação enviada não é verificada;
- o segredo do token é aleatório quando `MARTE_TOKEN_SECRET` não existe (só para desenvolvimento);
- o ranking público expõe nomes de pilotos;
- o limite de requisições fica em memória e vale por instância;
- a sessão fica só na memória (fechar o app exige novo login);
- Android testado só em emulador, com o aviso de 16 KB do libGDX 1.12.1.

Lista completa em [`LIMITACOES-SPRINT5.md`](LIMITACOES-SPRINT5.md).

**Melhorias futuras:**
- validar a partida no servidor (enviar os comandos e reexecutar);
- perfil de produção que exija o segredo;
- limite de requisições compartilhado (Redis) atrás de um proxy;
- atualizar o libGDX para 1.13.5+;
- câmera com rolagem para mapas maiores que 15x15;
- fonte pixelada e música;
- injetar serviços nas telas em vez de buscá-los no `MissaoMarteGame`.

## 5. Participação dos integrantes

Levantada do histórico do Git (`git shortlog -sn --all --no-merges`, com `.mailmap`), dos pull requests e das issues:

| Integrante | Commits (sem merges) | PRs | Principais contribuições |
|---|---|---|---|
| Jonathas Dantas Limeira | 24 | #1, #2, #16 | Sprints 1 e 2: estrutura Gradle, classes de domínio (`Nave`, `Passageiro` e subtipos, `Asteroide`, `Inimigo`, `Missao`) e testes; primeira versão libGDX (`MissaoMarteGame`, `GameScreen`, `DesktopLauncher`, áudio); correções da revisão da Sprint 1 |
| Daniela Aranha | 40 | #17, #18, #29, #30 | Integração das Sprints 1 e 2; Sprint 3 completa (servidor Spring Boot, segurança, API, cliente HTTP, integração); Sprint 4 (Android, toque, endereço configurável, melhoria dos inimigos, refatoração SOLID/GRASP, `.mailmap`, documentação) |
| Arthur Adcleybson | 23 | #38, #43, #54 | Sprint 5: verificação das Sprints 1–4, build reproduzível, identidade visual, animações, HUD, telas, áudio não bloqueante, níveis rebalanceados, naves atiradoras, Muito Difícil, base sorteada, controles inferiores, login/ranking simplificados, divisão da `GameScreen`/`LoginScreen`, correções (#44–#52) e documentação final |

> A equipe deve revisar esta tabela antes da entrega e acrescentar o que não aparece nos commits (revisões de PR, testes manuais, apresentação).
