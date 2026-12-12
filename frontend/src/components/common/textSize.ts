/* Hasta 200 %: el criterio de baja visión exige ampliar sin romper la página */
export const SIZES = [100, 125, 150, 175, 200] as const;
export const STORAGE_KEY = "techstore-text-size";
export const CONTRAST_KEY = "techstore-high-contrast";

export function readStored(): number {
  try {
    const value = Number(localStorage.getItem(STORAGE_KEY));
    return (SIZES as readonly number[]).includes(value) ? value : 100;
  } catch {
    return 100;
  }
}

export function readContrast(): boolean {
  try {
    const saved = localStorage.getItem(CONTRAST_KEY);
    if (saved !== null) return saved === "1";
  } catch {
    /* sin almacenamiento: se usa la preferencia del sistema */
  }
  return window.matchMedia?.("(prefers-contrast: more)").matches ?? false;
}

export function applyContrast(on: boolean) {
  document.documentElement.dataset.contrast = on ? "high" : "normal";
}

/* Aplica las preferencias guardadas al iniciar la app (tienda y panel admin) */
export function applyTextSize(size: number) {
  document.documentElement.style.fontSize = `${size}%`;
  document.documentElement.dataset.textSize = String(size);
}

export function applyStoredTextSize() {
  applyTextSize(readStored());
  applyContrast(readContrast());
}
