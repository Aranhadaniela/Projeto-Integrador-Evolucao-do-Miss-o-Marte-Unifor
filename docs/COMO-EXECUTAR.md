# Como executar: servidor, desktop e Android

Guia único para compilar, testar e demonstrar o projeto. Comandos para Linux/macOS; no Windows use `gradlew.bat` no lugar de `./gradlew`.

## 1. Requisitos

| Item | Versão | Para quê |
|---|---|---|
| JDK | 17 | tudo (servidor, desktop, Android) |
| Android SDK (platform 35, build-tools) | `compileSdk 35`, `minSdk 26` | só o módulo Android |
| Android Studio (opcional) | recente | emulador e instalação no aparelho |

Não é preciso instalar Gradle: use o wrapper (`./gradlew`). O banco é H2 embutido; não há nada para instalar.

## 2. Servidor (`server/`)

```bash
cd server
./gradlew bootRun
```

Verificação: `curl http://localhost:8080/actuator/health` deve responder `{"status":"UP"}`. A tela inicial do jogo também mostra **online/offline**.

Desde a Sprint 5 não é preciso configurar nada para testar: sem `MARTE_TOKEN_SECRET` o servidor gera um segredo aleatório ao subir e avisa no log (os logins deixam de valer quando ele reinicia; as contas e o ranking continuam no banco). **Isso é só para desenvolvimento**: com o segredo aleatório, reiniciar o servidor derruba todos os logins e várias instâncias não aceitariam os tokens umas das outras. Em produção, defina a variável (mín. 32 caracteres; `openssl rand -base64 48`). O segredo nunca fica no código. A decisão e o seu custo estão em [`LIMITACOES-SPRINT5.md`](LIMITACOES-SPRINT5.md).

### Variáveis de ambiente

| Variável | Obrigatória | Padrão | Uso |
|---|---|---|---|
| `MARTE_TOKEN_SECRET` | em produção | aleatório a cada execução | chave de assinatura do token |
| `MARTE_PORT` | não | `8080` | porta HTTP |
| `MARTE_H2_PATH` | não | `~/.marte/marte` (Windows: `C:\Users\<você>\.marte\marte`) | caminho do arquivo H2 (sem extensão) |
| `MARTE_DB_URL` | não | `jdbc:h2:file:${MARTE_H2_PATH}` | URL JDBC completa (sobrepõe a anterior) |
| `MARTE_DB_USER` / `MARTE_DB_PASSWORD` | não | `sa` / vazio | credenciais do banco |
| `MARTE_TOKEN_TTL_MINUTES` | não | `60` | validade do token |
| `MARTE_RANKING_LIMITE` | não | `60` | requisições por minuto, por IP, ao ranking público (acima disso: 429) |

### Jar executável e persistência

```bash
cd server && ./gradlew bootJar
MARTE_TOKEN_SECRET=... MARTE_PORT=8080 MARTE_H2_PATH=/var/lib/marte/marte java -jar build/libs/marte-server-0.1.0.jar   # o *-plain.jar não é executável
```

Os dados (usuários e partidas) ficam em `<MARTE_H2_PATH>.mv.db`; sem a variável, em **`~/.marte/marte.mv.db`** (no Windows, `C:\Users\<você>\.marte\marte.mv.db`). Desde a Sprint 5 o caminho padrão é fixo: não importa de qual pasta o servidor é iniciado, as contas continuam as mesmas (antes era `./data/marte`, relativo à pasta atual, e um `bootRun` de outra pasta criava um banco vazio). Backup: pare o servidor e copie o arquivo. Mais detalhes em [`SPRINT4.md`](SPRINT4.md); endpoints em [`API.md`](API.md).

### Testando a API sem o jogo

```bash
curl -s -X POST localhost:8080/api/auth/register -H 'Content-Type: application/json' \
     -d '{"username":"ana_01","password":"senha-forte-1"}'          # devolve {"token": "..."}
curl -s localhost:8080/api/ranking                                  # público
```

Regras de entrada: usuário 3–20 caracteres (letras, números, `_`); senha 8–72 caracteres.

## 3. Cliente desktop

```bash
./gradlew :lwjgl3:run          # abre a janela do jogo (o servidor é opcional)
./gradlew test build           # testes e build de core e lwjgl3
```

Endereço do servidor (sem recompilar), em ordem de prioridade:

