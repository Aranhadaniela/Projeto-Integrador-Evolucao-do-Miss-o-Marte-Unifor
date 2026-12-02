package com.marte.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.marte.input.MapeadorToqueLogin.Alvo;
import com.marte.input.MapeadorToqueLogin.Area;
import org.junit.jupiter.api.Test;

class MapeadorToqueLoginTest {

    @Test
    void centroDeCadaAreaGeraSeuAlvo() {
        for (Area a : MapeadorToqueLogin.areas()) {
            assertEquals(a.alvo(), MapeadorToqueLogin.mapear(a.x() + a.largura() / 2, a.y() + a.altura() / 2));
        }
    }

    @Test
    void foraDasAreasNaoHaAlvo() {
        assertEquals(Alvo.NENHUM, MapeadorToqueLogin.mapear(5, 5));
        assertEquals(Alvo.NENHUM, MapeadorToqueLogin.mapear(480, 600));
    }

    @Test
    void areasNaoSeSobrepoemEFicamDentroDaTela() {
        var areas = MapeadorToqueLogin.areas();
        for (int i = 0; i < areas.size(); i++) {
            Area a = areas.get(i);
            assertFalse(a.x() < 0 || a.y() < 0 || a.x() + a.largura() > 960 || a.y() + a.altura() > 640);
            for (int j = i + 1; j < areas.size(); j++) {
                Area b = areas.get(j);
                boolean sobrepoe = a.x() < b.x() + b.largura() && b.x() < a.x() + a.largura()
                        && a.y() < b.y() + b.altura() && b.y() < a.y() + a.altura();
                assertFalse(sobrepoe, a.alvo() + " x " + b.alvo());
            }
        }
    }

    @Test
    void areasSaoGrandesParaODedo() {
        for (Area a : MapeadorToqueLogin.areas()) {
            assertFalse(a.altura() < 48f, a.alvo() + " muito baixo para toque");
        }
    }
}
