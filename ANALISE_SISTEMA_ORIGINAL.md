
# Análise do Sistema Original — Missão Marte

## 1. Introdução

O projeto Missão Marte é um jogo de exploração e resgate desenvolvido em Java, executado originalmente em modo texto pelo terminal.

O jogador controla uma nave em um mapa de Marte, com o objetivo de resgatar passageiros, evitar obstáculos e sobreviver aos perigos encontrados durante a missão.

Esta análise registra o funcionamento do sistema antes da refatoração realizada na Sprint 1.

## 2. Funcionamento geral do jogo

O sistema original apresenta as seguintes funcionalidades:

- Menu principal com opções para iniciar uma missão, consultar o ranking, limpar o histórico e sair.
- Identificação do piloto.
- Escolha de um nível de dificuldade.
- Definição do tamanho do mapa.
- Geração de passageiros, asteroides e inimigos.
- Movimentação da nave pelo mapa.
- Resgate de passageiros.
- Controle de pontuação e vidas.
- Registro de resultados no ranking Top 5.

## 3. Fluxo de uma partida

### 3.1 Inicialização

O jogador inicia o programa e visualiza o menu principal.

Ao selecionar a opção de iniciar uma missão, informa seu nome, escolhe a dificuldade e define o tamanho do mapa.

### 3.2 Preparação da missão

O sistema cria a nave e posiciona os elementos no mapa.

São gerados passageiros, asteroides e inimigos em posições disponíveis, evitando a sobreposição dos elementos e a posição inicial da nave.

### 3.3 Execução da partida

Durante a partida, o jogador visualiza o mapa e as informações da missão.

Os comandos disponíveis são:

| Comando | Ação |
|---|---|
| W | Move a nave para cima |
| A | Move a nave para a esquerda |
| S | Move a nave para baixo |
| D | Move a nave para a direita |
| C | Tenta embarcar um passageiro |
| Q | Encerra a partida |

A nave não pode ultrapassar os limites definidos para o mapa.

### 3.4 Resgate de passageiros

Quando a nave está na mesma posição de um passageiro, o jogador pode utilizar o comando C para embarcá-lo.

O resgate aumenta a pontuação de acordo com o passageiro e reduz a quantidade de passageiros restantes no mapa.

A nave possui capacidade limitada para transportar passageiros.

### 3.5 Perigos e colisões

Durante a partida, os inimigos podem se movimentar pelo mapa.

O sistema verifica colisões entre a nave e os elementos perigosos. Quando ocorre uma colisão, a nave perde uma vida.

### 3.6 Encerramento

A missão pode terminar quando:

- Todos os passageiros são resgatados e a condição de vitória é alcançada.
- A nave perde todas as vidas.
- A pontuação chega a zero.
- O jogador utiliza o comando Q para sair.

Ao final, o sistema apresenta informações da partida, como pontuação, movimentos, tempo de duração e passageiros resgatados.

O resultado é registrado no ranking Top 5.

## 4. Classes e responsabilidades

As classes identificadas no sistema original incluem:

| Classe | Responsabilidade |
|---|---|
| Main | Inicialização, menu, interação com o jogador e controle do fluxo principal |
| Missao | Gerenciamento dos elementos da missão e regras relacionadas ao resgate e às colisões |
| Nave | Representação da nave, movimentação, vidas e capacidade de passageiros |
| Passageiro | Representação dos passageiros disponíveis para resgate |
| Astronauta | Especialização de Passageiro |
| Engenheiro | Especialização de Passageiro |
| Professor | Especialização de Passageiro |
| Asteroide | Representação de obstáculos no mapa |
| Inimigo | Representação dos inimigos que oferecem perigo à nave |
| Dificuldade | Enumeração dos níveis de dificuldade |

## 5. Problemas de organização identificados

Na estrutura original, as classes estavam concentradas no diretório `src`, utilizando o pacote padrão do Java.

A classe principal acumulava diferentes responsabilidades, como interação com o usuário, execução da partida, apresentação das informações e controle do fluxo do jogo.

Essa organização aumentava o acoplamento entre as partes do sistema e dificultava a manutenção, os testes isolados e a evolução do projeto.

## 6. Proposta de melhoria

Para melhorar a organização, foi proposta uma arquitetura dividida em camadas:

- **Domínio:** entidades e regras centrais do jogo.
- **Aplicação:** coordenação das operações e gerenciamento da missão.
- **Interface de console:** entrada de comandos e apresentação das informações ao jogador.

Essa separação facilita a manutenção e permite que novas interfaces sejam desenvolvidas sem concentrar as regras do jogo nas telas.

## 7. Conclusão

A análise do sistema original permitiu compreender suas funcionalidades, identificar as principais classes e reconhecer problemas de acoplamento.

Essas observações serviram de base para a refatoração realizada na Sprint 1, com o objetivo de melhorar a organização interna sem abandonar a execução em modo texto.

## 8. Arquitetura após a refatoração

Após a análise do sistema original, o projeto foi reorganizado em módulos e pacotes para separar as responsabilidades e facilitar a manutenção.

