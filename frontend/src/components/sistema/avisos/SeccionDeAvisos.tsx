import { useId } from 'react';
import type { AccionDeAviso, Aviso } from '@/lib/sistema/alertas';
import { useSeccionDesplegable } from '@/hooks/avisos/useSeccionDesplegable';
import { Icon } from '../Icon';
import { TarjetaDeAviso } from './TarjetaDeAviso';
import { ICONO_DE_AVISO, NIVEL_DE_AVISO, NOMBRE_DE_TIPO, tituloDeGrupo } from './presentacion';

type Props = {
  /** Los avisos de un mismo tipo y nivel. */
  avisos: Aviso[];
  foco?: string | null;
  /** Si arranca abierta (solo la primera); la que tiene el aviso resaltado se abre siempre. */
  abiertaAlEmpezar: boolean;
  onAccion: (accion: AccionDeAviso) => void;
  onDescartar: (aviso: Aviso) => void;
};

// Los avisos de un mismo tipo y nivel: un encabezado que se despliega y dice cuántos son, y una fila por aviso.
export function SeccionDeAvisos({ avisos, foco, abiertaAlEmpezar, onAccion, onDescartar }: Props) {
  const idTitulo = useId();
  const idFilas = useId();
  const desplegable = useSeccionDesplegable(abiertaAlEmpezar || contieneElFoco(avisos, foco));
  const [primero] = avisos;
  if (!primero) return null;

  return (
    <section
      className={`aviso-seccion p${primero.prioridad}`}
      data-tipo={primero.tipo}
      data-grupo={primero.tipo}
      data-abierta={desplegable.abierta}
      aria-labelledby={idTitulo}
    >
      <EncabezadoDeSeccion
        idTitulo={idTitulo}
        idFilas={idFilas}
        primero={primero}
        cantidad={avisos.length}
        {...desplegable}
      />
      <FilasDeAvisos
        id={idFilas}
        avisos={avisos}
        foco={foco}
        onAccion={onAccion}
        onDescartar={onDescartar}
      />
    </section>
  );
}

const contieneElFoco = (avisos: Aviso[], foco?: string | null) =>
  avisos.some((aviso) => aviso.id === foco);

function FilasDeAvisos({
  id,
  avisos,
  foco,
  onAccion,
  onDescartar,
}: Omit<Props, 'abiertaAlEmpezar'> & { id: string }) {
  return (
    <ul id={id} className="aviso-seccion-filas">
      {avisos.map((aviso) => (
        <li key={aviso.id}>
          <TarjetaDeAviso
            aviso={aviso}
            enfocado={foco === aviso.id}
            conNegocio={hayVariosNegocios(avisos)}
            onAccion={onAccion}
            onDescartar={onDescartar}
          />
        </li>
      ))}
    </ul>
  );
}

const hayVariosNegocios = (avisos: Aviso[]) =>
  new Set(avisos.map((aviso) => aviso.sistemaId)).size > 1;

function EncabezadoDeSeccion({
  idTitulo,
  idFilas,
  primero,
  cantidad,
  abierta,
  alternar,
}: {
  idTitulo: string;
  idFilas: string;
  primero: Aviso;
  cantidad: number;
  abierta: boolean;
  alternar: () => void;
}) {
  return (
    <h2 className="aviso-seccion-encabezado">
      <button
        type="button"
        className="aviso-seccion-cabeza"
        aria-expanded={abierta}
        aria-controls={idFilas}
        onClick={alternar}
      >
        <span className="aviso-seccion-icono">
          <Icon name={ICONO_DE_AVISO[primero.tipo]} />
        </span>
        <span className="aviso-seccion-textos">
          <span className="aviso-seccion-meta">
            <span className="aviso-seccion-tipo">{NOMBRE_DE_TIPO[primero.tipo]}</span>
            <span className="aviso-seccion-nivel">{NIVEL_DE_AVISO[primero.prioridad]}</span>
          </span>
          <span id={idTitulo} className="aviso-seccion-titulo">
            {tituloDeGrupo(primero.tipo, primero.prioridad, cantidad)}
          </span>
        </span>
        <span className="aviso-seccion-flecha">
          <Icon name="down" />
        </span>
      </button>
    </h2>
  );
}
