package controller;

import model.HasilSort;
import model.Transaksi;
import service.DataService;
import service.InsertionSort;
import service.MergeSort;
import service.SortService;

import java.util.Scanner;

public class TransaksiController {
    private Scanner input;
    private SortService sortService;
    private DataService dataService;

    public TransaksiController(Scanner input, SortService sortService, DataService dataService) {
        this.input = input;
        this.sortService = sortService;
        this.dataService = dataService;
    }

    public void tampilkanTransaksi(Transaksi[] data, int jumlah) {
        if (data == null || data.length == 0) {
            System.out.println("Data transaksi kosong.");
            return;
        }

        int batas = jumlah;
        if (batas > data.length) {
            batas = data.length;
        }
        if (batas <= 0) {
            batas = 10;
        }

        System.out.println("\n=======================================================================");
        System.out.printf("%-5s | %-16s | %-16s | %-11s | %-8s%n",
                "No", "Order ID", "Category", "Sales", "Discount");
        System.out.println("=======================================================================");

        for (int i = 0; i < batas; i++) {
            System.out.printf("%-5d | %s%n", (i + 1), data[i].toString());
        }

        System.out.println("=======================================================================");
        System.out.println("Menampilkan " + batas + " dari total " + data.length + " transaksi.");
    }

    public void menuUrutkan(Transaksi[] data) {
        System.out.println("\n--- URUTKAN TRANSAKSI BERDASARKAN NILAI PENJUALAN (SALES) ---");
        System.out.println("Pilih Algoritma Pengurutan:");
        System.out.println("1. Insertion Sort (Iteratif)");
        System.out.println("2. Merge Sort     (Rekursif)");
        int pilihanAlgoritma = bacaAngka("Masukkan pilihan (1/2): ");

        if (pilihanAlgoritma == 1) {
            sortService.setStrategi(new InsertionSort());
        } else if (pilihanAlgoritma == 2) {
            sortService.setStrategi(new MergeSort());
        } else {
            System.out.println("Pilihan algoritma tidak valid.");
            return;
        }

        System.out.println("\nPilih Ukuran Input (n):");
        System.out.println("1. Seluruh dataset Superstore asli (" + data.length + " transaksi)");
        System.out.println("2. Tentukan ukuran input n sendiri (sampling / duplikasi)");
        int pilihanUkuran = bacaAngka("Masukkan pilihan (1/2): ");

        Transaksi[] dataUji;
        String namaSkenario = "Asli";
        if (pilihanUkuran == 1) {
            dataUji = dataService.salin(data);
        } else if (pilihanUkuran == 2) {
            int n = bacaAngka("Masukkan jumlah data n (contoh 100, 1000, 20000): ");
            if (n <= 0) {
                System.out.println("Ukuran input n harus lebih dari 0.");
                return;
            }

            System.out.println("\nPilih Skenario Data:");
            System.out.println("1. Acak (average case)");
            System.out.println("2. Hampir Terurut (k = 10 data baru di akhir)");
            System.out.println("3. Terurut Terbalik (worst case Insertion Sort)");
            int pilihanSkenario = bacaAngka("Masukkan pilihan (1/2/3): ");

            if (pilihanSkenario == 1) {
                namaSkenario = "Acak";
                dataUji = dataService.sampelAcak(data, n);
            } else if (pilihanSkenario == 2) {
                namaSkenario = "Hampir Terurut";
                dataUji = dataService.hampirTerurut(data, n, 10);
            } else if (pilihanSkenario == 3) {
                namaSkenario = "Terbalik";
                dataUji = dataService.terbalik(data, n);
            } else {
                System.out.println("Pilihan skenario tidak valid.");
                return;
            }
        } else {
            System.out.println("Pilihan ukuran tidak valid.");
            return;
        }

        HasilSort hasil = sortService.urutkan(dataUji, namaSkenario);

        System.out.println("\n================ HASIL PENGURUTAN TRANSAKSI ================");
        System.out.println("Algoritma                : " + hasil.getAlgoritma());
        System.out.println("Skenario Data            : " + hasil.getSkenario());
        System.out.println("Ukuran Input (n)         : " + hasil.getN() + " transaksi");
        System.out.println("Operasi Dasar C(n)       : " + hasil.getPerbandingan() + " perbandingan sales");
        System.out.printf("Running Time T(n)        : %.4f ms%n", hasil.getWaktuMs());
        System.out.println("Verifikasi Terurut       : " + (dataService.sudahTerurut(dataUji) ? "YA (menaik berdasarkan Sales)" : "TIDAK - ADA KESALAHAN!"));
        System.out.println("============================================================");

        int tampil = 5;
        if (dataUji.length < 5) {
            tampil = dataUji.length;
        }

        System.out.println("\n[" + tampil + " Transaksi dengan Nilai Sales Terkecil]");
        for (int i = 0; i < tampil; i++) {
            System.out.printf("%-5d | %s%n", (i + 1), dataUji[i].toString());
        }

        System.out.println("\n[" + tampil + " Transaksi dengan Nilai Sales Terbesar]");
        for (int i = dataUji.length - tampil; i < dataUji.length; i++) {
            System.out.printf("%-5d | %s%n", (i + 1), dataUji[i].toString());
        }
    }

