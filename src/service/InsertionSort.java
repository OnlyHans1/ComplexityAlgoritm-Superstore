package service;

import model.Transaksi;

public class InsertionSort implements ISortStrategy {
    private long perbandingan;

    @Override
    public void sort(Transaksi[] data) {
        perbandingan = 0;

        if (data == null || data.length <= 1) {
            return;
        }

        int n = data.length;

        for (int i = 1; i < n; i++) {
            Transaksi kunci = data[i];
            int j = i - 1;

            while (j >= 0) {
                perbandingan = perbandingan + 1; // Operasi dasar: perbandingan sales
                if (data[j].getSales() > kunci.getSales()) {
                    data[j + 1] = data[j];
                    j = j - 1;
                } else {
                    break;
                }
            }

            data[j + 1] = kunci;
        }
    }

    @Override
    public long getJumlahPerbandingan() {
        return perbandingan;
    }

    @Override
    public String getNama() {
        return "Insertion Sort";
    }
}
