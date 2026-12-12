1. Implementasikan Insertion Sort dan Merge Sort sendiri (dilarang pakai fungsi sort bawaan bahasa pemrograman).
2. Bangun aplikasi sederhana yang menjalankan fitur di atas, dengan data diambil (sampling/duplikasi bila perlu) dari dataset Superstore Dataset.
3. Uji kedua algoritma pada minimal 6 ukuran data (n = 100 s.d. 1000), dengan skenario data yang hampir terurut (best case, misalnya data baru yang ditambahkan ke data yang sudah terurut), data acak (average case), dan data terurut terbalik (worst case).
4. Sajikan hasil pengujian dalam grafik waktu eksekusi vs ukuran data.
5. Buat mini ADR (Architecture Decision Record): dalam kondisi seperti apa Insertion Sort lebih menguntungkan (data yang hampir terurut / pembaruan inkremental) dibanding Merge Sort untuk pengurutan ulang data besar dari nol.

- Import dataset Superstore Dataset, ambil minimal kolom Sales (nilai penjualan) dan kolom pendukung lain yang relevan (Category, Discount).
- Fitur urutkan daftar transaksi berdasarkan nilai penjualan, dengan dua mode algoritma yang bisa dipilih pengguna.
- Algoritma wajib: Insertion Sort (iteratif) dan Merge Sort (rekursif).
- Tampilkan waktu eksekusi (dan jumlah perbandingan, jika relevan) setiap kali pengurutan dijalankan.
- Kedua algoritma diakses lewat satu interface/kontrak yang sama (Strategy Pattern) agar bisa saling ditukar tanpa mengubah kode pemanggil.

"Sebagai staf finance, saya ingin mengurutkan daftar transaksi berdasarkan nilai penjualan, sehingga saya bisa menyusun laporan performa penjualan dengan cepat."

Merge Sort and Selection Sort

Fitur Urutkan Transaksi berdasarkan Nilai penjualan (dashboard retail)

Kolom Sales(nilai penjualan)