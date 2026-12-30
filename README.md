# Analisis Perbandingan Insertion Sort (Iteratif) dan Merge Sort (Rekursif) untuk Pengurutan Transaksi Penjualan Superstore

> Tugas Besar Mata Kuliah **Analisis Kompleksitas Algoritma (CII2C2)**  
> Program Studi S1 Rekayasa Perangkat Lunak — Fakultas Informatika, Telkom University

---

## 1. Identitas

| No | Nama Lengkap | NIM | Kelas |
| :-: | :--- | :---: | :---: |
| 1 | Rhaihan Aditya Hidayat | 103022500105 | SE-49-01 |

---

## 2. Deskripsi Studi Kasus Permasalahan

### Latar Belakang & User Story
> *"Sebagai staf finance, saya ingin mengurutkan daftar transaksi berdasarkan nilai penjualan, sehingga saya bisa menyusun laporan performa penjualan dengan cepat."*

Dalam operasional perusahaan ritel, staf *finance* rutin menyusun laporan transaksi penjualan terendah hingga tertinggi untuk evaluasi performa produk, audit diskon, dan rekonsiliasi laporan bulanan maupun pembaruan harian. Pemilihan algoritma pengurutan sangat menentukan kecepatan penyusunan laporan ketika jumlah transaksi meningkat dari ratusan menjadi puluhan hingga ratusan ribu baris—serta berbeda kebutuhannya antara **mengurutkan ulang data besar dari nol** dibanding **memperbarui laporan yang sudah terurut dengan sedikit transaksi baru**.

### Dataset yang Digunakan
- **Nama Dataset:** Superstore Dataset (`data/Sample - Superstore.csv`)
- **Sumber:** https://www.kaggle.com/datasets/vivek468/superstore-dataset-final
- **Jumlah Data:** **9.994** baris transaksi valid (21 kolom, `0` baris gagal dimuat dengan encoding `windows-1252` dan parser karakter-per-karakter untuk menangani koma & kutip ganda di nama produk)
- **Kolom yang Dipakai:**
  - `Sales` *(indeks 17)* — **kunci utama pengurutan** (nilai penjualan)
  - `Order ID` *(indeks 1)*, `Category` *(indeks 14)*, `Discount` *(indeks 19)* — kolom pendukung laporan staf *finance*

---

## 3. Deskripsi Algoritma, Arsitektur, & Alasan Relevansi

Seluruh algoritma diimplementasikan sendiri dari nol **tanpa** menggunakan fungsi sort bawaan Java (`Arrays.sort()`, `Collections.sort()`, `Stream.sorted()`, dsb.).

### 3.1 Insertion Sort (Pendekatan Iteratif)
Algoritma pengurutan iteratif (*in-place*, ruang $\Theta(1)$) yang membangun bagian terurut di sisi kiri array satu elemen demi satu elemen. Setiap elemen `kunci = data[i]` dibandingkan ke kiri (`data[j]`) dan elemen yang lebih besar digeser ke kanan hingga ditemukan posisi yang tepat. Penggunaan operator `>` (bukan `>=`) menjaga sifat ***stable sort*** agar transaksi dengan nilai `Sales` sama tidak tertukar urutannya.

**Pseudocode:**
```text
procedure InsertionSort(in/out data : array[0..n-1] of Transaksi)
    perbandingan <- 0
    if data == null or n <= 1 then
        return
    endif

    for i <- 1 to n - 1 do
        kunci <- data[i]
        j <- i - 1
        while j >= 0 do
            perbandingan <- perbandingan + 1                 // Operasi dasar
            if data[j].sales > kunci.sales then              // '>' agar stable
                data[j + 1] <- data[j]
                j <- j - 1
            else
                break
            endif
        endwhile
        data[j + 1] <- kunci
    endfor
endprocedure
```

