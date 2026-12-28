package quantlab.model;

import java.time.LocalDate;

public class PriceBar {
    private LocalDate date;
    private double closePrice;

    public PriceBar(LocalDate date, double closePrice) {
        this.date = date;
        this.closePrice = closePrice;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getClosePrice() {
        return closePrice;
    }

    @Override
    public String toString() {
        return date + " : " + String.format("%.2f", closePrice);
    }
}