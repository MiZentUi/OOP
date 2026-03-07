package infrastructure;

import java.util.HashMap;
import java.util.Map;

import models.orders.Order;

public class LocalCacheService implements CacheService {
    private Map<String, Order> orders;

    public LocalCacheService() {
        orders = new HashMap<>();
    }

    @Override
    public boolean add(Order order) {
        if (orders.containsKey(order.getId())) {
            return false;
        }
        orders.put(order.getId(), order);
        return true;
    }

    @Override
    public Order find(String orderId) {
        return orders.get(orderId);
    }

    @Override
    public void clear() {
        orders.clear();
    }
}
