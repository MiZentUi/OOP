package infrastructure;

import models.orders.Order;

public interface CacheService {
    boolean add(Order order);

    Order find(String orderId);

    void clear();
}
