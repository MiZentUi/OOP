package models.orders;

import java.util.List;

import models.Address;
import models.Item;
import models.cards.DiscountCard;

/**
 * Order - заказ
 */
public abstract class Order {
    private String id;
    protected List<Item> items;
    protected String clientEmail;
    protected Address destination;
    protected DiscountCard card;

    public Order(String id, List<Item> items, String clientEmail, Address destination, DiscountCard card) {
        this.id = id;
        this.items = items;
        this.clientEmail = clientEmail;
        this.destination = destination;
        this.card = card;
    }

    public String getId() {
        return id;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public Address getDestination() {
        return destination;
    }

    public void setDestination(Address destination) {
        this.destination = destination;
    }

    public DiscountCard getCard() {
        return card;
    }

    public void setCard(DiscountCard card) {
        this.card = card;
    }

    public abstract double getTax();
}
