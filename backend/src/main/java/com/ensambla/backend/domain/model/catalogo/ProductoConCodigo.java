package com.ensambla.backend.domain.model.catalogo;

import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/** Un producto del que ya se sabe el código de barras, nombrado como se lo anota en un cuaderno. */
public record ProductoConCodigo(String nombre, String codigo) {

    private static final Pattern NUMERO = Pattern.compile("\\d+");

    public ProductoConCodigo {
        codigo = new CodigoBarras(codigo).valor();
    }

    /**
     * Otra medida es otro producto, con otro código: los números de este nombre tienen que ser los del buscado. Un
     * producto que se nombra sin medida admite cualquiera.
     */
    public boolean admiteLaMedidaDe(String buscado) {
        List<String> propios = numerosDe(nombre);
        return propios.isEmpty() || propios.equals(numerosDe(buscado));
    }

    private static List<String> numerosDe(String texto) {
        return NUMERO.matcher(texto).results().map(MatchResult::group).toList();
    }
}
