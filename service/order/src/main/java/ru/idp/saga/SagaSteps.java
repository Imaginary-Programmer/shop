package ru.idp.saga;

public final class SagaSteps {

    // Заказ сохранён
    public static final String ORDER_CREATED = "ORDER_CREATED";

    // Товар зарезервирован
    public static final String PRODUCT_RESERVED = "PRODUCT_RESERVED";

    // Уведомление отправлено, терминальный статус
    public static final String NOTIFY_SENT = "NOTIFY_SENT";

    // Компенсация: товар возвращён на склад
    public static final String PRODUCT_RELEASED = "PRODUCT_RELEASED";

    // Заказ отменён, терминальный статус
    public static final String CANCELLED = "CANCELLED";

    private SagaSteps() {
    }
}
