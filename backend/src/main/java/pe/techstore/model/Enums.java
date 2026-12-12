package pe.techstore.model;

public final class Enums {
    private Enums() {}

    public enum Role { CLIENT, ADMIN }

    public enum OrderStatus {
        RECEIVED, PAID, PREPARING, SHIPPED, NEARBY, DELIVERED, CANCELLED
    }

    public enum MovementType { INITIAL, SALE, RESTOCK, ADJUSTMENT, CANCELLATION }
}
