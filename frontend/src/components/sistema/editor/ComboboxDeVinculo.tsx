import type { OpcionDeCombobox } from '@/hooks/useComboboxDeVinculo';
import { ComboboxBuscable } from './ComboboxBuscable';
import type { ControlProps } from './tiposDeControl';

type Props = ControlProps & { opciones: OpcionDeCombobox[]; ayuda: string };

// El combobox de un campo vinculado: lee y escribe el valor del campo.
export function ComboboxDeVinculo({ campo, valor, onCambio, ayuda, ...props }: Props) {
  return (
    <ComboboxBuscable
      id={props.id}
      name={props.name}
      etiqueta={props.etiqueta}
      invalido={props.invalido}
      opciones={props.opciones}
      elegida={valor == null ? '' : String(valor)}
      alElegir={onCambio}
      placeholder={ayuda}
      requerido={campo.required}
    />
  );
}
