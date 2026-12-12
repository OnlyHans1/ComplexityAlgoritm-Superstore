package service;

import model.Transaksi;

public interface ISortStrategy {
    public void sort(Transaksi[] data);

    public long getJumlahPerbandingan();

    public String getNama();
}