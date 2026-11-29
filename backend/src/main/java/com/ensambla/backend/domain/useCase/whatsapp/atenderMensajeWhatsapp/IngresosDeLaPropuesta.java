package com.ensambla.backend.domain.useCase.whatsapp.atenderMensajeWhatsapp;

import com.ensambla.backend.domain.model.bloque.Bloque;
import com.ensambla.backend.domain.model.bloque.EstructuraFija;
import com.ensambla.backend.domain.model.bloque.TipoBloque;
import com.ensambla.backend.domain.model.campo.Campo;
import com.ensambla.backend.domain.model.common.ZonaNegocio;
import com.ensambla.backend.domain.model.negocio.NegocioId;
import com.ensambla.backend.domain.model.proyecto.ProyectoId;
import com.ensambla.backend.domain.model.registro.IngresoDeStock;
import com.ensambla.backend.domain.model.registro.MovimientoDeStock;
import com.ensambla.backend.domain.model.registro.Registro;
import com.ensambla.backend.domain.model.sistema.Sistema;
import com.ensambla.backend.domain.model.whatsapp.FilaPropuesta;
import com.ensambla.backend.domain.repository.bloque.BloqueRepository;
import com.ensambla.backend.domain.repository.campo.CampoRepository;
import com.ensambla.backend.domain.repository.registro.RegistroRepository;
import com.ensambla.backend.domain.repository.sistema.SistemaRepository;
import com.ensambla.backend.domain.service.plan.ControlPlanService;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Lo que una carga le suma al stock queda anotado en la tabla de entradas de ese stock, una fila por producto. La
 * cantidad del producto ya la puso la carga: la entrada sólo la deja registrada.
 */
@RequiredArgsConstructor
final class IngresosDeLaPropuesta {

    private final BloqueRepository bloqueRepository;
    private final CampoRepository campoRepository;
    private final RegistroRepository registroRepository;
    private final SistemaRepository sistemaRepository;
    private final ControlPlanService controlPlanService;

    /** Un producto que la carga guardó y lo que tenía antes; nada si es nuevo. */
    record ProductoGuardado(Registro producto, Map<String, Object> antes) {
    }

    /** La tabla donde se anotan los ingresos de un stock. */
    private record TablaDeEntradas(Bloque bloque, List<Campo> campos) {
    }

    /**
     * Antes de cargar en un stock que todavía no tiene entradas, completa la estructura fija del negocio. Va antes de
     * guardar las filas porque completar reescribe el negocio entero.
     */
    void prepararPara(Bloque destino, NegocioId negocioId, OffsetDateTime ahora) {
        if (esStock(destino) && tablaDeEntradasDe(destino, negocioId).isEmpty()) {
            completarElNegocio(destino.getProyectoId(), negocioId, ahora);
        }
    }

    /** @return el nombre de la tabla donde quedaron anotados; vacío si la carga no sumó stock */
    Optional<String> anotar(Bloque destino, List<Campo> campos, List<ProductoGuardado> guardados,
                            NegocioId negocioId, OffsetDateTime ahora) {
        List<IngresoDeStock> ingresos = esStock(destino) ? ingresosDe(campos, guardados) : List.of();
        if (ingresos.isEmpty()) {
            return Optional.empty();
        }
        return tablaDeEntradasDe(destino, negocioId)
                .map(tabla -> anotarEn(tabla, ingresos, negocioId, ahora));
    }

    private static boolean esStock(Bloque bloque) {
        return bloque.getTipo() == TipoBloque.INVENTARIO;
    }

    private static List<IngresoDeStock> ingresosDe(List<Campo> campos, List<ProductoGuardado> guardados) {
        return campoConClave(campos, MovimientoDeStock.CLAVE_CANTIDAD)
                .map(cantidad -> ingresosSegun(cantidad.getId().toString(), guardados))
                .orElse(List.of());
    }

