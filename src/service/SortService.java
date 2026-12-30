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
            return null;
        }

        long waktuMulai = System.nanoTime();
        strategi.sort(data);
        long waktuSelesai = System.nanoTime();

        double waktuMs = (waktuSelesai - waktuMulai) / 1000000.0;
        return new HasilSort(
                strategi.getNama(),
                skenario,
                data.length,
                waktuMs,
                strategi.getJumlahPerbandingan()
        );
    }
}