### 3.2 Merge Sort (Pendekatan Rekursif)
Algoritma pengurutan berbasis ***Divide and Conquer*** yang secara rekursif membelah array menjadi dua sub-array sama besar hingga tersisa 1 elemen (*base case*), lalu menggabungkan kembali kedua belahan yang sudah terurut melalui tahap `merge()`. Untuk efisiensi memori, satu array bantu `penyangga` berukuran $n$ dialokasikan **satu kali** di awal `sort()` lalu dipakai ulang selama proses rekursi (kompleksitas ruang $\Theta(n)$). Penggunaan `<=` saat penggabungan menjaga sifat ***stable sort***.

**Pseudocode:**
```text
procedure MergeSort(in/out data : array of Transaksi, in kiri, kanan : integer)
    if kiri >= kanan then                                    // Base case: T(1) = 0
        return
    endif

    tengah <- kiri + (kanan - kiri) div 2                    // Divide
    MergeSort(data, kiri, tengah)                            // Recursive case kiri  : T(n/2)
    MergeSort(data, tengah + 1, kanan)                       // Recursive case kanan : T(n/2)
    Merge(data, kiri, tengah, kanan)                         // Combine              : +(n - 1)
endprocedure

procedure Merge(in/out data : array of Transaksi, in kiri, tengah, kanan : integer)
    for x <- kiri to kanan do
        penyangga[x] <- data[x]
    endfor

    i <- kiri
    j <- tengah + 1
    k <- kiri
    while i <= tengah and j <= kanan do
        perbandingan <- perbandingan + 1                     // Operasi dasar
        if penyangga[i].sales <= penyangga[j].sales then     // '<=' agar stable
            data[k] <- penyangga[i]
            i <- i + 1
        else
            data[k] <- penyangga[j]
            j <- j + 1
        endif
        k <- k + 1
    endwhile

    while i <= tengah do
        data[k] <- penyangga[i]; i <- i + 1; k <- k + 1
    endwhile
    while j <= kanan do
        data[k] <- penyangga[j]; j <- j + 1; k <- k + 1
    endwhile
endprocedure
```

### 3.3 Relevansi, Arsitektur, & Class Diagram
- **Relevansi:** Studi kasus staf *finance* memiliki dua pola kerja kontras—pengurutan data besar acak/terbalik dari nol (keunggulan **Merge Sort** $\Theta(n \log n)$) dan pembaruan laporan harian yang sudah hampir terurut dengan sedikit transaksi baru (keunggulan **Insertion Sort** $\Theta(n)$ *in-place*).
- **Arsitektur & Pola Desain:** Dibangun sebagai **Java CLI** dengan pola **Monolith MVC Tanpa View** (`model`, `service`, `controller`), **Strategy Pattern** (`ISortStrategy`), dan prinsip **SOLID**:
  - **S (Single Responsibility):** seluruh `service/` dan `model/` bebas dari `System.out.println`; tampilan terminal hanya ditangani `Main` dan `controller/`.
  - **O & D (Open/Closed & Dependency Inversion):** `SortService`, `DataService`, `BenchmarkService`, dan `TransaksiController` hanya bergantung pada interface `ISortStrategy`, bukan class konkret `InsertionSort`/`MergeSort`.
  - **L & I (Liskov Substitution & Interface Segregation):** `ISortStrategy` hanya berisi 3 kontrak inti dan kedua implementasinya dapat saling menggantikan tanpa mengubah pemanggil.

File sumber diagram UML (hitam-putih): [`class_diagram.drawio`](class_diagram.drawio)

