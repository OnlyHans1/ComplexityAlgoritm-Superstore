package service;

import service.ISortStrategy;

public class InsertionSort implements ISortStrategy {
    private long perbandingan;

    public InsertionSort(long perbandingan){
        this.perbandingan = perbandingan;
    }

    @Override
    public void(Transaksi[] data){

    }

    @Override
    public long getJumlahPerbandingan(){
        return perbandingan;
    }

    @Override 
    public String getNama(){

    }
}