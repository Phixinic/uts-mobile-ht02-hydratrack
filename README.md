# 💧 HydraTrack (HT-02)

Aplikasi Android pencatatan konsumsi minuman harian dan pemantauan progres terhadap target pribadi pengguna. Proyek UAS Pemrograman Bergerak (SSI3140), Program Studi Sistem Informasi, Universitas Ma Chung, kelompok 2 — HealthTrack Mobile Suite. Pengembangan melanjutkan repository dan tag `v1.0-uts`.

## Anggota kelompok

| NIM | Nama | Fokus UAS |
| --- | --- | --- |
| 322410004 | Farid Heka Magfirio | Repository, ViewModel, logika, validasi, pengujian data dan dokumentasi |
| 322410010 | Lucas Vincent Kurniawan Obedius Nobel | Fondasi Room, UI/UX, navigasi, integrasi layar, autentikasi Firebase, pengujian UI dan dokumentasi |

## Latar belakang, pengguna, dan tujuan

Kesibukan sehari-hari dapat membuat pengguna lupa mencatat konsumsi minuman. HydraTrack membantu mahasiswa, pekerja, dan masyarakat umum mencatat aktivitas minum, melihat riwayat, dan memantau pencapaian target yang ditentukan sendiri. Aplikasi bersifat edukatif dan bukan alat diagnosis, bukan penentu kebutuhan cairan medis, serta tidak ditujukan untuk pasien dengan pembatasan cairan. Gunakan data simulasi, bukan data pribadi atau medis nyata.

## Perubahan UTS ke UAS

| Aspek | UTS (`v1.0-uts`) | UAS |
| --- | --- | --- |
| Penyimpanan | State dalam memori | Room Database lokal |
| Layar | Satu layar | Empat layar utama, Analytics, Profile, serta empat tampilan autentikasi |
| Pengelolaan catatan | Pencatatan sederhana | Create, Read, Update, Delete (CRUD) |
| Riwayat | Daftar sederhana | Filter tanggal/jenis, kombinasi filter, dan sorting |
| Ringkasan | Progres dan total sederhana | Empat ringkasan utama, grafik, dan progres harian |
| Tema | Mode terang/gelap | Material 3, Poppins, preferensi tema tersimpan |
| Autentikasi | Tidak ada | Firebase Email/Password, Google, reset kata sandi dan Guest Mode lokal |
| Pengujian | 10 skenario UTS | 27 skenario UAS (16 inti + 11 autentikasi) dan pengujian otomatis |

## Layar dan fitur

| Layar | Fungsi |
| --- | --- |
| Dashboard | Total cairan tercatat, jumlah aktivitas, persentase target hari ini, jenis minuman paling sering dicatat, grafik dan progres |
| Records (Riwayat) | LazyColumn, empty state, filter tanggal dan jenis minuman, urutan terbaru/terlama/volume terbesar |
| Form Tambah/Ubah | Input tanggal, waktu, jumlah, jenis, target, catatan; validasi, isian lama untuk edit, konfirmasi buang perubahan dan pencegah simpan ganda |
| Detail | Informasi berdasarkan ID, ubah, hapus dengan konfirmasi |
| Analytics | Visualisasi konsumsi dan statistik |
| Profile | Informasi sesi, keluar akun/tamu dengan konfirmasi, pengaturan tema dan generator data simulasi |
| Welcome | Pilihan masuk, daftar, Google atau lanjut sebagai tamu |
| Login | Email/kata sandi, Google, tautan lupa kata sandi dan pilihan tamu |
| Register | Email, kata sandi, konfirmasi kata sandi dan validasi |
| Forgot Password | Permintaan tautan reset kata sandi melalui email |

Snackbar memberi umpan balik operasi. Data dan ringkasan diperbarui melalui state yang diamati UI. Operasi inti menggunakan Room lokal. Autentikasi akun dan reset kata sandi memerlukan koneksi internet; Guest Mode tidak memerlukan autentikasi server. Sesi akun yang sudah tersimpan dapat membuka data lokal tanpa sinkronisasi cloud; Guest Mode terverifikasi berjalan dalam mode pesawat (TC-19), dan login tanpa internet menampilkan pesan kesalahan tanpa crash (TC-27).

