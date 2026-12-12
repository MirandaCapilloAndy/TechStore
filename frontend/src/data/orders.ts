import { api } from "./api";
import { money, type Product } from "./products";

export type OrderStatus =
  | "RECEIVED"
  | "PAID"
  | "PREPARING"
  | "SHIPPED"
  | "NEARBY"
  | "DELIVERED"
  | "CANCELLED";

export const ORDER_FLOW: OrderStatus[] = [
  "RECEIVED",
  "PAID",
  "PREPARING",
  "SHIPPED",
  "NEARBY",
  "DELIVERED",
];

export const STATUS_LABEL: Record<OrderStatus, string> = {
  RECEIVED: "Pedido recibido",
  PAID: "Pago confirmado",
  PREPARING: "En preparación",
  SHIPPED: "Enviado",
  NEARBY: "Cerca de ti",
  DELIVERED: "Entregado",
  CANCELLED: "Cancelado",
};

export const STATUS_HELP: Record<OrderStatus, string> = {
  RECEIVED: "Registramos tu pedido y estamos validando los datos.",
  PAID: "Confirmamos tu pago. Pronto empezaremos a prepararlo.",
  PREPARING: "Estamos empaquetando tus productos.",
  SHIPPED: "Tu pedido salió de nuestro almacén.",
  NEARBY: "Tu pedido está cerca de tu dirección. Mantente atento a la entrega.",
  DELIVERED: "Tu pedido fue entregado.",
  CANCELLED: "Este pedido fue cancelado.",
};

export type OrderItem = {
  productId: number;
  name: string;
  quantity: number;
  price: number;
};

export type Order = {
  id: string;
  number: string;
  customerEmail: string;
  customerName: string;
  address: string;
  createdAt: string;
  status: OrderStatus;
  items: OrderItem[];
  total: number;
};

/* Mismo formato de precio que el catálogo */
export const formatPrice = money;

/* El servidor envía el id como número; en la interfaz se usa como texto */
type OrderResponse = Omit<Order, "id"> & { id: number };

const toOrder = (o: OrderResponse): Order => ({ ...o, id: String(o.id) });

/** Pedidos del cliente con sesión iniciada, del más reciente al más antiguo. */
export async function fetchMyOrders(): Promise<Order[]> {
  const list = await api<OrderResponse[]>("GET", "/api/orders/mine");
  return list.map(toOrder);
}

/** Todos los pedidos (solo administrador). */
export async function fetchAllOrders(): Promise<Order[]> {
  const list = await api<OrderResponse[]>("GET", "/api/orders");
  return list.map(toOrder);
}

/** Cambia el estado de un pedido. Cancelar devuelve el stock en el servidor. */
export async function updateOrderStatus(
  id: string,
  status: OrderStatus
): Promise<Order> {
  return toOrder(
    await api<OrderResponse>("PATCH", `/api/orders/${id}/status`, { status })
  );
}

/** El servidor valida el stock, descuenta las unidades y registra la venta. */
export async function createOrder(data: {
  shippingAddress: string;
  items: { productId: number; quantity: number }[];
}): Promise<Order> {
  return toOrder(await api<OrderResponse>("POST", "/api/orders", data));
}

export function getOrderTotal(items: OrderItem[]) {
  return items.reduce((sum, it) => sum + it.price * it.quantity, 0);
}

/* Convierte los productos del carrito en las líneas que pide el servidor */
export function orderLinesFromCart(
  cart: { product: Product; qty: number }[]
): { productId: number; quantity: number }[] {
  return cart.map(({ product, qty }) => ({
    productId: product.id,
    quantity: qty,
  }));
}
