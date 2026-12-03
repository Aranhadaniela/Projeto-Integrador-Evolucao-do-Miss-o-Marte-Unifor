package com.marte.visual;

import java.util.HashMap;
import java.util.Map;

/**
 * Arte pixel-art do jogo descrita como texto: cada caractere e um pixel e a {@link #PALETA} diz a
 * sua cor (RGBA8888). Classe pura: nao depende de libGDX, entao as grades sao validadas por testes
 * e o modulo grafico apenas as converte em texturas (ver com.marte.gdx.RecursosVisuais).
 */
public enum SpriteMarte {

    NAVE(
            ".......KK.......",
            "......KRRK......",
            ".....KRRRRK.....",
            ".....KWWWWK.....",
            "....KWWWWWWK....",
            "....KWWCCWWK....",
            "....KWCBBCWK....",
            "....KWCBBCWK....",
            "....KWWCCWWK....",
            "....KWWWWWWK....",
            "...KRKWLLWKRK...",
            "..KRRKWWWWKRRK..",
            "..KRRKLLLLKRRK..",
            "..KRK.KDDK.KRK..",
            "..KK...KK...KK..",
            "................"),
    CHAMA_A(
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "......OYYO......",
            ".......OO......."),
    CHAMA_B(
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            ".......YY.......",
            "......O..O......"),
    ASTRONAUTA(
            "................",
            ".....KKKKKK.....",
            "....KWWWWWWK....",
            "...KWWWWWWWWK...",
            "...KWKYYYYKWK...",
            "...KWKYOOYKWK...",
            "...KWWKKKKWWK...",
            "....KWWWWWWK....",
            "..KKWWWRRWWWKK..",
            ".KWWKWWRRWWKWWK.",
            ".KWK.KWWWWK.KWK.",
            ".KK..KWWWWK..KK.",
            ".....KWKKWK.....",
            ".....KWK..KWK...",
            "....KDDK..KDDK..",
            "....KKKK..KKKK.."),
    ENGENHEIRO(
            "................",
            "......KKKK......",
            ".....KYYYYK.....",
            "....KYYYYYYK....",
            "...KKKKKKKKKK...",
            "....KSSSSSSK....",
            "....KSESSESK....",
            "....KSSSSSSK....",
            ".....KSSSSK.....",
            "...KKOOOOOOKK...",
            "..KOOOYOOYOOOK..",
            "..KSKOOOOOOKSK..",
            "..KKKBBBBBBKDDK.",
            ".....KBBKBBK.KD.",
            ".....KBBKBBK....",
            ".....KKKKKKK...."),
    PROFESSOR(
            "................",
            ".....KKKKKK.....",
            "....KHHHHHHK....",
            "...KHSSSSSSHK...",
            "...KSKCKKCKSK...",
            "...KSSSSSSSSK...",
            "....KSSKKSSK....",
            ".....KSSSSK.....",
            "...KKPPWWPPKK...",
            "..KPPPPWWPPPPK..",
            "..KPPKNNNNKPPK..",
            "..KSKKNYYNKKSK..",
            "....KKNNNNKK....",
            "....KPPKKPPK....",
            "....KDDK.KDDK...",
            "....KKKK.KKKK..."),
    ALIENIGENA(
            "...K........K...",
            "....K......K....",
            ".....KKKKKK.....",
            "....KGGGGGGK....",
            "...KGGGGGGGGK...",
            "..KGGEEGGEEGGK..",
            "..KGGEWGGEWGGK..",
            "..KGGGGGGGGGGK..",
            "..KGGGKKKKGGGK..",
            "...KGGGGGGGGK...",
            "..KgKGGGGGGKgK..",
            ".KgK.KGGGGK.KgK.",
            ".KK..KgKKgK..KK.",
            ".....Kg..gK.....",
            "....KKK..KKK....",
            "................"),
    OVNI(
            "................",
            "................",
            "................",
            "......KKKK......",
            ".....KCCCCK.....",
            "....KCCWCCCK....",
            "....KCGGGCCK....",
            "..KKKKKKKKKKKK..",
            ".KppppppppppppK.",
            "KPPPYPPPYPPPYPPK",
            ".KPPPPPPPPPPPPK.",
            "..KKKKKKKKKKKK..",
            "....KYK..KYK....",
            "...Y..Y..Y..Y...",
            "................",
            "................"),
    DRONE(
            "................",
            ".......KK.......",
            ".......KR.......",
            "....KKKKKKKK....",
            "...KMMMMMMMMK...",
            "..KMMKKKKKKMMK..",
            "..KMKRRYYRRKMK..",
            "..KMKRYWWYRKMK..",
            "..KMKRRYYRRKMK..",
            "..KMMKKKKKKMMK..",
            "...KMMMMMMMMK...",
            "..KKKDDDDDDKKK..",
            ".KDK.KDKKDK.KDK.",
            ".KK..KK..KK..KK.",
            "................",
            "................"),
    ASTEROIDE(
            "................",
            ".....KKKKK......",
            "...KKNNNNNKK....",
            "..KNNNnNNNNNK...",
            ".KNNnnNNNDNNNK..",
            ".KNNnnNNNNNNNK..",
            "KNNNNNNNNNnNNNK.",
            "KNNDNNNNNnnnNNK.",
            "KNNNNNNNNNnNNNNK",
            "KNNNNnnNNNNNNNNK",
            ".KNNnnnNNNNDNNK.",
            ".KNNNnNNNNNNNK..",
            "..KNNNNNNnNNK...",
            "...KKNNNNNKK....",
            ".....KKKKK......",
            "................"),
    BASE(
            "................",
            ".....DDDDDD.....",
            "...DDLLLLLLDD...",
            "..DLLLLLLLLLLD..",
            ".DLLYLLLLLLYLLD.",
            ".DLLYLLLLLLYLLD.",
            "DLLLYLLLLLLYLLLD",
            "DLLLYYYYYYYYLLLD",
            "DLLLYYYYYYYYLLLD",
            "DLLLYLLLLLLYLLLD",
            ".DLLYLLLLLLYLLD.",
            ".DLLYLLLLLLYLLD.",
            "..DLLLLLLLLLLD..",
            "...DDLLLLLLDD...",
            ".....DDDDDD.....",
            "................"),
    CORACAO(
            ".RR..RR.",
            "RRRRRRRR",
            "RRWRRRRR",
            "RRRRRRRR",
            ".RRRRRR.",
            "..RRRR..",
            "...RR..."),
    NAVE_INIMIGA(
            "................",
            "................",
            ".......YY.......",
            "......KOOK......",
            "...KK.KRRK.KK...",
            ".KKRRKRRRRKRRKK.",
            "KRRrRRRRRRRRrRRK",
            "KRRRRRRDDRRRRRRK",
            ".KRRKKRDDRKKRRK.",
            "..KK.KDDDDK.KK..",
            ".....KDCCDK.....",
            ".....KDCCDK.....",
            "......KDDK......",
            ".......KK.......",
            "................",
            "................"),
    /** Nuvem de gas toxico dos asteroides instaveis (modo Muito Dificil). */
    GAS(
            "................",
            "................",
            ".....gggg.......",
            "....gGGGGg..gg..",
            "...gGGGGGGggGGg.",
            "..gGGWGGGGGGGGg.",
            "..gGGGGGGGGWGGg.",
            ".gGGGGGGGGGGGGGg",
            ".gGGGgGGGGGGgGGg",
            ".gGGGGGGGGGGGGGg",
            "..gGGGGGGgGGGGg.",
            "...ggGGGGGGGgg..",
            ".....gggggggg...",
            "................",
            "................",
            "................"),
    BOLA(
            "..KKKK..",
            ".KOOOOK.",
            "KOYYYOOK",
            "KOYWYOOK",
            "KOYYYOOK",
            "KOOOOOrK",
            ".KOOOrK.",
            "..KKKK..");

