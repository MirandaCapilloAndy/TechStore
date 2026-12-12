import { useEffect, useState, type ReactNode } from "react";
import { useLocation } from "react-router-dom";
import { errorMessage } from "../../data/api";
import { loadProducts } from "../../data/products";

/**
 * Carga el catálogo desde el servidor antes de mostrar la tienda y lo
 * actualiza en cada cambio de página para que el stock sea reciente.
 */
export default function DataGate({ children }: { children: ReactNode }) {
  const [ready, setReady] = useState(false);
  const [error, setError] = useState("");
  const [attempt, setAttempt] = useState(0);
  const { pathname } = useLocation();

  useEffect(() => {
    let alive = true;

    loadProducts()
      .then(() => {
        if (!alive) return;
        setError("");
        setReady(true);
      })
      .catch((e) => {
        if (alive && !ready) setError(errorMessage(e));
      });

    return () => {
      alive = false;
    };
    // `ready` no debe relanzar la carga
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [pathname, attempt]);

  if (ready) return <>{children}</>;

  if (error) {
    return (
      <main role="alert" style={{ maxWidth: 520, margin: "4rem auto", padding: "0 1rem" }}>
        <h1>No pudimos cargar la tienda</h1>
        <p>{error}</p>
        <button
          type="button"
          className="btn-primary"
          onClick={() => {
            setError("");
            setAttempt((n) => n + 1);
          }}
        >
          Reintentar
        </button>
      </main>
    );
  }

  return (
    <main role="status" style={{ maxWidth: 520, margin: "4rem auto", padding: "0 1rem" }}>
      <p>Cargando TechStore…</p>
    </main>
  );
}
