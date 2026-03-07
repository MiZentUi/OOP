package models.orders;

import java.util.List;

import models.Address;
import models.Item;
import models.cards.DiscountCard;

public class InternationalOrder extends Order {

    public InternationalOrder(String id, List<Item> items, String clientEmail, Address destination, DiscountCard card) {
        super(id, items, clientEmail, destination, card);
    }

    @Override
    public double getTax() {
        if (destination.getCity() == "Nowhere") {
            throw new RuntimeException("cannot ship to Nowhere");
        }
        return 1.5;
    }
}
