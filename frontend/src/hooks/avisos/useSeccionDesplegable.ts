import { useState } from 'react';

/** Una sección de avisos que se abre y se cierra: arranca como dice `abiertaAlEmpezar` hasta que la persona la toca. */
export function useSeccionDesplegable(abiertaAlEmpezar: boolean) {
  const [elegida, setElegida] = useState<boolean | null>(null);
  const abierta = elegida ?? abiertaAlEmpezar;
  const alternar = () => setElegida(!abierta);
  return { abierta, alternar };
}
