# Changelog - HydraTrack (HT-02)

Seluruh catatan perubahan proyek HydraTrack dari versi UTS menuju UAS didokumentasikan pada file ini.

## [Unreleased] - Tahap UAS
### Rencana Pengembangan
- Migrasi penyimpanan sementara ke Room Database (`HydrationRecordEntity`, `HydrationDao`, `AppDatabase`)
- Implementasi operasi CRUD lengkap (Tambah, Tampil, Ubah, dan Hapus dengan dialog konfirmasi)
- Pengembangan navigasi 4 layar menggunakan Navigation Compose (Dashboard, Riwayat, Form Tambah/Ubah, Detail)
- Penambahan fitur filter riwayat berdasarkan tanggal dan jenis minuman

## [v1.0-uts] - Tahap UTS
### Added
- Antarmuka satu layar menggunakan Jetpack Compose dan Material 3
- Formulir pencatatan waktu, volume minuman (mL), jenis minuman, target harian, dan catatan opsional
- Validasi input anti-crash melalui `HydraLogic`
- Ringkasan otomatis (total volume, jumlah aktivitas, rata-rata, sisa target, dan persentase progres)
- Pengaturan tema Cerah (Light Mode) dan Gelap (Dark Mode)