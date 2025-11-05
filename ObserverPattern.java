/**
 * 觀察者模式 - Java 實現
 * Observer Pattern Implementation in Java
 */

import java.util.ArrayList;
import java.util.List;

// 觀察者接口
interface Observer {
    /**
     * 當主題狀態改變時被調用
     * @param subject 主題對象
     */
    void update(Subject subject);
}

// 主題接口
interface Subject {
    /**
     * 註冊觀察者
     * @param observer 觀察者對象
     */
    void attach(Observer observer);

    /**
     * 移除觀察者
     * @param observer 觀察者對象
     */
    void detach(Observer observer);

    /**
     * 通知所有觀察者
     */
    void notifyObservers();
}

// 具體主題：股票
class Stock implements Subject {
    private String symbol;
    private double price;
    private List<Observer> observers;

    public Stock(String symbol, double initialPrice) {
        this.symbol = symbol;
        this.price = initialPrice;
        this.observers = new ArrayList<>();
    }

    @Override
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            System.out.println("✓ 已註冊觀察者: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void detach(Observer observer) {
        if (observers.remove(observer)) {
            System.out.println("✗ 已移除觀察者: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void notifyObservers() {
        System.out.println("\n📢 股票 " + symbol + " 正在通知所有觀察者...");
        for (Observer observer : observers) {
            observer.update(this);
        }
    }

    /**
     * 設置股票價格
     * @param newPrice 新價格
     */
    public void setPrice(double newPrice) {
        System.out.println("\n📈 股票 " + symbol + " 價格更新:");
        System.out.println("   舊價格: $" + String.format("%.2f", price));
        System.out.println("   新價格: $" + String.format("%.2f", newPrice));

        double change = newPrice - price;
        double changePercent = (change / price) * 100;
        System.out.println("   變化: " + (change >= 0 ? "+" : "") +
                         String.format("%.2f", change) +
                         " (" + (change >= 0 ? "+" : "") +
                         String.format("%.2f", changePercent) + "%)");

        this.price = newPrice;
        notifyObservers();
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }
}

// 具體觀察者：投資者
class Investor implements Observer {
    private String name;
    private double buyPrice;

    public Investor(String name, double buyPrice) {
        this.name = name;
        this.buyPrice = buyPrice;
    }

    @Override
    public void update(Subject subject) {
        if (subject instanceof Stock) {
            Stock stock = (Stock) subject;
            double currentPrice = stock.getPrice();
            double profit = currentPrice - buyPrice;
            double profitPercent = (profit / buyPrice) * 100;

            System.out.println("👤 [投資者] " + name + ":");
            System.out.println("   購入價: $" + String.format("%.2f", buyPrice));
            System.out.println("   當前價: $" + String.format("%.2f", currentPrice));
            System.out.println("   損益: " + (profit >= 0 ? "+" : "") +
                             String.format("%.2f", profit) +
                             " (" + (profit >= 0 ? "+" : "") +
                             String.format("%.2f", profitPercent) + "%)");

            if (profit > 0) {
                System.out.println("   狀態: ✅ 獲利中");
            } else if (profit < 0) {
                System.out.println("   狀態: ⚠️ 虧損中");
            } else {
                System.out.println("   狀態: ➖ 持平");
            }
        }
    }
}

// 具體觀察者：交易機器人
class TradingBot implements Observer {
    private String botId;
    private double upperThreshold;
    private double lowerThreshold;

    public TradingBot(String botId, double lowerThreshold, double upperThreshold) {
        this.botId = botId;
        this.lowerThreshold = lowerThreshold;
        this.upperThreshold = upperThreshold;
    }

    @Override
    public void update(Subject subject) {
        if (subject instanceof Stock) {
            Stock stock = (Stock) subject;
            double currentPrice = stock.getPrice();

            System.out.println("🤖 [交易機器人] " + botId + ":");
            System.out.println("   當前價格: $" + String.format("%.2f", currentPrice));
            System.out.println("   買入閾值: $" + String.format("%.2f", lowerThreshold));
            System.out.println("   賣出閾值: $" + String.format("%.2f", upperThreshold));

            if (currentPrice <= lowerThreshold) {
                System.out.println("   ⚡ 執行操作: 買入!");
            } else if (currentPrice >= upperThreshold) {
                System.out.println("   ⚡ 執行操作: 賣出!");
            } else {
                System.out.println("   💤 執行操作: 持有");
            }
        }
    }
}

// 具體觀察者：分析報告生成器
class AnalyticsReporter implements Observer {
    private List<Double> priceHistory;

    public AnalyticsReporter() {
        this.priceHistory = new ArrayList<>();
    }

    @Override
    public void update(Subject subject) {
        if (subject instanceof Stock) {
            Stock stock = (Stock) subject;
            double currentPrice = stock.getPrice();
            priceHistory.add(currentPrice);

            double average = priceHistory.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

            double max = priceHistory.stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.0);

            double min = priceHistory.stream()
                .mapToDouble(Double::doubleValue)
                .min()
                .orElse(0.0);

            System.out.println("📊 [分析報告]:");
            System.out.println("   數據點數: " + priceHistory.size());
            System.out.println("   平均價格: $" + String.format("%.2f", average));
            System.out.println("   最高價格: $" + String.format("%.2f", max));
            System.out.println("   最低價格: $" + String.format("%.2f", min));
            System.out.println("   波動範圍: $" + String.format("%.2f", max - min));
        }
    }
}

// 具體觀察者：警報系統
class AlertSystem implements Observer {
    private double alertThreshold;

