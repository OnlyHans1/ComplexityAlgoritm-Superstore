import controller.BenchmarkController;
import controller.TransaksiController;
import model.Transaksi;
import service.BenchmarkService;
import service.DataService;
import service.SortService;

import java.util.Scanner;

public class Main {
    private static Scanner input = new Scanner(System.in);
    private static Transaksi[] daftarTransaksi;

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("   APLIKASI PENGURUTAN TRANSAKSI PENJUALAN (SUPERSTORE)     ");
        System.out.println("   Insertion Sort (Iteratif) vs Merge Sort (Rekursif)       ");
        System.out.println("============================================================");

        DataService dataService = new DataService();
        SortService sortService = new SortService();
        BenchmarkService benchmarkService = new BenchmarkService(sortService, dataService);

        TransaksiController transaksiController = new TransaksiController(input, sortService, dataService);
        BenchmarkController benchmarkController = new BenchmarkController(benchmarkService);

        daftarTransaksi = dataService.bacaCsv("data/Sample - Superstore.csv");
        if (daftarTransaksi.length == 0) {
            System.out.println("Aplikasi dihentikan karena dataset tidak ditemukan atau kosong.");
            return;
        }

        boolean berjalan = true;
        while (berjalan) {
            tampilkanMenu();
            String pilihan = input.nextLine().trim();

            if (pilihan.equals("1")) {
                System.out.print("Masukkan jumlah baris transaksi yang ingin ditampilkan (contoh 10): ");
                String teksJumlah = input.nextLine().trim();
                int jumlah = 10;
                try {
                    jumlah = Integer.parseInt(teksJumlah);
                } catch (NumberFormatException e) {
                    jumlah = 10;
                }
                transaksiController.tampilkanTransaksi(daftarTransaksi, jumlah);
            } else if (pilihan.equals("2")) {
                transaksiController.menuUrutkan(daftarTransaksi);
            } else if (pilihan.equals("3")) {
                transaksiController.menuSimulasiInkremental(daftarTransaksi);
            } else if (pilihan.equals("4")) {
                benchmarkController.jalankan(daftarTransaksi);
            } else if (pilihan.equals("0")) {
                berjalan = false;
                System.out.println("Terima kasih telah menggunakan aplikasi.");
            } else {
                System.out.println("Pilihan menu tidak valid. Silakan pilih angka 0 sampai 4.");
            }
        }
    }

    private static void tampilkanMenu() {
        System.out.println("\n======================== MENU UTAMA =========================");
        System.out.println("1. Tampilkan Sampel Data Transaksi");
        System.out.println("2. Urutkan Transaksi Berdasarkan Nilai Penjualan (Sales)");
        System.out.println("3. Simulasi Pembaruan Harian Staf Finance (Mini ADR, k = 10)");
        System.out.println("4. Jalankan Benchmark Lengkap (10 Ukuran x 3 Skenario)");
        System.out.println("0. Keluar");
        System.out.println("============================================================");
        System.out.print("Pilih menu (0-4): ");
    }
}
