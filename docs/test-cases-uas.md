# Test Case UAS — HydraTrack (HT-02)

Catatan pengujian Heka pada **10–11 Desember 2026**, versi UAS sebelum UI Tahap 2, di HP **Xiaomi 2201117PG**; TC-05 menggunakan unit test. Hasil historis dipertahankan sebagai catatan anggota, bukan klaim pengujian ulang versi final.

Keterangan hasil aktual: **✅ Lulus**, **❌ Gagal** (tulis defect di bagian bawah), atau kosong jika belum diuji.

| ID | Skenario | Langkah | Data uji | Hasil yang diharapkan | Hasil aktual |
| --- | --- | --- | --- | --- | --- |
| TC-01 | Membuka aplikasi dengan database kosong | Hapus data aplikasi, lalu buka HydraTrack; buka tab Riwayat | Tidak ada catatan | Dashboard menampilkan 0 mL dan 0 aktivitas tanpa crash; Riwayat menampilkan empty state "Belum ada catatan" | ✅ Lulus |
| TC-02 | Menambah catatan valid | Dashboard → Tambah → isi semua kolom → Simpan Catatan | 2026-12-10, 08:30, 250 mL, Air putih, target 2000 | Kembali ke layar sebelumnya, Snackbar "Catatan berhasil disimpan", catatan muncul di Riwayat | ✅ Lulus |
| TC-03 | Validasi kolom wajib kosong | Buka Tambah, kosongkan tanggal, waktu, jumlah, jenis → Simpan | Semua kolom kosong | Pesan error muncul di tiap kolom, data tidak tersimpan, aplikasi tidak crash | ✅ Lulus |
| TC-04 | Validasi jumlah tidak wajar | Isi jumlah dengan huruf, 0, lalu 2500 → Simpan setiap kali | "abc", 0, 2500 | Pesan error jumlah muncul, data ditolak, tombol Simpan tetap bisa ditekan | ✅ Lulus |
| TC-05 | Validasi format tanggal dan waktu | Ketik tanggal dan waktu yang salah → Simpan | 2026-13-40, 11-12-2026, 25:00 | Pesan error format tanggal/waktu muncul, data ditolak | ✅ Lulus (unit test `HydraLogicUasTest`) |
| TC-06 | Mengubah catatan | Riwayat → pilih catatan → Detail → Ubah → ganti jumlah dan jenis → Simpan Perubahan | 250 mL Air putih → 330 mL Teh | Form terisi data lama, Snackbar "Perubahan berhasil disimpan", Detail dan Riwayat menampilkan data baru | ✅ Lulus |
| TC-07 | Batal tanpa perubahan dan dengan perubahan | (a) Buka Tambah → Batal. (b) Buka Tambah, ubah jumlah → Batal / ‹ Kembali / tombol back HP → pilih "Lanjut mengisi", lalu ulangi dan pilih "Buang" | Jumlah 500 | (a) Langsung keluar tanpa dialog. (b) Dialog "Buang perubahan?" muncul; "Lanjut mengisi" mempertahankan isian, "Buang" keluar tanpa menyimpan | ✅ Lulus |
| TC-08 | Mencegah simpan ganda | Isi data valid → tekan Simpan berkali-kali dengan cepat | 200 mL Susu | Hanya satu catatan baru yang tersimpan | ✅ Lulus |
| TC-09 | Menampilkan detail sesuai ID | Riwayat → ketuk dua catatan berbeda bergantian | Dua catatan berbeda | Detail menampilkan tanggal, waktu, jumlah, jenis, target, dan catatan milik item yang diketuk | ✅ Lulus |
| TC-10 | Menghapus lewat dialog konfirmasi | Detail → Hapus Catatan → Batal; lalu Hapus Catatan → Hapus | Satu catatan | Batal tidak menghapus apa pun; Hapus menghilangkan catatan, Snackbar "Catatan berhasil dihapus", ringkasan Dashboard ikut berubah | ✅ Lulus |
| TC-11 | Filter berdasarkan tanggal | Isi data simulasi → Riwayat → pilih tanggal kemarin | Tanggal kemarin | Hanya catatan pada tanggal itu yang tampil; tanggal tanpa catatan menampilkan empty state | ✅ Lulus |
| TC-12 | Filter jenis, kombinasi, dan reset | Pilih jenis "Teh"; tambahkan filter tanggal; tekan "Reset semua filter" | Teh + tanggal kemarin | Daftar menyesuaikan setiap filter; kombinasi menampilkan irisan keduanya; reset menampilkan semua catatan lagi | ✅ Lulus |
| TC-13 | Mengurutkan riwayat | Riwayat → pilih chip Terbaru, Terlama, Volume terbesar; ulangi saat filter jenis aktif | Data simulasi | Urutan berubah sesuai pilihan tanpa menghapus filter; catatan baru tampil di bawah saat urutan "Terlama" | ✅ Lulus |
| TC-14 | Data simulasi dan 4 ringkasan Dashboard | Profile → Isi Data Simulasi → Batal; ulangi → Tambahkan; buka Dashboard | 20 catatan contoh, 7 hari | Batal tidak menambah data; Tambahkan memunculkan Snackbar "20 catatan contoh berhasil ditambahkan"; Dashboard menampilkan total cairan, jumlah aktivitas, persentase target, dan jenis terbanyak (hari ini 1.050 mL dari 3 aktivitas) | ✅ Lulus |
| TC-15 | Data tetap ada setelah aplikasi ditutup | Catat jumlah catatan → tutup paksa aplikasi dari recent apps (atau restart HP) → buka lagi | Data simulasi | Semua catatan dan ringkasan sama seperti sebelum ditutup | ✅ Lulus |
| TC-16 | Aplikasi berjalan tanpa internet | Nyalakan mode pesawat → tambah, ubah, hapus, filter, urutkan | Mode pesawat aktif | Semua fitur berjalan normal karena data disimpan lokal di Room | ✅ Lulus |

