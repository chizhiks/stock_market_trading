package ua.foxminded.chyzhov.stockmarkettrading;

import lombok.Getter;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

@Getter
public class StockMarket {

    private final AtomicReference<Double> index;
    private final List<Stock> stocks;
    private final ExecutorService executor;
    private final double indexThreshold;
    private final AtomicBoolean isMarketCrashed;
    private final ReentrantLock indexLock;
    private final Random eventRandom;

    public StockMarket(int threadPoolSize, double indexThreshold) {
        this.index = new AtomicReference<Double>(1000.0);
        this.stocks = new CopyOnWriteArrayList<Stock>();
        this.executor = Executors.newFixedThreadPool(threadPoolSize);
        this.indexThreshold = indexThreshold;
        this.isMarketCrashed = new AtomicBoolean(false);
        this.indexLock = new ReentrantLock();
        this.eventRandom = new Random();
    }

    public void addStock(Stock stock) {
        stocks.add(stock);
    }

    public void updateIndex() {
        if (stocks.isEmpty()) {
            return;
        }

        indexLock.lock();
        try {
            int totalPrice = 0;
            for (Stock stock : stocks) {
                totalPrice += stock.getPrice().get();
            }
            double newIndex = (double) totalPrice / stocks.size() / 100;

            if(eventRandom.nextDouble() < 0.05) {
                newIndex *= 0.95;
                System.out.println("External event: Negative news! Index dropped by 5%");
            } else if(eventRandom.nextDouble() < 0.05) {
                newIndex *= 1.05;
                System.out.println("External event: Positive news! Index increased by 5%");
            }

            index.set(newIndex);

            System.out.println("Current index: " + String.format("%.2f", newIndex));

            if (newIndex < indexThreshold && !isMarketCrashed.get()) {
                isMarketCrashed.set(true);
                System.out.println("\nMarket crashed: The index fell below " + indexThreshold);
            }
        } finally {
            indexLock.unlock();
        }
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }
}
