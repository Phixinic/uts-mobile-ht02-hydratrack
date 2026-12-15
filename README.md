# 💧 HydraTrack (HT-02)

Aplikasi Android pencatatan konsumsi minuman harian dan pemantauan progres terhadap target pribadi pengguna. Proyek UAS Pemrograman Bergerak (SSI3140), Program Studi Sistem Informasi, Universitas Ma Chung, kelompok 2 — HealthTrack Mobile Suite. Pengembangan melanjutkan repository dan tag `v1.0-uts`.

## Anggota kelompok

| NIM | Nama | Fokus UAS |
| --- | --- | --- |
| 322410004 | Farid Heka Magfirio | Repository, ViewModel, logika, validasi, pengujian data dan dokumentasi |
| 322410010 | Lucas Vincent Kurniawan Obedius Nobel | Fondasi Room, UI/UX, navigasi, integrasi layar, pengujian UI dan dokumentasi |

## Latar belakang, pengguna, dan tujuan

Kesibukan sehari-hari dapat membuat pengguna lupa mencatat konsumsi minuman. HydraTrack membantu mahasiswa, pekerja, dan masyarakat umum mencatat aktivitas minum, melihat riwayat, dan memantau pencapaian target yang ditentukan sendiri. Aplikasi bersifat edukatif dan bukan alat diagnosis, bukan penentu kebutuhan cairan medis, serta tidak ditujukan untuk pasien dengan pembatasan cairan. Gunakan data simulasi, bukan data pribadi atau medis nyata.

## Perubahan UTS ke UAS

| Aspek | UTS (`v1.0-uts`) | UAS |
| --- | --- | --- |
| Penyimpanan | State dalam memori | Room Database lokal |
| Layar | Satu layar | Empat layar utama dan dua layar tambahan |
| Pengelolaan catatan | Pencatatan sederhana | Create, Read, Update, Delete (CRUD) |
| Riwayat | Daftar sederhana | Filter tanggal/jenis, kombinasi filter, dan sorting |
| Ringkasan | Progres dan total sederhana | Empat ringkasan utama, grafik, dan progres harian |
| Tema | Mode terang/gelap | Material 3, Poppins, preferensi tema tersimpan |
| Pengujian | 10 skenario UTS | 16 skenario UAS dan pengujian otomatis |

## Layar dan fitur

| Layar | Fungsi |
| --- | --- |
| Dashboard | Total cairan tercatat, jumlah aktivitas, persentase target hari ini, jenis minuman paling sering dicatat, grafik dan progres |
| Records (Riwayat) | LazyColumn, empty state, filter tanggal dan jenis minuman, urutan terbaru/terlama/volume terbesar |
| Form Tambah/Ubah | Input tanggal, waktu, jumlah, jenis, target, catatan; validasi, isian lama untuk edit, konfirmasi buang perubahan dan pencegah simpan ganda |
| Detail | Informasi berdasarkan ID, ubah, hapus dengan konfirmasi |
| Analytics | Visualisasi konsumsi dan statistik |
| Profile | Pengaturan tema dan generator data simulasi |

Snackbar memberi umpan balik operasi. Data dan ringkasan diperbarui melalui state yang diamati UI. Operasi inti menggunakan penyimpanan lokal, tanpa kebutuhan koneksi server.

## Teknologi dan arsitektur

Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room (SQLite), KSP, ViewModel, Coroutines/Flow dan StateFlow. Aplikasi menggunakan satu ViewModel untuk layar pada NavGraph.

```mermaid
flowchart LR
    UI[Compose UI] <--> VM[HydrationViewModel]
    VM <--> R[HydrationRepository]
    R <--> DAO[HydrationDao]
    DAO <--> DB[(Room)]
```

| Komponen | Peran |
| --- | --- |
| `HydrationRecordEntity` | Struktur tabel catatan |
| `HydrationDao` | Insert, read all/by ID, update, delete, query filter |
| `AppDatabase` | Database `hydratrack_database`, versi skema 1 |
| `HydrationRepository` | Penghubung ViewModel dan DAO |
| `HydrationViewModel` | State, operasi, filter, urutan, ringkasan dan pesan |
| `HydraLogic.kt` | Validasi dan perhitungan |
| `DataSimulasi.kt`, `UrutanRiwayat.kt` | Data demo dan pengurutan |
| `ui/navigation`, `ui/screens`, `ui/components`, `ui/theme` | Navigasi, layar, komponen reusable dan design system |

## Model data dan validasi

