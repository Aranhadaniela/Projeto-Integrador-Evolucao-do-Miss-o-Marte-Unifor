package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.api.RankingEntry;
import com.marte.application.Artilharia;
import com.marte.application.EnvioDaPartida;
import com.marte.application.GeradorMissao;
import com.marte.application.MensagensPartida;
import com.marte.application.Missao;
import com.marte.application.Partida;
import com.marte.application.Ranking;
import com.marte.application.RankingGlobal;
import com.marte.domain.Asteroide;
import com.marte.domain.Dificuldade;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.domain.Projetil;
import com.marte.domain.TipoInimigo;
import com.marte.input.AcoesComposta;
import com.marte.input.FonteDeAcoes;
import com.marte.input.MapeadorToque;
import com.marte.visual.EfeitosVisuais;
import com.marte.visual.PosicaoSuave;
import com.marte.visual.SpriteMarte;
import com.marte.visual.SpritesDoJogo;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Tela da partida. Traduz entrada em comandos para {@link Partida} (onde ficam as regras) e desenha
 * o estado: solo marciano, sprites, HUD, legenda, painel de ranking e painel de fim de partida.
 * Animacoes ({@link PosicaoSuave}) e efeitos ({@link EfeitosVisuais}) sao so apresentacao: o
 * dominio continua discreto e testado sem janela.
 */
public class GameScreen extends ScreenAdapter {

    private static final float LARGURA_MUNDO = 960f;
    private static final float ALTURA_MUNDO = 640f;
    private static final float TILE_SIZE = 44f;
    private static final float SPRITE_SIZE = 38f;
    private static final float BASE_Y_TABULEIRO = 40f;
    private static final float VELOCIDADE_ANIMACAO = 9f; // casas por segundo
    private static final int RANKING_TOP = 5;

    private static final Color LARANJA = Color.valueOf("ff8a3d");
    private static final Color PAINEL = new Color(0.05f, 0.03f, 0.09f, 0.72f);
    private static final Color BORDA = Color.valueOf("c2552d");

    private final MissaoMarteGame game;
    private final RecursosVisuais rv;
    private Dificuldade dificuldade;
    private final int radius;
    private final Random random = new Random();

    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final SpriteBatch batch;
    private final GlyphLayout layout = new GlyphLayout();
    private final EfeitosSonoros sons = new EfeitosSonoros();
    private final FonteDeAcoes acoes;

    private Missao missao;
    private Partida partida;
    private String hudStatus;

    // Estado apenas visual.
    private final EfeitosVisuais efeitos = new EfeitosVisuais();
    private final PosicaoSuave naveVisual = new PosicaoSuave(0, 0, VELOCIDADE_ANIMACAO);
    private final Map<Inimigo, PosicaoSuave> inimigosVisuais = new IdentityHashMap<>();
    private float rotacaoNave;
    private float tempo;

    // Integracao com o servidor (estado so de apresentacao; as regras ficam em Partida).
    private boolean primeiroFrame = true;
    private final EnvioDaPartida envio;
    private final RankingGlobal rankingGlobal;
    private boolean mostrarRanking;

    public GameScreen(MissaoMarteGame game, Dificuldade dificuldade, int radius) {
        this.game = game;
        this.rv = game.getRecursos();
        this.envio = new EnvioDaPartida(game.getPublicador(), game.getSession(), Gdx.app::postRunnable);
        this.rankingGlobal = new RankingGlobal(game.getApi(), game.getSession(), Gdx.app::postRunnable);
        this.dificuldade = dificuldade;
        this.radius = radius;

        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(LARGURA_MUNDO, ALTURA_MUNDO, camera);
        this.batch = new SpriteBatch();

        this.acoes = game.getPlataforma().usaBotoesVirtuais()
                ? new AcoesComposta(new TecladoAcoes(), new ToqueAcoes(camera, viewport))
                : new TecladoAcoes();

        resetMatch();
    }

