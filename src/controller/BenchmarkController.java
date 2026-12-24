package controller;

import model.HasilSort;
import model.Transaksi;
import service.BenchmarkService;

import java.util.ArrayList;

public class BenchmarkController {
    private BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    public void jalankan(Transaksi[] sumber) {
        System.out.println("\n============================================================");
        System.out.println("   MULAI BENCHMARK INSERTION SORT VS MERGE SORT (10 UKURAN)");
        System.out.println("============================================================");

        ArrayList<HasilSort> hasil = benchmarkService.jalankanSemua(sumber);

        cetakTabel(hasil);

        cetakGrafikAscii(hasil, "Hampir Terurut");
        cetakGrafikAscii(hasil, "Acak");
        cetakGrafikAscii(hasil, "Terbalik");

        benchmarkService.simpanCsv(hasil, "hasil/hasil_benchmark.csv");
    }

    private void cetakTabel(ArrayList<HasilSort> hasil) {
        String[] daftarSkenario = {"Hampir Terurut", "Acak", "Terbalik"};

        System.out.println("\n\n==================== TABEL HASIL BENCHMARK RUNNING TIME & C(n) ====================");

        for (int s = 0; s < daftarSkenario.length; s++) {
            String skenario = daftarSkenario[s];
            System.out.println("\nSkenario: " + skenario);
            System.out.println("---------------------------------------------------------------------------------------");
            System.out.printf("%-10s | %-16s | %-16s | %-16s | %-16s%n",
                    "Ukuran (n)", "Insertion (ms)", "C(n) Insertion", "Merge (ms)", "C(n) Merge");
            System.out.println("---------------------------------------------------------------------------------------");

            for (int i = 0; i < hasil.size(); i = i + 2) {
                HasilSort ins = hasil.get(i);
                HasilSort mer = hasil.get(i + 1);

                if (ins.getSkenario().equals(skenario)) {
                    System.out.printf("%-10d | %16.4f | %16d | %16.4f | %16d%n",
                            ins.getN(),
                            ins.getWaktuMs(),
                            ins.getPerbandingan(),
                            mer.getWaktuMs(),
                            mer.getPerbandingan());
                }
            }
            System.out.println("---------------------------------------------------------------------------------------");
        }
    }

    private void cetakGrafikAscii(ArrayList<HasilSort> hasil, String skenario) {
        System.out.println("\n=== GRAFIK BATANG ASCII RUNNING TIME - SKENARIO: " + skenario.toUpperCase() + " ===");
        System.out.println("Keterangan: [#] = Insertion Sort (Iteratif), [=] = Merge Sort (Rekursif)");

        double waktuMaks = 0.0;
        for (int i = 0; i < hasil.size(); i++) {
            HasilSort baris = hasil.get(i);
            if (baris.getSkenario().equals(skenario)) {
                if (baris.getWaktuMs() > waktuMaks) {
                    waktuMaks = baris.getWaktuMs();
                }
            }
        }

        if (waktuMaks <= 0.0) {
            waktuMaks = 1.0;
        }

        int lebarMaksBatang = 35;

        for (int i = 0; i < hasil.size(); i++) {
            HasilSort baris = hasil.get(i);
            if (baris.getSkenario().equals(skenario)) {
                int panjang = (int) Math.round((baris.getWaktuMs() / waktuMaks) * lebarMaksBatang);
                if (panjang == 0 && baris.getWaktuMs() > 0) {
                    panjang = 1;
                }

                char simbol = '=';
                String singkatan = "Merge    ";
                if (baris.getAlgoritma().equals("Insertion Sort")) {
                    simbol = '#';
                    singkatan = "Insertion";
                }

                String batang = "";
                for (int b = 0; b < panjang; b++) {
                    batang = batang + simbol;
                }

                System.out.printf("n=%-6d | %s | %-35s %.4f ms%n",
                        baris.getN(), singkatan, batang, baris.getWaktuMs());
            }
        }
    }
}
