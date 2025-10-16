package ua.foxminded.chyzhov.stockmarkettrading;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;

public class Broker implements Runnable {

    private final String name;
    private final StockMarket stockMarket;
    private final int transactionsCount;
    private final Random random;
    private final CountDownLatch latch;
    private int balance = 100_000_00; //$100,000
    private final List<String> tradeHistory = new CopyOnWriteArrayList<>();

    public Broker(String name, StockMarket stockMarket, int transactionsCount, CountDownLatch latch) {
        this.name = name;
        this.stockMarket = stockMarket;
        this.transactionsCount = transactionsCount;
        this.random = new Random();
        this.latch = latch;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < transactionsCount; i++) {
                if (stockMarket.getIsMarketCrashed().get()) {
                    System.out.println(name + ": stock market is crashed, completing work...");
                    break;
                }

                List<Stock> stocks = stockMarket.getStocks();

                if(stocks.isEmpty()) {
                    continue;
                }

                Stock stock = stocks.get(random.nextInt(stocks.size()));

                boolean isBuy = random.nextBoolean();

                if(isBuy) {
                    buyStock(stock);
                } else {
                    sellStock(stock);
                }

                stockMarket.updateIndex();

                Thread.sleep(random.nextInt(500) + 200);
            }
        } catch (InterruptedException e) {
            System.err.printf("[%s] thread interrupted\n", name);
        } finally {
            latch.countDown();
            System.out.printf("[%s] completed work.\n", name);
        }
    }

    private void buyStock(Stock stock) {
        int priceChange = random.nextInt(500) + 100;
        int price = stock.getPrice().get();

        if(balance >= price) {
            balance -= price;
            double priceInDollars = stock.getPriceInDollars();

            stock.updatePrice(priceChange);

            String trade = String.format("BOUGHT %s at $%.2f", stock.getName(), priceInDollars);
            tradeHistory.add(trade);
            double newPrice = stock.getPriceInDollars();
            System.out.printf("[%s] BOUGHT %s | $%.2f -> $%.2f (+$%.2f)\n", name, stock.getName(), priceInDollars, newPrice, (newPrice - priceInDollars));
        }

    }

    private void sellStock(Stock stock) {
        int priceChange = -(random.nextInt(500) + 100);
        int price = stock.getPrice().get();

        balance += price;
        double priceInDollars = stock.getPriceInDollars();

        stock.updatePrice(priceChange);

        String trade = String.format("SELL %s at $%.2f", stock.getName(), priceInDollars);
        tradeHistory.add(trade);
        double newPrice = stock.getPriceInDollars();
        System.out.printf("[%s] SOLD %s | $%.2f -> $%.2f (-$%.2f)\n", name, stock.getName(), priceInDollars, newPrice, (priceInDollars - newPrice));
    }
}
