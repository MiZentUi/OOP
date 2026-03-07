package models.orders;

import java.util.List;

import models.Address;
import models.Item;
import models.cards.DiscountCard;

public class BudgetOrder extends Order {

    public BudgetOrder(String id, List<Item> items, String clientEmail, Address destination, DiscountCard card) {
        super(id, items, clientEmail, destination, card);
    }

    @Override
    public double getTax() {
        if (items.size() > 3) {
            throw new RuntimeException("Budget orders cannot have more than 3 items. Skipping.");
        }
        return 1;
    }
}
