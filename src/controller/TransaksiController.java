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
        
    }

    public void menuSimulasiInkremental(Transaksi[] data) {
        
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
