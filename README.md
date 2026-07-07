# Stock Market Trading Application

A real-time stock market simulation built with plain Java — no frameworks — focused entirely on practicing safe concurrent programming.

## Why this project

Most of the other portfolio projects lean on Spring for structure. This one deliberately strips that away to focus on a single hard problem: multiple stocks changing price concurrently on independent threads, while a broker thread reads that shared state and reacts to it — without race conditions or stale reads. It's a small, focused exercise in Java's concurrency primitives rather than a business application.

## How It Works

- Each `Stock` has a price that fluctuates continuously
- `StockMarket` owns the collection of stocks and runs their price updates concurrently, each on its own thread
- `Broker` runs on a separate thread, observing market state and executing simulated buy/sell trades based on price movement
- `StockMarketSimulation` wires everything together and starts the simulation

The core challenge is coordinating concurrent reads (broker) and writes (price updates) to shared stock state safely — the kind of problem that comes up constantly in real backend systems (caches, in-memory counters, connection pools) but is easy to get subtly wrong.

## Tech Stack

| Category | Technology |
|---|---|
| Language | Java |
| Build Tool | Maven |
| Concurrency | Java multithreading (`Thread`/concurrent utilities) |
| Boilerplate | Lombok |

## Core Classes

| Class | Responsibility |
|---|---|
| `StockMarketSimulation` | Entry point; wires up and starts the simulation |
| `StockMarket` | Owns the stock collection; coordinates concurrent price updates |
| `Stock` | An individual stock with a continuously fluctuating price |
| `Broker` | Reads market state and executes simulated trades based on price movement |

## Running Locally

```bash
git clone https://github.com/chizhiks/stock_market_trading.git
cd stock_market_trading
mvn clean install
mvn exec:java -Dexec.mainClass="ua.foxminded.chyzhov.stockmarkettrading.StockMarketSimulation"
```

## Author

Andrii Chyzhov
