package model;

public class HasilSort {
    private String algoritma, skenario;
    private long perbandingan;
    private int n; 
    private double waktuMs;

    public HasilSort(String algoritma, String skenario, int n, double waktuMs, long perbandingan){
        this.algoritma = algoritma;
        this.skenario = skenario;
        this.perbandingan = perbandingan;
        this.n = n;
        this.waktuMs = waktuMs;
    }

    public String getAlgoritma(){
        return algoritma;
    }

    public String getSkenario(){
        return skenario;
    }

    public long getPerbandingan(){
        return perbandingan;
    }

    public int getN(){
        return n;
    }

    public double getWaktuMs(){
        return waktuMs;
    }
}
