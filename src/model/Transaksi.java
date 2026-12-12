package model;

public class Transaksi {
    private String orderId, category;
    private double sales, discount;

    public Transaksi(String orderId, String category, double sales, double discount){
        this.orderId = orderId;
        this.category = category;
        this.sales = sales;
        this.discount = discount;
    }

    public String getOrderId(){
        return orderId;
    }

    public String category(){
        return category;
    }

    public double sales(){
        return sales;
    }

    public double discount(){
        return discount;
    }
}