## Teknologi dan arsitektur

Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room (SQLite), KSP, ViewModel, Coroutines/Flow, StateFlow, Firebase Authentication dan Android Credential Manager. Satu `HydrationViewModel` digunakan bersama oleh layar utama pada setiap sesi; `AuthViewModel` mengelola autentikasi secara terpisah.

```mermaid
flowchart LR
    AUTH[AuthScreens / AuthRoot] <--> AVM[AuthViewModel]
    AVM <--> AR[AuthRepository]
    AR <--> FB[Firebase Authentication]
    AUTH -->|Sesi Guest atau UID| UI[HydraNavGraph / Compose UI]
    UI <--> VM[HydrationViewModel per sesi]
    VM <--> R[HydrationRepository]
    R <--> DAO[HydrationDao]
    DAO <--> DB[(Room per sesi)]
```

| Komponen | Peran |
| --- | --- |
| `HydrationRecordEntity` | Struktur tabel catatan |
| `HydrationDao` | Insert, read all/by ID, update, delete, query filter |
| `AppDatabase` | Guest: `hydratrack_database`; akun: `hydratrack_account_` + SHA-256 UID, versi skema 1 |
| `AuthRepository` | Login, register, reset, Google credential dan sign-out melalui Firebase |
| `AuthViewModel` | State autentikasi, validasi, Credential Manager, sesi Firebase dan preferensi Guest |
| `AuthRoot` dan `AuthScreens` | Pemilihan layar autentikasi atau navigasi utama, ViewModel terpisah per sesi |
| `HydrationRepository` | Penghubung ViewModel dan DAO |
| `HydrationViewModel` | State, operasi, filter, urutan, ringkasan dan pesan |
| `HydraLogic.kt` | Validasi dan perhitungan |
| `DataSimulasi.kt`, `UrutanRiwayat.kt` | Data demo dan pengurutan |
| `ui/navigation`, `ui/screens`, `ui/components`, `ui/theme` | Navigasi, layar, komponen reusable dan design system |

## Autentikasi dan pemisahan data

Firebase menyimpan identitas akun; catatan minuman tidak diunggah ke Firebase. Guest Mode memakai database lokal lama agar catatan sebelumnya tidak dipindahkan atau dihapus. Setiap UID akun Firebase memakai file database lokal berbeda. `AuthRoot` membuat `HydrationViewModel` dan penyimpanan ViewModel terpisah ketika sesi berubah. Logout mengakhiri sesi tanpa menghapus catatan. Login pada HP lain tidak memulihkan catatan dari HP sebelumnya. Hash UID dipakai untuk penamaan file, bukan enkripsi database. Isolasi data antar-akun dan Guest telah diverifikasi secara manual (TC-25).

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
2. Siapkan `app/google-services.json` dari proyek Firebase yang diizinkan untuk package `com.kelompok2.hydratrack`. File konfigurasi disediakan kepada anggota secara terpisah; jangan menaruh service-account key atau OAuth client secret dalam repository. Jika memakai proyek sendiri, aktifkan Email/Password dan Google pada Authentication.
3. Untuk Google Sign-In dari build lokal, jalankan `./gradlew.bat :app:signingReport`, daftarkan SHA-1/SHA-256 sertifikat yang digunakan pada Firebase, lalu unduh ulang JSON. Build APK yang ditandatangani sertifikat lain memerlukan fingerprint yang sesuai. Google Sign-In memerlukan layanan Google yang kompatibel pada perangkat.
4. Lakukan Gradle Sync. Pilih konfigurasi `app` dan perangkat Android yang kompatibel (minSdk 24). Klik Run. Untuk build debug Windows: `./gradlew.bat :app:assembleDebug`.
5. Pilih masuk/daftar atau **Lanjutkan sebagai tamu** jika belum memiliki sesi. Gunakan akun pengujian dan data simulasi.
6. APK hasil build berada di `app/build/outputs/apk/debug/app-debug.apk`. Nama APK final pengumpulan: `UAS_PemrogramanBergerak_HT-02_HydraTrack.apk`. Buat ulang setelah integrasi Firebase dan uji sebelum pengumpulan.

Konfigurasi yang berhasil dibangun: Kotlin 2.2.10, Firebase BoM 34.8.0 (Auth 24.0.1), Google Services 4.6.0, Credential Manager 1.3.0, Google ID 1.1.1. Versi BoM 35.3.0 sebelumnya menghasilkan ketidakcocokan metadata Kotlin; versi proyek inti dipertahankan.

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