**Ringkasan historis:** 16 dari 16 skenario sesuai hasil yang diharapkan menurut catatan Heka (termasuk TC-05 yang diverifikasi melalui unit test).

## Pengujian Otomatis

| File | Jenis | Isi | Hasil |
| --- | --- | --- | --- |
| `app/src/test/.../HydraLogicUasTest.kt` | Unit test (JVM) | Validasi tanggal, waktu, jumlah, jenis, target; jenis terbanyak; ringkasan dashboard (7 test) | ✅ Lulus |
| `app/src/test/.../DataSimulasiTest.kt` | Unit test (JVM) | Data simulasi mencakup 7 hari, aman melewati pergantian bulan/tahun, lolos validasi, memakai semua jenis, ringkasan hari ini 1.050 mL (5 test) | ✅ Lulus |
| `app/src/test/.../UrutanRiwayatTest.kt` | Unit test (JVM) | Urutan terbaru, terlama, volume terbesar, daftar kosong (4 test) | ✅ Lulus |
| `app/src/androidTest/.../HydrationRepositoryTest.kt` | Instrumented test (Room in-memory, di HP) | Create, read all, read by id, update, delete, filter, ringkasan (6 test) | ✅ Lulus |
| `app/src/androidTest/.../HydraNavigationTest.kt` | Instrumented UI test | Navigasi antar layar (dibuat oleh Lucas), 6 test | ✅ Lulus 6/6 pada percobaan terakhir, 15 Des 2026 |

### Laporan 15 Desember 2026 — Lucas

| Kelas / kelompok | Jumlah | Lulus | Gagal | Dilewati |
| --- | ---: | ---: | ---: | ---: |
| DataSimulasiTest | 5 | 5 | 0 | 0 |
| ExampleUnitTest (test contoh bawaan) | 1 | 1 | 0 | 0 |
| HydraLogicUasTest | 7 | 7 | 0 | 0 |
| UrutanRiwayatTest | 4 | 4 | 0 | 0 |
| Total unit test | 17 | 17 | 0 | 0 |
| HydraNavigationTest (vivo I2505, Android 16) | 6 | 6 | 0 | 0 |
| Total laporan terbaru | 23 | 23 | 0 | 0 |

Durasi unit test 0,846 detik; UI navigation test 15,884 detik menurut laporan yang diperlihatkan. Percobaan UI test sebelumnya sempat gagal saat perangkat tidak terhubung dan saat Activity berada pada state CREATED, bukan RESUMED. Percobaan ulang berhasil; kestabilan berulang belum disimpulkan. Tes Repository 6/6 dilaporkan Heka secara terpisah dan tidak ditambahkan ke total 23 laporan terbaru.