```mermaid
classDiagram
  class Main {
    -Scanner input$
    -Transaksi[] daftarTransaksi$
    +main(String[] args)$ void
    -tampilkanMenu()$ void
  }

  class TransaksiController {
    -Scanner input
    -SortService sortService
    -DataService dataService
    -ISortStrategy[] daftarStrategi
    +TransaksiController(input, sortService, dataService, daftarStrategi)
    +tampilkanTransaksi(Transaksi[] data, int jumlah) void
    +menuUrutkan(Transaksi[] data) void
    -bacaAngka(String pesan) int
  }

  class BenchmarkController {
    -BenchmarkService benchmarkService
    +BenchmarkController(BenchmarkService benchmarkService)
    +jalankan(Transaksi[] sumber) void
    -cetakTabel(ArrayList~HasilSort~ hasil, String[] daftarSkenario) void
    -cetakGrafikAscii(ArrayList~HasilSort~ hasil, String skenario) void
  }

  class ISortStrategy {
    <<interface>>
    +sort(Transaksi[] data) void
    +getJumlahPerbandingan() long
    +getNama() String
  }

  class InsertionSort {
    -long perbandingan
    +sort(Transaksi[] data) void
    +getJumlahPerbandingan() long
    +getNama() String
  }

  class MergeSort {
    -long perbandingan
    -Transaksi[] penyangga
    +sort(Transaksi[] data) void
    -mergeSort(Transaksi[] data, int kiri, int kanan) void
    -merge(Transaksi[] data, int kiri, int tengah, int kanan) void
    +getJumlahPerbandingan() long
    +getNama() String
  }

  class SortService {
    -ISortStrategy strategi
    +setStrategi(ISortStrategy strategi) void
    +urutkan(Transaksi[] data, String skenario) HasilSort
  }

  class DataService {
    -Random random
    -ISortStrategy pengurut
    -int barisGagal
    +DataService(ISortStrategy pengurut)
    +bacaCsv(String path) Transaksi[]
    +getBarisGagal() int
    -cariFileCsv(String path) File
    -parseBaris(String baris) String[]
    +salin(Transaksi[] data) Transaksi[]
    +sampelAcak(Transaksi[] sumber, int n) Transaksi[]
    +hampirTerurut(Transaksi[] sumber, int n, int k) Transaksi[]
    +terbalik(Transaksi[] sumber, int n) Transaksi[]
    +sudahTerurut(Transaksi[] data) boolean
  }

  class BenchmarkService {
    -int[] UKURAN
    -SortService sortService
    -DataService dataService
    -ISortStrategy[] daftarStrategi
    +BenchmarkService(sortService, dataService, daftarStrategi)
    +pemanasanJvm(Transaksi[] sumber) void
    +jalankanSkenario(Transaksi[] sumber, String skenario) ArrayList~HasilSort~
    +simpanCsv(ArrayList~HasilSort~ hasil, String path) File
    -siapkanPathOutput(String path) File
  }

  class Transaksi {
    -String orderId
    -String category
    -double sales
    -double discount
    +Transaksi(orderId, category, sales, discount)
    +getOrderId() String
    +getCategory() String
    +getSales() double
    +getDiscount() double
    +toString() String
  }

  class HasilSort {
    -String algoritma
    -String skenario
    -int n
    -double waktuMs
    -long perbandingan
    +HasilSort(algoritma, skenario, n, waktuMs, perbandingan)
    +getAlgoritma() String
    +getSkenario() String
    +getN() int
    +getWaktuMs() double
    +getPerbandingan() long
  }

  ISortStrategy <|.. InsertionSort
  ISortStrategy <|.. MergeSort
  SortService o-- ISortStrategy
  DataService o-- ISortStrategy
  BenchmarkService o-- ISortStrategy
  TransaksiController o-- ISortStrategy
  SortService ..> HasilSort
  DataService ..> Transaksi
  Main --> TransaksiController
  Main --> BenchmarkController
  Main --> DataService
  TransaksiController --> SortService
  TransaksiController --> DataService
  BenchmarkController --> BenchmarkService
  BenchmarkController ..> HasilSort
  BenchmarkService --> SortService
  BenchmarkService --> DataService
```

