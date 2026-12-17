# Changelog - HydraTrack (HT-02)

Seluruh catatan perubahan proyek HydraTrack dari versi UTS menuju UAS didokumentasikan pada file ini.

## [v2.0-uas] - Tahap UAS (dalam persiapan rilis)

### Pembaruan 16 Desember 2026
- Autentikasi Firebase: Email/Password, Google Sign-In, reset kata sandi, Guest Mode lokal, dan database Room terpisah per akun (`d2158e5`, `e0abd04`, merge `8d940e0`) — Lucas.
- Dokumentasi akhir, slide presentasi, dan ikon launcher baru (`aa77f4d`, `c12db48`, `1cb89a9`) — Lucas.
- Retest 16 skenario inti 16/16 (`f5164a1`) serta 11 test case autentikasi TC-17–TC-27 dengan hasil 11/11 — Heka.

### Pembaruan 15 Desember 2026
- Penyempurnaan layout, spacing, tipografi dan konsistensi Material 3 pada enam file UI (`03ca140`) — Lucas.
- Delapan screenshot aplikasi dan bukti pengujian (`8d558f1`) — Lucas.
- Build debug berhasil; laporan unit test 17/17 dan UI navigation test 6/6 pada percobaan terakhir.
- Dokumentasi UAS diperbarui; APK final dan tag rilis diverifikasi sebelum pengumpulan.

### Pengembangan sampai 11 Desember 2026
### Added
- Penyimpanan permanen dengan Room Database (`HydrationRecordEntity`, `HydrationDao`, `AppDatabase`) - Lucas
- Lapisan data `HydrationRepository` dan `HydrationViewModel` (StateFlow, filter, ringkasan, pesan hasil operasi) - Heka
- Navigasi 4 layar dengan Navigation Compose: Dashboard, Riwayat, Form Tambah/Ubah, Detail, ditambah Analytics dan Profile - Lucas
- CRUD lengkap dengan dialog konfirmasi hapus dan Snackbar hasil operasi - Lucas & Heka
- Filter riwayat berdasarkan tanggal dan jenis minuman - Lucas (tampilan) & Heka (logika)
- 4 ringkasan Dashboard: total cairan, jumlah aktivitas, persentase target, jenis terbanyak - Heka (logika) & Lucas (tampilan)
- Validasi tanggal (`yyyy-MM-dd`) dan catatan maksimal 100 karakter - Heka
- Konfirmasi "Buang perubahan?" dan pencegah simpan ganda pada form - Heka
- Tombol isi data simulasi 7 hari untuk demo - Heka
- Urutan riwayat: terbaru, terlama, volume terbesar - Heka
- Grafik hidrasi, progres melingkar, dan bottom bar melayang - Lucas
- Unit test logika, tes Room in-memory, dan tes navigasi UI - Heka & Lucas
- Dokumen kontrak ViewModel dan test case UAS - Heka

### Changed
- Desain baru dengan Poppins, warna gradasi, dan pengaturan tema gelap yang tersimpan - Lucas
- Data tidak lagi hilang saat aplikasi ditutup dan aplikasi berjalan tanpa internet

## [v1.0-uts] - Tahap UTS
### Added
- Antarmuka satu layar menggunakan Jetpack Compose dan Material 3
- Formulir pencatatan waktu, volume minuman (mL), jenis minuman, target harian, dan catatan opsional
- Validasi input anti-crash melalui `HydraLogic`
- Ringkasan otomatis (total volume, jumlah aktivitas, rata-rata, sisa target, dan persentase progres)
- Pengaturan tema Cerah (Light Mode) dan Gelap (Dark Mode)
