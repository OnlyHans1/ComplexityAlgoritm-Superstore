# Analisis Perbandingan Insertion Sort (Iteratif) dan Merge Sort (Rekursif) untuk Pengurutan Transaksi Penjualan Superstore

Tugas Besar Mata Kuliah **Analisis Kompleksitas Algoritma**  
S1 Rekayasa Perangkat Lunak, Fakultas Informatika, Telkom University

---

## 1. Identitas

| No | Nama Lengkap | NIM | Kelas |
| :-: | :--- | :---: | :---: |
| 1 | Rhaihan Aditya Hidayat | 103022500105 | SE-49-01 |

---

## 2. Studi Kasus dan Dataset

### User Story
> *"Sebagai staf finance, saya ingin mengurutkan daftar transaksi berdasarkan nilai penjualan, sehingga saya bisa menyusun laporan performa penjualan dengan cepat."*

Staf *finance* sering perlu mengurutkan daftar transaksi dari nilai penjualan terkecil sampai terbesar untuk menyusun laporan bulanan, cek diskon, dan audit transaksi. Kebutuhan pengurutannya terbagi dua: mengurutkan ulang data besar yang masih acak dari awal, dan memperbarui laporan lama yang sudah terurut saat masuk sedikit transaksi harian baru.

### Dataset
- **File:** `data/Sample - Superstore.csv`
- **Sumber:** https://www.kaggle.com/datasets/vivek468/superstore-dataset-final
- **Jumlah data:** **9.994** baris transaksi valid (21 kolom, `0` baris gagal dibaca).
- **Kolom yang dipakai:**
  - `Sales` (kolom ke-17): kunci utama pengurutan
  - `Order ID` (kolom ke-1), `Category` (kolom ke-14), `Discount` (kolom ke-19): data pendukung laporan

---

## 3. Algoritma dan Arsitektur


### 3.1 Insertion Sort (Iteratif)
Insertion Sort bekerja secara *in-place* (memori tambahan $\Theta(1)$) dengan membangun bagian terurut di sisi kiri array satu per satu. Setiap elemen `kunci = data[i]` dibandingkan dengan elemen di sebelah kirinya (`data[j]`), lalu elemen yang lebih besar digeser ke kanan sampai ketemu posisi yang pas. Operator `>` (bukan `>=`) dipakai supaya urutan data dengan nilai `Sales` yang sama tidak tertukar (*stable sort*).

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
            perbandingan <- perbandingan + 1
            if data[j].sales > kunci.sales then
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

### 3.2 Merge Sort (Rekursif)
Merge Sort memakai pendekatan *Divide and Conquer*. Array dibelah dua secara rekursif sampai sisa 1 elemen (*base case*), lalu kedua bagian yang sudah terurut digabung kembali lewat `merge()`. Array bantu `penyangga` berukuran $n$ dibuat sekali saja di awal `sort()` supaya tidak bolak-balik alokasi memori saat rekursi (kompleksitas ruang $\Theta(n)$). Operator `<=` menjaga sifat *stable sort*.

```text
procedure MergeSort(in/out data : array of Transaksi, in kiri, kanan : integer)
    if kiri >= kanan then
        return
    endif

    tengah <- kiri + (kanan - kiri) div 2
    MergeSort(data, kiri, tengah)
    MergeSort(data, tengah + 1, kanan)
    Merge(data, kiri, tengah, kanan)
endprocedure

procedure Merge(in/out data : array of Transaksi, in kiri, tengah, kanan : integer)
    for x <- kiri to kanan do
        penyangga[x] <- data[x]
    endfor

    i <- kiri
    j <- tengah + 1
    k <- kiri
    while i <= tengah and j <= kanan do
        perbandingan <- perbandingan + 1
        if penyangga[i].sales <= penyangga[j].sales then
            data[k] <- penyangga[i]
            i <- i + 1
        else
            data[k] <- penyangga[j]
            j <- j + 1
        endif
        k <- k + 1
    endwhile

    while i <= tengah do
        data[k] <- penyangga[i]
        i <- i + 1
        k <- k + 1
    endwhile

    while j <= kanan do
        data[k] <- penyangga[j]
        j <- j + 1
        k <- k + 1
    endwhile
endprocedure
```

