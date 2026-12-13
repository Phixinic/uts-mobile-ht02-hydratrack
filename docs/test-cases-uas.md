# Test Case UAS — HydraTrack (HT-02)

Pengujian manual di HP **Xiaomi 2201117PG**, aplikasi versi UAS (Room + 4 layar). Tanggal uji: **10–11 Desember 2026**.

Keterangan hasil aktual: **✅ Lulus**, **❌ Gagal** (tulis defect di bagian bawah), atau kosong jika belum diuji.

| ID | Skenario | Langkah | Data uji | Hasil yang diharapkan | Hasil aktual |
| --- | --- | --- | --- | --- | --- |
| TC-01 | Membuka aplikasi dengan database kosong | Hapus data aplikasi, lalu buka HydraTrack; buka tab Riwayat | Tidak ada catatan | Dashboard menampilkan 0 mL dan 0 aktivitas tanpa crash; Riwayat menampilkan empty state "Belum ada catatan" || ✅ Lulus |
| TC-02 | Menambah catatan valid | Dashboard → Tambah → isi semua kolom → Simpan Catatan | 2026-12-10, 08:30, 250 mL, Air putih, target 2000 | Kembali ke layar sebelumnya, Snackbar "Catatan berhasil disimpan", catatan muncul di Riwayat | ✅ Lulus |
| TC-03 | Validasi kolom wajib kosong | Buka Tambah, kosongkan tanggal, waktu, jumlah, jenis → Simpan | Semua kolom kosong | Pesan error muncul di tiap kolom, data tidak tersimpan, aplikasi tidak crash | ✅ Lulus |
| TC-04 | Validasi jumlah tidak wajar | Isi jumlah dengan huruf, 0, lalu 2500 → Simpan setiap kali | "abc", 0, 2500 | Pesan error jumlah muncul, data ditolak, tombol Simpan tetap bisa ditekan | ✅ Lulus |
| TC-05 | Validasi format tanggal dan waktu | Ketik tanggal dan waktu yang salah → Simpan | 2026-13-40, 11-12-2026, 25:00 | Pesan error format tanggal/waktu muncul, data ditolak | ✅ Lulus (unit test `HydraLogicUasTest`) |
| TC-06 | Mengubah catatan | Riwayat → pilih catatan → Detail → Ubah → ganti jumlah dan jenis → Simpan Perubahan | 250 mL Air putih → 330 mL Teh | Form terisi data lama, Snackbar "Perubahan berhasil disimpan", Detail dan Riwayat menampilkan data baru | ✅ Lulus |
| TC-07 | Batal tanpa perubahan dan dengan perubahan | (a) Buka Tambah → Batal. (b) Buka Tambah, ubah jumlah → Batal / ‹ Kembali / tombol back HP → pilih "Lanjut mengisi", lalu ulangi dan pilih "Buang" | Jumlah 500 | (a) Langsung keluar tanpa dialog. (b) Dialog "Buang perubahan?" muncul; "Lanjut mengisi" mempertahankan isian, "Buang" keluar tanpa menyimpan | ✅ Lulus |
| TC-08 | Mencegah simpan ganda | Isi data valid → tekan Simpan berkali-kali dengan cepat | 200 mL Susu | Hanya satu catatan baru yang tersimpan | ✅ Lulus |
| TC-09 | Menampilkan detail sesuai ID | Riwayat → ketuk dua catatan berbeda bergantian | Dua catatan berbeda | Detail menampilkan tanggal, waktu, jumlah, jenis, target, dan catatan milik item yang diketuk || ✅ Lulus |
| TC-10 | Menghapus lewat dialog konfirmasi | Detail → Hapus Catatan → Batal; lalu Hapus Catatan → Hapus | Satu catatan | Batal tidak menghapus apa pun; Hapus menghilangkan catatan, Snackbar "Catatan berhasil dihapus", ringkasan Dashboard ikut berubah || ✅ Lulus |
| TC-11 | Filter berdasarkan tanggal | Isi data simulasi → Riwayat → pilih tanggal kemarin | Tanggal kemarin | Hanya catatan pada tanggal itu yang tampil; tanggal tanpa catatan menampilkan empty state || ✅ Lulus |
| TC-12 | Filter jenis, kombinasi, dan reset | Pilih jenis "Teh"; tambahkan filter tanggal; tekan "Reset semua filter" | Teh + tanggal kemarin | Daftar menyesuaikan setiap filter; kombinasi menampilkan irisan keduanya; reset menampilkan semua catatan lagi || ✅ Lulus |
| TC-13 | Mengurutkan riwayat | Riwayat → pilih chip Terbaru, Terlama, Volume terbesar; ulangi saat filter jenis aktif | Data simulasi | Urutan berubah sesuai pilihan tanpa menghapus filter; catatan baru tampil di bawah saat urutan "Terlama" | ✅ Lulus |
| TC-14 | Data simulasi dan 4 ringkasan Dashboard | Profile → Isi Data Simulasi → Batal; ulangi → Tambahkan; buka Dashboard | 20 catatan contoh, 7 hari | Batal tidak menambah data; Tambahkan memunculkan Snackbar "20 catatan contoh berhasil ditambahkan"; Dashboard menampilkan total cairan, jumlah aktivitas, persentase target, dan jenis terbanyak (hari ini 1.050 mL dari 3 aktivitas) | ✅ Lulus |
| TC-15 | Data tetap ada setelah aplikasi ditutup | Catat jumlah catatan → tutup paksa aplikasi dari recent apps (atau restart HP) → buka lagi | Data simulasi | Semua catatan dan ringkasan sama seperti sebelum ditutup || ✅ Lulus |
| TC-16 | Aplikasi berjalan tanpa internet | Nyalakan mode pesawat → tambah, ubah, hapus, filter, urutkan | Mode pesawat aktif | Semua fitur berjalan normal karena data disimpan lokal di Room || ✅ Lulus |