1. variável de ambiente `MARTE_SERVER_URL` (ex.: `MARTE_SERVER_URL=http://192.168.0.10:8080 ./gradlew :lwjgl3:run`);
2. arquivo `marte-client.properties` na pasta onde o jogo roda (não é versionado). **O jeito mais fácil de criá-lo é pela própria tela inicial**: clique em "Servidor: ... alterar", digite o endereço e ENTER;
3. padrão `http://localhost:8080`.

### Controles

| Ação | Teclado | Toque / clique |
|---|---|---|
| Mover | `W A S D` ou setas | cruz W/A/S/D no canto inferior esquerdo |
| Embarcar | `C` | botão grande C, canto inferior direito |
| Reiniciar | `R` | botão R, canto inferior direito |
| Encerrar partida | `Q` | botão Q, canto inferior direito |
| Nível Fácil/Médio/Difícil/Muito Difícil | `1` `2` `3` `4` | botões no alto da direita |
| Ranking global | `G` | botão "G Ranking" |
| Voltar ao menu/login | `ESC` | botão MENU (Android: tecla Voltar) |

Tela inicial: **JOGAR** entra direto como convidado (sem servidor, ranking local). A conta é opcional e só serve para o ranking global: preencha usuário e senha e use ENTRAR ou Criar conta; a linha "Servidor" mostra se ele está online e permite trocar o endereço. No desktop, digite pelo teclado (`TAB` troca de campo, `ENTER` confirma, `ESC` = JOGAR).

## 4. Android

O módulo `android` reutiliza o `core` e não altera o desktop.

### Gerar o APK de debug

```bash
export ANDROID_HOME=$HOME/Android/Sdk          # no zsh/bash; ou sdk.dir=... em local.properties (não versionado)
./gradlew :android:assembleDebug
# resultado: android/build/outputs/apk/debug/android-debug.apk
```

### Pelo Android Studio

1. **Open** e escolha a pasta raiz do projeto (a que contém `settings.gradle`), não a subpasta `android`.
2. Aguarde o *Gradle sync*. Se pedir o SDK, aponte para `~/Android/Sdk`.
3. Na barra superior escolha a configuração **android** e um dispositivo (emulador via *Device Manager* ou celular) e clique em **Run ▶**.

### Pela linha de comando

```bash
$ANDROID_HOME/emulator/emulator -list-avds
$ANDROID_HOME/emulator/emulator -avd <nome_do_avd> &
adb install -r android/build/outputs/apk/debug/android-debug.apk
adb shell am start -n com.marte.android/.AndroidLauncher
```

### Apontando o app para o servidor

| Onde roda o app | Endereço do servidor |
|---|---|
| Emulador | nada a fazer: padrão `http://10.0.2.2:8080` (o `10.0.2.2` é o computador host) |
| Celular físico | IP do computador na mesma rede Wi-Fi, ex.: `http://192.168.0.10:8080` |

No Android não há variáveis de ambiente. Desde a Sprint 5, **toque em "Servidor: ... alterar" na tela inicial** e digite o endereço (ex.: `192.168.0.10:8080`); ele é salvo no `marte-client.properties` do app e a tela mostra na hora se o servidor respondeu (online/offline). Não precisa mais de `adb`.

Para celular físico: computador e celular na mesma rede Wi-Fi, servidor rodando no computador, porta 8080 liberada no firewall (Linux: `sudo ufw allow 8080/tcp`; Windows: permitir o Java quando o firewall perguntar) e o IP do computador na rede (`ip addr` / `ipconfig`). O tráfego é HTTP puro (`usesCleartextTraffic` ligado) porque o servidor local não tem HTTPS; para uma publicação real, use HTTPS.

### Usando no celular

Tela de login: toque em **Criar conta** → toque nos campos Usuario e Senha (abre o teclado do aparelho; confirme com ✓/Enter ou OK) → **CADASTRAR**. Depois, **ENTRAR**. **Jogar como convidado** não precisa de servidor e grava só no ranking local.

## 5. Roteiro de demonstração (5 minutos)

