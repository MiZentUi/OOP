package infrastructure;

import models.orders.Order;

public interface OrderRepository {

    /**
     * Сохранение заказа в "базу данных"
     * 
     * @param order
     * @param total
     * @throws InterruptedException
     */
    void saveOrder(Order order, double total) throws InterruptedException;
}
