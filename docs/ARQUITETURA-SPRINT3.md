# Arquitetura da Sprint 3: SOLID e GRASP no codigo

Pacotes em `server/src/main/java/com/marte/server`: `web` (controladores, interceptor, handler de erros), `dto` (contrato da API), `exception` (erros de caso de uso, sem Spring), `service` (casos de uso), `ranking`, `mapper`, `repository`, `domain` (entidades JPA), `security`.

## SOLID

**S — Responsabilidade unica.** `AuthController`, `MatchController` e `RankingController` so traduzem HTTP (validar `@Valid`, chamar o servico, devolver o DTO). As regras ficam em `DefaultAuthService`, `DefaultMatchService` e `DefaultRankingService`; persistencia em `UserRepository`/`MatchRepository`; conversao em `MatchMapper`; hash em `BCryptPasswordHasher`; token em `JwtTokenService`; autenticacao de requisicao em `AuthInterceptor`. Foi util porque cada teste exercita uma unica coisa (ex.: `JwtTokenServiceTest` nao sobe Spring).

**O — Aberto/fechado.** `PasswordHasher`, `TokenService` e `RankingStrategy` sao pontos de extensao. Para outro algoritmo de hash ou outro criterio de ranking cria-se uma nova implementacao (`@Component`) sem editar `DefaultAuthService` nem `DefaultRankingService`. Foi util para o ranking, que tende a mudar (melhor pontuacao, soma, semanal).

**L — Substituicao de Liskov.** Qualquer `TokenService` honra o contrato "`issue` gera, `validate` devolve vazio se invalido". `FakeTokenService` (testes) respeita isso sem relogio nem segredo e substitui `JwtTokenService` em `DefaultAuthServiceTest` sem o servico notar. O `FakeClock` faz o mesmo papel para `java.time.Clock`.

**I — Segregacao de interfaces.** Em vez de um `GameService`, ha `AuthService`, `MatchService` e `RankingService`, cada um com 1–2 metodos, alem de `PasswordHasher` (2 metodos) e `RankingStrategy` (1). Os controladores dependem so do que usam.

**D — Inversao de dependencia.** Servicos recebem `UserRepository`, `PasswordHasher`, `TokenService`, `RankingStrategy` e `Clock` por construtor (nunca `new` de implementacao). Nos testes (`DefaultAuthServiceTest`, `DefaultMatchServiceTest`) injetam-se dubles e Mockito, sem contexto Spring.

## GRASP

**Especialista na informacao.** O calculo do ranking esta com quem tem os dados das partidas: a consulta `MatchRepository.findBestScorePerPlayer`, usada por `BestScorePerPlayerRanking`. O historico e consultado em `MatchRepository.findByPlayerIdOrderByPlayedAtDesc`, filtrado pelo jogador na propria consulta.

**Criador.** `DefaultMatchService` cria o `Match` porque tem o usuario, o `MatchRequest` ja validado e o `Clock`; `DefaultAuthService` cria o `User` com o hash pronto. `MatchMapper` cria o `MatchResponse` a partir da entidade.

**Controlador.** Os `*Controller` sao adaptadores finos: sem `if` de regra de negocio, so delegam. A autenticacao tambem fica fora deles (`AuthInterceptor`).

**Baixo acoplamento.** Camadas conversam por interfaces e DTOs; `service` e `ranking` dependem so de `dto` e `exception`, nunca de `web` (`RegisterRequest`, `AuthResponse`, `MatchResponse`...). O servidor nao importa nada do cliente, e o cliente so conhece o contrato HTTP (`MarteApi`/`HttpMarteApi` usam JSON, nao classes do servidor).

**Alta coesao.** Autenticacao e ranking estao em servicos separados; `GlobalExceptionHandler` so converte excecoes em `ApiError`; `Session` (cliente) so guarda o token em memoria.

**Polimorfismo.** O comportamento variavel do ranking e do hash/token e escolhido por implementacao de interface (`RankingStrategy`, `PasswordHasher`, `TokenService`), nao por `if`/`switch` por tipo. Os erros HTTP tambem: cada `ApiException` (`UnauthorizedException`, `UsernameAlreadyExistsException`) carrega seu proprio status.

**Fabricacao pura.** `BCryptPasswordHasher`, `JwtTokenService`, `AuthInterceptor`, `MatchMapper` e `GlobalExceptionHandler` nao representam conceitos do dominio (jogador, partida); existem para manter `User`/`Match` simples e os servicos coesos.

**Variacoes protegidas.** Algoritmo de hash e formato do token ficam atras de `PasswordHasher` e `TokenService`; o banco, atras dos repositorios e de `MARTE_DB_URL` (trocar H2 por outro banco = driver + variavel). A forma do ranking fica atras de `RankingStrategy`.

**Indirecao.** `AuthInterceptor` e `WebConfig` intermedeiam HTTP e servicos (token → `AuthenticatedUser`); `MatchMapper` intermedeia entidade e DTO; no cliente, `MarteApi` intermedeia o jogo e a rede, deixando a UI independente de `java.net.http`.
