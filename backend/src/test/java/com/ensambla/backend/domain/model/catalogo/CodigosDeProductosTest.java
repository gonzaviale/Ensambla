package com.ensambla.backend.domain.model.catalogo;

import com.ensambla.backend.domain.exception.BusinessRuleException;
import com.ensambla.backend.support.SamiPruebas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class CodigosDeProductosTest {

    private final CodigosDeProductos codigos = SamiPruebas.codigosReales();

    private Optional<String> codigo;
    private Throwable rechazo;

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
            "Aceite Cocinero 900ml            | 7790070012050",
            "Lavandina Ayudin 1L              | 7793253003777",
            "Fideos Luchetti 500g             | 7790070336385",
            "Yerba Nobleza Gaucha 1kg         | 7790070507129",
            "Mayonesa Natura 475 g            | 7791866001364",
            "Mermelada BC La Campagnola 454g  | 7793360131530",
            "Dulce de leche Sancor 400g       | 7790080031867",
            "Alfajor Capitan del Espacio      | 7798039910027",
            "Galletitas Sonrisas 118g         | 7790040931206",
            "Leche Llolay 1L                  | 7790787002528",
            "Agua Glaciar 2L                  | 7792931000039",
            "Harina Favorita 000 1kg          | 7790070562258",
            "Galletitas Don Satur 200g        | 7795735000328",
            "Azúcar Ledesma 1kg               | 7792540260138",
            "Cerveza Quilmes 1L               | 7792798007387",
            "Coca-Cola 2,25L                  | 7790895000997"})
    @DisplayName("Cada producto de la planilla, como está escrito a mano, encuentra su código")
    void cadaProductoDeLaPlanillaEncuentraSuCodigo(String nombre, String esperado) {
        cuandoSeBusca(nombre);

        entoncesElCodigoEs(esperado);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"Coca-Cola 1,5L", "Arroz Macovi 1kg", "Pan lactal Fargo 360g", "Queso cremoso por kilo"})
    @DisplayName("Otra presentación o un producto que no se conoce queda sin código")
    void otraPresentacionOUnProductoQueNoSeConoceQuedaSinCodigo(String nombre) {
        cuandoSeBusca(nombre);

        entoncesNoHayCodigo();
    }

    @Test
    @DisplayName("Un código con el dígito de control mal no se admite en la lista")
    void unCodigoConElDigitoDeControlMalNoSeAdmite() {
        cuandoSeIntentaSumar("7790895000990");

        entoncesSeRechaza();
    }

    private void cuandoSeBusca(String nombre) {
        codigo = codigos.codigoDe(nombre);
    }

    private void cuandoSeIntentaSumar(String invalido) {
        rechazo = catchThrowable(() -> new CodigosDeProductos(List.of(new ProductoConCodigo("Coca", invalido))));
    }

    private void entoncesElCodigoEs(String esperado) {
        assertThat(codigo).contains(esperado);
    }

    private void entoncesNoHayCodigo() {
        assertThat(codigo).isEmpty();
    }

    private void entoncesSeRechaza() {
        assertThat(rechazo).isInstanceOf(BusinessRuleException.class);
    }
}
