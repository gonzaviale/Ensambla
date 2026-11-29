import { expect } from 'vitest';
import { aplicarAcciones } from '@/lib/sistema/acciones';
import { allBlocks, makeSystem, upsertRow } from '@/lib/sistema/core';
import { valoresDelFormularioNuevo } from '@/lib/sistema/valoresDeArranque';
import type { Bloque, Fila, Sistema, TipoBloque, Valor } from '@/lib/sistema/tipos';

const CODIGO = '7790895000997';

let sistema: Sistema;
let delFormulario: Record<string, Valor>;

const piezaDelTipo = (tipo: TipoBloque) =>
  allBlocks(sistema).find((bloque) => bloque.type === tipo) as Bloque;

const productos = () => piezaDelTipo('inventory').rows;

const cargarDesdeUnaFoto = (...filas: Record<string, unknown>[]) =>
  aplicarAcciones(sistema, [
    { herramienta: 'cargar_registros', argumentos: { pieza: 'inventory', filas } },
  ]);

export const dadoUnStockVacio = () => {
  sistema = makeSystem('Mi almacén', ['inventory', 'clients']);
};

export const cuandoSamiCargaUnProductoSinCantidad = () => {
  cargarDesdeUnaFoto({ Producto: 'Yerba' });
};

export const cuandoSamiCargaUnProductoConCantidadYSinControl = () => {
  cargarDesdeUnaFoto({ Producto: 'Yerba', Cantidad: 4, 'Controlar stock': false });
};

export const cuandoSamiCargaDosVecesElMismoCodigo = () => {
  cargarDesdeUnaFoto(
    { Producto: 'Coca-Cola', 'Código de barras': CODIGO },
    { Producto: 'Coca-Cola repetida', 'Código de barras': CODIGO },
  );
};

export const cuandoSeAgregaUnProductoSinDecirSiSeControla = () => {
  upsertRow(piezaDelTipo('inventory'), { name: 'Yerba' }, null, sistema);
};

export const cuandoSeAbreUnFormularioDe = (tipo: TipoBloque) => {
  delFormulario = valoresDelFormularioNuevo(piezaDelTipo(tipo));
};

export const entoncesElProductoQuedaCon = (esperado: Partial<Fila>) => {
  expect(productos()).toEqual([expect.objectContaining(esperado)]);
};

export const entoncesSoloElPrimeroConservaElCodigo = () => {
  expect(productos().map((fila) => fila.barcode)).toEqual([CODIGO, undefined]);
};

export const entoncesElFormularioMuestra = (esperado: Record<string, Valor>) => {
  expect(delFormulario).toEqual(esperado);
};
