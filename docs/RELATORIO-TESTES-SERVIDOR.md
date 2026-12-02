# Relatorio de testes do servidor (Sprint 3)

Gerado em 2026-11-29 por `./gradlew test` (JUnit 5) no modulo `server/`.

| Classe de teste | Testes | Falhas |
|---|---|---|
| ServerApplicationTest | 1 | 0 |
| RepositoryTest | 4 | 0 |
| BCryptPasswordHasherTest | 2 | 0 |
| JwtTokenServiceTest | 6 | 0 |
| DefaultAuthServiceTest | 5 | 0 |
| DefaultMatchServiceTest | 3 | 0 |
| DefaultRankingServiceTest | 2 | 0 |
| ApiFlowIntegrationTest | 9 | 0 |

**Total na Sprint 3: 32 testes, 0 falhas.**

Atualização (Sprint 4): `HealthEndpointTest` (2 testes, `/actuator/health`) eleva o total para **34 testes, 0 falhas**.

Cobertura por tipo: repositorios (H2), hash BCrypt, token JWT (valido, expirado, adulterado, outra chave),
servicos com dubles (Mockito e `FakeTokenService`) e integracao MockMvc (cadastro, duplicado, senha errada,
entrada invalida, 401 sem token/token invalido, historico restrito ao jogador, ordenacao e limite do ranking).