**Struktur Folder Repositori (11 File Sumber Java):**
```text
TugasBesar/
├── README.md
├── class_diagram.drawio
├── data/
│   └── Sample - Superstore.csv
├── hasil/
│   └── hasil_benchmark.csv
├── screenshots/
│   ├── grafik_hampir_terurut.png
│   ├── grafik_acak.png
│   ├── grafik_terbalik.png
│   └── grafik_operasi_dasar.png
└── src/
    ├── Main.java
    ├── model/
    │   ├── Transaksi.java
    │   └── HasilSort.java
    ├── service/
    │   ├── ISortStrategy.java
    │   ├── InsertionSort.java
    │   ├── MergeSort.java
    │   ├── SortService.java
    │   ├── DataService.java
    │   └── BenchmarkService.java
    └── controller/
        ├── TransaksiController.java
        └── BenchmarkController.java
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
Saat dijalankan, aplikasi otomatis memuat seluruh **9.994 transaksi Superstore** dan langsung menampilkan **5 sampel transaksi awal**, lalu menampilkan menu ringkas:
1. **`[1] Urutkan Transaksi`:** memilih algoritma (`Insertion Sort` / `Merge Sort`), memilih seluruh dataset asli (`9.994`) atau menentukan ukuran `n` & skenario sendiri (`Acak`, `Hampir Terurut k = 10`, atau `Terbalik`), lalu menampilkan waktu eksekusi `T(n)` (ms), jumlah perbandingan `C(n)`, status verifikasi terurut, serta 5 transaksi `Sales` terkecil & 5 terbesar.
2. **`[2] Benchmark Lengkap`:** melakukan pemanasan JVM, menguji 10 ukuran input (`100` s.d. `100.000`) × 3 skenario, mencetak tabel perbandingan dan grafik batang ASCII di terminal, serta mengekspor hasil ke `hasil/hasil_benchmark.csv`.
3. **`[0] Keluar`:** menutup aplikasi.

---

## 5. Contoh Output Aplikasi CLI Saat Dijalankan

```text
Dataset dimuat: 9994 transaksi (gagal: 0)

No    | Order ID         | Category         | Sales       | Discount
1     | CA-2016-152156   | Furniture        | $    261,96 |     0%
2     | CA-2016-152156   | Furniture        | $    731,94 |     0%
3     | CA-2016-138688   | Office Supplies  | $     14,62 |     0%
4     | US-2015-108966   | Furniture        | $    957,58 |    45%
5     | US-2015-108966   | Office Supplies  | $     22,37 |    20%

[1] Urutkan Transaksi  [2] Benchmark Lengkap  [0] Keluar
Pilih menu: 1

[Insertion Sort | Asli | n=9994] T(n) = 152,5726 ms | C(n) = 24989875 | Terurut = YA

5 Sales Terkecil:
1     | US-2017-102288   | Office Supplies  | $      0,44 |    80%
2     | CA-2017-124114   | Office Supplies  | $      0,56 |    80%
...
5 Sales Terbesar:
9993  | CA-2016-118689   | Technology       | $  17499,95 |     0%
9994  | CA-2014-145317   | Technology       | $  22638,48 |    50%

[Merge Sort | Asli | n=9994] T(n) = 5,6495 ms | C(n) = 120246 | Terurut = YA

