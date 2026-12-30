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
    private ISortStrategy[] daftarStrategi;

    public BenchmarkService(SortService sortService, DataService dataService, ISortStrategy[] daftarStrategi) {
        this.sortService = sortService;
        this.dataService = dataService;
        this.daftarStrategi = daftarStrategi;
    }

    public void pemanasanJvm(Transaksi[] sumber) {
        for (int i = 0; i < 5; i++) {
            Transaksi[] sampelAcak = dataService.sampelAcak(sumber, 4000);
            Transaksi[] sampelHampir = dataService.hampirTerurut(sumber, 10000, 10);
            for (int s = 0; s < daftarStrategi.length; s++) {
                daftarStrategi[s].sort(dataService.salin(sampelAcak));
                daftarStrategi[s].sort(dataService.salin(sampelHampir));
            }
        }
    }

    public ArrayList<HasilSort> jalankanSkenario(Transaksi[] sumber, String skenario) {
        ArrayList<HasilSort> daftarHasil = new ArrayList<HasilSort>();

        for (int u = 0; u < UKURAN.length; u++) {
            int n = UKURAN[u];
            int ulang = (n >= 50000) ? 3 : 5;

            double[] totalWaktu = new double[daftarStrategi.length];
            long[] totalPerbandingan = new long[daftarStrategi.length];

            for (int r = 0; r < ulang; r++) {
                Transaksi[] dataDasar;
                if (skenario.equals("Hampir Terurut")) {
                    dataDasar = dataService.hampirTerurut(sumber, n, 10);
                } else if (skenario.equals("Acak")) {
                    dataDasar = dataService.sampelAcak(sumber, n);
                } else {
                    dataDasar = dataService.terbalik(sumber, n);
                }

                for (int s = 0; s < daftarStrategi.length; s++) {
                    sortService.setStrategi(daftarStrategi[s]);
                    HasilSort hasil = sortService.urutkan(dataService.salin(dataDasar), skenario);
                    totalWaktu[s] = totalWaktu[s] + hasil.getWaktuMs();
                    totalPerbandingan[s] = totalPerbandingan[s] + hasil.getPerbandingan();
                }
            }

            for (int s = 0; s < daftarStrategi.length; s++) {
                daftarHasil.add(new HasilSort(
                        daftarStrategi[s].getNama(),
                        skenario,
                        n,
                        totalWaktu[s] / ulang,
                        totalPerbandingan[s] / ulang
                ));
            }
        }

        return daftarHasil;
    }

    public File simpanCsv(ArrayList<HasilSort> hasil, String path) {
        File file = siapkanPathOutput(path);

        try {
            File folderInduk = file.getParentFile();
            if (folderInduk != null && !folderInduk.exists()) {
                folderInduk.mkdirs();
            }

            PrintWriter penulis = new PrintWriter(new FileWriter(file));
            penulis.println("n,skenario,algoritma,waktu_ms,perbandingan");

            for (int i = 0; i < hasil.size(); i++) {
                HasilSort baris = hasil.get(i);
                penulis.println(String.format(
                        Locale.US,
                        "%d,%s,%s,%.4f,%d",
                        baris.getN(),
                        baris.getSkenario(),
                        baris.getAlgoritma(),
                        baris.getWaktuMs(),
                        baris.getPerbandingan()
                ));
            }

            penulis.close();
            return file;
        } catch (IOException e) {
            return null;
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
