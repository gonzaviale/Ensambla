import type { Bloque, TipoBloque, Valor } from './tipos';

// Con qué arranca una fila nueva cuando nadie lo dijo. En el stock, un producto nuevo se controla; si además llega
// cargado (una foto, una lectura, un vínculo nuevo) sin cantidad, arranca en 0.
type Valores = Record<string, Valor>;

const AL_ESCRIBIRLA: Partial<Record<TipoBloque, Valores>> = {
  inventory: { stockControl: true },
};

const AL_CARGARLA: Partial<Record<TipoBloque, Valores>> = {
  inventory: { ...AL_ESCRIBIRLA.inventory, quantity: 0 },
};

const deSusColumnas = (bloque: Bloque, valores: Valores = {}): Valores =>
  Object.fromEntries(
    Object.entries(valores).filter(([clave]) => bloque.fields.some((campo) => campo.key === clave)),
  );

/** Lo que un formulario en blanco muestra ya elegido. */
export const valoresDelFormularioNuevo = (bloque: Bloque) =>
  deSusColumnas(bloque, AL_ESCRIBIRLA[bloque.type]);

/** La fila con lo que le faltaba; lo que ya trae, aunque sea vacío o «no», se respeta. */
export const completarLaCarga = <T extends object>(bloque: Bloque, fila: T) => ({
  ...deSusColumnas(bloque, AL_CARGARLA[bloque.type]),
  ...fila,
});