    private void resetMatch() {
        envio.reiniciar();
        this.missao = new Missao(new Nave("A-1", 5));

        GeradorMissao gerador = new GeradorMissao(random);
        int scoreInicial = gerador.pontuacaoInicial(dificuldade);

        this.hudStatus = "Resgate a tripulacao e volte a base. Cuidado com asteroides e alienigenas!";

        gerador.gerarElementos(missao, radius, dificuldade);

        this.partida = new Partida(
                missao,
                scoreInicial,
                -radius,
                radius,
                -radius,
                radius
        );

        efeitos.limpar();
        naveVisual.teleportar(0, 0);
        rotacaoNave = 0f;
        inimigosVisuais.clear();
        for (Inimigo i : missao.getInimigos()) {
            inimigosVisuais.put(i, new PosicaoSuave(i.getX(), i.getY(), VELOCIDADE_ANIMACAO));
        }
    }

    private static char nivelDoBotao(Dificuldade d) {
        return d == Dificuldade.FACIL ? '1' : (d == Dificuldade.MEDIO ? '2' : '3');
    }

    // ------------------------------------------------------------------ entrada

    private void handleInput() {
        char acao = acoes.proximaAcao();

        switch (acao) {
            case 'm':
                game.voltarAoLogin();
                return;
            case 'g':
                mostrarRanking = !mostrarRanking;
                if (mostrarRanking) rankingGlobal.carregar(RANKING_TOP);
                return;
            case '1':
            case '2':
            case '3':
                dificuldade = acao == '1' ? Dificuldade.FACIL
                        : (acao == '2' ? Dificuldade.MEDIO : Dificuldade.DIFICIL);
                resetMatch();
                sons.reinicio();
                return;
            case 'r':
                resetMatch();
                sons.reinicio();
                return;
            default:
                break;
        }

        if (partida.isEncerrada()) return;

        char comando = acao;
        if (comando == 0) return;

        int vidasAntes = partida.getVidas();

        Partida.ResultadoComando resultado =
                partida.executarComando(comando, random);

        if (resultado == Partida.ResultadoComando.ABORTOU) {
            hudStatus = MensagensPartida.abortada();
            sons.derrota();
            return;
        }

        Nave nave = missao.getNave();
        switch (resultado) {
            case MOVIMENTOU:
                rotacaoNave = SpritesDoJogo.rotacaoNave(comando);
                hudStatus = MensagensPartida.movimento();
                sons.movimento();
                break;

            case PASSAGEIRO_RESGATADO:
                Passageiro passageiro = nave.getPassageiros().get(nave.getPassageiros().size() - 1);
                hudStatus = MensagensPartida.resgate(passageiro);
                efeitos.texto(nave.getX(), nave.getY(), "+" + passageiro.getPontuacao());
                efeitos.brilho(nave.getX(), nave.getY());
                sons.resgate();
                break;

            case NENHUM_PASSAGEIRO:
                hudStatus = MensagensPartida.semPassageiro();
                sons.recusa();
                break;

            case NAVE_CHEIA:
                hudStatus = MensagensPartida.naveCheia();
                sons.recusa();
                break;

            default:
                break;
        }

        if (partida.getVidas() < vidasAntes) {
            hudStatus = MensagensPartida.colisao(partida.getVidas());
            efeitos.explosao(nave.getX(), nave.getY());
            sons.colisao();
        }

        if (partida.isVitoria()) {
            hudStatus = MensagensPartida.vitoria();
            efeitos.brilho(0, 0);
            sons.vitoria();
        } else if (partida.isEncerrada()) {
            hudStatus = MensagensPartida.derrota();
            sons.derrota();
        } else if (missao.todosEmbarcados()) {
            hudStatus = MensagensPartida.voltarABase();
        } else if (missao.passageiroNaPosicao() != null && resultado == Partida.ResultadoComando.MOVIMENTOU
                && partida.getVidas() == vidasAntes) {
            hudStatus = MensagensPartida.dicaEmbarque(missao.passageiroNaPosicao());
        }
    }

    // ------------------------------------------------------------------ ciclo de vida

