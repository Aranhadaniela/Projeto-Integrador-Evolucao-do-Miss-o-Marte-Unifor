package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.AudioDevice;

/** Efeitos sonoros sintetizados. Se nao houver dispositivo de audio, todos viram no-op. */
public class EfeitosSonoros {

    private static final int SAMPLE_RATE = 22050;

    private final AudioDevice dispositivo;

    public EfeitosSonoros() {
        AudioDevice d = null;
        try {
            if (Gdx.audio != null) d = Gdx.audio.newAudioDevice(SAMPLE_RATE, true);
        } catch (Exception ignored) {
            // sem placa de som
        }
        this.dispositivo = d;
    }

    public void reinicio()  { tocar(520.0, 0.08, 0.25); }
    public void movimento() { tocar(330.0, 0.05, 0.2); }
    public void resgate()   { tocar(660.0, 0.12, 0.3); }
    public void recusa()    { tocar(220.0, 0.07, 0.2); }
    public void colisao()   { tocar(150.0, 0.18, 0.35); }
    public void vitoria()   { tocar(880.0, 0.22, 0.35); }
    public void derrota()   { tocar(130.0, 0.28, 0.35); }

    private void tocar(double freqHz, double durationSec, double volume) {
        if (dispositivo == null) return;
        int n = Math.max(1, (int) (SAMPLE_RATE * durationSec));
        short[] samples = new short[n];
        for (int i = 0; i < n; i++) {
            double envelope = 1.0 - ((double) i / n);
            double wave = Math.sin(2.0 * Math.PI * freqHz * i / SAMPLE_RATE);
            samples[i] = (short) (wave * envelope * volume * Short.MAX_VALUE);
        }
        try {
            dispositivo.writeSamples(samples, 0, samples.length);
        } catch (Exception ignored) {
            // ignora falhas de dispositivo
        }
    }

    public void dispose() {
        if (dispositivo != null) dispositivo.dispose();
    }
}
