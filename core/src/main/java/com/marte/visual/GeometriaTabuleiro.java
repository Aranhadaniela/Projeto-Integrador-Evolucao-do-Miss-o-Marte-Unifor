package com.marte.visual;

import com.marte.domain.Tabuleiro;

/**
 * Converte casas do tabuleiro em coordenadas do mundo 960x640 (y para cima). O tamanho da casa se
 * ajusta para o mapa caber na area entre os controles: 44 px no mapa 11x11, 32 px no 15x15. Classe
 * pura (Pure Fabrication): os renderizadores e os testes usam a mesma conta, sem libGDX.
 */
public final class GeometriaTabuleiro {

    /** Area reservada ao tabuleiro (entre a legenda/setas a esquerda e os botoes a direita). */
    public static final float AREA_X = 238f;
    public static final float AREA_Y = 40f;
    public static final float AREA_LARGURA = 484f;
    public static final float AREA_ALTURA = 484f;
    /** Maior casa usada (a do mapa 11x11 original). */
    public static final float CASA_MAXIMA = 44f;
    /** Proporcao sprite/casa (38 px numa casa de 44). */
    private static final float PROPORCAO_SPRITE = 38f / 44f;

    private final Tabuleiro tabuleiro;
    private final float casa;
    private final float inicioX;
    private final float inicioY;

    public GeometriaTabuleiro(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
        float porLargura = (float) Math.floor(AREA_LARGURA / tabuleiro.colunas());
        float porAltura = (float) Math.floor(AREA_ALTURA / tabuleiro.linhas());
        this.casa = Math.min(CASA_MAXIMA, Math.min(porLargura, porAltura));
        this.inicioX = AREA_X + (AREA_LARGURA - largura()) / 2f;
        this.inicioY = AREA_Y + (AREA_ALTURA - altura()) / 2f;
    }

    public float casa() { return casa; }
    public float sprite() { return casa * PROPORCAO_SPRITE; }
    public float largura() { return casa * tabuleiro.colunas(); }
    public float altura() { return casa * tabuleiro.linhas(); }
    public float inicioX() { return inicioX; }
    public float inicioY() { return inicioY; }
    public Tabuleiro tabuleiro() { return tabuleiro; }

    /** Canto inferior esquerdo da casa gx (aceita posicoes fracionarias, para animacao). */
    public float telaX(float gx) {
        return inicioX + (gx - tabuleiro.minX()) * casa;
    }

    /** Canto inferior esquerdo da casa gy: 'w' (y menor) sobe na tela. */
    public float telaY(float gy) {
        return inicioY + (tabuleiro.maxY() - gy) * casa;
    }

    /** Escala de tamanhos pensados para a casa de 44 px (fontes, bolinhas, particulas). */
    public float escala() {
        return casa / CASA_MAXIMA;
    }
}
