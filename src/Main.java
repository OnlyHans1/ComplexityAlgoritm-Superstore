import controller.BenchmarkController;
import controller.TransaksiController;
import model.Transaksi;
import service.BenchmarkService;
import service.DataService;
import service.ISortStrategy;
import service.InsertionSort;
import service.MergeSort;
import service.SortService;

import java.util.Scanner;

public class Main {
    private static Scanner input = new Scanner(System.in);
    private static Transaksi[] daftarTransaksi;

    public static void main(String[] args) {
        ISortStrategy[] daftarStrategi = {new InsertionSort(), new MergeSort()};
        DataService dataService = new DataService(new MergeSort());
        SortService sortService = new SortService();
        BenchmarkService benchmarkService = new BenchmarkService(sortService, dataService, daftarStrategi);

        TransaksiController transaksiController = new TransaksiController(
                input, sortService, dataService, daftarStrategi);
        BenchmarkController benchmarkController = new BenchmarkController(benchmarkService);

        daftarTransaksi = dataService.bacaCsv("data/Sample - Superstore.csv");
        if (daftarTransaksi.length == 0) {
            System.out.println("Dataset tidak ditemukan atau kosong.");
            return;
        }

        System.out.println("Dataset dimuat: " + daftarTransaksi.length + " transaksi (gagal: " + dataService.getBarisGagal() + ")");
        transaksiController.tampilkanTransaksi(daftarTransaksi, 5);

        boolean berjalan = true;
        while (berjalan) {
            tampilkanMenu();
            String pilihan = input.nextLine().trim();

            if (pilihan.equals("1")) {
                transaksiController.menuUrutkan(daftarTransaksi);
            } else if (pilihan.equals("2")) {
                benchmarkController.jalankan(daftarTransaksi);
            } else if (pilihan.equals("0")) {
                berjalan = false;
            } else {
                System.out.println("Pilihan tidak valid (0-2).");
            }
        }
    }

    private static void tampilkanMenu() {
        System.out.println("\n[1] Urutkan Transaksi  [2] Benchmark Lengkap  [0] Keluar");
        System.out.print("Pilih menu: ");
    }
}