### 3.3 Arsitektur dan Class Diagram
Aplikasi dibuat sebagai **Java CLI** dengan struktur **MVC Tanpa View** (`model`, `service`, `controller`) dan **Strategy Pattern** (`ISortStrategy`):
- `service/` dan `model/` tidak berisi `System.out.println`; semua output terminal ditangani `Main` dan `controller/`.
- `SortService`, `DataService`, `BenchmarkService`, dan `TransaksiController` bergantung pada interface `ISortStrategy`, bukan class konkret `InsertionSort` atau `MergeSort`, sehingga algoritma mudah ditukar.

File UML Class Diagram: [`class_diagram.drawio`](class_diagram.drawio)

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

**Struktur Folder (11 File Java):**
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

## 4. Cara Menjalankan Program

### Prasyarat
- JDK 17 atau lebih baru

### Kompilasi dan Eksekusi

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

### Menu CLI
Saat dijalankan, program otomatis memuat 9.994 transaksi Superstore dan mencetak 5 data pertama, lalu menampilkan menu:
1. **`[1] Urutkan Transaksi`:** pilih algoritma (`Insertion Sort` / `Merge Sort`), lalu pilih seluruh dataset asli (`9.994`) atau ukuran `n` & skenario sendiri (`Acak`, `Hampir Terurut k = 10`, atau `Terbalik`). Hasilnya menampilkan `T(n)` (ms), `C(n)` (jumlah perbandingan), status verifikasi terurut, serta 5 `Sales` terkecil dan 5 terbesar.
2. **`[2] Benchmark Lengkap`:** menjalankan *JVM warm-up*, menguji 10 ukuran (`100` s.d. `100.000`) pada 3 skenario, mencetak tabel dan grafik batang ASCII, lalu menyimpan hasil ke `hasil/hasil_benchmark.csv`.
3. **`[0] Keluar`:** keluar dari program.

---

## 5. Contoh Output CLI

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

Dari hasil di atas, seluruh 9.994 data terbaca tanpa error (`gagal: 0`). Pada data asli yang masih acak (selalu disalin dulu lewat `dataService.salin()`), Merge Sort jauh lebih cepat (~27×) karena perbandingannya turun dari 24,99 juta menjadi 120.246. Sebaliknya pada data hampir terurut (`n = 10.000`, `k = 10`), Insertion Sort lebih cepat 5,5× (`0,82 ms` vs `4,55 ms`).

---

## 6. Hasil Pengujian dan Grafik Running Time

### Pengaturan Pengujian
- **Ukuran input (`n`):** `100, 200, 400, 600, 800, 1.000` (sampling tanpa pengembalian dari data asli) dan `5.000, 10.000, 50.000, 100.000` (sampling dan *bootstrap*/duplikasi dari data asli untuk `n > 9.994`).
- **3 Skenario:**
  1. **Hampir Terurut:** `n - 10` data pertama sudah terurut menaik + `k = 10` data acak baru di bagian akhir.
  2. **Acak:** sampel acak dengan `Random(42)`.
  3. **Terbalik:** data diurutkan menurun dulu lalu diurutkan menaik.
- **Cara ukur:** `System.nanoTime()` hanya mengapit `strategi.sort(data)`. Sebelum dicatat dilakukan *JVM warm-up* (5 putaran `n = 4.000` dan `n = 10.000`), lalu hasil dirata-ratakan (5× untuk `n <= 10.000` dan 3× untuk `n >= 50.000`) menggunakan salinan data yang sama persis.
- **Perangkat uji:** Windows 11 64-bit, AMD64 (12 logical cores), Java HotSpot 64-Bit Server VM (JDK `26.0.2.1`).

### 6.1 Skenario Hampir Terurut (`k = 10`)
![Grafik Running Time Hampir Terurut](screenshots/grafik_hampir_terurut.png)

### 6.2 Skenario Data Acak (Average Case)
![Grafik Running Time Data Acak](screenshots/grafik_acak.png)

### 6.3 Skenario Terurut Terbalik (Worst Case)
![Grafik Running Time Terbalik](screenshots/grafik_terbalik.png)

### 6.4 Perbandingan Jumlah Operasi Dasar `C(n)`
![Grafik Operasi Dasar C(n)](screenshots/grafik_operasi_dasar.png)

### 6.5 Tabel Lengkap Benchmark ([`hasil/hasil_benchmark.csv`](hasil/hasil_benchmark.csv))

