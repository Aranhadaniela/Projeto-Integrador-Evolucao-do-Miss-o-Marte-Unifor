# API do servidor (Sprint 3)

Servidor Spring Boot independente em `server/`. JSON em UTF-8. Todas as respostas de erro seguem o mesmo formato (ver abaixo).

## Configuracao (variaveis de ambiente)

| Variavel | Obrigatoria | Padrao | Descricao |
|---|---|---|---|
| `MARTE_TOKEN_SECRET` | em producao | aleatorio por execucao | Chave de assinatura dos tokens, minimo 32 caracteres. Sem ela (desenvolvimento), o servidor gera uma aleatoria ao subir e avisa no log; os logins deixam de valer quando ele reinicia. |
| `MARTE_PORT` | nao | `8080` | Porta HTTP. |
| `MARTE_DB_URL` | nao | `jdbc:h2:file:~/.marte/marte` | URL JDBC. Trocar de banco exige so o driver e esta variavel. |
| `MARTE_RANKING_LIMITE` | nao | `60` | Requisicoes por minuto, por IP, ao `GET /api/ranking`. |
| `MARTE_DB_USER` / `MARTE_DB_PASSWORD` | nao | `sa` / vazio | Credenciais do banco. |
| `MARTE_TOKEN_TTL_MINUTES` | nao | `60` | Validade do token. |

Nunca coloque valores reais destas variaveis em arquivos versionados.

## Subindo o servidor

```bash
cd server
./gradlew bootRun          # desenvolvimento: segredo do token gerado automaticamente
```

Em producao (ou para os logins sobreviverem a um reinicio), defina o segredo antes:

```bash
export MARTE_TOKEN_SECRET="$(openssl rand -base64 48)"   # gere o seu; nao reutilize nem publique
```

Testes e build: `./gradlew test` e `./gradlew build` (requer Java 17).

## Autenticacao

`/api/auth/*`, `/api/ranking` e `/actuator/health` sao publicos (desde a Sprint 5 o ranking global pode ser visto por convidados). `/api/matches/**` exige o cabecalho:

```
Authorization: Bearer <token>
```

Sem token, token invalido, adulterado ou expirado → `401`.

## Formato de erro (todos os endpoints)

```json
{ "timestamp": "2026-11-29T03:04:20Z", "status": 409, "error": "Conflict",
  "message": "nome de usuario ja esta em uso", "path": "/api/auth/register" }
```

## Endpoints

### POST /api/auth/register
Corpo: `{"username": "ana_01", "password": "senha-forte-1"}`
- `username`: 3–20 caracteres, apenas letras, numeros e `_`.
- `password`: 8–72 caracteres.

`201`: `{"token": "<jwt>", "username": "ana_01"}`
Erros: `400` entrada invalida (mensagem lista os campos), `409` nome ja em uso.

### POST /api/auth/login
Corpo: `{"username": "ana_01", "password": "senha-forte-1"}`
`200`: `{"token": "<jwt>", "username": "ana_01"}`
Erros: `400` entrada invalida, `401` usuario ou senha invalidos (mesma mensagem nos dois casos).

### POST /api/matches  (autenticado)
Corpo: `{"score": 250, "durationSeconds": 60}` — `score` 0..1.000.000.000; `durationSeconds` 0..86400.
`201`: `{"id": 1, "score": 250, "durationSeconds": 60, "playedAt": "2026-11-29T03:04:20Z"}`
Erros: `400`, `401`.

### GET /api/matches/me?limit=50  (autenticado)
Historico **somente do jogador do token**, mais recente primeiro. `limit` 1..100 (padrao 50).
`200`: lista de objetos como o da resposta acima. Erros: `400` (limit invalido), `401`.

### GET /api/ranking?limit=10  (publico)
Ranking global: melhor pontuacao de cada jogador, ordem decrescente (desempate por nome). `limit` 1..100 (padrao 10).
`200`: `[{"position": 1, "username": "ana_01", "bestScore": 250}]`. Erros: `400`, `429`. So leitura; expoe apenas nome e melhor pontuacao.

Por ser publico, tem limite de requisicoes por IP (padrao 60 por minuto, `MARTE_RANKING_LIMITE`). Acima dele responde `429 Too Many Requests` no formato de erro padrao, com o cabecalho `Retry-After` (segundos):

```json
{"timestamp":"...","status":429,"error":"Too Many Requests","message":"muitas requisicoes ao ranking; tente de novo em 42 s","path":"/api/ranking"}
```

## Fluxo completo com curl

```bash
U=http://localhost:8080; H='Content-Type: application/json'
curl -s -X POST $U/api/auth/register -H "$H" -d '{"username":"ana_01","password":"senha-forte-1"}'
TOKEN=$(curl -s -X POST $U/api/auth/login -H "$H" -d '{"username":"ana_01","password":"senha-forte-1"}' \
        | python3 -c 'import sys,json;print(json.load(sys.stdin)["token"])')
curl -s -X POST $U/api/matches -H "$H" -H "Authorization: Bearer $TOKEN" -d '{"score":250,"durationSeconds":60}'
curl -s $U/api/matches/me -H "Authorization: Bearer $TOKEN"
curl -s "$U/api/ranking?limit=5" -H "Authorization: Bearer $TOKEN"
```
