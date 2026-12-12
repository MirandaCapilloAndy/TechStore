import { useCallback, useEffect, useState } from "react";
import { errorMessage } from "../data/api";
import { fetchAllOrders, fetchMyOrders, type Order } from "../data/orders";

/**
 * Carga los pedidos desde la API.
 * "mine" = pedidos del cliente actual, "all" = todos (administrador).
 */
export function useOrders(scope: "mine" | "all") {
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const reload = useCallback(async () => {
    try {
      setOrders(await (scope === "all" ? fetchAllOrders() : fetchMyOrders()));
      setError("");
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setLoading(false);
    }
  }, [scope]);

  useEffect(() => {
    let alive = true;

    (scope === "all" ? fetchAllOrders() : fetchMyOrders())
      .then((list) => {
        if (alive) setOrders(list);
      })
      .catch((e) => {
        if (alive) setError(errorMessage(e));
      })
      .finally(() => {
        if (alive) setLoading(false);
      });

    return () => {
      alive = false;
    };
  }, [scope]);

  return { orders, loading, error, reload };
}