    public void menuSimulasiInkremental(Transaksi[] data) {
        int n = data.length;
        int k = 10;

        System.out.println("\n--- SIMULASI PEMBARUAN HARIAN STAF FINANCE (MINI ADR) ---");
        System.out.println("Kondisi: Laporan berisi " + (n - k) + " transaksi lama yang sudah terurut,");
        System.out.println("         lalu masuk k = " + k + " transaksi harian baru di bagian akhir (total n = " + n + ").");

        Transaksi[] pemanasan1 = dataService.sampelAcak(data, 1000);
        Transaksi[] pemanasan2 = dataService.salin(pemanasan1);
        new InsertionSort().sort(pemanasan1);
        new MergeSort().sort(pemanasan2);

        Transaksi[] dataHampirTerurut = dataService.hampirTerurut(data, n, k);
        Transaksi[] salinanUntukInsertion = dataService.salin(dataHampirTerurut);
        Transaksi[] salinanUntukMerge = dataService.salin(dataHampirTerurut);

        sortService.setStrategi(new InsertionSort());
        HasilSort hasilIns = sortService.urutkan(salinanUntukInsertion, "Hampir Terurut");

        sortService.setStrategi(new MergeSort());
        HasilSort hasilMer = sortService.urutkan(salinanUntukMerge, "Hampir Terurut");

        System.out.println("\n============================================================================");
        System.out.printf("%-20s | %-12s | %-18s | %-20s%n",
                "Algoritma", "Ukuran (n)", "Running Time (ms)", "Operasi Dasar C(n)");
        System.out.println("============================================================================");
        System.out.printf("%-20s | %-12d | %15.4f ms | %20d%n",
                hasilIns.getAlgoritma(), hasilIns.getN(), hasilIns.getWaktuMs(), hasilIns.getPerbandingan());
        System.out.printf("%-20s | %-12d | %15.4f ms | %20d%n",
                hasilMer.getAlgoritma(), hasilMer.getN(), hasilMer.getWaktuMs(), hasilMer.getPerbandingan());
        System.out.println("============================================================================");
        System.out.println("Verifikasi terurut   : Insertion Sort = " + dataService.sudahTerurut(salinanUntukInsertion)
                + ", Merge Sort = " + dataService.sudahTerurut(salinanUntukMerge));
        System.out.println("Kesimpulan: Pada data hampir terurut (pembaruan inkremental k kecil),");
        System.out.println("Insertion Sort bekerja mendekati Best-Case O(n) tanpa alokasi array baru.");
    }

    private int bacaAngka(String pesan) {
        System.out.print(pesan);
        String teks = input.nextLine().trim();
        try {
            return Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