    private static List<IngresoDeStock> ingresosSegun(String cantidad, List<ProductoGuardado> guardados) {
        return guardados.stream()
                .flatMap(guardado -> IngresoDeStock.entre(guardado.producto().getId(),
                        unidadesEn(guardado.antes(), cantidad),
                        unidadesEn(guardado.producto().getValores(), cantidad)).stream())
                .toList();
    }

    private static BigDecimal unidadesEn(Map<String, Object> valores, String cantidad) {
        return FilaPropuesta.sumado(valores.get(cantidad), BigDecimal.ZERO);
    }

    private String anotarEn(TablaDeEntradas tabla, List<IngresoDeStock> ingresos, NegocioId negocioId,
                            OffsetDateTime ahora) {
        validarAlta(negocioId, ingresos.size(), ahora);
        guardarFilas(filasDe(tabla, ingresos, negocioId, ahora));
        return tabla.bloque().getNombre();
    }

    private List<Registro> filasDe(TablaDeEntradas tabla, List<IngresoDeStock> ingresos, NegocioId negocioId,
                                   OffsetDateTime ahora) {
        int primero = siguienteOrden(tabla.bloque(), negocioId);
        return IntStream.range(0, ingresos.size())
                .mapToObj(i -> Registro.deWhatsapp(negocioId, tabla.bloque().getId(),
                        ingresos.get(i).comoFila(tabla.campos(), ZonaNegocio.dia(ahora)), primero + i, ahora))
                .toList();
    }

    private Optional<TablaDeEntradas> tablaDeEntradasDe(Bloque stock, NegocioId negocioId) {
        return buscarBloques(stock.getProyectoId(), negocioId).stream()
                .filter(bloque -> bloque.getTipo() == TipoBloque.ENTRADAS)
                .sorted(Comparator.comparing(Bloque::getPosicion))
                .map(bloque -> new TablaDeEntradas(bloque, buscarCampos(bloque, negocioId)))
                .filter(tabla -> anotaIngresosDe(tabla, stock))
                .findFirst();
    }

    private static boolean anotaIngresosDe(TablaDeEntradas tabla, Bloque stock) {
        return campoConClave(tabla.campos(), MovimientoDeStock.CLAVE_PRODUCTO)
                .filter(producto -> stock.getId().equals(producto.getBloqueRelacionadoId()))
                .isPresent();
    }

    private static Optional<Campo> campoConClave(List<Campo> campos, String clave) {
        return campos.stream().filter(campo -> clave.equals(campo.getClave())).findFirst();
    }

    private void completarElNegocio(ProyectoId proyectoId, NegocioId negocioId, OffsetDateTime ahora) {
        buscarSistema(proyectoId, negocioId)
                .filter(sistema -> !EstructuraFija.estaCompleta(sistema))
                .ifPresent(sistema -> guardarSistema(EstructuraFija.completar(sistema, ahora), ahora));
    }

    private Optional<Sistema> buscarSistema(ProyectoId proyectoId, NegocioId negocioId) {
        return sistemaRepository.findAllByNegocioId(negocioId).stream()
                .filter(sistema -> sistema.id().equals(proyectoId))
                .findFirst();
    }

    private void guardarSistema(Sistema sistema, OffsetDateTime leidoEn) {
        sistemaRepository.guardar(sistema, leidoEn);
    }

    private List<Bloque> buscarBloques(ProyectoId proyectoId, NegocioId negocioId) {
        return bloqueRepository.findByProyectoIdAndNegocioId(proyectoId, negocioId);
    }

    private List<Campo> buscarCampos(Bloque bloque, NegocioId negocioId) {
        return campoRepository.findByBloqueIdAndNegocioId(bloque.getId(), negocioId);
    }

    private void validarAlta(NegocioId negocioId, int filas, OffsetDateTime ahora) {
        controlPlanService.validarAltaRegistros(negocioId, filas, ahora);
    }

    private int siguienteOrden(Bloque bloque, NegocioId negocioId) {
        return registroRepository.siguienteOrden(bloque.getId(), negocioId);
    }

    private void guardarFilas(List<Registro> filas) {
        registroRepository.saveAll(filas);
    }
}