| Welcome | Login | Register |
| --- | --- | --- |
| ![Welcome](docs/screenshots/09_Welcome.jpeg) | ![Login](docs/screenshots/10_Login.jpeg) | ![Register](docs/screenshots/11_Register.jpeg) |

| Forgot Password | Profile setelah login |
| --- | --- |
| ![Forgot Password](docs/screenshots/12_Forgot_Password.jpeg) | ![Profile Login](docs/screenshots/13_Profile_Login.jpeg) |

## Pengujian

| Pengujian | Hasil tercatat | Waktu/perangkat |
| --- | --- | --- |
| 16 skenario UAS | 16 sesuai harapan menurut catatan Heka; TC-05 menggunakan unit test | 10–11 Desember 2026, Xiaomi 2201117PG dan JVM |
| Retest 16 skenario inti | 16/16 menurut catatan Heka pada commit `ad9360f` (sebelum Firebase) | 16 Desember 2026, Xiaomi 2201117PG |
| Unit test | 17/17, termasuk satu ExampleUnitTest | 15 Desember 2026, Gradle/JVM |
| UI navigation test | 6/6 setelah penyesuaian autentikasi (bagian dari 13 instrumented test) | 15 Desember 2026, vivo I2505 (Android 16) |
| Repository test (Room in-memory) | 6 test lulus menurut catatan Heka; tercakup dalam suite instrumented | 8 Desember 2026, perangkat Xiaomi |
| Seluruh instrumented test setelah Firebase | 13/13, 0 gagal, 0 dilewati | 15 Desember 2026, vivo I2505 (Android 16) |
| 11 skenario autentikasi Firebase (TC-17–TC-27) | 11/11 lulus: Welcome, Guest Mode, offline, register, login email/Google, reset, isolasi data akun, logout | 16 Desember 2026, Xiaomi 2201117PG, commit `1cb89a9` |

Hasil 10–11 Desember berasal dari versi sebelum penyempurnaan UI Tahap 2. Sebelum Firebase, total 17 unit test + 13 instrumented test lulus. Setelah Firebase, task build dan unit test sukses (UP-TO-DATE), dan 13 instrumented test dijalankan ulang serta lulus. Enam UI test termasuk dalam 13, bukan tambahan. Setelah merge pada `8d940e0`, build dan task unit test berhasil. Instrumented test tidak diulang setelah merge; pengujian manual autentikasi dan isolasi akun (TC-17–TC-27) dilakukan Heka pada 16 Desember 2026 dan seluruhnya lulus. Retest Heka pada `ad9360f` tidak mewakili versi setelah Firebase. Screenshot layar tidak membuktikan keberhasilan seluruh proses autentikasi. Lihat [test case UAS](docs/test-cases-uas.md) dan [bukti pengujian](docs/testing/) dan [laporan instrumented setelah Firebase](docs/testing/10_Instrumented_Test_After_Firebase.jpeg). [Test case UTS](docs/test-cases.md) adalah arsip.

## Kontribusi dan dokumentasi

- [Kontribusi anggota](CONTRIBUTIONS.md)
- [Catatan penggunaan AI](AI_USAGE.md)
- [Changelog](CHANGELOG.md)
- [Rencana presentasi UAS](PRESENTATION.md)
- [Slide presentasi](docs/Presentasi_UAS_HydraTrack.pptx)
- [Lisensi Poppins](docs/POPPINS_LICENSE.txt)

## Keterbatasan

Data minuman disimpan di perangkat tanpa sinkronisasi cloud. Akun online bersifat opsional; login/register/reset awal membutuhkan internet, dan verifikasi email belum diwajibkan dalam implementasi saat ini. Guest Mode lokal bukan Firebase Anonymous Authentication. Firebase Auth bukan enkripsi database atau backup cloud. Penghapusan data aplikasi atau uninstall dapat menghilangkan catatan lokal. Belum ada klaim kompatibilitas seluruh ukuran layar; pengujian terdokumentasi dilakukan pada perangkat yang disebutkan di atas. Aplikasi tidak memberikan rekomendasi medis atau notifikasi pengingat sebagai fitur wajib.
