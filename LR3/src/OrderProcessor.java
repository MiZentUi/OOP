import java.util.List;

import infrastructure.CacheService;
import infrastructure.OrderRepository;
import infrastructure.notifier.Notifier;
import models.orders.Order;

/**
 * Основная бизнес-логика.
 */
public class OrderProcessor {
    private final OrderRepository repository;
    private final CacheService cache;
    private final List<Notifier> notifiers;

    public OrderProcessor(OrderRepository repository, CacheService cache, List<Notifier> notifier) {
        this.repository = repository;
        this.cache = cache;
        this.notifiers = notifier;
    }

    public void Process(Order order) {
        System.out.printf("--- Processing Order %s ---\n", order.getId());
        var orderItems = order.getItems();

        // 1. Логика валидации
        if (orderItems.isEmpty()) {
            throw new RuntimeException("order must have at least one item");
        }
        if (order.getDestination().getCity().isEmpty()) {
            throw new RuntimeException("destination city is required");
        }

        // 2. Логика расчета суммы
        double total = 0;
        for (var item : orderItems) {
            total += item.getPrice();
        }

        // 3. Логика скидок и налогов
        total *= order.getTax();
        total *= 1 - order.getCard().getDiscount();

        // 4. Логика сохранения
        if (!cache.add(order)) {
            System.out.println("Order already exists in database");
        } else {
            try {
                repository.saveOrder(order, total);
            } catch (Exception e) {
                System.err.println("database error: " + e.getMessage());
                throw new RuntimeException(e);
            }
        }

        // 5. Логика уведомлений
        var body = String.format("<h1>Your order %s is confirmed!</h1><p>Total: %.2f</p>", order.getId(), total);
        notifiers.forEach(n -> n.notify(order.getClientEmail(), "Order Confirmation", body));
    }
}
