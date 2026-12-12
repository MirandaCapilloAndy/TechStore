import { useEffect, useState } from "react";

import {
  CONTRAST_KEY,
  SIZES,
  STORAGE_KEY,
  applyContrast,
  applyTextSize,
  readContrast,
  readStored,
} from "./textSize";

function save(key: string, value: string) {
  try {
    localStorage.setItem(key, value);
  } catch {
    /* sin almacenamiento disponible: el cambio dura solo esta visita */
  }
}

export default function TextSizeControl() {
  const [size, setSize] = useState<number>(readStored);
  const [contrast, setContrast] = useState<boolean>(readContrast);

  useEffect(() => {
    applyTextSize(size);
    save(STORAGE_KEY, String(size));
  }, [size]);

  useEffect(() => {
    applyContrast(contrast);
    save(CONTRAST_KEY, contrast ? "1" : "0");
  }, [contrast]);

  const index = SIZES.indexOf(size as (typeof SIZES)[number]);
  const smaller = () => setSize(SIZES[Math.max(0, index - 1)]);
  const larger = () => setSize(SIZES[Math.min(SIZES.length - 1, index + 1)]);

  return (
    <div className="text-size a11y-float" role="group" aria-label="Opciones de accesibilidad">
      <button
        type="button"
        className="btn-secondary"
        onClick={smaller}
        disabled={index === 0}
        aria-label="Reducir tamaño del texto"
      >
        <span aria-hidden="true">A−</span>
      </button>

      <span className="a11y-level" aria-hidden="true">
        {size}%
      </span>

      <button
        type="button"
        className="btn-secondary"
        onClick={larger}
        disabled={index === SIZES.length - 1}
        aria-label="Aumentar tamaño del texto"
      >
        <span aria-hidden="true">A+</span>
      </button>

      <button
        type="button"
        className="btn-secondary contrast-toggle"
        onClick={() => setContrast((v) => !v)}
        aria-pressed={contrast}
        aria-label="Alto contraste"
      >
        <span aria-hidden="true">◐</span>
      </button>

      <span className="visually-hidden" role="status" aria-live="polite">
        Tamaño del texto al {size} por ciento. Alto contraste{" "}
        {contrast ? "activado" : "desactivado"}.
      </span>
    </div>
  );
}
