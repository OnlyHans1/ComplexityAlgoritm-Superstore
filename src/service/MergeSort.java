package service;

import model.Transaksi;

public class MergeSort implements ISortStrategy {
    private long perbandingan;

    @Override
    public void sort(Transaksi[] data) {
        perbandingan = 0;

        if (data == null || data.length <= 1){
            return;
        }

        mergeSort(data, 0, data.length - 1);
    }

    private void mergeSort(Transaksi[] data, int kiri, int kanan) {
        if (kiri >= kanan){
            return;
        } else {
            int tengah = (kiri + kanan) / 2;

            mergeSort(data, kiri, tengah);
            mergeSort(data, tengah + 1, kanan);
            merge(data, kiri, tengah, kanan);
        }
    }

    private void merge(Transaksi[] data, int kiri, int tengah, int kanan) {
        int ukuranKiri = tengah - kiri + 1; 
        int ukuranKanan = kanan - tengah;

        Transaksi[] arrayKiri = new Transaksi[ukuranKiri];
        Transaksi[] arrayKanan = new Transaksi[ukuranKanan];

        for (int i = 0; i < ukuranKiri; i++){
            arrayKiri[i] = data[kiri + i]; 
        }

        for (int j = 0; j < ukuranKanan; j++){
            arrayKanan[j] = data[tengah + 1 + j]; 
        }

        int i = 0; 
        int j = 0;
        int k = kiri;

        while (i < ukuranKiri && j < ukuranKanan){
            perbandingan++;

            if (arrayKiri[i].getSales() <= arrayKanan[j].getSales()){
                data[k] = arrayKiri[i];
                i = i + 1; 
            } else {
                data[k] = arrayKanan[j];
                j = j + 1;
            }
            k = k + 1;
        }

        while (i < ukuranKiri){
            data[k] = arrayKiri[i];
            i = i + 1;
            k = k + 1;
        }

        while (j < ukuranKanan){
            data[k] = arrayKanan[j];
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
