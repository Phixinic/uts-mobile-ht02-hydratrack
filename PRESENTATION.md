# Rencana Presentasi UAS — HydraTrack (HT-02)

Durasi sesuai panduan UAS: 15–18 menit. Rencana pembagian berikut dapat disepakati bersama sebelum presentasi.

| Bagian | Durasi | Penanggung jawab |
| --- | --- | --- |
| Masalah, pengguna, tujuan dan batas keselamatan | 2 menit | Lucas |
| Perubahan UTS menuju UAS, arsitektur dan model data | 3 menit | Lucas dan Heka |
| Demonstrasi aplikasi | 6 menit | Lucas (UI/navigasi), Heka (CRUD/data) |
| Defense individual dan live modification | 4–7 menit | Kedua anggota |

## 1. Masalah dan perubahan

Jelaskan pencatatan konsumsi minuman harian, pengguna sasaran, target pribadi dan batas keselamatan. Bandingkan prototipe UTS satu layar dan state sementara dengan enam layar, Room, CRUD, filter, sorting, ringkasan, grafik serta tema tersimpan pada UAS. Tunjukkan `v1.0-uts` dan riwayat commit.

## 2. Arsitektur

UI Compose → ViewModel → Repository → DAO → Room. Jelaskan Entity dengan tujuh atribut, primary key otomatis, lima operasi inti DAO, query filter, dan StateFlow yang diperbarui saat data berubah. Tunjukkan rancangan database serta NavGraph. Lucas menjelaskan desain dan integrasi; Heka menjelaskan pengolahan data.

## 3. Demo (data simulasi)

1. Buka Dashboard; tunjukkan empat ringkasan wajib dan grafik.
2. Tunjukkan empty state jika menggunakan database uji kosong. Tambah catatan valid: tanggal hari ini, 08:30, Air putih, 250 mL, target 2000 mL.
3. Coba jumlah 2500 mL; tunjukkan error dan data ditolak. Perbaiki input, atau batalkan dengan dialog konfirmasi.
4. Buka Records, pilih Detail, ubah 250 menjadi 330 mL dan jenis Teh. Tunjukkan perubahan data dan Snackbar.
5. Uji konfirmasi hapus: Batal dahulu, lalu Hapus pada catatan simulasi yang boleh dihapus.
6. Tunjukkan filter tanggal/jenis dan sorting; kembali ke Dashboard untuk melihat ringkasan otomatis.
7. Tutup dan buka lagi aplikasi, tunjukkan catatan tetap tersimpan. Jika memungkinkan, uji mode pesawat. Analytics, tema gelap dan data simulasi dapat ditunjukkan jika waktu cukup.

Siapkan data dan perangkat sebelum demo. Jangan menghapus data aplikasi utama tanpa backup; gunakan perangkat/profil uji untuk empty state.

## 4. Hasil dan kontribusi

Tunjukkan laporan 17 unit test dan 6 UI navigation test yang lulus pada 15 Desember 2026. Catatan Heka mencatat 16 skenario sesuai harapan pada 10–11 Desember dan 6 repository test lulus pada pengujian sebelumnya. Bedakan hasil historis dari hasil uji ulang APK final. Tunjukkan screenshot, changelog dan AI_USAGE. Snapshot `8d558f1`: Lucas 13, Heka 10, total 23 commit. Periksa jumlah terbaru sebelum presentasi.

## 5. Defense individual

| Pertanyaan | Poin jawaban |
| --- | --- |
| Mengapa Room? | Penyimpanan SQLite lokal dengan Entity, DAO dan database class; data bertahan setelah proses aplikasi ditutup. |
| Mengapa jumlah dan target Int? | Data numerik bulat diperlukan untuk total dan persentase. |
| Mengapa target ada pada Entity UAS? | Catatan UAS menyimpan target pribadi; ringkasan hari ini menggunakan target catatan terakhir pada hari ini, dengan default 2000 bila kosong. |
| Apa fungsi DAO? | Insert, getAllRecords, getRecordById, update, delete dan query filter. |
| Apa fungsi Repository dan ViewModel? | Repository menjembatani sumber data; ViewModel mengelola state, validasi, operasi, dan ringkasan. |
| Bagaimana UI otomatis berubah? | UI mengamati StateFlow/Flow; perubahan data diteruskan dari Room melalui Repository dan ViewModel. |
| Bagaimana navigasi tambah/ubah/detail? | Form menggunakan recordId 0 untuk tambah atau ID catatan untuk ubah; detail memakai ID; back stack untuk kembali. |
| Bagaimana data tidak valid ditolak? | validasiForm memeriksa input sebelum simpan; angka yang tidak bisa diparsing ditangani tanpa crash. |
| Bagaimana tema tersimpan? | Preferensi tema disimpan lokal; MaterialTheme menggunakan skema warna yang dipilih. |
| Apa beda filter dan sorting? | Filter membatasi item, sorting mengubah urutan item yang ditampilkan. |
| Apakah 23 test otomatis sama dengan 16 skenario UAS? | Tidak; jenis pengujian dan cakupannya berbeda. |
| Apakah aplikasi menentukan kebutuhan cairan medis? | Tidak, hanya pencatatan dan pemantauan target pribadi. |
| Bagaimana AI dipakai? | Jelaskan bantuan yang tercatat, perubahan pribadi, pengujian dan pemahaman sendiri. |

### Latihan live modification

- Lucas: ubah spacing, label atau warna komponen berdasarkan state, lalu build dan tunjukkan efeknya.
- Heka: ubah pesan validasi atau logika sorting, lalu jalankan test terkait.
- Keduanya: latihan menelusuri jalur simpan dari UI ke DAO dan menjelaskan perubahan ringkasan.

Panduan ini bukan file slide presentasi final; siapkan media presentasi sesuai ketentuan pengumpulan.
