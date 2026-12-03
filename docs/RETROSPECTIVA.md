# Retrospectiva do projeto

Retrospectiva das cinco sprints do Missão Marte (console → libGDX → servidor → Android → interface final).

## O que funcionou

- **Separar regra de tela desde a Sprint 1.** Como `Partida` e `Missao` não conheciam console nem libGDX, a Sprint 2 trocou a interface sem reescrever as regras, e a Sprint 4 levou tudo para o Android reaproveitando o `core` inteiro.
- **Testes sem janela.** Com 143 testes no cliente e 42 no servidor, foi possível mexer em regras perto da entrega (níveis, disparos, gás, base sorteada) com segurança. Simular o tempo nos testes (`ArtilhariaTest`, `ErupcoesDeGasTest`) evitou depender de "jogar para ver".
- **Uma issue por mudança, com PR revisado.** O quadro mostrava quem fazia o quê; o `.mailmap` e o histórico deixaram a participação clara no relatório.
- **Interfaces nos pontos de variação.** Quando o Android não tinha `java.net.http`, só a `HttpMarteApi` mudou; as telas nem perceberam (variações protegidas).
- **Arte em texto.** Sprites como grades de caracteres eliminaram problemas de arquivo, licença e carregamento no Android, e entraram nos testes.
- **Revisão automática.** Os comentários do Copilot nos PRs #38 e #43 apontaram problemas reais (descarte do áudio, mensagem de "salvo" sem salvar, teste que podia falhar por acaso), corrigidos em #52.

## O que não funcionou

- **A `GameScreen` cresceu até virar "tela Deus"** (702 linhas). Cada sprint colocou "só mais uma coisa" nela; a divisão só veio na Sprint 5 (#50), quando ficou difícil mexer sem quebrar outra parte.
- **Quebra do congelamento na semana da apresentação.** Ranking público, segredo opcional, rebalanceamento dos níveis e um nível novo entraram depois de a interface estar "pronta". Deu certo porque havia testes, mas gerou retrabalho na documentação (contagem de testes desatualizada, regras descritas de duas formas) e pouco tempo para revisão da equipe.
- **Ambiente de desenvolvimento diferente entre as máquinas.** JDK, SDK Android, OpenGL e o socket local do Gradle no Windows tomaram horas que não estavam no planejamento; o toolchain automático só veio na Sprint 5.
- **Dados do servidor na pasta errada.** Com o banco em `./data`, quem subia o servidor de outra pasta achava que as contas tinham sumido (#45).
- **Teste em celular real** ficou para depois e não aconteceu.

## O que faríamos diferente

1. **Congelamento de verdade:** regra nova só até uma data combinada; depois dela, apenas correções. O que surgisse depois iria para uma lista "pós-apresentação", como fizemos com parte da dívida técnica.
2. **Limite de tamanho para as telas:** acima de ~250 linhas, dividir antes de acrescentar. Revisar SRP em toda PR, não só no fim.
3. **Ambiente padronizado na primeira semana:** wrapper, toolchain e um guia `COMO-EXECUTAR` testado em Windows, Linux e Android antes de começar a programar.
4. **Celular físico desde a Sprint 4,** não só emulador.
5. **Decisões registradas no momento** (o que mudou, por quê, custo), em vez de reconstruídas na documentação final.
6. **Commits que compilam sozinhos** mesmo em mudanças grandes, para facilitar revisão e `git bisect`.
