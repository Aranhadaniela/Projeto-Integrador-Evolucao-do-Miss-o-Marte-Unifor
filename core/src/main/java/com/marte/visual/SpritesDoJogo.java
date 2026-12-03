package com.marte.visual;

import com.marte.domain.Passageiro;
import com.marte.domain.TipoInimigo;
import java.util.EnumMap;
import java.util.Map;

/**
 * Decide qual sprite representa cada elemento do dominio. Fica fora das telas (e sem libGDX) para
 * ser testavel e para que um novo tipo de passageiro ou inimigo exija mudar so este mapeamento.
 */
public final class SpritesDoJogo {

    private static final Map<TipoInimigo, SpriteMarte> INIMIGOS = new EnumMap<>(TipoInimigo.class);

    static {
        INIMIGOS.put(TipoInimigo.COMUM, SpriteMarte.ALIENIGENA);
        INIMIGOS.put(TipoInimigo.PATRULHEIRO, SpriteMarte.OVNI);
        INIMIGOS.put(TipoInimigo.PERSEGUIDOR, SpriteMarte.DRONE);
        INIMIGOS.put(TipoInimigo.ATIRADOR, SpriteMarte.NAVE_INIMIGA);
    }

    private SpritesDoJogo() {
    }

    /** Sprite do passageiro pelo seu tipo; tipos desconhecidos usam o astronauta. */
    public static SpriteMarte passageiro(Passageiro p) {
        switch (p.getTipo()) {
            case "Engenheiro":
                return SpriteMarte.ENGENHEIRO;
            case "Professor":
                return SpriteMarte.PROFESSOR;
            default:
                return SpriteMarte.ASTRONAUTA;
        }
    }

    public static SpriteMarte inimigo(TipoInimigo tipo) {
        return INIMIGOS.getOrDefault(tipo, SpriteMarte.ALIENIGENA);
    }

    /** Nome exibido na legenda para cada tipo de inimigo. */
    public static String nomeInimigo(TipoInimigo tipo) {
        switch (tipo) {
            case PATRULHEIRO:
                return "OVNI patrulheiro";
            case PERSEGUIDOR:
                return "Drone cacador";
            case ATIRADOR:
                return "Nave atiradora";
            default:
                return "Marciano";
        }
    }

    /**
     * Rotacao (graus, anti-horario) da nave para apontar na direcao do ultimo movimento. No tabuleiro
     * 'w' sobe na tela, 's' desce, 'a' vai para a esquerda e 'd' para a direita.
     */
    public static float rotacaoNave(char direcao) {
        switch (Character.toLowerCase(direcao)) {
            case 'a':
                return 90f;
            case 's':
                return 180f;
            case 'd':
                return 270f;
            default:
                return 0f;
        }
    }

    /**
     * Rotacao (graus) para o sprite da nave inimiga, que aponta para baixo, mirar no alvo. Recebe a
     * diferenca em coordenadas de tela (y para cima).
     */
    public static float rotacaoMirando(float dxTela, float dyTela) {
        if (dxTela == 0f && dyTela == 0f) return 0f;
        return (float) Math.toDegrees(Math.atan2(dyTela, dxTela)) + 90f;
    }

    /** Variacao de terreno (0..variacoes-1) estavel para cada casa, para o solo nao parecer repetido. */
    public static int variacaoTerreno(int x, int y, int variacoes) {
        int h = x * 73856093 ^ y * 19349663;
        return Math.floorMod(h, variacoes);
    }
}
