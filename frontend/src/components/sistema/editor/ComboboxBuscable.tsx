import { useId } from 'react';
import { useComboboxDeVinculo, type OpcionDeCombobox } from '@/hooks/useComboboxDeVinculo';
import { Icon } from '../Icon';

export type PropsDelCombobox = {
  id: string;
  etiqueta?: string;
  opciones: OpcionDeCombobox[];
  elegida: string;
  placeholder: string;
  /** Con `alElegir` el combobox es controlado; sin él, el formulario lee `name` al enviarse. */
  alElegir?: (id: string) => void;
  name?: string;
  requerido?: boolean;
  invalido?: boolean;
  deshabilitado?: boolean;
};

// Un desplegable donde se escribe para encontrar la opción, en lugar de recorrer una lista larga.
export function ComboboxBuscable(props: PropsDelCombobox) {
  const { id, etiqueta, opciones, elegida, placeholder, alElegir, name, requerido } = props;
  const idLista = useId();
  const combo = useComboboxDeVinculo(opciones, elegida, alElegir);
  const hayResaltada = combo.abierto && combo.resaltada >= 0;

  return (
    <div
      className="combobox"
      data-abierto={combo.abierto}
      onBlur={(evento) => alSalir(evento, combo.cerrar)}
    >
      <input
        id={id}
        className="input combobox-entrada"
        type="text"
        role="combobox"
        autoComplete="off"
        disabled={props.deshabilitado}
        aria-label={etiqueta}
        aria-expanded={combo.abierto}
        aria-controls={idLista}
        aria-autocomplete="list"
        aria-activedescendant={hayResaltada ? `${idLista}-${combo.resaltada}` : undefined}
        aria-describedby={`${id}-error`}
        aria-invalid={props.invalido || undefined}
        placeholder={placeholder}
        value={combo.textoMostrado}
        onClick={combo.abrir}
        onChange={(evento) => combo.escribir(evento.target.value)}
        onKeyDown={combo.alTocarTecla}
      />
      <span className="combobox-flecha" aria-hidden="true">
        <Icon name="down" />
      </span>
      {name && <input type="hidden" name={name} value={combo.elegida} required={requerido} />}
      {combo.abierto && <ListaDeOpciones idLista={idLista} combo={combo} />}
    </div>
  );
}

const alSalir = (evento: React.FocusEvent<HTMLElement>, cerrar: () => void) => {
  if (!evento.currentTarget.contains(evento.relatedTarget)) cerrar();
};

function ListaDeOpciones({
  idLista,
  combo,
}: {
  idLista: string;
  combo: ReturnType<typeof useComboboxDeVinculo>;
}) {
  return (
    <ul id={idLista} role="listbox" className="combobox-lista">
      {combo.visibles.map((opcion, posicion) => (
        <li
          key={opcion.id}
          id={`${idLista}-${posicion}`}
          role="option"
          aria-selected={opcion.id === combo.elegida}
          className={posicion === combo.resaltada ? 'combobox-opcion resaltada' : 'combobox-opcion'}
          onMouseDown={(evento) => evento.preventDefault()}
          onClick={() => combo.elegir(opcion.id)}
        >
          {opcion.texto}
        </li>
      ))}
      {!combo.visibles.length && <li className="combobox-vacio">No encontramos nada con eso</li>}
    </ul>
  );
}
