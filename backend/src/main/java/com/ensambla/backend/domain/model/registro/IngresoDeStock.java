package com.ensambla.backend.domain.model.registro;

import com.ensambla.backend.domain.model.campo.Campo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Las unidades que se le sumaron al stock de un producto, para dejarlas anotadas en las entradas. */
public record IngresoDeStock(RegistroId producto, BigDecimal unidades) {

    private static final String CLAVE_FECHA = "date";

    /** Sólo hay ingreso si el producto quedó con más unidades que las que tenía. */
    public static Optional<IngresoDeStock> entre(RegistroId producto, BigDecimal antes, BigDecimal despues) {
        return Optional.of(despues.subtract(antes))
                .filter(unidades -> unidades.signum() > 0)
                .map(unidades -> new IngresoDeStock(producto, unidades));
    }

    /** La fila de una tabla de entradas que anota este ingreso, con sólo las columnas que la tabla tiene. */
    public Map<String, Object> comoFila(List<Campo> columnas, LocalDate fecha) {
        Map<String, Object> datos = Map.of(
                MovimientoDeStock.CLAVE_PRODUCTO, producto.toString(),
                MovimientoDeStock.CLAVE_CANTIDAD, unidades,
                CLAVE_FECHA, fecha.toString());
        Map<String, Object> fila = new LinkedHashMap<>();
        columnas.stream()
                .filter(columna -> columna.getClave() != null && datos.containsKey(columna.getClave()))
                .forEach(columna -> fila.put(columna.getId().toString(), datos.get(columna.getClave())));
        return fila;
    }
}
