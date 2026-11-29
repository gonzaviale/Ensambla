import { pesos } from '@/lib/sistema/alertas';
import { EN_LINEA } from '@/lib/sistema/zona';

type Props = {
  minimo: number;
  promedio: number;
  maximo: number;
  /** Tu precio, si tenés el producto: se marca sobre el rango. */
  mio?: number;
};

// El rango de precios de la zona en una barra: mínimo, promedio y máximo, y el tuyo si lo tenés.
// La barra se pinta con los mismos tramos que la etiqueta de tu precio: más barato, en línea y más caro.
export function RangoDePrecios({ minimo, promedio, maximo, mio }: Props) {
  const enLineaDesde = promedio * EN_LINEA.desde;
  const enLineaHasta = promedio * EN_LINEA.hasta;
  // La barra se extiende un poco para que tu precio entre aunque esté fuera del rango de la zona.
  const desde = Math.min(minimo, mio ?? minimo);
  const hasta = Math.max(maximo, mio ?? maximo);
  const margen = (hasta - desde) * 0.08 || 1;
  const inicio = desde - margen;
  const largo = hasta + margen - inicio;
  const porcentaje = (valor: number) =>
    Math.max(0, Math.min(100, ((valor - inicio) / largo) * 100));
  const lugar = (valor: number) => `${porcentaje(valor)}%`;
  const corteBajo = porcentaje(enLineaDesde);
  const corteAlto = porcentaje(enLineaHasta);
  const lugarMinimo = porcentaje(minimo);
  const lugarPromedio = porcentaje(promedio);
  const lugarMaximo = porcentaje(maximo);
  const etiquetas = lugaresDeEtiquetas([lugarMinimo, lugarPromedio, lugarMaximo]);
  const promedioArriba = Math.abs(etiquetas[1] - lugarPromedio) > TOLERANCIA;
  const [bajoMinimo, bajoMaximo] = promedioArriba
    ? lugaresSinPromedio(lugarMinimo, lugarMaximo)
    : [etiquetas[0], etiquetas[2]];
  const lugarDelMinimo = promedioArriba ? lugarMinimo : bajoMinimo;

  return (
    <div
      className={promedioArriba ? 'zona-rango promedio-arriba' : 'zona-rango'}
      role="img"
      aria-label={`De ${pesos(minimo)} a ${pesos(maximo)}, promedio ${pesos(promedio)}. En línea entre ${pesos(enLineaDesde)} y ${pesos(enLineaHasta)}${mio ? `, tu precio ${pesos(mio)}` : ''}`}
      style={{
        background: `linear-gradient(to right, var(--blue) 0 ${corteBajo}%, var(--yellow) ${corteBajo}% ${corteAlto}%, var(--coral) ${corteAlto}% 100%)`,
      }}
    >
      <span className="minimo" style={{ left: `${lugarDelMinimo}%` }}>
        {pesos(minimo)}
      </span>
      <i style={{ left: lugar(promedio) }} />
      <span
        className="promedio"
        style={{ left: `${promedioArriba ? lugarPromedio : etiquetas[1]}%` }}
      >
        {pesos(promedio)}
        <small>promedio</small>
      </span>
      <span style={{ left: `${bajoMaximo}%` }}>{pesos(maximo)}</span>
      {mio ? <i className="mio" style={{ left: lugar(mio) }} /> : null}
    </div>
  );
}

// Lo más cerca que pueden quedar dos etiquetas, en % de la barra, para que los números no se pisen.
const SEPARACION_MINIMA = 12;
const BORDE_MINIMO = 5;

type TresLugares = [minimo: number, promedio: number, maximo: number];

// Las etiquetas siguen a sus marcas, pero se abren entre sí cuando la zona queda muy apretada en la barra.
function lugaresDeEtiquetas([minimo, promedio, maximo]: TresLugares): TresLugares {
  const primera = Math.max(minimo, BORDE_MINIMO);
  const segunda = Math.max(promedio, primera + SEPARACION_MINIMA);
  const tercera = Math.max(maximo, segunda + SEPARACION_MINIMA);
  const sobra = Math.max(0, tercera - (100 - BORDE_MINIMO));
  return [primera - sobra, segunda - sobra, tercera - sobra];
}

// Cuánto puede alejarse la etiqueta de su marca antes de pasarla arriba de la barra, donde no se mezcla con los demás números.
const TOLERANCIA = 1.5;

function lugaresSinPromedio(minimo: number, maximo: number): [number, number] {
  const primera = Math.max(minimo, BORDE_MINIMO);
  const segunda = Math.max(maximo, primera + SEPARACION_MINIMA);
  const sobra = Math.max(0, segunda - (100 - BORDE_MINIMO));
  return [primera - sobra, segunda - sobra];
}