**Ringkasan:** 16 dari 16 skenario sesuai dengan hasil yang diharapkan.

## Pengujian Otomatis

| File | Jenis | Isi | Hasil |
| --- | --- | --- | --- |
| `app/src/test/.../HydraLogicUasTest.kt` | Unit test (JVM) | Validasi tanggal, waktu, jumlah, jenis, target; jenis terbanyak; ringkasan dashboard (7 test) | ✅ Lulus |
| `app/src/test/.../DataSimulasiTest.kt` | Unit test (JVM) | Data simulasi mencakup 7 hari, aman melewati pergantian bulan/tahun, lolos validasi, memakai semua jenis, ringkasan hari ini 1.050 mL (5 test) | ✅ Lulus |
| `app/src/test/.../UrutanRiwayatTest.kt` | Unit test (JVM) | Urutan terbaru, terlama, volume terbesar, daftar kosong (4 test) | ✅ Lulus |
| `app/src/androidTest/.../HydrationRepositoryTest.kt` | Instrumented test (Room in-memory, di HP) | Create, read all, read by id, update, delete, filter, ringkasan (6 test) | ✅ Lulus |
| `app/src/androidTest/.../HydraNavigationTest.kt` | Instrumented UI test | Navigasi antar layar (dibuat oleh Lucas) | |

## Defect yang Ditemukan dan Perbaikannya

| No | Defect | Perbaikan | Commit |
| --- | --- | --- | --- |
| 1 | Menekan back di form yang sudah diisi langsung membuang isian tanpa peringatan | Dialog "Buang perubahan?" untuk tombol Batal, ‹ Kembali, dan back HP saat isian berubah | `add discard-changes confirmation and prevent double save on form` |
| 2 | Menekan Simpan berkali-kali dengan cepat bisa menyimpan catatan ganda | Tombol Simpan dan Batal dinonaktifkan setelah data valid dikirim | `add discard-changes confirmation and prevent double save on form` |
