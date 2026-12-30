package controller;

import model.HasilSort;
import model.Transaksi;
import service.DataService;
import service.ISortStrategy;
import service.SortService;

import java.util.Scanner;

public class TransaksiController {
    private Scanner input;
    private SortService sortService;
    private DataService dataService;
    private ISortStrategy[] daftarStrategi;

    public TransaksiController(Scanner input, SortService sortService, DataService dataService,
                               ISortStrategy[] daftarStrategi) {
        this.input = input;
        this.sortService = sortService;
        this.dataService = dataService;
        this.daftarStrategi = daftarStrategi;
    }

    public void tampilkanTransaksi(Transaksi[] data, int jumlah) {
        if (data == null || data.length == 0) {
            System.out.println("Data transaksi kosong.");
            return;
        }

        int batas = Math.min(jumlah <= 0 ? 10 : jumlah, data.length);
        System.out.printf("%n%-5s | %-16s | %-16s | %-11s | %-8s%n",
                "No", "Order ID", "Category", "Sales", "Discount");
        for (int i = 0; i < batas; i++) {
            System.out.printf("%-5d | %s%n", (i + 1), data[i].toString());
        }
    }

    public void menuUrutkan(Transaksi[] data) {
        System.out.println("\nPilih Algoritma:");
        for (int i = 0; i < daftarStrategi.length; i++) {
            System.out.println((i + 1) + ". " + daftarStrategi[i].getNama());
        }
        int pilihanAlgoritma = bacaAngka("Pilihan (1-" + daftarStrategi.length + "): ");
        if (pilihanAlgoritma < 1 || pilihanAlgoritma > daftarStrategi.length) {
            System.out.println("Pilihan algoritma tidak valid.");
            return;
        }
        sortService.setStrategi(daftarStrategi[pilihanAlgoritma - 1]);

        System.out.println("\nPilih Data Input:");
        System.out.println("1. Seluruh dataset asli (" + data.length + " transaksi)");
        System.out.println("2. Tentukan ukuran n & skenario sendiri");
        int pilihanUkuran = bacaAngka("Pilihan (1-2): ");

        Transaksi[] dataUji;
        String namaSkenario = "Asli";
        if (pilihanUkuran == 1) {
            dataUji = dataService.salin(data);
        } else if (pilihanUkuran == 2) {
            int n = bacaAngka("Jumlah data n: ");
            if (n <= 0) {
                System.out.println("Ukuran n harus lebih dari 0.");
                return;
            }
            System.out.println("Skenario: 1. Acak | 2. Hampir Terurut (k=10) | 3. Terbalik");
            int pilihanSkenario = bacaAngka("Pilihan (1-3): ");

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
            System.out.println("Pilihan data tidak valid.");
            return;
        }

        HasilSort hasil = sortService.urutkan(dataUji, namaSkenario);

        System.out.printf("%n[%s | %s | n=%d] T(n) = %.4f ms | C(n) = %d | Terurut = %s%n",
                hasil.getAlgoritma(), hasil.getSkenario(), hasil.getN(),
                hasil.getWaktuMs(), hasil.getPerbandingan(),
                dataService.sudahTerurut(dataUji) ? "YA" : "TIDAK");

        int tampil = Math.min(5, dataUji.length);
        System.out.println("\n5 Sales Terkecil:");
        for (int i = 0; i < tampil; i++) {
            System.out.printf("%-5d | %s%n", (i + 1), dataUji[i].toString());
        }
        System.out.println("\n5 Sales Terbesar:");
        for (int i = dataUji.length - tampil; i < dataUji.length; i++) {
            System.out.printf("%-5d | %s%n", (i + 1), dataUji[i].toString());
        }
    }

    private int bacaAngka(String pesan) {
        System.out.print(pesan);
        try {
            return Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
