
package com.marte.ui.console;

import com.marte.application.GeradorMissao;
import com.marte.application.Missao;
import com.marte.application.Partida;
import com.marte.application.Ranking;
import com.marte.domain.Asteroide;
import com.marte.domain.Dificuldade;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;
import java.util.Scanner;

public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Random RANDOM = new Random();

    private static final GeradorMissao GERADOR =
            new GeradorMissao(RANDOM);

    public static void main(String[] args) {
        try {
            Ranking ranking = new Ranking(Paths.get("ranking.json"));
            exibirMenu(ranking);
        } catch (IOException e) {
            System.out.println("Erro ao acessar o ranking: " + e.getMessage());
        }
    }

    private static void exibirMenu(Ranking ranking) throws IOException {
        boolean executando = true;

        while (executando) {
            System.out.println("\n===== MISSAO MARTE =====");
            System.out.println("1 - Iniciar missao");
            System.out.println("2 - Exibir ranking Top 5");
            System.out.println("3 - Limpar ranking");
            System.out.println("4 - Sair");
            System.out.print("Escolha uma opcao: ");

            String opcao = SCANNER.nextLine().trim();

            switch (opcao) {
                case "1":
                    iniciarMissao(ranking);
                    break;
                case "2":
                    exibirRanking(ranking);
                    break;
                case "3":
                    ranking.limpar();
                    System.out.println("Ranking limpo com sucesso!");
                    break;
                case "4":
                    executando = false;
                    System.out.println("Encerrando o jogo. Ate a proxima!");
                    break;
                default:
                    System.out.println("Opcao invalida. Tente novamente.");
            }
        }
    }

    private static void iniciarMissao(Ranking ranking) throws IOException {
        System.out.println("\n===== NOVA MISSAO =====");

        System.out.print("Nome do piloto: ");
        String piloto = SCANNER.nextLine().trim();

        if (piloto.isEmpty()) {
            piloto = "Piloto";
        }

        Dificuldade dificuldade = escolherDificuldade();
        int raio = escolherTamanhoMapa();

        Nave nave = new Nave("A-1", 5);
        Missao missao = new Missao(nave);

        GERADOR.gerarElementos(missao, raio, dificuldade);

        int totalPassageiros = GERADOR.quantidadePassageiros(dificuldade);

        Partida partida = new Partida(
                missao,
                GERADOR.pontuacaoInicial(dificuldade),
                -raio,
                raio,
                -raio,
                raio
        );

        while (!partida.isEncerrada()) {
            exibirMapa(missao, raio);

            System.out.printf(
                    "\nPiloto: %s | Dificuldade: %s | Pontos: %d | Vidas: %d%n",
                    piloto,
                    dificuldade,
                    partida.getPontuacao(),
                    partida.getVidas()
            );

            System.out.printf(
                    "Passageiros resgatados: %d/%d | Movimentos: %d%n",
                    totalPassageiros - missao.getPassageiros().size(),
                    totalPassageiros,
                    partida.getMovimentos()
            );

            System.out.print("Comando (W/A/S/D mover, C embarcar, Q sair): ");

            String comando = SCANNER.nextLine().trim().toLowerCase();

            // O jogo original aceita somente um comando por vez.
            char acao = comando.length() == 1
                    ? comando.charAt(0)
                    : '\0';

            int vidasAntes = partida.getVidas();

            Partida.ResultadoComando resultado =
                    partida.executarComando(acao, RANDOM);

            switch (resultado) {
                case PASSAGEIRO_RESGATADO:
                    System.out.println("Passageiro resgatado!");
                    break;
                case NENHUM_PASSAGEIRO:
                    System.out.println("Nao ha passageiro nesta posicao.");
                    break;
                case NAVE_CHEIA:
                    System.out.println("A nave esta cheia!");
                    break;
                case COMANDO_INVALIDO:
                    System.out.println("Comando invalido.");
                    break;
                case ABORTOU:
                    System.out.println("Missao encerrada pelo piloto.");
                    break;
                default:
                    break;
            }

            if (partida.getVidas() < vidasAntes) {
                System.out.println(
                        "Colisao! Vidas restantes: " + partida.getVidas()
                );
            }
        }

        exibirResultado(piloto, partida, totalPassageiros, missao);

        ranking.adicionar(piloto, partida.getPontuacao());
        System.out.println("Resultado registrado no ranking.");
    }

    private static void exibirResultado(
            String piloto,
            Partida partida,
            int totalPassageiros,
            Missao missao) {

        System.out.println("\n===== RESULTADO DA MISSAO =====");
        System.out.println("Piloto: " + piloto);
        System.out.println("Resultado: "
                + (partida.isVitoria() ? "VITORIA" : "FIM DE JOGO"));
        System.out.println("Pontuacao: " + partida.getPontuacao());
        System.out.println("Movimentos: " + partida.getMovimentos());

        System.out.println("Passageiros resgatados: "
                + (totalPassageiros - missao.getPassageiros().size()));

        System.out.println("Tempo: "
                + partida.getDuracaoSegundos() + " segundos");
    }

    private static Dificuldade escolherDificuldade() {
        while (true) {
            System.out.println("\nEscolha a dificuldade:");
            System.out.println("1 - Facil");
            System.out.println("2 - Medio");
            System.out.println("3 - Dificil");
            System.out.print("Opcao: ");

            String opcao = SCANNER.nextLine().trim();

            switch (opcao) {
                case "1":
                    return Dificuldade.FACIL;
                case "2":
                    return Dificuldade.MEDIO;
                case "3":
                    return Dificuldade.DIFICIL;
                default:
                    System.out.println("Opcao invalida.");
            }
        }
    }

    private static int escolherTamanhoMapa() {
        while (true) {
            System.out.print("Tamanho do mapa (raio de 3 a 10): ");

            try {
                int raio = Integer.parseInt(SCANNER.nextLine().trim());

                if (raio >= 3 && raio <= 10) {
                    return raio;
                }
            } catch (NumberFormatException ignored) {
                // Solicita novamente se a entrada nao for numerica.
            }

            System.out.println("Digite um numero entre 3 e 10.");
        }
    }

    private static void exibirMapa(Missao missao, int raio) {
        int tamanho = raio * 2 + 1;
        char[][] mapa = new char[tamanho][tamanho];

        for (int y = 0; y < tamanho; y++) {
            for (int x = 0; x < tamanho; x++) {
                mapa[y][x] = '.';
            }
        }

        for (Passageiro passageiro : missao.getPassageiros()) {
            mapa[passageiro.getY() + raio]
                    [passageiro.getX() + raio] = 'P';
        }

        for (Asteroide asteroide : missao.getAsteroides()) {
            mapa[asteroide.getY() + raio]
                    [asteroide.getX() + raio] = 'A';
        }

        for (Inimigo inimigo : missao.getInimigos()) {
            mapa[inimigo.getY() + raio]
                    [inimigo.getX() + raio] = 'I';
        }

        Nave nave = missao.getNave();
        mapa[nave.getY() + raio][nave.getX() + raio] = 'N';

        System.out.println("\n===== MAPA DE MARTE =====");
        System.out.println("N = Nave | P = Passageiro | A = Asteroide | I = Inimigo");

        for (int y = 0; y < tamanho; y++) {
            for (int x = 0; x < tamanho; x++) {
                System.out.print(mapa[y][x] + "  ");
            }
            System.out.println();
        }
    }

    private static void exibirRanking(Ranking ranking) {
        System.out.println("\n===== RANKING TOP 5 =====");

        if (ranking.getResultados().isEmpty()) {
            System.out.println("Ainda nao existem pontuacoes registradas.");
            return;
        }

        int posicao = 1;

        for (Ranking.Resultado resultado : ranking.getResultados()) {
            System.out.printf(
                    "%dº - %s: %d pontos%n",
                    posicao++,
                    resultado.piloto(),
                    resultado.pontuacao()
            );
        }
    }
}
