package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.AudioDevice;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Efeitos sonoros sintetizados (estilo retro). {@code AudioDevice.writeSamples} bloqueia ate o som
 * terminar; por isso os sons tocam em uma thread propria e a thread de render nunca espera o audio
 * (antes cada som travava a animacao por ate 0,3 s). Sem placa de som, todos viram no-op.
 */
public class EfeitosSonoros {

    private static final int SAMPLE_RATE = 22050;
    /** Sons pendentes alem deste limite sao descartados para nao acumular atraso. */
    private static final int MAX_PENDENTES = 3;

    private final AudioDevice dispositivo;
    private final ExecutorService tocador;
    private final java.util.concurrent.atomic.AtomicInteger pendentes = new java.util.concurrent.atomic.AtomicInteger();

    public EfeitosSonoros() {
        AudioDevice d = null;
        try {
            if (Gdx.audio != null) d = Gdx.audio.newAudioDevice(SAMPLE_RATE, true);
        } catch (Exception ignored) {
            // sem placa de som
        }
        this.dispositivo = d;
        this.tocador = d == null ? null : Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "marte-audio");
            t.setDaemon(true);
            return t;
        });
    }

    public void reinicio()  { tocar(new double[] {392, 523}, 0.07, 0.22); }
    public void movimento() { tocar(new double[] {300}, 0.04, 0.12); }
    public void resgate()   { tocar(new double[] {660, 880, 1046}, 0.07, 0.25); }
    public void recusa()    { tocar(new double[] {220, 180}, 0.06, 0.2); }
    public void tiro()      { tocar(new double[] {1200, 900, 600}, 0.025, 0.12); }
    public void colisao()   { ruido(0.25, 0.35); }
    public void vitoria()   { tocar(new double[] {523, 659, 784, 1046}, 0.12, 0.3); }
    public void derrota()   { tocar(new double[] {392, 330, 262, 196}, 0.14, 0.3); }

    /** Sequencia de notas (onda quadrada suavizada), uma apos a outra. */
    private void tocar(double[] notasHz, double duracaoNota, double volume) {
        int porNota = Math.max(1, (int) (SAMPLE_RATE * duracaoNota));
        short[] samples = new short[porNota * notasHz.length];
        for (int n = 0; n < notasHz.length; n++) {
            for (int i = 0; i < porNota; i++) {
                double envelope = 1.0 - ((double) i / porNota);
                double s = Math.sin(2.0 * Math.PI * notasHz[n] * i / SAMPLE_RATE);
                double quadrada = Math.signum(s) * 0.35 + s * 0.65;
                samples[n * porNota + i] = (short) (quadrada * envelope * volume * Short.MAX_VALUE);
            }
        }
        enfileirar(samples);
    }

    /** Explosao: ruido com decaimento. */
    private void ruido(double duracao, double volume) {
        int n = (int) (SAMPLE_RATE * duracao);
        short[] samples = new short[n];
        java.util.Random r = new java.util.Random();
        double anterior = 0;
        for (int i = 0; i < n; i++) {
            double envelope = Math.pow(1.0 - (double) i / n, 2);
            anterior = anterior * 0.6 + (r.nextDouble() * 2 - 1) * 0.4; // ruido grave
            samples[i] = (short) (anterior * envelope * volume * Short.MAX_VALUE * 1.8);
        }
        enfileirar(samples);
    }

    private void enfileirar(short[] samples) {
        if (tocador == null || pendentes.get() >= MAX_PENDENTES) return;
        pendentes.incrementAndGet();
        try {
            tocador.execute(() -> {
                try {
                    dispositivo.writeSamples(samples, 0, samples.length);
                } catch (Exception ignored) {
                    // ignora falhas de dispositivo
                } finally {
                    pendentes.decrementAndGet();
                }
            });
        } catch (RejectedExecutionException e) {
            pendentes.decrementAndGet();
        }
    }

    /**
     * Libera o audio sem descartar o dispositivo com um som ainda tocando: para de aceitar sons, espera
     * o que esta em andamento terminar (o som mais longo dura ~0,5 s) e so entao interrompe. Se a thread
     * ainda estiver escrevendo depois disso, o dispositivo nao e liberado (vaza um recurso no
     * encerramento, o que e melhor que uma falha nativa por uso apos o dispose).
     */
    public void dispose() {
        boolean terminou = true;
        if (tocador != null) {
            tocador.shutdown();
            try {
                if (!tocador.awaitTermination(2, TimeUnit.SECONDS)) {
                    tocador.shutdownNow();
                    terminou = tocador.awaitTermination(1, TimeUnit.SECONDS);
                }
            } catch (InterruptedException e) {
                tocador.shutdownNow();
                terminou = false;
                Thread.currentThread().interrupt();
            }
        }
        if (dispositivo != null && terminou) dispositivo.dispose();
    }
}
