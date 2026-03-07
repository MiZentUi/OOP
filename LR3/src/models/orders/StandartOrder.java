package models.orders;

import java.util.List;

import models.Address;
import models.Item;
import models.cards.DiscountCard;

public class StandartOrder extends Order {

    public StandartOrder(String id, List<Item> items, String clientEmail, Address destination, DiscountCard card) {
        super(id, items, clientEmail, destination, card);
    }

    @Override
    public double getTax() {
        return 1.2;
    }
}
