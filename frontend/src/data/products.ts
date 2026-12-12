/**
 * TECHSTORE
 * Catálogo de productos.
 *
 * Los datos vienen de la API (Spring Boot). El arreglo `products` funciona
 * como caché en memoria: se llena con loadProducts() y se puede leer de forma
 * síncrona. Los componentes que lo muestran usan useProducts() para
 * actualizarse cuando cambia.
 */

import { useMemo, useSyncExternalStore } from "react";
import { api } from "./api";

// ============================================
// CATEGORÍAS
// ============================================

export type Category =
  | "Laptops"
  | "Desktops"
  | "Monitores"
  | "Teclados"
  | "Mouse"
  | "Auriculares"
  | "Almacenamiento"
  | "Redes"
  | "Impresoras"
  | "Accesorios";

// ============================================
// MODELO DE PRODUCTO
// ============================================

export interface Product {
  id: number;
  /** Código generado por el servidor. Ejemplo: LAP-0001 */
  sku?: string;
  name: string;
  brand: string;
  category: Category;
  price: number;
  originalPrice: number;
  stock: number;
  description: string;
  image: string;
  rating: number;
  reviews: number;
}

/** Datos que el administrador envía al crear o editar un producto. */
export type ProductInput = Pick<
  Product,
  | "name"
  | "brand"
  | "category"
  | "price"
  | "originalPrice"
  | "stock"
  | "description"
  | "image"
>;

// ============================================
// CACHÉ EN MEMORIA Y SUSCRIPCIÓN
// ============================================

export const products: Product[] = [];

let version = 0;
const listeners = new Set<() => void>();

function notify() {
  version += 1;
  listeners.forEach((listener) => listener());
}

function subscribe(listener: () => void) {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

/** Devuelve el catálogo y vuelve a renderizar el componente si cambia. */
export function useProducts(): Product[] {
  const current = useSyncExternalStore(subscribe, () => version);
  // Copia nueva en cada versión: así useMemo y useEffect detectan el cambio
  // eslint-disable-next-line react-hooks/exhaustive-deps
  return useMemo(() => [...products], [current]);
}

// ============================================
// API
// ============================================

/** Descarga el catálogo y actualiza la caché. */
export async function loadProducts(): Promise<Product[]> {
  const list = await api<Product[]>("GET", "/api/products");
  products.splice(0, products.length, ...list);
  notify();
  return products;
}

export const fetchProducts = () => api<Product[]>("GET", "/api/products");

export const createProduct = (data: ProductInput) =>
  api<Product>("POST", "/api/products", data);

export const updateProduct = (id: number, data: ProductInput) =>
  api<Product>("PUT", `/api/products/${id}`, data);

/** El servidor oculta el producto; los pedidos anteriores se conservan. */
export const deleteProduct = (id: number) =>
  api<void>("DELETE", `/api/products/${id}`);

// ============================================
// FUNCIONES AUXILIARES
// ============================================

/**
 * Formatea un precio en soles peruanos.
 *
 * Ejemplo:
 * money(6269.97) -> S/ 6,269.97
 */
export const money = (amount: number): string => {
  return new Intl.NumberFormat("es-PE", {
    style: "currency",
    currency: "PEN",
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(amount);
};

/**
 * Busca un producto por su ID.
 */
export const getProductById = (
  id: number
): Product | undefined => {
  return products.find((product) => product.id === id);
};

/**
 * Devuelve todos los productos de una categoría.
 */
export const getProductsByCategory = (
  category: Category
): Product[] => {
  return products.filter(
    (product) => product.category === category
  );
};

/**
 * Devuelve productos que tienen stock disponible.
 */
export const getAvailableProducts = (): Product[] => {
  return products.filter((product) => product.stock > 0);
};

/**
 * Devuelve productos con stock bajo.
 */
export const getLowStockProducts = (
  limit: number = 5
): Product[] => {
  return products.filter(
    (product) =>
      product.stock > 0 && product.stock <= limit
  );
};

/**
 * Obtiene las marcas disponibles.
 */
export const getBrands = (): string[] => {
  return [...new Set(products.map((p) => p.brand))].sort();
};

/**
 * Calcula el porcentaje de descuento.
 */
export const getDiscountPercentage = (
  product: Product
): number => {
  if (product.originalPrice <= 0) {
    return 0;
  }

  const discount =
    ((product.originalPrice - product.price) /
      product.originalPrice) *
    100;

  return Math.max(0, Math.round(discount));
};

// ============================================
// ADMINISTRACIÓN DEL CATÁLOGO
// ============================================

export const CATEGORY_LIST: Category[] = [
  "Laptops",
  "Desktops",
  "Monitores",
  "Teclados",
  "Mouse",
  "Auriculares",
  "Almacenamiento",
  "Redes",
  "Impresoras",
  "Accesorios",
];

const CATEGORY_PREFIX: Record<Category, string> = {
  Laptops: "LAP",
  Desktops: "DES",
  Monitores: "MON",
  Teclados: "TEC",
  Mouse: "MOU",
  Auriculares: "AUR",
  Almacenamiento: "ALM",
  Redes: "RED",
  Impresoras: "IMP",
  Accesorios: "ACC",
};

/** Código del producto. Usa el del servidor y, si falta, lo calcula. */
export const productCode = (product: Product): string =>
  product.sku ??
  `${CATEGORY_PREFIX[product.category]}-${String(product.id).padStart(4, "0")}`;

/** Siguiente identificador estimado (solo para la vista previa del código). */
export const nextProductId = (): number =>
  products.reduce((max, p) => Math.max(max, p.id), 0) + 1;
