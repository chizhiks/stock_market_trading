package ua.foxminded.chyzhov.stockmarkettrading;

import java.util.concurrent.CountDownLatch;

public class StockMarketSimulation {
    public static void main(String[] args) {
        System.out.println("=== STOCK MARKET SIMULATION ===\n");

        int numberOfBrokers = 5;
        double indexThreshold = 50.0;

        StockMarket market = new StockMarket(numberOfBrokers, indexThreshold);

        market.addStock(new Stock("Apple", 24925));
        market.addStock(new Stock("Tesla", 43200));
        market.addStock(new Stock("Google", 25063));
        market.addStock(new Stock("Meta", 71650));
        market.addStock(new Stock("Microsoft", 51280));

        System.out.println("Stocks created:");
        for (Stock stock : market.getStocks()) {
            System.out.println("\t- " + stock.getName() + ": $" + stock.getPriceInDollars());
        }

        System.out.println("\nThe start of trading...\n");

        CountDownLatch latch = new CountDownLatch(numberOfBrokers);

        for (int i = 0; i < numberOfBrokers; i++) {
            Broker broker = new Broker("Broker-" + i, market, 100, latch);
            market.getExecutor().execute(broker);
        }

        try {
            latch.await();
            System.out.println("\nAll brokers have completed work");
        } catch (InterruptedException e) {
            System.out.println("\nExpectation error: " + e.getMessage());
        }

        System.out.println("\n=== FINAL STAGE ===");
        System.out.println("\nStock prices:");
        for (Stock stock : market.getStocks()) {
            System.out.println("\t- " + stock.getName() + ": $" + stock.getPriceInDollars());
        }

        market.shutdown();
        System.out.println("\nSimulation completed.");
    }
}
