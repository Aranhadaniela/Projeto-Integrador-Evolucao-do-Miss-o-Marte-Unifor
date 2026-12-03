# Relatório técnico — Missão Marte UNIFOR

Projeto Integrador de Projeto e Arquitetura de Sistemas, 2026.2. Evolução do jogo Missão Marte de uma aplicação Java de console para um jogo gráfico multiplataforma (desktop e Android) com servidor de ranking.

## 1. Arquitetura

```
src/                 versão-base em console (preservada, só referência)
core/                código compartilhado (sem dependência de plataforma)
  domain/            Nave, Passageiro (Astronauta, Engenheiro, Professor), Asteroide, Inimigo,
                     ComportamentoInimigo (+3 estratégias), TipoInimigo, Dificuldade
  application/       Missao, Partida, Artilharia (disparos em tempo real), GeradorMissao, Ranking, RankingGlobal, PublicadorDePartida,
                     EnvioDaPartida, MensagensPartida, Credenciais
  input/             FonteDeAcoes, AcoesComposta, MapeadorToque, MapeadorToqueLogin, EntradaDeTexto
  visual/            SpriteMarte, SpritesDoJogo, PosicaoSuave, EfeitosVisuais   (puro, sem libGDX)
  api/               MarteApi, HttpMarteApi, Session, ConfigServidor
  plataforma/        Plataforma (interface implementada por cada launcher)
  gdx/               MissaoMarteGame, LoginScreen, GameScreen, RecursosVisuais, EfeitosSonoros,
                     TecladoAcoes, ToqueAcoes            (única parte que conhece libGDX)
  ui/console/        Main da versão console refatorada
lwjgl3/              DesktopLauncher + PlataformaDesktop
android/             AndroidLauncher + PlataformaAndroid + EntradaTextoAndroid
server/              Spring Boot independente: web → service → repository, dto, security
```

**Regra de dependência:** `domain` não depende de nada; `application` depende de `domain`; `gdx` depende de tudo, mas nada depende de `gdx`. Por isso os 107 testes do `core` rodam sem abrir janela nem inicializar OpenGL. O servidor não importa nada do cliente; os dois só compartilham o contrato JSON documentado em `docs/API.md`.

**Fluxo de uma jogada:** `TecladoAcoes`/`ToqueAcoes` → caractere de ação (`'w'`, `'c'`...) → `GameScreen.handleInput` → `Partida.executarComando` (move, pontua, move inimigos, verifica colisão e fim) → `GameScreen.render` lê o estado e desenha.

```java
// GameScreen: a tela não decide nada, só repassa e reage ao resultado
Partida.ResultadoComando resultado = partida.executarComando(comando, random);
if (partida.getVidas() < vidasAntes) {
    efeitos.explosao(nave.getX(), nave.getY());   // apresentação
    sons.colisao();
}
```

**Cliente ↔ servidor:** `HttpMarteApi` usa `HttpURLConnection` dentro de `CompletableFuture` (funciona também no Android). A resposta volta para a thread do jogo com `Gdx.app.postRunnable`, então a renderização nunca espera a rede. Se o servidor cair, o resultado fica no ranking local e a tela mostra a mensagem.

**Servidor:** senhas com BCrypt, token JWT assinado com `MARTE_TOKEN_SECRET` (só do ambiente), validado no `AuthInterceptor`; entradas validadas com Bean Validation; respostas sempre por DTO e erros no formato único `ApiError` (`GlobalExceptionHandler`). Persistência com JPA + H2 em arquivo.

## 2. Padrões e princípios

