package com.ensambla.backend.domain.model.sami.taller.herramienta;

import com.ensambla.backend.domain.model.sami.taller.AccionTaller;
import com.ensambla.backend.domain.model.sami.taller.ArgumentosDeHerramienta;
import com.ensambla.backend.domain.model.sami.taller.CampoTaller;
import com.ensambla.backend.domain.model.sami.taller.PiezaTaller;
import com.ensambla.backend.domain.model.sami.taller.PiezasDelTurno;
import com.ensambla.backend.support.SamiPruebas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CargarRegistrosTest {

    private static final String CODIGO = "Código de barras";
    private static final String COCA = "Coca-Cola 2,25L";
    private static final List<CampoTaller> CAMPOS_DEL_STOCK = List.of(
            new CampoTaller("Producto", "text"), new CampoTaller(CODIGO, "text"));

    private final CargarRegistros cargar = new CargarRegistros(SamiPruebas.codigosReales());

    private PiezaTaller pieza = new PiezaTaller("e1", "inventory", "Stock", null, CAMPOS_DEL_STOCK);
    private Optional<AccionTaller> accion;

    @Test
    @DisplayName("Un producto del stock con código conocido llega con su código de barras")
    void unProductoDelStockConCodigoConocidoLlegaConSuCodigoDeBarras() {
        cuandoSeCarga(Map.of("Producto", COCA));

        entoncesLaFilaEs(Map.of("Producto", COCA, CODIGO, "7790895000997"));
    }

    @Test
    @DisplayName("Un código que ya vino en la fila se respeta")
    void unCodigoQueYaVinoEnLaFilaSeRespeta() {
        cuandoSeCarga(Map.of("Producto", COCA, CODIGO, "7791234567898"));

        entoncesLaFilaEs(Map.of("Producto", COCA, CODIGO, "7791234567898"));
    }

    @Test
    @DisplayName("Un producto que no se conoce queda sin código de barras")
    void unProductoQueNoSeConoceQuedaSinCodigoDeBarras() {
        cuandoSeCarga(Map.of("Producto", "Queso cremoso por kilo"));

        entoncesLaFilaEs(Map.of("Producto", "Queso cremoso por kilo"));
    }

    @Test
    @DisplayName("Una tabla que no es de stock no recibe códigos aunque tenga esa columna")
    void unaTablaQueNoEsDeStockNoRecibeCodigos() {
        dadaUnaTablaAMedida();

        cuandoSeCarga(Map.of("Producto", COCA));

        entoncesLaFilaEs(Map.of("Producto", COCA));
    }

    @Test
    @DisplayName("Un stock sin la columna del código se carga tal cual")
    void unStockSinLaColumnaDelCodigoSeCargaTalCual() {
        dadoUnStockSinColumnaDeCodigo();

        cuandoSeCarga(Map.of("Producto", COCA));

        entoncesLaFilaEs(Map.of("Producto", COCA));
    }

    private void dadaUnaTablaAMedida() {
        pieza = new PiezaTaller("e1", "form", "Pedidos al proveedor", null, CAMPOS_DEL_STOCK);
    }

    private void dadoUnStockSinColumnaDeCodigo() {
        pieza = new PiezaTaller("e1", "inventory", "Stock", null, List.of(new CampoTaller("Producto", "text")));
    }

    private void cuandoSeCarga(Map<String, Object> fila) {
        accion = cargar.aplicar(new ArgumentosDeHerramienta(Map.of("pieza", "e1", "filas", List.of(fila))),
                new PiezasDelTurno(List.of(pieza)));
    }

    private void entoncesLaFilaEs(Map<String, Object> esperada) {
        assertThat(accion).hasValueSatisfying(
                hecha -> assertThat(hecha.argumentos()).containsEntry("filas", List.of(esperada)));
    }
}