#### Skenario Hampir Terurut (`k = 10` transaksi baru)
| Ukuran (`n`) | Insertion Sort (ms) | `C(n)` Insertion | Merge Sort (ms) | `C(n)` Merge |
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

#### Skenario Acak (Average Case)
| Ukuran (`n`) | Insertion Sort (ms) | `C(n)` Insertion | Merge Sort (ms) | `C(n)` Merge |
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

#### Skenario Terurut Terbalik (Worst Case Insertion Sort)
| Ukuran (`n`) | Insertion Sort (ms) | `C(n)` Insertion | Merge Sort (ms) | `C(n)` Merge |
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

## 7. Kompleksitas Algoritma

- **Ukuran Input:** `n` (`data.length`, jumlah transaksi)
- **Operasi Dasar:** perbandingan nilai `Sales` antar dua transaksi

| Algoritma | Pendekatan | Best Case | Hampir Terurut (`k` tetap) | Average Case | Worst Case | Ruang | Stabilitas |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Insertion Sort** | Iteratif | $\Theta(n)$ | $\Theta(n)$ | $\Theta(n^2)$ | $\Theta(n^2)$ | $\Theta(1)$ (*in-place*) | *Stable* (`>`) |
| **Merge Sort** | Rekursif | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n)$ (`penyangga[]`) | *Stable* (`<=`) |

### 7.1 Penurunan Insertion Sort (Iteratif - Metode Sigma)

- **Best Case (data sudah terurut menaik):** tiap `i` dari `1` sampai `n - 1` langsung `break` setelah 1 perbandingan.

$$T_{\text{best}}(n) = \sum_{i=1}^{n-1} 1 = (n - 1) - 1 + 1 = n - 1 \in \Theta(n)$$

- **Hampir Terurut (`k = 10` data baru di akhir):**

$$T(n, 10) \le (n - 11) + 10n = 11n - 11 \in \Theta(n)$$

- **Worst Case (data terurut terbalik):** tiap iterasi `i` mundur penuh sebanyak `i` kali perbandingan.

$$T_{\text{worst}}(n) = \sum_{i=1}^{n-1} \sum_{j=0}^{i-1} 1 = \sum_{i=1}^{n-1} i = \frac{n(n - 1)}{2} = \frac{1}{2}n^2 - \frac{1}{2}n \in \Theta(n^2)$$

Bukti $\Theta(n^2)$: pilih $c_1 = \frac{1}{4}$, $c_2 = \frac{1}{2}$, dan $n_0 = 2$, sehingga $\frac{1}{4}n^2 \le \frac{1}{2}n^2 - \frac{1}{2}n \le \frac{1}{2}n^2$ berlaku untuk semua $n \ge 2$.

- **Average Case (data acak):**

$$T_{\text{avg}}(n) \approx \sum_{i=1}^{n-1} \frac{i}{2} = \frac{n(n - 1)}{4} \approx \frac{1}{4}n^2 \in \Theta(n^2)$$

### 7.2 Penurunan Merge Sort (Rekursif - Substitusi Berulang)

Karena array selalu dibelah dua (`n / 2`) pada semua urutan data, kompleksitas Merge Sort sama di semua kasus dengan 1 relasi rekurensi:

$$T(n) = 2T\left(\frac{n}{2}\right) + cn \quad (n > 1), \qquad T(1) = d$$

Penjabaran substitusi berulang:

$$T(n) = 2T\left(\frac{n}{2}\right) + cn = 4T\left(\frac{n}{4}\right) + 2cn = 8T\left(\frac{n}{8}\right) + 3cn$$

- **Bentuk Umum langkah ke `k`:**

$$T(n) = 2^k T\left(\frac{n}{2^k}\right) + kcn$$

- **Kondisi berhenti (*base case* saat ukuran menjadi 1):**

$$\frac{n}{2^k} = 1 \implies n = 2^k \implies k = \log_2 n$$

- **Solusi Umum** (substitusi $k = \log_2 n$ dan $T(1) = d$):

$$T(n) = n \cdot T(1) + cn \log_2 n = dn + cn \log_2 n \in \Theta(n \log n)$$

