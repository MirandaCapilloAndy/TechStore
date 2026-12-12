# Modelo de datos de TechStore

```mermaid
erDiagram
  USERS ||--o{ ADDRESSES : tiene
  USERS ||--o| CARTS : posee
  USERS ||--o{ ORDERS : realiza
  USERS ||--o{ REVIEWS : escribe
  USERS ||--o{ STOCK_MOVEMENTS : registra
  CATEGORIES ||--o{ PRODUCTS : clasifica
  BRANDS ||--o{ PRODUCTS : fabrica
  PRODUCTS ||--o{ CART_ITEMS : agregado_en
  PRODUCTS ||--o{ ORDER_ITEMS : vendido_en
  PRODUCTS ||--o{ REVIEWS : recibe
  PRODUCTS ||--o{ STOCK_MOVEMENTS : mueve
  CARTS ||--o{ CART_ITEMS : contiene
  ORDERS ||--|{ ORDER_ITEMS : detalla
  ORDERS ||--o{ ORDER_STATUS_HISTORY : historial
  ORDERS ||--o{ STOCK_MOVEMENTS : origina
  USERS {
    bigint id PK
    varchar name
    varchar last_name
    varchar email UK
    varchar password_hash
    varchar phone
    varchar company
    varchar role
    boolean active
    timestamp created_at
  }
  ADDRESSES {
    bigint id PK
    bigint user_id FK
    varchar street
    varchar district
    varchar city
    varchar reference
    boolean is_default
  }
  CATEGORIES {
    int id PK
    varchar name UK
    varchar code_prefix
  }
  BRANDS {
    int id PK
    varchar name UK
  }
  PRODUCTS {
    bigint id PK
    varchar sku UK
    varchar name
    int category_id FK
    int brand_id FK
    numeric price
    numeric original_price
    int stock
    text description
    varchar image_url
    boolean active
    timestamp created_at
  }
  CARTS {
    bigint id PK
    bigint user_id FK
    timestamp updated_at
  }
  CART_ITEMS {
    bigint id PK
    bigint cart_id FK
    bigint product_id FK
    int quantity
  }
  ORDERS {
    bigint id PK
    varchar order_number UK
    bigint user_id FK
    varchar customer_name
    varchar customer_email
    varchar shipping_address
    varchar status
    numeric total
    timestamp created_at
  }
  ORDER_ITEMS {
    bigint id PK
    bigint order_id FK
    bigint product_id FK
    varchar product_name
    int quantity
    numeric unit_price
  }
  ORDER_STATUS_HISTORY {
    bigint id PK
    bigint order_id FK
    varchar status
    bigint changed_by FK
    timestamp changed_at
  }
  STOCK_MOVEMENTS {
    bigint id PK
    bigint product_id FK
    bigint order_id FK
    bigint user_id FK
    varchar type
    int quantity
    int stock_before
    int stock_after
    varchar note
    timestamp created_at
  }
  REVIEWS {
    bigint id PK
    bigint product_id FK
    bigint user_id FK
    smallint rating
    text comment
    timestamp created_at
  }
```
