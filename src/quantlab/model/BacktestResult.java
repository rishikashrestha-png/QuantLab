package quantlab.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BacktestResult {
    private int id;
    private String title;
    private String stockSymbol;
    private String category;
    private String description;
    private LocalDate date;
    private double initialCapital;
    private int shortPeriod;
    private int longPeriod;
    private double returnPercent;
    private double profit;
    private double winRate;
    private double maxDrawdown;
    private List<Double> tradePnls = new ArrayList<>();

    public BacktestResult(int id, String title, String stockSymbol, String category,
                          String description, LocalDate date, double initialCapital,
                          int shortPeriod, int longPeriod, double returnPercent,
                          double profit, double winRate, double maxDrawdown) {
        this.id = id;
        this.title = title;
        this.stockSymbol = stockSymbol == null ? "" : stockSymbol.trim().toUpperCase();
        this.category = category;
        this.description = description;
        this.date = date;
        this.initialCapital = initialCapital;
        this.shortPeriod = shortPeriod;
        this.longPeriod = longPeriod;
        this.returnPercent = returnPercent;
        this.profit = profit;
        this.winRate = winRate;
        this.maxDrawdown = maxDrawdown;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getStockSymbol() { return stockSymbol; }
    public void setStockSymbol(String stockSymbol) { this.stockSymbol = stockSymbol == null ? "" : stockSymbol.trim().toUpperCase(); }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public double getInitialCapital() { return initialCapital; }
    public void setInitialCapital(double initialCapital) { this.initialCapital = initialCapital; }
    public int getShortPeriod() { return shortPeriod; }
    public void setShortPeriod(int shortPeriod) { this.shortPeriod = shortPeriod; }
    public int getLongPeriod() { return longPeriod; }
    public void setLongPeriod(int longPeriod) { this.longPeriod = longPeriod; }
    public double getReturnPercent() { return returnPercent; }
    public double getProfit() { return profit; }
    public void setProfit(double profit) { this.profit = profit; }
    public double getWinRate() { return winRate; }
    public double getMaxDrawdown() { return maxDrawdown; }
    public List<Double> getTradePnls() { return tradePnls; }
    public void setTradePnls(List<Double> tradePnls) {
        this.tradePnls = tradePnls == null ? new ArrayList<>() : new ArrayList<>(tradePnls);
    }

    public String toCsvRow() {
        return id + "," + escape(title) + "," + escape(stockSymbol) + ","
                + escape(category) + "," + escape(description) + "," + date + ","
                + initialCapital + "," + shortPeriod + "," + longPeriod + ","
                + returnPercent + "," + profit + "," + winRate + "," + maxDrawdown;
    }

    private String escape(String value) {
        if (value == null) return "";
        String cleaned = value.replace("\r", " ").replace("\n", " ");
        if (cleaned.contains(",") || cleaned.contains("\"")) {
            return "\"" + cleaned.replace("\"", "\"\"") + "\"";
        }
        return cleaned;
    }
}