# Limitações, dívida técnica e desvios de SOLID/GRASP (Sprint 5)

Complementa [`LIMITACOES-SPRINT3.md`](LIMITACOES-SPRINT3.md). O projeto segue SOLID e GRASP; o que não segue está aqui, com o motivo e o caminho para corrigir.

## 1. Decisões tomadas durante o congelamento

As três mudanças abaixo alteram regras ou contrato combinados antes. Elas entraram na semana da apresentação (ver [`RETROSPECTIVA.md`](RETROSPECTIVA.md)). São decisões conscientes, não descuidos:

| Decisão | Por quê | Custo assumido |
|---|---|---|
| **Ranking global público** (`GET /api/ranking` sem token, #42) | o convidado, que é o caminho principal do jogo, também vê o ranking; o endpoint só lê nome e melhor pontuação | expõe os nomes dos pilotos; sem limite de requisições virava alvo fácil. **Mitigado** em #47: 60 requisições por minuto por IP, resposta 429 |
| **Segredo do token aleatório quando `MARTE_TOKEN_SECRET` não existe** (#42) | o servidor sobe com `./gradlew bootRun` sem configurar nada, o que facilita a demonstração e o teste da equipe. Está documentado em `COMO-EXECUTAR.md`, e o log avisa ao subir | é **só para desenvolvimento**: ao reiniciar, todos os logins caem; com várias instâncias, cada uma assina com um segredo diferente; e a falta da variável fica escondida. Em produção a variável é obrigatória pelo processo de implantação (`SPRINT4.md`). Melhoria: perfil `prod` que recuse subir sem ela |
| **Rebalanceamento dos níveis** (#39, #40) e **Muito Difícil com base sorteada** (#48, #49) | o jogo estava fácil demais; os níveis agora sobem de verdade e a base sorteada impede decorar o caminho | quem comparar com a versão-base vê parâmetros diferentes; a tabela antiga e a nova estão em `SPRINT5.md`, e `GeradorMissaoTest`/`ModoMuitoDificilEBaseTest` fixam os novos valores |

## 2. Limitações conhecidas

- **Pontuação não verificada.** O servidor não executa a lógica do jogo, então um cliente modificado pode enviar qualquer pontuação dentro dos limites de validação.
- **Sessão só na memória.** O token nunca vai para o disco. Fechar o app exige novo login: foi uma escolha de segurança (um token roubado do disco valeria até expirar). Quando o servidor recusa o token (401), a sessão é encerrada e o jogo segue como convidado, com aviso (#46).
- **Limite de requisições em memória e por instância.** Atrás de um proxy reverso, `getRemoteAddr()` é o IP do proxy, e todos os jogadores dividiriam o limite. Em produção: usar `X-Forwarded-For` confiável (ou o limite do próprio proxy) e um contador compartilhado.
- **Banco H2 em arquivo** em `~/.marte/marte.mv.db` (#45), sem migrações versionadas (`ddl-auto=update`). Quem rodou versões antigas tem os dados em `server/data/marte.mv.db` e pode copiá-los para o novo caminho.
- **Android** testado só em emulador. O Android 15+ mostra o aviso de 16 KB porque as bibliotecas nativas do libGDX 1.12.1 não são alinhadas; a correção é atualizar para 1.13.5+.
- **Console por turnos.** Ali as naves atiradoras só perseguem: não há disparos nem gás, porque esses perigos dependem de tempo real (`Partida.avancarTempo`). O console também mantém a base no centro e o mapa escolhido pelo jogador.
- **Mapas maiores que 15x15** não cabem entre os controles sem câmera com rolagem: as casas ficariam pequenas demais no celular.

## 3. Desvios de SOLID/GRASP que ficaram

| Onde | Desvio | Por que ficou | Como corrigir |
|---|---|---|---|
| `MissaoMarteGame` | as telas buscam API, sessão, ranking e recursos em `game.getX()`: é um localizador de serviços, e as telas dependem da classe concreta (DIP) | o libGDX cria as telas a partir do `Game`; injetar tudo por construtor aumentaria muito as assinaturas na semana da entrega | um objeto `ServicosDoJogo` (interface) passado às telas, ou uma fábrica de telas |
| `SpritesDoJogo.passageiro` | `switch` pelo nome do tipo (`"Engenheiro"`, `"Professor"`): um passageiro novo exige editar o método (OCP) | `Passageiro.getTipo()` é texto desde a versão-base; trocar por enum mexeria no domínio e no console | enum `TipoPassageiro` no domínio e mapa tipo → sprite, como já é feito para os inimigos |
| `MarteApi` | 7 métodos; os dublês de teste implementam todos, mesmo usando um (ISP) | o contrato nasceu na Sprint 3 e já tem uma implementação real e três dublês de teste | separar em `AutenticacaoApi`, `PartidasApi` e `RankingApi` |
| `Partida` | internamente guarda um `Tabuleiro`, mas ainda aceita os construtores antigos com quatro limites soltos (e `Nave`/`Missao` mantêm as sobrecargas com quatro inteiros) | compatibilidade com o console e com os testes das Sprints 1–4 | migrar o console e os testes para `Tabuleiro` e remover as sobrecargas antigas |
| `Dificuldade` | construtor do enum com nove parâmetros posicionais | cada nível continua sendo uma linha (o ganho de OCP); o custo é a leitura | um `record ParametrosDoNivel` com nomes |
| `MensagensPartida` | classe estática de textos | é só formatação, sem estado; facilita os testes | aceitável; com internacionalização viraria um serviço injetado |
| `GameScreen` / `LoginScreen` | ainda são controladora e coordenadora do desenho (273 e 241 linhas; antes 702 e 441) | o restante já foi para renderizadores e classes puras (#50, #51) | um "presenter" por tela, se a interface crescer |
| `Artilharia.avancar` | além de `passo()`, mantém um `avancar()` só para uso isolado nos testes (o laço em si ficou em `SimuladorTempoReal`, compartilhado com a `Partida`, sem duplicação) | manteve os 15 testes da Sprint 5 sem reescrevê-los | testes chamarem o `SimuladorTempoReal` diretamente |
| Histórico | alguns commits intermediários desta branch não compilam sozinhos (um commit por issue, com mudanças interligadas) | o PR inteiro compila e passa nos testes | em mudanças grandes, ordenar os commits para cada um compilar |

## 4. O que não foi verificado

- Jogo em celular físico (só emulador).
- Carga no servidor e o limite de requisições atrás de um proxy real.
- Teste automatizado das telas libGDX: o que tem lógica foi extraído e testado (`FormularioLogin`, `MonitorServidor`, `GeometriaTabuleiro`, `CenaDaPartida`, `MapeadorToque`); o desenho foi conferido por capturas do framebuffer.
