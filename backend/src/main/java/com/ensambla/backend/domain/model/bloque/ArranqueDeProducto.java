package com.ensambla.backend.domain.model.bloque;

import com.ensambla.backend.domain.model.campo.Campo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Con qué arranca un producto nuevo del stock cuando nadie lo dijo: sin unidades y con el stock controlado. */
public final class ArranqueDeProducto {

    private static final String CLAVE_DEL_CONTROL = "stockControl";
    private static final Map<String, String> VALORES = Map.of("quantity", "0", CLAVE_DEL_CONTROL, "true");

    private ArranqueDeProducto() {
    }

    /** Los valores de arranque por id de campo; ninguno si las columnas no son las de un stock. */
    public static Map<String, String> para(List<Campo> campos) {
        Map<String, String> valores = new LinkedHashMap<>();
        if (sonDeUnStock(campos)) {
            campos.forEach(campo -> valorDe(campo)
                    .ifPresent(valor -> valores.put(campo.getId().toString(), valor)));
        }
        return valores;
    }

    private static boolean sonDeUnStock(List<Campo> campos) {
        return campos.stream().anyMatch(campo -> CLAVE_DEL_CONTROL.equals(campo.getClave()));
    }

    private static Optional<String> valorDe(Campo campo) {
        return Optional.ofNullable(campo.getClave()).map(VALORES::get);
    }
}
