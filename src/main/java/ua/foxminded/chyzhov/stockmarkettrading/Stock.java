package ua.foxminded.chyzhov.stockmarkettrading;

import lombok.Getter;

import java.util.concurrent.atomic.AtomicInteger;

@Getter
public class Stock {

    private final String name;
    private final AtomicInteger price;

    public Stock(String name, int price) {
        this.name = name;
        this.price = new AtomicInteger(price);
    }

    public double getPriceInDollars() {
        return (double) price.get() / 100;
    }

    public void updatePrice(int change) {
        int currentPrice;
        int newPrice;

        do {
            currentPrice = price.get();
            newPrice = currentPrice + change;

            if (newPrice < 100) {
                newPrice = 100;
            }
        } while (!price.compareAndSet(currentPrice, newPrice));
    }

}