[Insertion Sort | Hampir Terurut | n=10000] T(n) = 0,8218 ms | C(n) = 56324 | Terurut = YA
[Merge Sort     | Hampir Terurut | n=10000] T(n) = 4,5452 ms | C(n) = 69098 | Terurut = YA
```

**Penjelasan Tampilan:**
- Seluruh 9.994 transaksi Superstore berhasil dibaca (`gagal: 0`).
- Pada data mentah `9.994` transaksi (selalu disalin terlebih dahulu via `dataService.salin()`), Merge Sort memotong jumlah perbandingan dari **24,99 juta** menjadi **120.246** (~27× lebih cepat).
- Sebaliknya, pada skenario **Hampir Terurut (`n = 10.000`, `k = 10`)**, Insertion Sort justru **5,5× lebih cepat** (`0,82 ms` vs `4,55 ms`).

---

## 6. Hasil Pengujian & Grafik Perbandingan Running Time

### Metodologi Pengujian
- **Ukuran Input ($n$):** `100, 200, 400, 600, 800, 1.000` *(sampling tanpa pengembalian dari data asli)* dan `5.000, 10.000, 50.000, 100.000` *(sampling & bootstrap/duplikasi data asli untuk $n > 9.994$)*.
- **Skenario Uji:**
  1. **Hampir Terurut:** $n - 10$ data pertama diurutkan menaik + **$k = 10$** transaksi acak baru di bagian akhir (*best case* praktis Insertion Sort).
  2. **Acak:** sampel acak (*average case*, `Random(42)` agar reprodusibel).
  3. **Terbalik:** data diurutkan menurun lalu diurutkan kembali menaik (*worst case* Insertion Sort).
- **Pengukuran Waktu:** `System.nanoTime()` hanya mengapit `strategi.sort(data)`, didahului pemanasan JVM (5 putaran `n = 4.000` & `n = 10.000`), dan dirata-ratakan (5× untuk $n \le 10.000$, 3× untuk $n \ge 50.000$) pada salinan data identik untuk kedua algoritma.
- **Spesifikasi Perangkat Uji:** Windows 11 64-bit, Prosesor AMD64 (12 *logical cores*), Java HotSpot 64-Bit Server VM (JDK `26.0.2.1`).

### 6.1 Skenario Hampir Terurut (Best Case Praktis, $k = 10$)
![Grafik Running Time Hampir Terurut](screenshots/grafik_hampir_terurut.png)

### 6.2 Skenario Data Acak (Average Case)
![Grafik Running Time Data Acak](screenshots/grafik_acak.png)

### 6.3 Skenario Terurut Terbalik (Worst Case)
![Grafik Running Time Terbalik](screenshots/grafik_terbalik.png)

### 6.4 Perbandingan Jumlah Operasi Dasar $C(n)$
![Grafik Operasi Dasar C(n)](screenshots/grafik_operasi_dasar.png)

### 6.5 Data Lengkap Benchmark ([`hasil/hasil_benchmark.csv`](hasil/hasil_benchmark.csv))

#### Skenario Hampir Terurut ($k = 10$ transaksi baru)
| Ukuran ($n$) | Insertion Sort (ms) | $C(n)$ Insertion | Merge Sort (ms) | $C(n)$ Merge |
| :-: | :-: | :-: | :-: | :-: |
| 100 | 0,0039 | 577 | 0,0111 | 382 |
| 200 | 0,0052 | 1.151 | 0,0201 | 846 |
| 400 | 0,0086 | 2.222 | 0,0348 | 1.867 |
| 600 | 0,0232 | 3.839 | 0,0868 | 2.966 |
| 800 | 0,0281 | 4.730 | 0,1176 | 4.103 |
| 1.000 | 0,0337 | 6.051 | 0,1631 | 5.102 |
| 5.000 | 0,1034 | 26.359 | 0,5125 | 32.075 |
| 10.000 | 0,2456 | 64.218 | 1,0482 | 69.093 |
| 50.000 | 1,2261 | 305.892 | 5,6233 | 402.067 |
| 100.000 | **2,0072** | 559.548 | 11,8227 | 854.023 |

#### Skenario Acak (*Average Case*)
| Ukuran ($n$) | Insertion Sort (ms) | $C(n)$ Insertion | Merge Sort (ms) | $C(n)$ Merge |
| :-: | :-: | :-: | :-: | :-: |
| 100 | **0,0115** | 2.604 | 0,0131 | 541 |
| 200 | 0,0355 | 10.139 | **0,0294** | 1.277 |
| 400 | 0,1288 | 40.323 | 0,0626 | 2.968 |
| 600 | 0,2682 | 90.167 | 0,1025 | 4.795 |
| 800 | 0,4690 | 161.106 | 0,1427 | 6.718 |
| 1.000 | 0,7269 | 248.488 | 0,1846 | 8.715 |
| 5.000 | 18,7988 | 6.245.364 | 1,3093 | 55.226 |
| 10.000 | 78,4017 | 25.101.120 | 2,5421 | 120.421 |
| 50.000 | 2.396,2376 | 626.232.088 | 14,6700 | 718.073 |
| 100.000 | 9.191,4103 | 2.500.118.779 | **30,3159** | 1.536.619 |

#### Skenario Terurut Terbalik (*Worst Case* Insertion Sort)
| Ukuran ($n$) | Insertion Sort (ms) | $C(n)$ Insertion | Merge Sort (ms) | $C(n)$ Merge |
| :-: | :-: | :-: | :-: | :-: |
| 100 | 0,0175 | 4.950 | 0,0096 | 316 |
| 200 | 0,0546 | 19.899 | 0,0138 | 734 |
| 400 | 0,2159 | 79.795 | 0,0293 | 1.679 |
| 600 | 0,4903 | 179.688 | 0,0459 | 2.684 |
| 800 | 0,9257 | 319.579 | 0,0668 | 3.774 |
| 1.000 | 1,3899 | 499.458 | 0,0818 | 4.979 |
| 5.000 | 42,3218 | 12.495.539 | 0,5516 | 30.954 |
| 10.000 | 186,1086 | 49.981.800 | 1,2222 | 69.799 |
| 50.000 | 4.713,2809 | 1.249.557.447 | 6,3414 | 432.745 |
| 100.000 | 17.582,2722 | 4.998.157.798 | **12,7116** | 929.845 |

---

## 7. Rangkuman Kelas Kompleksitas Algoritma

- **Ukuran Input:** $n$ (`data.length`, jumlah transaksi)
- **Operasi Dasar:** Perbandingan nilai `Sales` antar dua objek `Transaksi`

| Algoritma | Pendekatan | Best Case | Hampir Terurut ($k$ konstan) | Average Case | Worst Case | Kompleksitas Ruang | Stabilitas |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Insertion Sort** | Iteratif | $\Theta(n)$ | $\Theta(n)$ | $\Theta(n^2)$ | $\Theta(n^2)$ | $\Theta(1)$ (*in-place*) | *Stable* (`>`) |
| **Merge Sort** | Rekursif | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n)$ (`penyangga[]`) | *Stable* (`<=`) |

### Ringkasan Penurunan Matematis
1. **Insertion Sort (Iteratif — Metode Sigma):**
   - **Best Case (terurut menaik):** setiap `i` dari `1` s.d. `n - 1` langsung `break` setelah 1 perbandingan:
     $$T_{\text{best}}(n) = \sum_{i=1}^{n-1} 1 = n - 1 \in \Omega(n) \text{ dan } \Theta(n)$$
   - **Hampir Terurut ($k = 10$ transaksi baru di akhir):**
     $$T(n, 10) \le (n - 11) + 10n = 11n - 11 \in \Theta(n)$$
   - **Worst Case (terurut terbalik):** iterasi ke-$i$ mundur penuh sebanyak $i$ kali:
     $$T_{\text{worst}}(n) = \sum_{i=1}^{n-1} i = \frac{n(n - 1)}{2} = \frac{1}{2}n^2 - \frac{1}{2}n \in O(n^2) \text{ dan } \Theta(n^2)$$
     *(Bukti formal $\Theta(n^2)$: dengan $c_1 = \frac{1}{4}$, $c_2 = \frac{1}{2}$, dan $n_0 = 2$, berlaku $\frac{1}{4}n^2 \le \frac{1}{2}n^2 - \frac{1}{2}n \le \frac{1}{2}n^2$ untuk semua $n \ge 2$).*
   - **Average Case (data acak):**
     $$T_{\text{avg}}(n) \approx \sum_{i=1}^{n-1} \frac{i}{2} = \frac{n(n - 1)}{4} \approx \frac{1}{4}n^2 \in \Theta(n^2)$$

2. **Merge Sort (Rekursif — Relasi Rekurensi, Peubah Variabel, Solusi Umum & Solusi Khusus):**
   - **Relasi rekurensi** (dari *base case* `kiri >= kanan`, 2 rekursi `mergeSort`, dan maksimal $n - 1$ perbandingan di `merge()`):
     $$T(n) = 2T\left(\frac{n}{2}\right) + n - 1 \quad (n > 1), \qquad T(1) = 0$$
   - **Peubah variabel** $n = 2^k \implies k = \log_2 n$ dan $t_k = T(2^k)$:
     $$t_k - 2t_{k-1} = 2^k - 1$$
   - **Persamaan karakteristik (non-homogen):** $(r - 2)^2(r - 1) = 0 \implies$ akar ganda $r_1 = r_2 = 2$ dan $r_3 = 1$.
   - **Solusi Umum:** $t_k = c_1 \cdot 2^k + c_2 \cdot k \cdot 2^k + c_3 \implies T(n) = c_1 n + c_2 n \log_2 n + c_3$.
   - **Nilai awal:** $T(1) = 0$, $T(2) = 1$, $T(4) = 5 \implies$ diperoleh $c_1 = -1$, $c_2 = 1$, $c_3 = 1$.
   - **Solusi Khusus:**
     $$T(n) = n \log_2 n - n + 1 \in \Theta(n \log n)$$
   - *(Pada kasus terbaik tahap `merge()`, $T_{\text{best}}(n) = \frac{1}{2} n \log_2 n \in \Theta(n \log n)$ — kelas kompleksitas tetap stabil di $\Theta(n \log n)$).*

---

## 8. Analisis Perbandingan & Mini ADR

### 8.1 Analisis Kesesuaian Hasil Empiris dengan Teori
1. **Validasi Jumlah Operasi Dasar $C(n)$:**
   - **Terbalik `n = 100` (Insertion Sort):** teori $\frac{100 \times 99}{2} = \mathbf{4.950}$, hasil nyata **`4.950`** (**100,00%** persis).
   - **Terbalik `n = 100.000` (Insertion Sort):** teori $\mathbf{4.999.950.000}$, hasil nyata **`4.998.157.798`** (**99,96%**). Selisih 0,04% disebabkan nilai `Sales` kembar dari dataset asli & *bootstrap* yang langsung berhenti (`break`) pada operator stabil `>`.
   - **Acak `n = 100.000` (Insertion Sort):** teori $\approx \frac{n^2}{4} = \mathbf{2.500.000.000}$, hasil nyata **`2.500.118.779`** (**99,995%**).
   - **Merge Sort `n = 100.000`:** hasil nyata **`1.536.619`** (Acak) dan **`929.845`** (Terbalik), berada persis di dalam rentang batas bawah ($\frac{1}{2}n\log_2 n \approx 830.482$) dan batas atas ($n\log_2 n - n + 1 \approx 1.560.965$).
2. **Validasi Rasio Penggandaan (*Doubling Ratio* $50.000 \to 100.000$):**
   - **Insertion Sort Acak:** `2.396,24 ms` → `9.191,41 ms` = **`3,84×`** ($\approx 4\times$, membuktikan $\Theta(n^2)$).
   - **Insertion Sort Terbalik:** `4.713,28 ms` → `17.582,27 ms` = **`3,73×`** ($\approx 4\times$, membuktikan $\Theta(n^2)$).
   - **Insertion Sort Hampir Terurut ($k=10$):** `1,2261 ms` → `2,0072 ms` = **`1,64×`** ($\approx 2\times$, membuktikan linear $\Theta(n)$).
   - **Merge Sort (Acak / Terbalik / Hampir Terurut):** `2,07×`, `2,00×`, dan `2,10×` (konsisten sedikit di atas $2\times$, membuktikan $\Theta(n \log n)$).
3. **Pengaruh Konstanta $c_{op}$ & Titik Potong (*Crossover Point*):**
   - Sesuai $T(n) \approx c_{op} \cdot C(n)$, nilai $c_{op}$ Insertion Sort lebih kecil karena bekerja *in-place* ($\Theta(1)$ ruang, ramah *CPU cache*) tanpa *overhead* pemanggilan rekursif maupun penyalinan array `penyangga`.
   - Dampaknya terlihat nyata pada **data Acak `n = 100`**: Insertion Sort (`0,0115 ms`) sedikit lebih cepat dari Merge Sort (`0,0131 ms`). Mulai **`n = 200`** ke atas, pertumbuhan $n^2$ mendominasi dan Merge Sort menang semakin telak hingga **303,2× lebih cepat** di `n = 100.000`.

### 8.2 Mini ADR (Architecture Decision Record)
- **Status:** Diterima (*Accepted*)
- **Konteks:** Sistem pelaporan keuangan staf *finance* menghadapi dua kebutuhan berbeda: (1) mengurutkan ulang ribuan hingga ratusan ribu transaksi acak/tak beraturan dari nol saat audit atau rekonsiliasi bulanan, dan (2) memperbarui laporan yang sudah terurut ketika masuk sedikit transaksi harian baru ($k$ kecil).
- **Keputusan:**
  - Gunakan **Insertion Sort (Iteratif)** ketika data **sudah hampir terurut** (pembaruan inkremental dengan jumlah data baru $k$ kecil/konstan) atau saat ukuran data sangat kecil ($n \le 100$).
  - Gunakan **Merge Sort (Rekursif)** ketika mengurutkan **dataset besar dari nol**, data acak, atau data yang urutannya tidak diketahui/berpotensi terbalik.
- **Alasan & Bukti Empiris:**
  - Pada `n = 100.000` skenario **Hampir Terurut ($k = 10$)**: Insertion Sort hanya butuh **`2,01 ms`** vs Merge Sort **`11,82 ms`** (**Insertion Sort 5,9× lebih cepat** dan hemat memori $\Theta(1)$).
  - Pada `n = 100.000` skenario **Acak**: Merge Sort hanya butuh **`30,32 ms`** vs Insertion Sort **`9.191,41 ms`** (**Merge Sort 303,2× lebih cepat**).
  - Pada `n = 100.000` skenario **Terbalik**: Merge Sort hanya butuh **`12,71 ms`** vs Insertion Sort **`17.582,27 ms`** (**Merge Sort 1.383,2× lebih cepat**).
- **Konsekuensi:**
  - Penerapan **Strategy Pattern** (`ISortStrategy`) dan **Dependency Inversion** memungkinkan aplikasi mengganti algoritma cukup melalui `sortService.setStrategi(...)` sesuai skenario tanpa mengubah kode pemanggil.
  - Pemilihan Merge Sort pada data besar menuntut *trade-off* memori tambahan $\Theta(n)$ untuk array bantu `penyangga`, yang tetap jauh lebih layak dibanding risiko lonjakan waktu kuadratik $\Theta(n^2)$ milik Insertion Sort.

---

## 9. Referensi

1. Levitin, A. (2012). *Introduction to the Design and Analysis of Algorithms* (3rd Ed.). Pearson.
2. Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. (2009). *Introduction to Algorithms* (3rd Ed.). MIT Press.
3. Neapolitan, R., & Naimipour, K. (2014). *Foundations of Algorithms* (5th Ed.). Jones and Bartlett Learning.
4. Chowdhury, V. *Superstore Dataset Final* — Kaggle: https://www.kaggle.com/datasets/vivek468/superstore-dataset-final