    @Override
    public void render(float delta) {
        // O ESC que levou a esta tela (convidado) ainda conta como "recem pressionado" no primeiro
        // frame; ignorar a entrada nele evita voltar ao login na mesma hora.
        if (primeiroFrame) {
            primeiroFrame = false;
        } else {
            handleInput();
        }
        envio.publicarSeTerminou(partida, () -> {
            if (mostrarRanking) rankingGlobal.carregar(RANKING_TOP);
        });

        avancarTempoReal(delta);
        atualizarAnimacoes(delta);

        Gdx.gl.glClearColor(0.04f, 0.02f, 0.07f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        float tremor = efeitos.intensidadeTremor() * 7f;
        camera.position.set(LARGURA_MUNDO / 2f + MathUtils.random(-tremor, tremor),
                ALTURA_MUNDO / 2f + MathUtils.random(-tremor, tremor), 0f);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.draw(rv.fundo(), 0, 0, LARGURA_MUNDO, ALTURA_MUNDO);
        desenharTabuleiro();
        desenharElementos();
        desenharEfeitos();
        desenharHud();
        desenharLegenda();
        if (game.getPlataforma().usaBotoesVirtuais()) desenharBotoes();
        if (mostrarRanking) {
            desenharRanking();
        } else if (partida.isEncerrada()) {
            desenharFimDePartida();
        }

        batch.end();
    }

    /**
     * Tempo real da partida (disparos das naves atiradoras no modo Dificil). Para enquanto o painel de
     * ranking esta aberto; o quadro e limitado a 0,1 s para uma travada nao virar varios acertos.
     */
    private void avancarTempoReal(float delta) {
        if (mostrarRanking || partida.isEncerrada() || primeiroFrame) return;
        Artilharia.Eventos e = partida.avancarTempo(Math.min(delta, 0.1f), random);
        if (e.disparos() > 0) sons.tiro();
        if (e.atingiu()) {
            Nave nave = missao.getNave();
            efeitos.explosao(nave.getX(), nave.getY());
            hudStatus = MensagensPartida.atingido(partida.getMeiasVidas());
            sons.colisao();
            if (partida.isEncerrada()) {
                hudStatus = MensagensPartida.derrota();
                sons.derrota();
            }
        }
    }

    private void atualizarAnimacoes(float delta) {
        tempo += delta;
        efeitos.atualizar(delta);
        Nave nave = missao.getNave();
        naveVisual.irPara(nave.getX(), nave.getY());
        naveVisual.atualizar(delta);
        for (Inimigo i : missao.getInimigos()) {
            PosicaoSuave p = inimigosVisuais.get(i);
            p.irPara(i.getX(), i.getY());
            p.atualizar(delta);
        }
    }

    // ------------------------------------------------------------------ desenho do tabuleiro

    private float inicioX() {
        return (LARGURA_MUNDO - (radius * 2 + 1) * TILE_SIZE) / 2f;
    }

    /** Canto inferior esquerdo da casa (gx, gy) em coordenadas do mundo; aceita posicoes fracionarias. */
    private float telaX(float gx) {
        return inicioX() + (gx + radius) * TILE_SIZE;
    }

    private float telaY(float gy) {
        return BASE_Y_TABULEIRO + (radius - gy) * TILE_SIZE;
    }

    private void desenharTabuleiro() {
        float lado = (radius * 2 + 1) * TILE_SIZE;
        retangulo(inicioX() - 6f, BASE_Y_TABULEIRO - 6f, lado + 12f, lado + 12f, BORDA, 0.9f);
        retangulo(inicioX() - 3f, BASE_Y_TABULEIRO - 3f, lado + 6f, lado + 6f, Color.BLACK, 0.8f);

        for (int gx = -radius; gx <= radius; gx++) {
            for (int gy = -radius; gy <= radius; gy++) {
                int v = SpritesDoJogo.variacaoTerreno(gx, gy, RecursosVisuais.VARIACOES_TERRENO);
                batch.draw(rv.terreno(v), telaX(gx), telaY(gy), TILE_SIZE, TILE_SIZE);
            }
        }

        // Base de pouso: pulsa em verde quando todos ja estao a bordo.
        if (missao.todosEmbarcados() && !partida.isEncerrada()) {
            float a = 0.35f + 0.25f * MathUtils.sin(tempo * 6f);
            retangulo(telaX(0), telaY(0), TILE_SIZE, TILE_SIZE, Color.GREEN, a);
        }
        desenharSprite(SpriteMarte.BASE, 0, 0, 0f, 0f);
    }

    private void desenharElementos() {
        for (Asteroide a : missao.getAsteroides()) {
            float giro = tempo * 25f + (a.getX() * 37 + a.getY() * 11);
            desenharSprite(SpriteMarte.ASTEROIDE, a.getX(), a.getY(), giro, 0f);
        }

        for (Passageiro p : missao.getPassageiros()) {
            float pulo = Math.abs(MathUtils.sin(tempo * 4f + p.getX() + p.getY() * 2)) * 4f;
            desenharSprite(SpritesDoJogo.passageiro(p), p.getX(), p.getY(), 0f, pulo);
        }

        for (Inimigo i : missao.getInimigos()) {
            PosicaoSuave pos = inimigosVisuais.get(i);
            float flutua = MathUtils.sin(tempo * 3f + pos.x()) * 3f;
            float giro = 0f;
            if (i.getTipo().atira()) {
                // Nave atiradora mira o jogador e brilha em vermelho logo antes de disparar.
                giro = SpritesDoJogo.rotacaoMirando(telaX(naveVisual.x()) - telaX(pos.x()),
                        telaY(naveVisual.y()) - telaY(pos.y()));
                flutua = 0f;
                if (partida.prestesAAtirar(i)) {
                    float a = 0.35f + 0.35f * MathUtils.sin(tempo * 30f);
                    retangulo(telaX(pos.x()) + 2f, telaY(pos.y()) + 2f, TILE_SIZE - 4f, TILE_SIZE - 4f, Color.RED, a);
                }
            }
            desenharSprite(SpritesDoJogo.inimigo(i.getTipo()), pos.x(), pos.y(), giro, flutua);
        }

        desenharProjeteis();

        // Nave: aponta para o ultimo movimento e o propulsor pisca (mais rapido em movimento).
        float freq = naveVisual.emMovimento() ? 18f : 7f;
        SpriteMarte chama = ((int) (tempo * freq)) % 2 == 0 ? SpriteMarte.CHAMA_A : SpriteMarte.CHAMA_B;
        boolean piscando = (efeitos.intensidadeTremor() > 0 || partida.isNaveInvulneravel())
                && ((int) (tempo * 20f)) % 2 == 0;
        if (!piscando) {
            desenharSprite(chama, naveVisual.x(), naveVisual.y(), rotacaoNave, 0f);
            desenharSprite(SpriteMarte.NAVE, naveVisual.x(), naveVisual.y(), rotacaoNave, 0f);
        }

        // Indicador "C" quando a nave esta sobre um passageiro.
        if (!partida.isEncerrada() && missao.passageiroNaPosicao() != null && !naveVisual.emMovimento()) {
            BitmapFont f = rv.fonte();
            float a = 0.6f + 0.4f * MathUtils.sin(tempo * 8f);
            f.setColor(1f, 0.85f, 0.2f, a);
            f.draw(batch, "C!", telaX(naveVisual.x()) + TILE_SIZE - 16f, telaY(naveVisual.y()) + TILE_SIZE + 6f);
        }
    }

    /** Bolinhas das naves atiradoras, com um rastro na direcao contraria ao movimento. */
    private void desenharProjeteis() {
        Texture bola = rv.sprite(SpriteMarte.BOLA);
        float meio = TILE_SIZE / 2f;
        for (Projetil p : partida.getProjeteis()) {
            for (int k = 3; k >= 1; k--) {
                float tx = p.getX() - p.getVx() * 0.035f * k;
                float ty = p.getY() - p.getVy() * 0.035f * k;
                float tam = 16f - k * 3f;
                batch.setColor(1f, 0.6f, 0.2f, 0.45f - k * 0.12f);
                batch.draw(bola, telaX(tx) + meio - tam / 2f, telaY(ty) + meio - tam / 2f, tam, tam);
            }
            batch.setColor(Color.WHITE);
            batch.draw(bola, telaX(p.getX()) + meio - 8f, telaY(p.getY()) + meio - 8f, 16f, 16f);
        }
    }

    private void desenharSprite(SpriteMarte s, float gx, float gy, float rotacao, float deslocY) {
        float margem = (TILE_SIZE - SPRITE_SIZE) / 2f;
        TextureRegion r = rv.regiao(s);
        batch.draw(r, telaX(gx) + margem, telaY(gy) + margem + deslocY,
                SPRITE_SIZE / 2f, SPRITE_SIZE / 2f, SPRITE_SIZE, SPRITE_SIZE, 1f, 1f, rotacao);
    }

    private void desenharEfeitos() {
        float meio = TILE_SIZE / 2f;
        for (EfeitosVisuais.Efeito e : efeitos.ativos()) {
            float cx = telaX(e.x()) + meio;
            float cy = telaY(e.y()) + meio;
            float t = e.progresso();
            switch (e.tipo()) {
                case TEXTO: {
                    BitmapFont f = rv.fonte();
                    f.setColor(1f, 0.85f, 0.2f, 1f - t);
                    f.draw(batch, e.texto(), cx - 12f, cy + 26f + t * 34f);
                    break;
                }
                case EXPLOSAO:
                    for (int k = 0; k < 14; k++) {
                        float ang = k * MathUtils.PI2 / 14f;
                        float dist = 6f + t * 34f;
                        float tam = 7f * (1f - t) + 2f;
                        batch.setColor(1f, 0.55f - 0.4f * t, 0.1f, 1f - t);
                        batch.draw(rv.pixel(), cx + MathUtils.cos(ang) * dist - tam / 2f,
                                cy + MathUtils.sin(ang) * dist - tam / 2f, tam, tam);
                    }
                    break;
                case BRILHO:
                    for (int k = 0; k < 10; k++) {
                        float ang = k * MathUtils.PI2 / 10f + t * 2f;
                        float dist = 10f + t * 22f;
                        batch.setColor(0.6f, 1f, 0.6f, 1f - t);
                        batch.draw(rv.pixel(), cx + MathUtils.cos(ang) * dist - 2f,
                                cy + MathUtils.sin(ang) * dist - 2f, 4f, 4f);
                    }
                    break;
                default:
                    break;
            }
        }
        batch.setColor(Color.WHITE);
    }

    // ------------------------------------------------------------------ HUD e paineis

    private void desenharHud() {
        retangulo(10f, 570f, LARGURA_MUNDO - 20f, 64f, PAINEL, 1f);
        retangulo(10f, 570f, LARGURA_MUNDO - 20f, 2f, BORDA, 1f);

        BitmapFont f = rv.fonte();
        f.setColor(LARANJA);
        f.draw(batch, "MISSAO MARTE", 22f, 625f);
        f.setColor(Color.WHITE);
        f.draw(batch, "Nivel: " + dificuldade, 200f, 625f);
        f.setColor(Color.CYAN);
        f.draw(batch, game.getSession().isLoggedIn()
                ? "Piloto: " + game.getSession().username()
                : "Piloto: convidado", 360f, 625f);

        f.setColor(Color.GOLD);
        f.draw(batch, "Pontos: " + partida.getPontuacao(), 22f, 597f);
        f.setColor(Color.LIGHT_GRAY);
        f.draw(batch, "Movimentos: " + partida.getMovimentos(), 200f, 597f);

        // Vidas em coracoes.
        f.setColor(Color.WHITE);
        f.draw(batch, "Vidas", 600f, 625f);
        desenharCoracoes(600f, 578f);

        // Passageiros a bordo em compartimentos.
        Nave nave = missao.getNave();
        f.setColor(Color.WHITE);
        f.draw(batch, "A bordo " + nave.getPassageiros().size() + "/" + nave.getCapacidade()
                + "   Restantes: " + missao.getPassageiros().size(), 700f, 625f);
        List<Passageiro> bordo = nave.getPassageiros();
        for (int i = 0; i < nave.getCapacidade(); i++) {
            float x = 700f + i * 30f;
            retangulo(x, 576f, 26f, 26f, Color.BLACK, 0.6f);
            retangulo(x, 576f, 26f, 1f, BORDA, 1f);
            if (i < bordo.size()) {
                batch.draw(rv.sprite(SpritesDoJogo.passageiro(bordo.get(i))), x + 1f, 577f, 24f, 24f);
            }
        }

        // Mensagem de status logo acima do tabuleiro (a parte de baixo e dos controles).
        f.setColor(Color.GOLD);
        layout.setText(f, hudStatus);
        f.draw(batch, hudStatus, (LARGURA_MUNDO - layout.width) / 2f, 556f);
    }

    /** Tres coracoes; cada metade vale um acerto de disparo (colisao tira um inteiro). */
    private void desenharCoracoes(float x, float y) {
        TextureRegion coracao = rv.regiao(SpriteMarte.CORACAO);
        int meias = partida.getMeiasVidas();
        float w = 24f;
        float h = 21f;
        for (int i = 0; i < 3; i++) {
            float cx = x + i * 28f;
            batch.setColor(0.25f, 0.25f, 0.25f, 0.8f);
            batch.draw(coracao, cx, y, w, h);
            batch.setColor(Color.WHITE);
            int cheias = meias - i * 2;
            if (cheias >= 2) {
                batch.draw(coracao, cx, y, w, h);
            } else if (cheias == 1) {
                int metade = coracao.getRegionWidth() / 2;
                batch.draw(coracao.getTexture(), cx, y, w / 2f, h,
                        0, 0, metade, coracao.getRegionHeight(), false, false);
            }
        }
        batch.setColor(Color.WHITE);
    }

    private void desenharLegenda() {
        retangulo(10f, 300f, 210f, 262f, PAINEL, 1f);
        BitmapFont f = rv.fontePequena();
        float y = 552f;
        f.setColor(LARANJA);
        f.draw(batch, "TRIPULACAO", 20f, y);
        y = linhaLegenda(SpriteMarte.ASTRONAUTA, "Astronauta  +20", y);
        y = linhaLegenda(SpriteMarte.ENGENHEIRO, "Engenheiro  +15", y);
        y = linhaLegenda(SpriteMarte.PROFESSOR, "Professor   +10", y);
        y -= 26f;
        f.setColor(LARANJA);
        f.draw(batch, "PERIGOS (-1 vida)", 20f, y);
        y = linhaLegenda(SpriteMarte.ASTEROIDE, "Asteroide", y);
        for (TipoInimigo t : TipoInimigo.values()) {
            y = linhaLegenda(SpritesDoJogo.inimigo(t), SpritesDoJogo.nomeInimigo(t), y);
        }
        linhaLegenda(SpriteMarte.BOLA, "Disparo (-1/2 vida)", y);
    }

    private float linhaLegenda(SpriteMarte s, String texto, float y) {
        float novaY = y - 22f;
        batch.draw(rv.sprite(s), 20f, novaY - 16f, 20f, 20f);
        BitmapFont f = rv.fontePequena();
        f.setColor(Color.WHITE);
        f.draw(batch, texto, 46f, novaY);
        return novaY;
    }

    private void desenharBotoes() {
        BitmapFont f = rv.fonte();
        BitmapFont pequena = rv.fontePequena();
        Color texto = Color.valueOf("ffd2b0");
        for (MapeadorToque.Botao b : MapeadorToque.botoes()) {
            boolean atual = b.comando() == nivelDoBotao(dificuldade)
                    || (b.comando() == 'g' && mostrarRanking);
            retangulo(b.x(), b.y(), b.largura(), b.altura(), atual ? BORDA : PAINEL, atual ? 0.85f : 1f);
            retangulo(b.x(), b.y(), b.largura(), 2f, BORDA, 1f);
            retangulo(b.x(), b.y() + b.altura() - 2f, b.largura(), 2f, BORDA, 1f);
            retangulo(b.x(), b.y(), 2f, b.altura(), BORDA, 1f);
            retangulo(b.x() + b.largura() - 2f, b.y(), 2f, b.altura(), BORDA, 1f);
            f.setColor(atual ? Color.WHITE : texto);
            layout.setText(f, b.rotulo());
            float letraLargura = layout.width;
            float letraAltura = layout.height;
            if (b.largura() > 150f) {
                // Botoes largos (nivel, ranking, menu): texto alinhado a esquerda.
                f.draw(batch, b.rotulo(), b.x() + 14f, b.y() + (b.altura() + letraAltura) / 2f);
            } else if (b.dica().isEmpty()) {
                f.draw(batch, b.rotulo(), b.x() + (b.largura() - letraLargura) / 2f, b.y() + (b.altura() + letraAltura) / 2f);
            } else if (b.altura() >= 80f) {
                // Botao grande: letra em cima, nome da acao embaixo.
                f.draw(batch, b.rotulo(), b.x() + (b.largura() - letraLargura) / 2f, b.y() + b.altura() / 2f + 18f);
                pequena.setColor(Color.LIGHT_GRAY);
                layout.setText(pequena, b.dica());
                pequena.draw(batch, b.dica(), b.x() + (b.largura() - layout.width) / 2f, b.y() + b.altura() / 2f - 10f);
            } else {
                // Botao baixo: letra e nome lado a lado.
                pequena.setColor(Color.LIGHT_GRAY);
                layout.setText(pequena, b.dica());
                float total = letraLargura + 8f + layout.width;
                float x0 = b.x() + (b.largura() - total) / 2f;
                f.draw(batch, b.rotulo(), x0, b.y() + (b.altura() + letraAltura) / 2f);
                pequena.draw(batch, b.dica(), x0 + letraLargura + 8f, b.y() + (b.altura() + layout.height) / 2f);
            }
        }
    }

    private void desenharRanking() {
        float x = 250f;
        float y = 110f;
        float w = 460f;
        float h = 420f;
        painel(x, y, w, h);
        BitmapFont f = rv.fonte();
        float ty = y + h - 24f;
        f.setColor(LARANJA);
        f.draw(batch, "RANKING LOCAL (Top 5)", x + 24f, ty);
        f.setColor(Color.WHITE);
        int pos = 1;
        for (Ranking.Resultado r : game.getRanking().getResultados()) {
            if (pos > RANKING_TOP) break;
            ty -= 24f;
            f.draw(batch, pos++ + ". " + r.piloto() + " - " + r.pontuacao(), x + 36f, ty);
        }
        ty -= 40f;
        f.setColor(LARANJA);
        f.draw(batch, "RANKING GLOBAL (Top 5)", x + 24f, ty);
        f.setColor(Color.WHITE);
        if (rankingGlobal.entradas() != null) {
            for (RankingEntry e : rankingGlobal.entradas()) {
                ty -= 24f;
                f.draw(batch, e.position() + ". " + e.username() + " - " + e.bestScore(), x + 36f, ty);
            }
        }
        if (!rankingGlobal.status().isEmpty()) {
            ty -= 24f;
            f.setColor(Color.LIGHT_GRAY);
            f.draw(batch, rankingGlobal.status(), x + 36f, ty);
        }
        if (!rankingGlobal.dicaParaConvidado().isEmpty()) {
            ty -= 30f;
            rv.fontePequena().setColor(Color.GOLD);
            rv.fontePequena().draw(batch, rankingGlobal.dicaParaConvidado(), x + 36f, ty);
        }
        f.setColor(Color.GRAY);
        f.draw(batch, "G: fechar", x + 24f, y + 28f);
    }

    private void desenharFimDePartida() {
        float x = 250f;
        float y = 190f;
        float w = 460f;
        float h = 270f;
        painel(x, y, w, h);

        BitmapFont grande = rv.fonteGrande();
        String titulo = MensagensPartida.tituloFim(partida);
        grande.setColor(partida.isVitoria() ? Color.valueOf("7CFC9A") : Color.valueOf("ff6b5a"));
        layout.setText(grande, titulo);
        grande.draw(batch, titulo, x + (w - layout.width) / 2f, y + h - 28f);

        SpriteMarte figura = partida.isVitoria() ? SpriteMarte.NAVE
                : (partida.isAbortada() ? SpriteMarte.ASTRONAUTA : SpriteMarte.ALIENIGENA);
        batch.draw(rv.sprite(figura), x + w / 2f - 24f, y + 108f, 48f, 48f);

        BitmapFont f = rv.fonte();
        String resumo = MensagensPartida.resumoFim(partida, missao.getNave().getPassageiros().size());
        f.setColor(Color.WHITE);
        layout.setText(f, resumo);
        f.draw(batch, resumo, x + (w - layout.width) / 2f, y + 96f);

        if (!envio.status().isEmpty()) {
            f.setColor(Color.CYAN);
            layout.setText(f, envio.status());
            f.draw(batch, envio.status(), x + (w - layout.width) / 2f, y + 68f);
        }
        String dica = "R: nova missao   1/2/3: nivel   G: ranking";
        f.setColor(Color.GOLD);
        layout.setText(f, dica);
        f.draw(batch, dica, x + (w - layout.width) / 2f, y + 36f);
    }

    private void painel(float x, float y, float w, float h) {
        retangulo(0f, 0f, LARGURA_MUNDO, ALTURA_MUNDO, Color.BLACK, 0.45f);
        retangulo(x - 3f, y - 3f, w + 6f, h + 6f, BORDA, 1f);
        retangulo(x, y, w, h, new Color(0.07f, 0.04f, 0.11f, 1f), 0.96f);
    }

    private void retangulo(float x, float y, float w, float h, Color cor, float alfa) {
        batch.setColor(cor.r, cor.g, cor.b, cor.a * alfa);
        batch.draw(rv.pixel(), x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        // Texturas e fontes sao compartilhadas (RecursosVisuais) e liberadas pelo MissaoMarteGame.
        batch.dispose();
        sons.dispose();
    }
}