A estrutura atual do módulo `core` está organizada da seguinte forma:

- `com.marte.domain`: contém as entidades e regras fundamentais do jogo, como Nave, Passageiro, Astronauta, Engenheiro, Professor, Asteroide, Inimigo e Dificuldade.
- `com.marte.application`: concentra a lógica de execução e coordenação da missão, incluindo Missao, Partida, GeradorMissao e Ranking.
- `com.marte.ui.console`: contém a interface de console, responsável pela interação com o jogador e pela apresentação das informações.

Os testes automatizados foram separados em `core/src/test/java`, utilizando JUnit 5.

## 9. Comparação entre a estrutura original e a refatorada

| Aspecto | Estrutura original | Estrutura refatorada |
|---|---|---|
| Organização | Classes concentradas no diretório original `src` | Pacotes separados por responsabilidade |
| Domínio | Misturado com outras responsabilidades | Entidades e regras organizadas em `domain` |
| Aplicação | Fluxo concentrado na classe principal | Coordenação organizada em `application` |
| Interface | Interação concentrada na implementação original | Interface separada em `ui.console` |
| Compilação | Estrutura anterior à migração | Gradle e Gradle Wrapper |
| Testes | Sem a organização atual de testes automatizados | JUnit 5 em diretório próprio |

## 10. Decisões arquiteturais

Durante a refatoração, foram adotadas as seguintes decisões:

1. Separar as entidades do domínio da lógica de coordenação da partida.
2. Concentrar a execução das regras e operações da missão na camada de aplicação.
3. Manter a interface de console responsável pela entrada de comandos e apresentação dos resultados.
4. Organizar os testes em um diretório independente do código principal.
5. Utilizar Gradle para padronizar a compilação, a execução e os testes.
6. Utilizar o Gradle Wrapper para permitir que outros integrantes executem o projeto com a versão definida do Gradle.

Essa organização reduz o acoplamento entre as responsabilidades e facilita a evolução do projeto, permitindo que novas interfaces sejam implementadas sem transferir as regras centrais do jogo para as telas.

## 11. Validação da Sprint 1

A validação técnica foi realizada por meio da compilação, execução do jogo pelo terminal e testes automatizados.

Resultados registrados:

- Compilação do módulo `core`: concluída com sucesso.
- Execução do jogo pelo Gradle: concluída com sucesso.
- Testes automatizados: 17 executados.
- Falhas: 0.
- Erros: 0.

As suítes de teste contemplam as classes `Missao`, `Ranking`, `Partida` e `GeradorMissao`.

## 12. Aplicação de GRASP e SOLID

### GRASP

- **Information Expert:** `Nave` conhece seus passageiros e capacidade; `Missao` conhece seus elementos e verifica colisões e resgates; `Ranking` conhece os resultados e aplica o limite do Top 5.
- **Creator:** `GeradorMissao` cria e posiciona os elementos da missão, centralizando o conhecimento necessário para essa construção.
- **Controller:** `Partida` coordena os comandos e o avanço do estado da missão, sem concentrar entrada e saída do console.
- **Low Coupling / High Cohesion:** entidades do domínio não dependem de console ou Gradle; a aplicação coordena o domínio; `Main` trata apenas apresentação e entrada.
- **Polymorphism:** passageiros especializados herdam de `Passageiro` e fornecem pontuação e comportamento próprios.

### SOLID

- **SRP:** cada classe principal possui responsabilidade delimitada (domínio, coordenação da partida, geração, ranking ou interface).
- **OCP:** especializações de `Passageiro` permitem ampliar tipos sem alterar a estrutura base da nave.
- **LSP:** `Astronauta`, `Engenheiro` e `Professor` podem substituir `Passageiro` mantendo o contrato de posição e pontuação.
- **ISP:** as APIs utilizadas pelas interfaces estão limitadas às operações necessárias da missão, partida e nave; não há uma interface monolítica criada na Sprint 1.
- **DIP:** as regras de aplicação dependem das entidades do domínio, em vez de dependerem diretamente de detalhes de entrada ou de uma implementação gráfica específica.

## 13. Checklist de conclusão da Sprint 1

- [x] Sistema original executado e observado em modo texto.
- [x] Classes, responsabilidades e fluxo principal registrados neste documento.
- [x] Acoplamento analisado e arquitetura em domínio, aplicação e console proposta.
- [x] Aplicação refatorada, preservando o fluxo de missão, resgate, colisão e ranking.
- [x] Build de execução e testes migrados para Gradle e Gradle Wrapper.
- [x] JUnit 5 configurado e testes automatizados executáveis.
- [x] Decisões arquiteturais, comparação antes/depois e princípios GRASP/SOLID registrados.
- [x] Aplicação de console executável pela tarefa `run`.

## 14. Conclusão

A Sprint 1 estabeleceu uma base organizada para a evolução do projeto Missão Marte. A análise do sistema original, a separação de responsabilidades, a migração para Gradle e a configuração dos testes automatizados prepararam a aplicação para receber novas funcionalidades e interfaces nas próximas etapas.