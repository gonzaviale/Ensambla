package com.ensambla.backend.domain.useCase.whatsapp.atenderMensajeWhatsapp;

import com.ensambla.backend.domain.model.bloque.Bloque;
import com.ensambla.backend.domain.model.bloque.BloqueId;
import com.ensambla.backend.domain.model.bloque.EstructuraFija;
import com.ensambla.backend.domain.model.bloque.TipoBloque;
import com.ensambla.backend.domain.model.campo.Campo;
import com.ensambla.backend.domain.model.campo.CampoId;
import com.ensambla.backend.domain.model.campo.TipoCampo;
import com.ensambla.backend.domain.model.negocio.NegocioId;
import com.ensambla.backend.domain.model.proyecto.Proyecto;
import com.ensambla.backend.domain.model.proyecto.ProyectoId;
import com.ensambla.backend.domain.model.registro.Registro;
import com.ensambla.backend.domain.model.registro.RegistroId;
import com.ensambla.backend.domain.model.sistema.Sistema;
import com.ensambla.backend.domain.repository.bloque.BloqueRepository;
import com.ensambla.backend.domain.repository.campo.CampoRepository;
import com.ensambla.backend.domain.repository.registro.RegistroRepository;
import com.ensambla.backend.domain.repository.sistema.SistemaRepository;
import com.ensambla.backend.domain.service.plan.ControlPlanService;
import com.ensambla.backend.domain.useCase.whatsapp.atenderMensajeWhatsapp.IngresosDeLaPropuesta.ProductoGuardado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IngresosDeLaPropuestaTest {

    private static final OffsetDateTime AHORA = OffsetDateTime.parse("2026-11-28T15:00:00Z");
    private static final NegocioId NEGOCIO_ID = NegocioId.de("a0000000-0000-4000-8000-000000000001");
    private static final ProyectoId PROYECTO_ID = ProyectoId.de("d0000000-0000-4000-8000-000000000001");
    private static final BloqueId STOCK_ID = BloqueId.de("b0000000-0000-4000-8000-000000000001");
    private static final BloqueId OTRO_STOCK_ID = BloqueId.de("b0000000-0000-4000-8000-000000000002");
    private static final BloqueId ENTRADAS_ID = BloqueId.de("b0000000-0000-4000-8000-000000000003");
    private static final CampoId CANTIDAD_ID = CampoId.de("c0000000-0000-4000-8000-000000000001");
    private static final CampoId PRODUCTO_ID = CampoId.de("c0000000-0000-4000-8000-000000000002");
    private static final CampoId UNIDADES_ID = CampoId.de("c0000000-0000-4000-8000-000000000003");
    private static final CampoId FECHA_ID = CampoId.de("c0000000-0000-4000-8000-000000000004");
    private static final CampoId PROPIO_ID = CampoId.de("c0000000-0000-4000-8000-000000000005");
    private static final CampoId NOTAS_ID = CampoId.de("c0000000-0000-4000-8000-000000000006");
    private static final RegistroId YERBA_ID = RegistroId.de("e0000000-0000-4000-8000-000000000001");

    private final BloqueRepository bloqueRepository = mock(BloqueRepository.class);
    private final CampoRepository campoRepository = mock(CampoRepository.class);
    private final RegistroRepository registroRepository = mock(RegistroRepository.class);
    private final SistemaRepository sistemaRepository = mock(SistemaRepository.class);
    private final ControlPlanService controlPlanService = mock(ControlPlanService.class);
    private final IngresosDeLaPropuesta ingresos = new IngresosDeLaPropuesta(bloqueRepository, campoRepository,
            registroRepository, sistemaRepository, controlPlanService);

    private final Bloque stock = bloque(STOCK_ID, "Stock", TipoBloque.INVENTARIO, 0);

    private Bloque destino = stock;
    private List<Campo> columnasDelStock = List.of(campo(CANTIDAD_ID, TipoCampo.NUMERO, "quantity"));
    private Optional<String> anotadoEn;

    @BeforeEach
    void dadoUnStockConSusEntradas() {
        dadasLasTablas(bloque(ENTRADAS_ID, "Entradas", TipoBloque.ENTRADAS, 1));
        dadasLasEntradasDe(STOCK_ID);
        when(registroRepository.siguienteOrden(ENTRADAS_ID, NEGOCIO_ID)).thenReturn(4);
    }

    @Test
    @DisplayName("Un producto nuevo con unidades deja la entrada con el producto, la cantidad y la fecha")
    void unProductoNuevoConUnidadesDejaLaEntradaConElProductoLaCantidadYLaFecha() {
        cuandoSeAnotaUnProductoQuePasaDe(null, "10");

        entoncesLaEntradaDice(new BigDecimal("10"));
    }

    @Test
    @DisplayName("A un producto que ya estaba se le anota sólo lo que sumó")
    void aUnProductoQueYaEstabaSeLeAnotaSoloLoQueSumo() {
        cuandoSeAnotaUnProductoQuePasaDe("5", "15");

        entoncesLaEntradaDice(new BigDecimal("10"));
    }

    @Test
    @DisplayName("Al anotar se avisa el nombre de la tabla y se cuida el cupo del plan")
    void alAnotarSeAvisaElNombreDeLaTablaYSeCuidaElCupoDelPlan() {
        cuandoSeAnotaUnProductoQuePasaDe("5", "15");

        entoncesQuedoAnotadoEnEntradasDentroDelCupo();
    }

    @Test
    @DisplayName("Un producto cargado sin unidades no deja ninguna entrada")
    void unProductoCargadoSinUnidadesNoDejaNingunaEntrada() {
        cuandoSeAnotaUnProductoQuePasaDe(null, "0");

        entoncesNoSeAnotaNada();
    }

    @Test
    @DisplayName("Un producto que queda con menos unidades no deja ninguna entrada")
    void unProductoQueQuedaConMenosUnidadesNoDejaNingunaEntrada() {
        cuandoSeAnotaUnProductoQuePasaDe("8", "3");

        entoncesNoSeAnotaNada();
    }

    @Test
    @DisplayName("Un stock sin columna de cantidad no anota entradas")
    void unStockSinColumnaDeCantidadNoAnotaEntradas() {
        dadoUnStockSinColumnaDeCantidad();

        cuandoSeAnotaUnProductoQuePasaDe(null, "10");

        entoncesNoSeAnotaNada();
    }

    @Test
    @DisplayName("Una carga en una tabla que no es de stock no anota entradas")
    void unaCargaEnUnaTablaQueNoEsDeStockNoAnotaEntradas() {
        dadoQueSeCargaEnClientes();

        cuandoSeAnotaUnProductoQuePasaDe(null, "10");

        entoncesNoSeAnotaNada();
    }

    @Test
    @DisplayName("Las entradas de otro stock no reciben los ingresos de éste")
    void lasEntradasDeOtroStockNoRecibenLosIngresosDeEste() {
        dadasLasEntradasDe(OTRO_STOCK_ID);

        cuandoSeAnotaUnProductoQuePasaDe(null, "10");

        entoncesNoSeAnotaNada();
    }

    @Test
    @DisplayName("Unas entradas sin columna de producto no reciben ingresos")
    void unasEntradasSinColumnaDeProductoNoRecibenIngresos() {
        dadasUnasEntradasSinColumnaDeProducto();

        cuandoSeAnotaUnProductoQuePasaDe(null, "10");

        entoncesNoSeAnotaNada();
    }

    @Test
    @DisplayName("Antes de cargar en un stock sin entradas se completa la estructura del negocio")
    void antesDeCargarEnUnStockSinEntradasSeCompletaLaEstructuraDelNegocio() {
        dadoUnNegocioSinEntradas();

        cuandoSePreparaLaCarga();

        entoncesElNegocioSeGuardaCompleto();
    }

    @Test
    @DisplayName("Un negocio que ya está completo no se vuelve a guardar")
    void unNegocioQueYaEstaCompletoNoSeVuelveAGuardar() {
        dadoUnNegocioCompletoSinEntradasParaEsteStock();

        cuandoSePreparaLaCarga();

        entoncesElNegocioNoSeGuarda();
    }

    @Test
    @DisplayName("Un stock que ya tiene entradas no necesita revisar el negocio")
    void unStockQueYaTieneEntradasNoNecesitaRevisarElNegocio() {
        cuandoSePreparaLaCarga();

        entoncesNoSeLeeElNegocio();
    }

    @Test
    @DisplayName("Una carga que no va a un stock no revisa el negocio")
    void unaCargaQueNoVaAUnStockNoRevisaElNegocio() {
        dadoQueSeCargaEnClientes();

        cuandoSePreparaLaCarga();

        entoncesNoSeLeeElNegocio();
    }

    // --- dado ---

    private void dadasLasTablas(Bloque... tablas) {
        when(bloqueRepository.findByProyectoIdAndNegocioId(PROYECTO_ID, NEGOCIO_ID)).thenReturn(List.of(tablas));
    }

    private void dadasLasEntradasDe(BloqueId vinculado) {
        Campo producto = Campo.builder().id(PRODUCTO_ID).nombre("Producto").tipo(TipoCampo.RELACION).clave("product")
                .bloqueRelacionadoId(vinculado).opciones(List.of()).posicion((short) 0).build();
        when(campoRepository.findByBloqueIdAndNegocioId(ENTRADAS_ID, NEGOCIO_ID)).thenReturn(List.of(producto,
                campo(UNIDADES_ID, TipoCampo.NUMERO, "quantity"), campo(FECHA_ID, TipoCampo.FECHA, "date"),
                campo(PROPIO_ID, TipoCampo.TEXTO, null), campo(NOTAS_ID, TipoCampo.TEXTO, "notes")));
    }

    private void dadasUnasEntradasSinColumnaDeProducto() {
        when(campoRepository.findByBloqueIdAndNegocioId(ENTRADAS_ID, NEGOCIO_ID))
                .thenReturn(List.of(campo(UNIDADES_ID, TipoCampo.NUMERO, "quantity")));
    }

    private void dadoUnStockSinColumnaDeCantidad() {
        columnasDelStock = List.of();
    }

    private void dadoQueSeCargaEnClientes() {
        destino = bloque(OTRO_STOCK_ID, "Clientes", TipoBloque.CLIENTES, 2);
    }

    private void dadoUnNegocioSinEntradas() {
        dadasLasTablas(stock);
        dadoElNegocio(sistemaCon(stock));
    }

    private void dadoUnNegocioCompletoSinEntradasParaEsteStock() {
        dadasLasTablas(stock);
        dadoElNegocio(EstructuraFija.completar(sistemaCon(bloque(STOCK_ID, "Stock", TipoBloque.INVENTARIO, 0)), AHORA));
    }

    private void dadoElNegocio(Sistema sistema) {
        when(sistemaRepository.findAllByNegocioId(NEGOCIO_ID)).thenReturn(List.of(sistema));
    }

    // --- cuando ---

    private void cuandoSeAnotaUnProductoQuePasaDe(String antes, String despues) {
        Registro producto = Registro.nuevo(NEGOCIO_ID, STOCK_ID, Map.of(CANTIDAD_ID.toString(),
                new BigDecimal(despues)), AHORA);
        producto.setId(YERBA_ID);
        Map<String, Object> previos = antes == null ? Map.of() : Map.of(CANTIDAD_ID.toString(), new BigDecimal(antes));
        anotadoEn = ingresos.anotar(destino, columnasDelStock, List.of(new ProductoGuardado(producto, previos)),
                NEGOCIO_ID, AHORA);
    }

    private void cuandoSePreparaLaCarga() {
        ingresos.prepararPara(destino, NEGOCIO_ID, AHORA);
    }

    // --- entonces ---

    private void entoncesLaEntradaDice(BigDecimal unidades) {
        assertThat(entoncesLasFilasGuardadas()).singleElement().satisfies(entrada -> {
            assertThat(entrada.getBloqueId()).isEqualTo(ENTRADAS_ID);
            assertThat(entrada.getOrden()).isEqualTo(4);
            assertThat(entrada.getOrigen()).isEqualTo(Registro.ORIGEN_WHATSAPP);
            assertThat(entrada.getValores()).containsOnly(
                    Map.entry(PRODUCTO_ID.toString(), YERBA_ID.toString()),
                    Map.entry(UNIDADES_ID.toString(), unidades),
                    Map.entry(FECHA_ID.toString(), "2026-11-28"));
        });
    }

    private void entoncesQuedoAnotadoEnEntradasDentroDelCupo() {
        assertThat(anotadoEn).contains("Entradas");
        verify(controlPlanService).validarAltaRegistros(NEGOCIO_ID, 1, AHORA);
    }

    private void entoncesNoSeAnotaNada() {
        assertThat(anotadoEn).isEmpty();
        verify(registroRepository, never()).saveAll(anyList());
    }

    private void entoncesElNegocioSeGuardaCompleto() {
        ArgumentCaptor<Sistema> guardado = ArgumentCaptor.forClass(Sistema.class);
        verify(sistemaRepository).guardar(guardado.capture(), any());
        assertThat(EstructuraFija.estaCompleta(guardado.getValue())).isTrue();
    }

    private void entoncesElNegocioNoSeGuarda() {
        verify(sistemaRepository, never()).guardar(any(Sistema.class), any());
    }

    private void entoncesNoSeLeeElNegocio() {
        verify(sistemaRepository, never()).findAllByNegocioId(any());
        verify(registroRepository, never()).siguienteOrden(any(), any());
        verify(controlPlanService, never()).validarAltaRegistros(any(), anyInt(), any());
    }

    // --- datos ---

    private List<Registro> entoncesLasFilasGuardadas() {
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Registro>> filas = ArgumentCaptor.forClass(List.class);
        verify(registroRepository).saveAll(filas.capture());
        return filas.getValue();
    }

    private static Sistema sistemaCon(Bloque bloque) {
        Proyecto proyecto = Proyecto.builder().id(PROYECTO_ID).negocioId(NEGOCIO_ID).nombre("Almacén")
                .bloques(new ArrayList<>(List.of(bloque))).build();
        return new Sistema(proyecto, List.of(), Map.of());
    }

    private static Bloque bloque(BloqueId id, String nombre, TipoBloque tipo, int posicion) {
        return Bloque.builder().id(id).negocioId(NEGOCIO_ID).proyectoId(PROYECTO_ID).nombre(nombre).tipo(tipo)
                .posicion((short) posicion).build();
    }

    private static Campo campo(CampoId id, TipoCampo tipo, String clave) {
        return Campo.builder().id(id).nombre("Campo").tipo(tipo).clave(clave).opciones(List.of())
                .posicion((short) 0).build();
    }
}
