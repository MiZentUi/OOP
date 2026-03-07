package models.cards;

public class GoldCard implements DiscountCard {

    @Override
    public double getDiscount() {
        return 0.15;
    }
}