| Padrão / princípio | Onde | Por que ajudou |
|---|---|---|
| Strategy | `ComportamentoInimigo` (aleatório, patrulha, perseguidor; a nave atiradora reutiliza o do perseguidor); `FonteDeAcoes`; `RankingStrategy` no servidor | a melhoria da Sprint 4 (novos inimigos) entrou sem mexer em `Missao` nem `Partida` |
| Factory Method | `TipoInimigo.criar` | cada tipo cria o inimigo com o seu comportamento, sem `switch` |
| Adapter | `TecladoAcoes`, `ToqueAcoes` | traduzem teclado/toque do libGDX para o vocabulário de ações do jogo |
| Composite | `AcoesComposta` | teclado e toque ao mesmo tempo, sem `if` de plataforma |
| Injeção de dependência / DIP | `Plataforma`, relógio de `Partida`, `PasswordHasher`/`TokenService` | o `core` não pergunta em que plataforma está; duração e segurança testáveis com dublês |
| SRP | `EfeitosSonoros`, `MensagensPartida`, `RankingGlobal`, `EnvioDaPartida`, `RecursosVisuais` | a `GameScreen` só traduz entrada e desenha |
| OCP | `Dificuldade` carrega seus parâmetros; `SpritesDoJogo` mapeia tipo → sprite | novo nível ou novo sprite sem editar o gerador ou a tela |
| GRASP Especialista | `Missao.posicaoOcupada`, `Nave.embarcar` | a regra fica com quem tem a informação |
| GRASP Controlador | `Partida` | ponto único de entrada das regras para console e libGDX |
| DTO | `server/dto` | o contrato da API não muda se a entidade JPA mudar e o hash da senha nunca sai |

## 3. Testes

| Módulo | Testes | O que cobrem |
|---|---|---|
| `core` | 107 | regras (movimento, resgate, colisão, vitória/derrota, abortar), disparos do modo Difícil com tempo simulado (acerto, desvio, bloqueio, meio coração), gerador por nível, inimigos (inclui equivalência com a versão-base), ranking local, cliente HTTP contra servidor falso, envio único por partida, mapeamento de toque, arte (grades e paleta), animação e efeitos |
| `server` | 36 | hash, token (expiração com relógio falso, segredo gerado quando não configurado), serviços, repositórios, fluxo HTTP completo cadastro → login → partida → ranking público, health check |

Comandos: `./gradlew test` (raiz) e `cd server && ./gradlew test`. Também verificado manualmente: console (`./gradlew run`), desktop (`./gradlew :lwjgl3:run`, capturas em `docs/imagens/`) e APK de debug.

## 4. Dificuldades, limitações e melhorias futuras

- **Áudio bloqueante:** `AudioDevice.writeSamples` travava a animação a cada som; resolvido com uma thread de áudio.
- **Ambiente:** OpenGL indisponível em alguns ambientes de desenvolvimento (Sprint 2) e falta de JDK 17 (resolvido com o toolchain automático na Sprint 5). No Windows, o daemon do Gradle pode precisar de `jdk.net.unixdomain.tmpdir` (ver `COMO-EXECUTAR.md`).
- **Android:** `java.net.http` não existe no Android; trocado por `HttpURLConnection`. Testado apenas em emulador.
- **Limitação de segurança:** o servidor não executa a lógica do jogo; uma pontuação enviada pelo cliente não é verificada (`LIMITACOES-SPRINT3.md`).
- **Futuro:** validar a partida no servidor (enviar a sequência de comandos e reexecutar), fonte pixelada própria, música, mapa maior com câmera, publicação do servidor em nuvem com banco gerenciado.

## 5. Participação dos integrantes

Levantada do histórico do Git (`git shortlog -sn`, com `.mailmap`) e das issues:

| Integrante | Principais contribuições |
|---|---|
| Jonathas Dantas Limeira | Sprints 1 e 2: estrutura Gradle, classes de domínio, `Missao` e testes, primeira versão libGDX (`MissaoMarteGame`, `GameScreen`, `DesktopLauncher`, áudio) |
| Daniela Aranha | Revisão da Sprint 1; Sprint 3 (servidor completo, cliente HTTP, integração); Sprint 4 (Android, toque, configuração, melhoria dos inimigos, refatoração SOLID/GRASP, documentação) |
| Arthur Adcleybson | Sprint 5: verificação das Sprints 1–4, build reproduzível, identidade visual marciana, animações, HUD e painéis, tela de login, áudio não bloqueante, documentação final (issues #31–#37) |

> A equipe deve revisar esta tabela antes da entrega e acrescentar contribuições que não aparecem nos commits (revisões, testes manuais, apresentação).