Bukti: [Build](testing/01_Build_Successful.jpeg), [Unit Test](testing/02_Unit_Test.jpeg), [Unit Test tambahan](testing/02_Unit_Test%202.jpeg), [UI Navigation](testing/03_UI_Navigation_Test.jpeg), [konfirmasi hapus](testing/04_Konfirmasi_Hapus.jpeg), [validasi input](testing/05_Validasi_Input.jpeg), [konfirmasi batal](testing/06_Konfirmasi_Batal.jpeg), [Git](testing/08_Git_Commit.jpeg). Kedua file Unit Test perlu dicocokkan isinya jika ingin memilih satu laporan utama. Screenshot layar kecil tidak dikumpulkan.

## Defect yang Ditemukan dan Perbaikannya

| No | Defect | Perbaikan | Commit |
| --- | --- | --- | --- |
| 1 | Menekan back di form yang sudah diisi langsung membuang isian tanpa peringatan | Dialog "Buang perubahan?" untuk tombol Batal, ‹ Kembali, dan back HP saat isian berubah | `add discard-changes confirmation and prevent double save on form` |
| 2 | Menekan Simpan berkali-kali dengan cepat bisa menyimpan catatan ganda | Tombol Simpan dan Batal dinonaktifkan setelah data valid dikirim | `add discard-changes confirmation and prevent double save on form` |

## Verifikasi sebelum rilis APK final

Ulangi TC-01 sampai TC-16 pada APK final menggunakan data simulasi (gunakan perangkat/profil uji terpisah untuk TC-01 agar tidak menghapus data yang diperlukan). Catat tanggal, perangkat, hasil aktual, dan defect apabila ada. Tabel ini tidak mengubah hasil historis di atas.

Diuji ulang oleh Heka pada **16 Desember 2026** di HP **Xiaomi 2201117PG** menggunakan versi terbaru (commit `ad9360f`, setelah penyempurnaan UI Tahap 2). Hasil: **16 dari 16 skenario lulus**, tidak ditemukan regresi.

| ID | Pemeriksaan | Hasil uji ulang APK final |
| --- | --- | --- |
| TC-01 | Database kosong | ✅ Lulus |
| TC-02 | Tambah valid | ✅ Lulus |
| TC-03 | Kolom wajib | ✅ Lulus |
| TC-04 | Jumlah tidak wajar | ✅ Lulus |
| TC-05 | Tanggal/waktu tidak valid | ✅ Lulus |
| TC-06 | Ubah catatan | ✅ Lulus |
| TC-07 | Batal dan buang perubahan | ✅ Lulus |
| TC-08 | Cegah simpan ganda | ✅ Lulus |
| TC-09 | Detail sesuai ID | ✅ Lulus |
| TC-10 | Hapus dan konfirmasi | ✅ Lulus |
| TC-11 | Filter tanggal | ✅ Lulus |
| TC-12 | Filter jenis/kombinasi/reset | ✅ Lulus |
| TC-13 | Sorting | ✅ Lulus |
| TC-14 | Data simulasi dan ringkasan | ✅ Lulus |
| TC-15 | Persistensi | ✅ Lulus |
| TC-16 | Offline | ✅ Lulus |

## Hasil Pengujian Otomatis Akhir — 15 Desember 2026

Pengujian otomatis akhir dilakukan menggunakan Gradle dan perangkat Vivo I2505 dengan Android 16.

| Jenis Pengujian | Total Test | Pass | Fail | Skipped |
|---|---:|---:|---:|---:|
| Unit Test | 17 | 17 | 0 | 0 |
| Instrumented Test | 13 | 13 | 0 | 0 |
| **Total** | **30** | **30** | **0** | **0** |

Tingkat keberhasilan pengujian otomatis: **100%**.

Durasi pengujian instrumented: 15,446 detik.

Seluruh pengujian otomatis pada laporan terakhir berhasil tanpa kegagalan maupun pengujian yang dilewati.

### Bukti Pengujian

- [Hasil Instrumented Test Akhir](testing/09_Final_Instrumented_Test.jpeg)

Hasil pengujian otomatis ini dicatat secara terpisah dari hasil pengujian fungsional manual.