package models.cards;

public class SilverCard implements DiscountCard {

    @Override
    public double getDiscount() {
        return 0.1;
    }
}
