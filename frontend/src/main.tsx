
import React from "react";
import ReactDOM from "react-dom/client";
import { BrowserRouter } from "react-router-dom";

import { AuthProvider } from "./context/AuthContext";
import { CartProvider } from "./context/CartContext";

import App from "./App";
import DataGate from "./components/common/DataGate";
import TextSizeControl from "./components/common/TextSizeControl";
import "./styles/style.css";
import { applyStoredTextSize } from "./components/common/textSize";

applyStoredTextSize();

ReactDOM.createRoot(
  document.getElementById("root")!
).render(
  <React.StrictMode>
    <BrowserRouter>
      <AuthProvider>
        <DataGate>
          <CartProvider>
            <App />
            <TextSizeControl />
          </CartProvider>
        </DataGate>
      </AuthProvider>
    </BrowserRouter>
  </React.StrictMode>
);
