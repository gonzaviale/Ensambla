import { useState, type KeyboardEvent } from 'react';

const SIN_RESALTAR = -1;

export type OpcionDeCombobox = { id: string; texto: string };

const sinTildes = (texto: string) =>
  texto
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .toLowerCase();

const queCoincidenCon = (busqueda: string | null) => (opcion: OpcionDeCombobox) =>
  !busqueda || sinTildes(opcion.texto).includes(sinTildes(busqueda));

/** El estado de un combobox con buscador: qué se escribió, qué opciones quedan, cuál está resaltada y cuál se eligió. */
export function useComboboxDeVinculo(
  opciones: OpcionDeCombobox[],
  elegidaDeAfuera: string,
  alElegir?: (id: string) => void,
) {
  const [elegidaPropia, setElegidaPropia] = useState(elegidaDeAfuera);
  const [abierto, setAbierto] = useState(false);
  const [busqueda, setBusqueda] = useState<string | null>(null);
  const [resaltada, setResaltada] = useState(SIN_RESALTAR);

  const elegida = alElegir ? elegidaDeAfuera : elegidaPropia;
  const visibles = opciones.filter(queCoincidenCon(busqueda));
  const textoElegido = opciones.find((opcion) => opcion.id === elegida)?.texto ?? '';

  const guardar = (id: string) => {
    setElegidaPropia(id);
    alElegir?.(id);
  };
  const elegir = (id: string) => {
    guardar(id);
    cerrar();
  };
  const cerrar = () => {
    setAbierto(false);
    setBusqueda(null);
    setResaltada(SIN_RESALTAR);
  };
  const abrir = () => setAbierto(true);
  const escribir = (texto: string) => {
    setBusqueda(texto);
    setResaltada(SIN_RESALTAR);
    setAbierto(true);
    if (!texto) guardar('');
  };
  const mover = (paso: number) => {
    setAbierto(true);
    setResaltada((actual) => Math.min(Math.max(actual + paso, 0), visibles.length - 1));
  };
  const alTocarTecla = (evento: KeyboardEvent) => {
    const accion = teclas(evento.key, { mover, cerrar, confirmar });
    if (!accion) return;
    if (evento.key !== 'Tab' && (evento.key !== 'Enter' || abierto)) evento.preventDefault();
    accion();
  };
  const confirmar = () => {
    const opcion = visibles[resaltada] ?? (visibles.length === 1 ? visibles[0] : undefined);
    if (abierto && opcion) elegir(opcion.id);
  };

  return {
    abierto,
    elegida,
    visibles,
    resaltada,
    textoMostrado: busqueda ?? textoElegido,
    abrir,
    cerrar,
    elegir,
    escribir,
    alTocarTecla,
  };
}

type Acciones = { mover: (paso: number) => void; cerrar: () => void; confirmar: () => void };

const teclas = (tecla: string, { mover, cerrar, confirmar }: Acciones) =>
  ({
    ArrowDown: () => mover(1),
    ArrowUp: () => mover(-1),
    Enter: confirmar,
    Escape: cerrar,
    Tab: cerrar,
  })[tecla];
