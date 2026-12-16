package model;

public class Transaksi {
    private String orderId;
    private String category;
    private double sales;
    private double discount;

    public Transaksi(String orderId, String category, double sales, double discount) {
        this.orderId = orderId;
        this.category = category;
        this.sales = sales;
        this.discount = discount;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCategory() {
        return category;
    }

    public double getSales() {
        return sales;
    }

    public double getDiscount() {
        return discount;
    }

    @Override
    public String toString() {
        return String.format("%-16s | %-16s | $%10.2f | %5.0f%%",
                orderId, category, sales, discount * 100);
    }
}
