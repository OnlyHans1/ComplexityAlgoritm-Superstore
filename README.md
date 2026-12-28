# Analisis Perbandingan Insertion Sort (Iteratif) dan Merge Sort (Rekursif) untuk Pengurutan Transaksi Penjualan Superstore

> Tugas Besar Mata Kuliah **Analisis Kompleksitas Algoritma**  
> Program Studi S1 Rekayas Perangkat Lunak — Fakultas Informatika, Telkom University

---

## 1. Identitas Kelompok

| No | Nama Lengkap | NIM | Kelas |
| :-: | :--- | :---: | :---: |
| 1 | Rhaihan Aditya Hidayat | 103022500105 | SE-49-01 |

---

## 2. Deskripsi Studi Kasus Permasalahan

### Latar Belakang & User Story
> *"Sebagai staf finance, saya ingin mengurutkan daftar transaksi berdasarkan nilai penjualan, sehingga saya bisa menyusun laporan performa penjualan dengan cepat."*

### Dataset yang Digunakan
- **Nama Dataset:** Superstore Dataset (`Sample - Superstore.csv`)
- **Sumber:** https://www.kaggle.com/datasets/vivek468/superstore-dataset-final
- **Jumlah Data:** 9.994 baris transaksi valid (21 kolom)
- **Kolom yang Dipakai:**
  - `Sales` *(indeks 17)* — **kunci utama pengurutan** (nilai penjualan)
  - `Order ID` *(indeks 1)*, `Category` *(indeks 14)*, `Discount` *(indeks 19)* — kolom pendukung laporan staf *finance*

---

## 3. Deskripsi Algoritma, Arsitektur, & Alasan Relevansi

### 3.1 Insertion Sort (Pendekatan Iteratif)
Algoritma pengurutan sederhana yang menyusun daftar elemen satu per satu menggunakan perulangan (loop)

**Pseudocode:**
```text
[Tempel pseudocode InsertionSort yang Anda buat sendiri di sini]
```

### 3.2 Merge Sort (Pendekatan Rekursif)
Algoritma pengurutan berbasis Divide and Conquer (pecah dan taklukkan) yang menggunakan rekursi untuk membagi daftar menjadi bagian-bagian kecil, mengurutkannya, lalu mengabungkannya kembali

**Pseudocode:**
```text
[Tempel pseudocode MergeSort dan Merge yang Anda buat sendiri di sini]
```

### 3.3 Alasan Relevansi dengan Studi Kasus & Arsitektur Aplikasi
- **Relevansi:** [Jelaskan mengapa kedua algoritma ini cocok dibandingkan pada studi kasus staf finance: membandingkan pendekatan iteratif sederhana yang unggul di data hampir terurut vs pendekatan rekursif *divide-and-conquer* yang stabil di data besar.]
- **Arsitektur & Pola Desain:** Aplikasi dibangun sebagai **Java CLI** dengan pola **Monolith MVC Tanpa View** (`model`, `service`, `controller`) dan **Strategy Pattern** (`ISortStrategy`) sehingga algoritma bisa ditukar tanpa mengubah kode pemanggil di `SortService`.

![Class Diagram Aplikasi](screenshots/class_diagram.png)

**Struktur Folder Repositori:**
```text
Nama_Kelas_Judul/
├── README.md
├── class_diagram.drawio
├── data/
│   └── Sample - Superstore.csv
├── hasil/
│   └── hasil_benchmark.csv
├── screenshots/
│   ├── class_diagram.png
│   ├── demo_cli.png
│   ├── grafik_hampir_terurut.png
│   ├── grafik_acak.png
│   ├── grafik_terbalik.png
│   └── grafik_operasi_dasar.png
└── src/
    ├── Main.java
    ├── model/
    ├── service/
    └── controller/
```

---

## 4. Cara Menjalankan Aplikasi

### Prasyarat
- Java Development Kit (**JDK 17** atau lebih baru)

### Langkah Kompilasi & Eksekusi Lokal

**Windows (PowerShell):**
```powershell
javac -encoding UTF-8 -d "$env:TEMP\tubes_aka" (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "$env:TEMP\tubes_aka" Main
```

