package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.input.FonteDeAcoes;
import com.marte.input.MapeadorToque;

/** Adapter: toque/clique em coordenadas de tela para acoes, via {@link MapeadorToque}. */
final class ToqueAcoes implements FonteDeAcoes {

    private final Camera camera;
    private final Viewport viewport;

    ToqueAcoes(Camera camera, Viewport viewport) {
        this.camera = camera;
        this.viewport = viewport;
    }

    @Override
    public char proximaAcao() {
        if (!Gdx.input.justTouched()) return NENHUMA;
        Vector3 p = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0),
                viewport.getScreenX(), viewport.getScreenY(),
                viewport.getScreenWidth(), viewport.getScreenHeight());
        return MapeadorToque.mapear(p.x, p.y);
    }
}
