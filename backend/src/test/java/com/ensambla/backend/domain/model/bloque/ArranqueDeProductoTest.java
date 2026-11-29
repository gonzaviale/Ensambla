package com.ensambla.backend.domain.model.bloque;

import com.ensambla.backend.domain.model.campo.Campo;
import com.ensambla.backend.domain.model.campo.CampoId;
import com.ensambla.backend.domain.model.campo.TipoCampo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ArranqueDeProductoTest {

    private final Campo cantidad = campo("quantity", TipoCampo.NUMERO);
    private final Campo control = campo("stockControl", TipoCampo.SI_NO);
    private final Campo propio = campo(null, TipoCampo.TEXTO);

    private Map<String, String> valores;

    @Test
    @DisplayName("Un producto nuevo arranca sin unidades y con el stock controlado")
    void unProductoNuevoArrancaSinUnidadesYConElStockControlado() {
        cuandoSePidenLosValoresPara(List.of(cantidad, control, propio));

        entoncesArrancaEnCeroYControlado();
    }

    @Test
    @DisplayName("Una tabla de movimientos con cantidad no arranca con nada")
    void unaTablaDeMovimientosConCantidadNoArrancaConNada() {
        cuandoSePidenLosValoresPara(List.of(cantidad, propio));

        entoncesNoArrancaConNada();
    }

    private void cuandoSePidenLosValoresPara(List<Campo> campos) {
        valores = ArranqueDeProducto.para(campos);
    }

    private void entoncesArrancaEnCeroYControlado() {
        assertThat(valores).containsOnly(
                Map.entry(cantidad.getId().toString(), "0"),
                Map.entry(control.getId().toString(), "true"));
    }

    private void entoncesNoArrancaConNada() {
        assertThat(valores).isEmpty();
    }

    private static Campo campo(String clave, TipoCampo tipo) {
        return Campo.builder().id(CampoId.nuevo()).nombre("Campo").tipo(tipo).clave(clave).build();
    }
}