1. `cd server && ./gradlew bootRun` (com `MARTE_TOKEN_SECRET`); mostrar `/actuator/health`.
2. `./gradlew :lwjgl3:run`: criar conta, jogar uma partida no nível Difícil (inimigos roxo e rosa), terminar e apertar `G` para ver o ranking global.
3. Abrir o app no emulador/celular: entrar com a mesma conta por toque, jogar com os botões e conferir o ranking.
4. Derrubar o servidor e mostrar que o jogo segue: aviso de servidor indisponível e modo convidado/ranking local.
5. `./gradlew test build` (raiz) e `cd server && ./gradlew test`: testes verdes.

## 6. Testes

| Onde | Comando |
|---|---|
| Cliente (`core`, `lwjgl3`) | `./gradlew test` |
| Servidor | `cd server && ./gradlew test` |
| Android (build + lint) | `./gradlew :android:assembleDebug` |
| Tudo | `./gradlew clean test build :android:assembleDebug && (cd server && ./gradlew clean test build)` |

Relatórios HTML: `core/build/reports/tests/test/index.html` e `server/build/reports/tests/test/index.html`.

## 7. Problemas comuns

| Sintoma | Causa e solução |
|---|---|
| `MARTE_TOKEN_SECRET ausente ou curto demais` | a variável foi definida com menos de 32 caracteres; aumente-a ou remova-a (aí o servidor gera uma) |
| Erro do Hibernate/H2 ao subir (banco travado) | outro servidor usa o mesmo arquivo `~/.marte/marte.mv.db`; pare-o ou use outro `MARTE_H2_PATH` |
| Minhas contas "sumiram" | versões antes da Sprint 5 gravavam em `server/data/marte.mv.db`; copie esse arquivo para `~/.marte/marte.mv.db` com o servidor parado |
| `429 Too Many Requests` no ranking | mais de 60 consultas por minuto do mesmo IP; espere o tempo do cabeçalho `Retry-After` ou aumente `MARTE_RANKING_LIMITE` |
| `Port 8080 was already in use` | outro processo usa a porta; use `MARTE_PORT=18080` e aponte o cliente (`MARTE_SERVER_URL`) |
| `/actuator/health` dá 404 | há um servidor antigo (de antes da Sprint 4) na porta; encerre-o (`ss -ltnp \| grep 8080`) e suba o atual |
| "Servidor indisponivel" no app | URL errada, servidor desligado ou firewall; no emulador é `10.0.2.2`, não `localhost` |
| `SDK location not found` | versões antigas exigiam o SDK até para `test`. Desde a Sprint 5 o módulo `android` só entra no build se houver SDK: em `ANDROID_HOME`/`ANDROID_SDK_ROOT`, em `sdk.dir` do `local.properties` ou na pasta padrão do Android Studio (`%LOCALAPPDATA%\Android\Sdk`, `~/Android/Sdk`, `~/Library/Android/sdk`). Na pasta padrão, o caminho é gravado sozinho no `local.properties`. Para gerar o APK com o SDK em outro lugar: `ANDROID_HOME=<caminho>` |
| App Android fecha ao abrir | veja `adb logcat \| grep -i FATAL`; confirme `minSdk 26` (Android 8+) |
| Em paisagem o teclado cobre o botão OK (tela de senha) | toque no ✓ do teclado em vez de OK |
| `Cannot find a Java installation ... languageVersion=17` | desde a Sprint 5 o Gradle baixa o JDK 17 sozinho (plugin `foojay-resolver-convention` nos `settings.gradle`); precisa de internet na primeira execução. Sem internet, instale um JDK 17 |
| `Unable to establish loopback connection` (Windows, JDK 16+) | o daemon do Gradle não consegue criar o socket local no diretório temporário. No PowerShell: `New-Item -ItemType Directory -Force C:\Users\Public\jdktmp` e `$env:JAVA_TOOL_OPTIONS="-Djdk.net.unixdomain.tmpdir=C:\Users\Public\jdktmp"`, depois rode o `gradlew.bat` de novo |
| Senha esquecida | não há recuperação (limitação documentada); crie outro usuário ou apague o arquivo `.mv.db` com o servidor parado |

## 8. Limitações conhecidas

- O servidor **não executa a lógica do jogo**: a pontuação enviada pelo cliente não é verificada (ver [`LIMITACOES-SPRINT3.md`](LIMITACOES-SPRINT3.md)).
- Android testado só no **emulador**; não em aparelho físico.
- Servidor não publicado em nuvem; configuração para publicação documentada acima e em [`SPRINT4.md`](SPRINT4.md).
