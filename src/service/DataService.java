package service;

import model.Transaksi;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Random;

public class DataService {
    private Random random;
    private MergeSort pengurut;

    public DataService() {
        this.random = new Random(42);
        this.pengurut = new MergeSort();
    }

    public Transaksi[] bacaCsv(String path) {
        File file = cariFileCsv(path);
        ArrayList<Transaksi> daftar = new ArrayList<Transaksi>();
        int barisGagal = 0;

        try {
            FileInputStream fis = new FileInputStream(file);
            InputStreamReader isr = new InputStreamReader(fis, "windows-1252");
            BufferedReader pembaca = new BufferedReader(isr);

            String baris = pembaca.readLine();

            while ((baris = pembaca.readLine()) != null) {
                if (baris.trim().isEmpty()) {
                    continue;
                }

                String[] kolom = parseBaris(baris);
                if (kolom.length >= 20) {
                    try {
                        String orderId = kolom[1];
                        String category = kolom[14];
                        double sales = Double.parseDouble(kolom[17]);
                        double discount = Double.parseDouble(kolom[19]);

                        daftar.add(new Transaksi(orderId, category, sales, discount));
                    } catch (NumberFormatException e) {
                        barisGagal = barisGagal + 1;
                    }
                } else {
                    barisGagal = barisGagal + 1;
                }
            }

            pembaca.close();
        } catch (IOException e) {
            System.out.println("Gagal membaca file CSV: " + e.getMessage());
            return new Transaksi[0];
        }

        Transaksi[] hasil = new Transaksi[daftar.size()];
        for (int i = 0; i < daftar.size(); i++) {
            hasil[i] = daftar.get(i);
        }

        System.out.println("Berhasil memuat " + hasil.length + " transaksi dari CSV (gagal: " + barisGagal + ").");
        return hasil;
    }

    private File cariFileCsv(String path) {
        File fileLangsung = new File(path);
        if (fileLangsung.exists()) {
            return fileLangsung;
        }

        File fileDariInduk = new File("TugasBesar/" + path);
        if (fileDariInduk.exists()) {
            return fileDariInduk;
        }

        return fileLangsung;
    }

    private String[] parseBaris(String baris) {
        ArrayList<String> daftarKolom = new ArrayList<String>();
        StringBuilder isiKolom = new StringBuilder();
        boolean dalamKutip = false;

        for (int i = 0; i < baris.length(); i++) {
            char huruf = baris.charAt(i);

            if (huruf == '"') {
                if (dalamKutip && i + 1 < baris.length() && baris.charAt(i + 1) == '"') {
                    isiKolom.append('"');
                    i = i + 1;
                } else {
                    dalamKutip = !dalamKutip;
                }
            } else if (huruf == ',' && !dalamKutip) {
                daftarKolom.add(isiKolom.toString());
                isiKolom.setLength(0);
            } else {
                isiKolom.append(huruf);
            }
        }

        daftarKolom.add(isiKolom.toString());

        String[] hasilKolom = new String[daftarKolom.size()];
        for (int i = 0; i < daftarKolom.size(); i++) {
            hasilKolom[i] = daftarKolom.get(i);
        }
        return hasilKolom;
    }

    public Transaksi[] salin(Transaksi[] data) {
        Transaksi[] salinan = new Transaksi[data.length];
        for (int i = 0; i < data.length; i++) {
            salinan[i] = data[i];
        }
        return salinan;
    }

    public Transaksi[] sampelAcak(Transaksi[] sumber, int n) {
        Transaksi[] hasil = new Transaksi[n];

        if (n <= sumber.length) {
            Transaksi[] acak = salin(sumber);
            for (int i = acak.length - 1; i > 0; i--) {
                int indeksTukar = random.nextInt(i + 1);
                Transaksi sementara = acak[i];
                acak[i] = acak[indeksTukar];
                acak[indeksTukar] = sementara;
            }

            for (int i = 0; i < n; i++) {
                hasil[i] = acak[i];
            }
        } else {
            for (int i = 0; i < n; i++) {
                int indeksAcak = random.nextInt(sumber.length);
                hasil[i] = sumber[indeksAcak];
            }
        }

        return hasil;
    }

    public Transaksi[] hampirTerurut(Transaksi[] sumber, int n, int k) {
        Transaksi[] data = sampelAcak(sumber, n);

        if (k >= n) {
            return data;
        }

        int jumlahTerurut = n - k;
        Transaksi[] bagianAwal = new Transaksi[jumlahTerurut];

        for (int i = 0; i < jumlahTerurut; i++) {
            bagianAwal[i] = data[i];
        }

        pengurut.sort(bagianAwal);

        for (int i = 0; i < jumlahTerurut; i++) {
            data[i] = bagianAwal[i];
        }

        return data;
    }

    public Transaksi[] terbalik(Transaksi[] sumber, int n) {
        Transaksi[] naik = sampelAcak(sumber, n);
        pengurut.sort(naik);

        Transaksi[] turun = new Transaksi[n];
        for (int i = 0; i < n; i++) {
            turun[i] = naik[n - 1 - i];
        }

        return turun;
    }

    public boolean sudahTerurut(Transaksi[] data) {
        for (int i = 1; i < data.length; i++) {
            if (data[i - 1].getSales() > data[i].getSales()) {
                return false;
            }
        }
        return true;
    }
}
