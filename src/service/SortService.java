package service;

import model.HasilSort;
import model.Transaksi;

public class SortService {
    private ISortStrategy strategi;

    public void setStrategi(ISortStrategy strategi) {
        this.strategi = strategi;
    }

    public HasilSort urutkan(Transaksi[] data, String skenario) {
        if (strategi == null) {
            System.out.println("Peringatan: Strategi algoritma belum dipilih!");
            return null;
        }

        long waktuMulai = System.nanoTime();
        strategi.sort(data);
        long waktuSelesai = System.nanoTime();

        double waktuMs = (waktuSelesai - waktuMulai) / 1000000.0;
        long jumlahPerbandingan = strategi.getJumlahPerbandingan();
        String namaAlgoritma = strategi.getNama();

        return new HasilSort(
                namaAlgoritma,
                skenario,
                data.length,
                waktuMs,
                jumlahPerbandingan
        );
    }
}
