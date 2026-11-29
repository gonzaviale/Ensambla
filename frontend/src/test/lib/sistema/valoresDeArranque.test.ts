import { describe, it } from 'vitest';
import {
  cuandoSamiCargaDosVecesElMismoCodigo,
  cuandoSamiCargaUnProductoConCantidadYSinControl,
  cuandoSamiCargaUnProductoSinCantidad,
  cuandoSeAbreUnFormularioDe,
  cuandoSeAgregaUnProductoSinDecirSiSeControla,
  dadoUnStockVacio,
  entoncesElFormularioMuestra,
  entoncesElProductoQuedaCon,
  entoncesSoloElPrimeroConservaElCodigo,
} from '@/test/valoresDeArranque';

describe('con qué arranca un producto nuevo', () => {
  it('lo que Sami carga sin cantidad queda en cero y con el stock controlado', () => {
    dadoUnStockVacio();

    cuandoSamiCargaUnProductoSinCantidad();

    entoncesElProductoQuedaCon({ quantity: 0, stockControl: true });
  });

  it('la cantidad y el control que Sami sí manda se respetan', () => {
    dadoUnStockVacio();

    cuandoSamiCargaUnProductoConCantidadYSinControl();

    entoncesElProductoQuedaCon({ quantity: 4, stockControl: false });
  });

  it('un código de barras repetido en la carga queda sólo en el primer producto', () => {
    dadoUnStockVacio();

    cuandoSamiCargaDosVecesElMismoCodigo();

    entoncesSoloElPrimeroConservaElCodigo();
  });

  it('un producto agregado sin decir nada del control queda controlado', () => {
    dadoUnStockVacio();

    cuandoSeAgregaUnProductoSinDecirSiSeControla();

    entoncesElProductoQuedaCon({ stockControl: true });
  });

  it('el formulario de un producto nuevo trae marcado el control de stock', () => {
    dadoUnStockVacio();

    cuandoSeAbreUnFormularioDe('inventory');

    entoncesElFormularioMuestra({ stockControl: true });
  });

  it('el formulario de una tabla que no es de stock no trae nada elegido', () => {
    dadoUnStockVacio();

    cuandoSeAbreUnFormularioDe('clients');

    entoncesElFormularioMuestra({});
  });
});