**Linux / macOS / Git Bash:**
```bash
javac -encoding UTF-8 -d /tmp/tubes_aka $(find src -name "*.java")
java -cp /tmp/tubes_aka Main
```

### Daftar Menu Aplikasi CLI
1. **Menu 1:** [Jelaskan singkat: menampilkan sampel transaksi dari CSV]
2. **Menu 2:** [Jelaskan singkat: mengurutkan transaksi berdasarkan Sales dengan pilihan Insertion Sort / Merge Sort]
3. **Menu 3:** [Jelaskan singkat: simulasi laporan harian staf finance dengan k = 10 data baru]
4. **Menu 4:** [Jelaskan singkat: menjalankan benchmark otomatis 10 ukuran × 3 skenario, grafik ASCII, dan ekspor CSV]

---

## 5. Screenshot Aplikasi yang Sedang Berjalan

![Demo Aplikasi CLI](screenshots/demo_cli.png)

**Penjelasan Tampilan:**
- [Jelaskan apa yang terlihat pada screenshot di atas: pembacaan 9.994 baris CSV, menu utama, hasil pengurutan Sales terkecil/terbesar beserta waktu eksekusi (ms) & jumlah perbandingan C(n), serta output grafik ASCII/benchmark.]

---

## 6. Hasil Pengujian & Grafik Perbandingan Running Time

### Metodologi Pengujian
- **Ukuran Input ($n$):** `100, 200, 400, 600, 800, 1.000` *(sampling data asli)* dan `5.000, 10.000, 50.000, 100.000` *(sampling & duplikasi/bootstrap untuk $n > 9.994$)*.
- **Skenario Uji:** Hampir Terurut ($k = 10$ transaksi baru di akhir), Acak (*average case*), dan Terurut Terbalik (*worst case*).
- **Pengukuran Waktu:** Memakai `System.nanoTime()` murni pada pemanggilan `strategi.sort(data)`, didahului *JVM warm-up*, dan dirata-ratakan ($5\times$ untuk $n \le 10.000$, $3\times$ untuk $n \ge 50.000$).
- **Spesifikasi Perangkat Uji:** [Isi CPU, RAM, OS, dan versi JDK laptop Anda]

### 6.1 Skenario Hampir Terurut (Best Case Praktis, $k = 10$)
![Grafik Running Time Hampir Terurut](screenshots/grafik_hampir_terurut.png)

### 6.2 Skenario Data Acak (Average Case)
![Grafik Running Time Data Acak](screenshots/grafik_acak.png)

### 6.3 Skenario Terurut Terbalik (Worst Case)
![Grafik Running Time Terbalik](screenshots/grafik_terbalik.png)

### 6.4 Perbandingan Jumlah Operasi Dasar $C(n)$
![Grafik Operasi Dasar C(n)](screenshots/grafik_operasi_dasar.png)

### 6.5 Ringkasan Data Benchmark (`hasil/hasil_benchmark.csv`)
| Ukuran ($n$) | Skenario | Insertion Sort (ms) | $C(n)$ Insertion | Merge Sort (ms) | $C(n)$ Merge |
| :-: | :--- | :-: | :-: | :-: | :-: |
| 100 | Hampir Terurut | [isi] | [isi] | [isi] | [isi] |
| 1.000 | Hampir Terurut | [isi] | [isi] | [isi] | [isi] |
| 10.000 | Hampir Terurut | [isi] | [isi] | [isi] | [isi] |
| 100.000 | Hampir Terurut | [isi] | [isi] | [isi] | [isi] |
| 100 | Acak | [isi] | [isi] | [isi] | [isi] |
| 1.000 | Acak | [isi] | [isi] | [isi] | [isi] |
| 10.000 | Acak | [isi] | [isi] | [isi] | [isi] |
| 100.000 | Acak | [isi] | [isi] | [isi] | [isi] |
| 100 | Terbalik | [isi] | [isi] | [isi] | [isi] |
| 1.000 | Terbalik | [isi] | [isi] | [isi] | [isi] |
| 10.000 | Terbalik | [isi] | [isi] | [isi] | [isi] |
| 100.000 | Terbalik | [isi] | [isi] | [isi] | [isi] |

