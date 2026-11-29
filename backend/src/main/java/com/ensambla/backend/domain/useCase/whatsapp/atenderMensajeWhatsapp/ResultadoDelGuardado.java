package com.ensambla.backend.domain.useCase.whatsapp.atenderMensajeWhatsapp;

import com.ensambla.backend.domain.model.registro.MovimientoDeStock;

import java.util.List;
import java.util.Optional;

/**
 * Lo que se guardó al confirmar una carga, para contárselo a la persona.
 *
 * @param entradas la tabla donde quedó anotado lo que la carga le sumó al stock, si sumó algo
 */
record ResultadoDelGuardado(String tabla, int nuevas, int actualizadas, List<String> sumados,
                            List<MovimientoDeStock> stock, Optional<String> entradas) {
}
