package service;

import model.HasilSort;
import model.Transaksi;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Locale;

public class BenchmarkService {
    private int[] UKURAN = {100, 200, 400, 600, 800, 1000, 5000, 10000, 50000, 100000};
    private SortService sortService;
    private DataService dataService;

    public BenchmarkService(SortService sortService, DataService dataService) {
        this.sortService = sortService;
        this.dataService = dataService;
    }

    public ArrayList<HasilSort> jalankanSemua(Transaksi[] sumber) {
        ArrayList<HasilSort> daftarHasil = new ArrayList<HasilSort>();

        System.out.println("\nMelakukan pemanasan JVM terlebih dahulu...");
        pemanasanJvm(sumber);

        String[] daftarSkenario = {"Hampir Terurut", "Acak", "Terbalik"};
        InsertionSort strategiInsertion = new InsertionSort();
        MergeSort strategiMerge = new MergeSort();

        for (int s = 0; s < daftarSkenario.length; s++) {
            String skenario = daftarSkenario[s];
            System.out.println("\n--- Menguji Skenario: " + skenario + " ---");

            for (int u = 0; u < UKURAN.length; u++) {
                int n = UKURAN[u];

                int ulang = 5;
                if (n >= 50000) {
                    ulang = 3;
                }

                System.out.println("Sedang memproses ukuran input n = " + n + " (" + ulang + "x pengulangan)...");

                double totalWaktuInsertion = 0.0;
                long totalPerbandinganInsertion = 0;

                double totalWaktuMerge = 0.0;
                long totalPerbandinganMerge = 0;

                for (int r = 0; r < ulang; r++) {
                    Transaksi[] dataDasar;
                    if (skenario.equals("Hampir Terurut")) {
                        dataDasar = dataService.hampirTerurut(sumber, n, 10);
                    } else if (skenario.equals("Acak")) {
                        dataDasar = dataService.sampelAcak(sumber, n);
                    } else {
                        dataDasar = dataService.terbalik(sumber, n);
                    }

                    Transaksi[] dataUntukInsertion = dataService.salin(dataDasar);
                    Transaksi[] dataUntukMerge = dataService.salin(dataDasar);

                    sortService.setStrategi(strategiInsertion);
                    HasilSort hasilIns = sortService.urutkan(dataUntukInsertion, skenario);
                    totalWaktuInsertion = totalWaktuInsertion + hasilIns.getWaktuMs();
                    totalPerbandinganInsertion = totalPerbandinganInsertion + hasilIns.getPerbandingan();

                    sortService.setStrategi(strategiMerge);
                    HasilSort hasilMer = sortService.urutkan(dataUntukMerge, skenario);
                    totalWaktuMerge = totalWaktuMerge + hasilMer.getWaktuMs();
                    totalPerbandinganMerge = totalPerbandinganMerge + hasilMer.getPerbandingan();
                }

                double rataWaktuInsertion = totalWaktuInsertion / ulang;
                double rataWaktuMerge = totalWaktuMerge / ulang;
                long perbandinganInsertion = totalPerbandinganInsertion / ulang;
                long perbandinganMerge = totalPerbandinganMerge / ulang;

                daftarHasil.add(new HasilSort("Insertion Sort", skenario, n, rataWaktuInsertion, perbandinganInsertion));
                daftarHasil.add(new HasilSort("Merge Sort", skenario, n, rataWaktuMerge, perbandinganMerge));
            }
        }

        return daftarHasil;
    }

    private void pemanasanJvm(Transaksi[] sumber) {
        InsertionSort ins = new InsertionSort();
        MergeSort mer = new MergeSort();

        for (int i = 0; i < 5; i++) {
            Transaksi[] sampelAcak = dataService.sampelAcak(sumber, 4000);
            ins.sort(dataService.salin(sampelAcak));
            mer.sort(dataService.salin(sampelAcak));

            Transaksi[] sampelHampir = dataService.hampirTerurut(sumber, 10000, 10);
            ins.sort(dataService.salin(sampelHampir));
            mer.sort(dataService.salin(sampelHampir));
        }
    }

    public void simpanCsv(ArrayList<HasilSort> hasil, String path) {
        File file = siapkanPathOutput(path);

        try {
            File folderInduk = file.getParentFile();
            if (folderInduk != null && !folderInduk.exists()) {
                folderInduk.mkdirs();
            }

            FileWriter fw = new FileWriter(file);
            PrintWriter penulis = new PrintWriter(fw);

            penulis.println("n,skenario,algoritma,waktu_ms,perbandingan");

            for (int i = 0; i < hasil.size(); i++) {
                HasilSort baris = hasil.get(i);
                String teksBaris = String.format(
                        Locale.US,
                        "%d,%s,%s,%.4f,%d",
                        baris.getN(),
                        baris.getSkenario(),
                        baris.getAlgoritma(),
                        baris.getWaktuMs(),
                        baris.getPerbandingan()
                );
                penulis.println(teksBaris);
            }

            penulis.close();
            System.out.println("\nHasil benchmark berhasil disimpan ke: " + file.getPath());
        } catch (IOException e) {
            System.out.println("Gagal menyimpan CSV hasil benchmark: " + e.getMessage());
        }
    }

    private File siapkanPathOutput(String path) {
        File folderTugasBesar = new File("TugasBesar");
        if (folderTugasBesar.exists() && folderTugasBesar.isDirectory()) {
            return new File("TugasBesar/" + path);
        }
        return new File(path);
    }
}