*(Catatan: Anda boleh mencantumkan seluruh 10 ukuran atau menautkan file lengkapnya di `[hasil/hasil_benchmark.csv](hasil/hasil_benchmark.csv)`).*

---

## 7. Rangkuman Kelas Kompleksitas Algoritma

- **Ukuran Input:** $n$ (jumlah transaksi)
- **Operasi Dasar:** Perbandingan nilai `Sales` antar dua objek `Transaksi`

| Algoritma | Pendekatan | Best Case | Hampir Terurut ($k$ konstan) | Average Case | Worst Case | Kompleksitas Ruang | Stabilitas |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Insertion Sort** | Iteratif | $\Theta(n)$ | $\Theta(n)$ | $\Theta(n^2)$ | $\Theta(n^2)$ | $\Theta(1)$ (*in-place*) | *Stable* |
| **Merge Sort** | Rekursif | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n)$ | *Stable* |

### Ringkasan Penurunan Matematis
- **Insertion Sort (Metode Sigma):** [Tulis ringkas rumus $C_{\text{best}}(n)$, $C(n, k)$, $C_{\text{avg}}(n)$, dan $C_{\text{worst}}(n)$ dari perhitungan manual Anda.]
- **Merge Sort (Relasi Rekurensi & Substitusi):** [Tulis ringkas relasi $C(n) = 2C(n/2) + (n-1)$, $C(1) = 0$ hingga diperoleh $n \log_2 n - n + 1 \in \Theta(n \log n)$.]

---

## 8. Analisis Perbandingan & Mini ADR

### 8.1 Analisis Kesesuaian Hasil Empiris dengan Teori
1. **Validasi Jumlah Operasi Dasar $C(n)$:** [Bandingkan angka teori mis. $\frac{n(n-1)}{2}$ dengan hasil nyata program di tabel, termasuk jelaskan selisih tipis di $n = 100.000$ akibat nilai `Sales` kembar hasil *bootstrap*.]
2. **Validasi Rasio Penggandaan (*Doubling Ratio* $50.000 \to 100.000$):** [Jelaskan bahwa saat $n$ naik $2\times$, waktu Insertion Sort pada data Acak/Terbalik naik $\approx 4\times$ (bukti $\Theta(n^2)$), pada Hampir Terurut naik $\approx 2\times$ (bukti $\Theta(n)$), dan Merge Sort naik $\approx 2\times$ (bukti $\Theta(n \log n)$).]
3. **Pengaruh Konstanta $c_{op}$ & Titik Potong (*Crossover Point*):** [Jelaskan mengapa pada data sangat kecil ($n \le 200$) Insertion Sort bisa sedikit lebih cepat dari Merge Sort karena bekerja *in-place* tanpa alokasi array sementara.]

### 8.2 Mini ADR (Architecture Decision Record)
- **Status:** Diterima (*Accepted*)
- **Konteks:** [Jelaskan 2 kondisi kerja nyata staf finance: (1) mengurutkan ulang seluruh data transaksi dari nol saat audit/rekonsiliasi bulanan, dan (2) memperbarui laporan yang sudah terurut saat masuk sedikit transaksi harian baru.]
- **Keputusan:**
  - Gunakan **Insertion Sort** ketika [tulis kondisinya: data sudah hampir terurut / pembaruan inkremental dengan jumlah data baru $k$ kecil, atau ukuran data sangat kecil $n \le 200$].
  - Gunakan **Merge Sort** ketika [tulis kondisinya: mengurutkan data besar dari nol, data acak, atau urutan data tidak diketahui/berpotensi terbalik].
- **Alasan & Bukti Empiris:** [Masukkan angka perbandingan dari benchmark $n = 100.000$ Anda untuk mendukung keputusan di atas.]
- **Konsekuensi:** [Jelaskan keuntungan penggunaan **Strategy Pattern** (`ISortStrategy`) sehingga aplikasi dapat mengganti algoritma sesuai skenario tanpa mengubah kode pemanggil, serta *trade-off* memori $\Theta(n)$ pada Merge Sort.]

---

## 9. Referensi

1. Chowdhury, V. *Superstore Dataset Final* — Kaggle: https://www.kaggle.com/datasets/vivek468/superstore-dataset-final