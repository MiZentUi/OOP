package models.orders;

import java.util.List;

import models.Address;
import models.Item;
import models.cards.DiscountCard;

public class PremiumOrder extends Order {

    public PremiumOrder(String id, List<Item> items, String clientEmail, Address destination, DiscountCard card) {
        super(id, items, clientEmail, destination, card);
    }

    @Override
    public double getTax() {
        return 0.9 * 1.2;
    }
}