- **Solusi Khusus:**
  - Dengan konstanta perbandingan pada kode ($d = 0$, $c = 1$): $T(n) = n \log_2 n \in \Theta(n \log n)$.
  - Contoh untuk $n = 1.000$: $T(1.000) = 1.000d + 1.000c \log_2 1.000 \approx 1.000d + 9.966c$.
  - Pada bentuk eksak perbandingan tahap `merge()` yaitu $T(n) = 2T(n/2) + n - 1$ dengan $T(1) = 0$, solusi khususnya adalah $T(n) = n \log_2 n - n + 1 \in \Theta(n \log n)$.

---

## 8. Analisis Perbandingan dan Mini ADR

### 8.1 Pencocokan Teori dengan Hasil Pengujian
1. **Jumlah operasi dasar `C(n)`:**
   - Insertion Sort Terbalik `n = 100`: rumus `100 × 99 / 2 = 4.950`, hasil program **`4.950`** (sama persis).
   - Insertion Sort Terbalik `n = 100.000`: rumus `4.999.950.000`, hasil program **`4.998.157.798`** (99,96%; selisih tipis karena ada nilai `Sales` kembar yang langsung `break` pada tanda `>`).
   - Insertion Sort Acak `n = 100.000`: rumus `n²/4 = 2.500.000.000`, hasil program **`2.500.118.779`** (99,995%).
   - Merge Sort Acak `n = 100.000`: hasil program **`1.536.619`**, tepat di bawah batas atas `n log₂ n - n + 1 ≈ 1.560.965`.
2. **Rasio penggandaan waktu (`n = 50.000` ke `100.000`):**
   - Insertion Sort Acak dan Terbalik naik **`3,84×`** dan **`3,73×`** (mendekati `4×`, sesuai $\Theta(n^2)$).
   - Insertion Sort Hampir Terurut (`k = 10`) naik **`1,64×`** (mendekati `2×`, sesuai linear $\Theta(n)$).
   - Merge Sort di semua skenario naik **`2,00×` sampai `2,10×`** (sesuai $\Theta(n \log n)$).
3. **Titik potong (*crossover*):**
   - Di data Acak `n = 100`, Insertion Sort (`0,0115 ms`) masih sedikit lebih cepat dari Merge Sort (`0,0131 ms`) karena tidak perlu rekursi dan array bantu. Mulai `n = 200` ke atas, Merge Sort terus memimpin sampai **303,2× lebih cepat** di `n = 100.000`.

### 8.2 Mini ADR (Architecture Decision Record)
- **Status:** Accepted
- **Konteks:** Staf *finance* perlu mengurutkan data transaksi besar yang masih acak (saat audit/laporan bulanan) sekaligus memperbarui laporan lama yang sudah terurut ketika masuk sedikit transaksi harian baru.
- **Keputusan:**
  - Pakai **Insertion Sort** untuk data **hampir terurut** (update harian dengan `k` data baru kecil) atau data sangat kecil (`n <= 100`).
  - Pakai **Merge Sort** untuk mengurutkan **data besar dari nol**, data acak, atau data yang berpotensi terbalik.
- **Bukti hasil uji (`n = 100.000`):**
  - Hampir Terurut (`k = 10`): Insertion Sort **`2,01 ms`** vs Merge Sort **`11,82 ms`** (Insertion Sort **5,9× lebih cepat** dan hemat memori $\Theta(1)$).
  - Acak: Merge Sort **`30,32 ms`** vs Insertion Sort **`9.191,41 ms`** (Merge Sort **303,2× lebih cepat**).
  - Terbalik: Merge Sort **`12,71 ms`** vs Insertion Sort **`17.582,27 ms`** (Merge Sort **1.383,2× lebih cepat**).
- **Konsekuensi:**
  - Dengan Strategy Pattern (`ISortStrategy`), algoritma bisa diganti lewat `sortService.setStrategi(...)` sesuai skenario.
  - Merge Sort memakai memori tambahan $\Theta(n)$ untuk array `penyangga`, tapi jauh lebih aman daripada risiko waktu kuadratik $\Theta(n^2)$ pada Insertion Sort.

---

## 9. Referensi

1. PPT Materi Analisis Kompleksitas Algoritma - Fakultas Informatika Telkom University
4. Chowdhury, V. *Superstore Dataset Final* — Kaggle: https://www.kaggle.com/datasets/vivek468/superstore-dataset-final
