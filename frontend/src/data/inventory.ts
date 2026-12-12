import { api } from "./api";

/* ---------- Estado del stock ---------- */

export const LOW_STOCK = 5;

export type StockKey = "ok" | "low" | "out";

export function stockState(stock: number): { key: StockKey; label: string } {
  if (stock <= 0) return { key: "out", label: "Agotado" };
  if (stock <= LOW_STOCK) return { key: "low", label: "Stock bajo" };
  return { key: "ok", label: "Disponible" };
}

/* ---------- Historial de movimientos ---------- */

export type MovementType =
  | "INITIAL"
  | "SALE"
  | "RESTOCK"
  | "ADJUSTMENT"
  | "CANCELLATION";

export const MOVEMENT_LABEL: Record<MovementType, string> = {
  INITIAL: "Stock inicial",
  SALE: "Venta",
  RESTOCK: "Reposición",
  ADJUSTMENT: "Corrección",
  CANCELLATION: "Devolución por cancelación",
};

export type StockMovement = {
  id: number;
  productId: number;
  productName: string;
  type: MovementType;
  /* Positivo = entra al inventario, negativo = sale */
  quantity: number;
  before: number;
  after: number;
  note: string;
  by: string;
  createdAt: string;
};

/* Del más reciente al más antiguo (solo administrador) */
export const fetchMovements = (limit = 300) =>
  api<StockMovement[]>("GET", `/api/inventory/movements?limit=${limit}`);

/* Repone o corrige el stock. El servidor valida que no quede en negativo. */
export const adjustStock = (data: {
  productId: number;
  delta: number;
  type?: "RESTOCK" | "ADJUSTMENT";
  note?: string;
}) => api<StockMovement>("POST", "/api/inventory/adjust", data);
