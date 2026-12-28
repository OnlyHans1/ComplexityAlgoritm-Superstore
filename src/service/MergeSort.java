package service;

import model.Transaksi;

public class MergeSort implements ISortStrategy {
    private long perbandingan;
    private Transaksi[] penyangga;

    @Override
    public void sort(Transaksi[] data) {
        perbandingan = 0;

        if (data == null || data.length <= 1) {
            return;
        }

        penyangga = new Transaksi[data.length];
        mergeSort(data, 0, data.length - 1);
        penyangga = null;
    }

    private void mergeSort(Transaksi[] data, int kiri, int kanan) {
        if (kiri >= kanan) {
            return;
        }

        int tengah = kiri + (kanan - kiri) / 2;

        mergeSort(data, kiri, tengah);
        mergeSort(data, tengah + 1, kanan);

        merge(data, kiri, tengah, kanan);
    }

    private void merge(Transaksi[] data, int kiri, int tengah, int kanan) {
        for (int x = kiri; x <= kanan; x++) {
            penyangga[x] = data[x];
        }

        int i = kiri;
        int j = tengah + 1;
        int k = kiri;

        while (i <= tengah && j <= kanan) {
            perbandingan++;

            if (penyangga[i].getSales() <= penyangga[j].getSales()) {
                data[k] = penyangga[i];
                i = i + 1;
            } else {
                data[k] = penyangga[j];
                j = j + 1;
            }
            k = k + 1;
        }

        while (i <= tengah) {
            data[k] = penyangga[i];
            i = i + 1;
            k = k + 1;
        }

        while (j <= kanan) {
            data[k] = penyangga[j];
            j = j + 1;
            k = k + 1;
        }
    }

    @Override
    public long getJumlahPerbandingan() {
        return perbandingan;
    }

    @Override
    public String getNama() {
        return "Merge Sort";
    }
}