    public AlertSystem(double alertThreshold) {
        this.alertThreshold = alertThreshold;
    }

    @Override
    public void update(Subject subject) {
        if (subject instanceof Stock) {
            Stock stock = (Stock) subject;
            double currentPrice = stock.getPrice();

            System.out.println("🚨 [警報系統]:");

            if (currentPrice > alertThreshold) {
                System.out.println("   ⚠️ 警報: 價格超過警戒線 $" +
                                 String.format("%.2f", alertThreshold));
                System.out.println("   當前價格: $" + String.format("%.2f", currentPrice));
            } else {
                System.out.println("   ✅ 狀態: 價格正常");
            }
        }
    }
}

// 主程式
public class ObserverPattern {
    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("觀察者模式示範 - 股票交易系統");
        System.out.println("=".repeat(60));

        // 創建股票（主題）
        Stock appleStock = new Stock("AAPL", 150.00);

        // 創建觀察者
        Investor investor1 = new Investor("張三", 145.00);
        Investor investor2 = new Investor("李四", 155.00);
        TradingBot bot = new TradingBot("BOT-001", 148.00, 155.00);
        AnalyticsReporter reporter = new AnalyticsReporter();
        AlertSystem alertSystem = new AlertSystem(160.00);

        // 註冊觀察者
        System.out.println("\n--- 階段 1: 註冊觀察者 ---");
        appleStock.attach(investor1);
        appleStock.attach(investor2);
        appleStock.attach(bot);
        appleStock.attach(reporter);
        appleStock.attach(alertSystem);

        // 第一次價格更新
        System.out.println("\n" + "=".repeat(60));
        System.out.println("--- 階段 2: 價格上漲 ---");
        appleStock.setPrice(152.50);

        // 第二次價格更新
        System.out.println("\n" + "=".repeat(60));
        System.out.println("--- 階段 3: 價格大幅上漲 ---");
        appleStock.setPrice(162.00);

        // 移除一個觀察者
        System.out.println("\n" + "=".repeat(60));
        System.out.println("--- 階段 4: 移除投資者觀察者 ---");
        appleStock.detach(investor1);

        // 第三次價格更新
        System.out.println("\n" + "=".repeat(60));
        System.out.println("--- 階段 5: 價格下跌 ---");
        appleStock.setPrice(147.00);

        System.out.println("\n" + "=".repeat(60));
        System.out.println("示範完成！");
        System.out.println("=".repeat(60));
    }
}