Tabel `hydration_records` memiliki `id` (Int, primary key auto-generated), `tanggal` (String), `waktu` (String), `jumlahMl` (Int), `jenisMinuman` (String), `targetPribadi` (Int) dan `catatan` (String). DAO menyediakan query berdasarkan tanggal, jenis dan kombinasinya.

| Input | Aturan |
| --- | --- |
| Tanggal | Wajib, format yyyy-MM-dd dan tanggal valid |
| Waktu | Wajib, format HH:mm (00:00–23:59) |
| Jumlah minuman | Bilangan bulat 1–2000 mL per catatan |
| Jenis | Wajib, pilihan yang tersedia |
| Target pribadi | Bilangan bulat 500–5000 mL |
| Catatan | Opsional, maksimal 100 karakter |

Total cairan dan jumlah aktivitas utama mencakup seluruh catatan. Persentase target menggunakan konsumsi hari ini dibanding target hari ini; target hari ini diambil dari catatan terakhir hari ini, atau 2000 mL jika belum ada. Jenis terbanyak dihitung menurut frekuensi pencatatan. Nilai target adalah pilihan pengguna, bukan anjuran medis.

Rancangan: [model database, alur navigasi dan wireframe skematis UAS](docs/rancangan-uas.md). [Wireframe UTS](docs/wireframe.png) dipertahankan sebagai arsip. [Kontrak ViewModel](docs/KONTRAK_VIEWMODEL.md).

## Cara menjalankan

1. Clone repository `https://github.com/Phixinic/uts-mobile-ht02-hydratrack.git` dan buka proyek di Android Studio.
2. Lakukan Gradle Sync. Pilih konfigurasi `app` dan perangkat Android yang kompatibel (minSdk 24).
3. Klik Run. Untuk build debug di Windows: `./gradlew.bat :app:assembleDebug`.
4. APK hasil build berada di `app/build/outputs/apk/debug/app-debug.apk`. Nama APK final pengumpulan: `UAS_PemrogramanBergerak_HT-02_HydraTrack.apk` (siapkan dan uji sebelum pengumpulan).

## Screenshot UAS

| Dashboard | Analytics | Records |
| --- | --- | --- |
| ![Dashboard](docs/screenshots/01_Dashboard.jpeg) | ![Analytics](docs/screenshots/02_Analytics.jpeg) | ![Records](docs/screenshots/03_Records.jpeg) |

| Form tambah | Form ubah | Detail |
| --- | --- | --- |
| ![Form tambah](docs/screenshots/04_Form_Tambah.jpeg) | ![Form ubah](docs/screenshots/05_Form_Ubah.jpeg) | ![Detail](docs/screenshots/06_Detail_Catatan.jpeg) |

| Profile | Mode gelap |
| --- | --- |
| ![Profile](docs/screenshots/07_Profile.jpeg) | ![Dark mode](docs/screenshots/08_Dark_Mode.jpeg) |

## Pengujian

| Pengujian | Hasil tercatat | Waktu/perangkat |
| --- | --- | --- |
| 16 skenario UAS | 16 sesuai harapan menurut catatan Heka; TC-05 menggunakan unit test | 10–11 Desember 2026, Xiaomi 2201117PG dan JVM |
| Unit test | 17/17, termasuk satu ExampleUnitTest | 15 Desember 2026, Gradle/JVM |
| UI navigation test | 6/6 pada percobaan terakhir | 15 Desember 2026, vivo I2505 (Android 16) |
| Repository test (Room in-memory) | 6 test lulus menurut catatan Heka | 8 Desember 2026, perangkat Xiaomi |

Hasil 10–11 Desember berasal dari versi sebelum penyempurnaan UI Tahap 2. Pengujian ulang alur inti pada APK final diperlukan untuk memastikan tidak ada regresi. Lihat [test case UAS](docs/test-cases-uas.md) dan [bukti pengujian](docs/testing/). [Test case UTS](docs/test-cases.md) adalah arsip.

## Kontribusi dan dokumentasi

- [Kontribusi anggota](CONTRIBUTIONS.md)
- [Catatan penggunaan AI](AI_USAGE.md)
- [Changelog](CHANGELOG.md)
- [Rencana presentasi UAS](PRESENTATION.md)
- [Lisensi Poppins](docs/POPPINS_LICENSE.txt)

## Keterbatasan

Data disimpan di perangkat, tanpa sinkronisasi cloud atau akun online. Penghapusan data aplikasi atau uninstall dapat menghilangkan catatan lokal. Belum ada klaim kompatibilitas seluruh ukuran layar; pengujian terdokumentasi dilakukan pada perangkat yang disebutkan di atas. Aplikasi tidak memberikan rekomendasi medis atau notifikasi pengingat sebagai fitur wajib.