    /** Cor transparente (pixel nao desenhado). */
    public static final int TRANSPARENTE = 0x00000000;

    /** Paleta marciana: caractere -> cor RGBA8888. */
    public static final Map<Character, Integer> PALETA = criarPaleta();

    private final String[] linhas;

    SpriteMarte(String... linhas) {
        this.linhas = linhas;
    }

    public int largura() {
        return linhas[0].length();
    }

    public int altura() {
        return linhas.length;
    }

    /** Cor do pixel (x, y), com y = 0 na linha de cima, como no Pixmap. */
    public int cor(int x, int y) {
        Integer c = PALETA.get(linhas[y].charAt(x));
        if (c == null) {
            throw new IllegalStateException(name() + ": caractere sem cor na paleta em (" + x + "," + y + ")");
        }
        return c;
    }

    String linha(int y) {
        return linhas[y];
    }

    private static Map<Character, Integer> criarPaleta() {
        Map<Character, Integer> p = new HashMap<>();
        p.put('.', TRANSPARENTE);
        p.put('K', 0x1b1426ff); // contorno
        p.put('W', 0xf4f1ecff); // branco (traje, casco)
        p.put('L', 0xb8bcc6ff); // cinza claro (metal)
        p.put('D', 0x5b5f6bff); // cinza escuro
        p.put('R', 0xd7372fff); // vermelho
        p.put('r', 0x8e1f1bff); // vermelho escuro
        p.put('B', 0x2f5fd0ff); // azul
        p.put('C', 0x8fd8ffff); // ciano (vidro)
        p.put('O', 0xf2862bff); // laranja
        p.put('Y', 0xf9d342ff); // amarelo
        p.put('G', 0x5fd35bff); // verde alienigena
        p.put('g', 0x2b7d33ff); // verde escuro
        p.put('P', 0x7b3fd6ff); // roxo
        p.put('p', 0xc6a8ffff); // lilas
        p.put('N', 0x8a5a3cff); // marrom (rocha)
        p.put('n', 0x5a3826ff); // marrom escuro
        p.put('S', 0xf0bf90ff); // pele
        p.put('H', 0xa9adb7ff); // cabelo grisalho
        p.put('M', 0xc2306bff); // magenta
        p.put('E', 0x101010ff); // olho
        return Map.copyOf(p);
    }
}
