package com.ensambla.backend.domain.model.catalogo;

import com.ensambla.backend.domain.model.whatsapp.CoincidenciaDeFilas;

import java.util.List;
import java.util.Optional;

/** Los códigos de barras que Ensambla ya conoce, para completarlos solos al cargar productos. */
public record CodigosDeProductos(List<ProductoConCodigo> productos) {

    public CodigosDeProductos {
        productos = List.copyOf(productos);
    }

    /** El código del producto que se quiso nombrar, aunque no esté escrito tal cual; vacío si no hay uno claro. */
    public Optional<String> codigoDe(String nombre) {
        List<ProductoConCodigo> candidatos = conLaMedidaDe(nombre);
        return CoincidenciaDeFilas.buscar(nombre, nombresDe(candidatos))
                .map(posicion -> candidatos.get(posicion).codigo());
    }

    private List<ProductoConCodigo> conLaMedidaDe(String nombre) {
        return productos.stream().filter(producto -> producto.admiteLaMedidaDe(nombre)).toList();
    }

    private static List<String> nombresDe(List<ProductoConCodigo> candidatos) {
        return candidatos.stream().map(ProductoConCodigo::nombre).toList();
    }
}
