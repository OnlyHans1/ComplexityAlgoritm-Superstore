package controller;

import model.HasilSort;
import model.Transaksi;
import service.BenchmarkService;

import java.io.File;
import java.util.ArrayList;

public class BenchmarkController {
    private BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    public void jalankan(Transaksi[] sumber) {
        String[] daftarSkenario = {"Hampir Terurut", "Acak", "Terbalik"};
        ArrayList<HasilSort> semuaHasil = new ArrayList<HasilSort>();

        System.out.println("\nPemanasan JVM...");
        benchmarkService.pemanasanJvm(sumber);

        for (int s = 0; s < daftarSkenario.length; s++) {
            System.out.println("Menguji skenario: " + daftarSkenario[s] + "...");
            ArrayList<HasilSort> hasilSkenario = benchmarkService.jalankanSkenario(sumber, daftarSkenario[s]);
            semuaHasil.addAll(hasilSkenario);
        }

        cetakTabel(semuaHasil, daftarSkenario);
        for (int s = 0; s < daftarSkenario.length; s++) {
            cetakGrafikAscii(semuaHasil, daftarSkenario[s]);
        }

        File fileCsv = benchmarkService.simpanCsv(semuaHasil, "hasil/hasil_benchmark.csv");
        if (fileCsv != null) {
            System.out.println("\nCSV disimpan: " + fileCsv.getPath());
        }
    }

    private void cetakTabel(ArrayList<HasilSort> hasil, String[] daftarSkenario) {
        for (int s = 0; s < daftarSkenario.length; s++) {
            String skenario = daftarSkenario[s];
            System.out.println("\nSkenario: " + skenario);
            System.out.printf("%-8s | %-15s | %-15s | %-15s | %-15s%n",
                    "n", "Insertion (ms)", "C(n) Insertion", "Merge (ms)", "C(n) Merge");

            for (int i = 0; i + 1 < hasil.size(); i = i + 2) {
                HasilSort ins = hasil.get(i);
                HasilSort mer = hasil.get(i + 1);
                if (ins.getSkenario().equals(skenario)) {
                    System.out.printf("%-8d | %15.4f | %15d | %15.4f | %15d%n",
                            ins.getN(), ins.getWaktuMs(), ins.getPerbandingan(),
                            mer.getWaktuMs(), mer.getPerbandingan());
                }
            }
        }
    }

    private void cetakGrafikAscii(ArrayList<HasilSort> hasil, String skenario) {
        System.out.println("\nGrafik ASCII [" + skenario + "] (#=Insertion, ==Merge):");

        double waktuMaks = 0.0;
        for (int i = 0; i < hasil.size(); i++) {
            HasilSort baris = hasil.get(i);
            if (baris.getSkenario().equals(skenario) && baris.getWaktuMs() > waktuMaks) {
                waktuMaks = baris.getWaktuMs();
            }
        }
        if (waktuMaks <= 0.0) {
            waktuMaks = 1.0;
        }

        for (int i = 0; i < hasil.size(); i++) {
            HasilSort baris = hasil.get(i);
            if (baris.getSkenario().equals(skenario)) {
                int panjang = (int) Math.round((baris.getWaktuMs() / waktuMaks) * 35);
                if (panjang == 0 && baris.getWaktuMs() > 0) {
                    panjang = 1;
                }

                char simbol = baris.getAlgoritma().equals("Insertion Sort") ? '#' : '=';
                String singkatan = baris.getAlgoritma().equals("Insertion Sort") ? "Insertion" : "Merge    ";

                StringBuilder batang = new StringBuilder();
                for (int b = 0; b < panjang; b++) {
                    batang.append(simbol);
                }

                System.out.printf("n=%-6d | %s | %-35s %.4f ms%n",
                        baris.getN(), singkatan, batang.toString(), baris.getWaktuMs());
            }
        }
    }
}
