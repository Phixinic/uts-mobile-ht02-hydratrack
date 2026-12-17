# Rancangan UAS — HydraTrack (HT-02)

Rancangan ini mendokumentasikan implementasi UAS yang sudah dikembangkan, berdasarkan source Kotlin yang diekspor, revisi UI Tahap 2, dan paket autentikasi Firebase yang dipasang. Wireframe berikut bersifat skematis/as-built, bukan klaim sketsa awal sebelum implementasi. Screenshot aktual berada di `screenshots/`.

## 1. Alur navigasi

```mermaid
flowchart TD
    START[MainActivity / AuthRoot] --> S{Sesi tersedia?}
    S -->|Ya| D[Dashboard]
    S -->|Tidak| W[Welcome]
    W --> L[Login]
    W --> G[Register]
    L --> G
    G --> L
    L --> FP[Forgot Password]
    FP --> L
    W -->|Google| FB[Firebase Auth]
    L -->|Email atau Google| FB
    G -->|Daftar atau Google| FB
    FB -->|Sesi berhasil| D
    W -->|Guest lokal| D
    L -->|Guest lokal| D
    G -->|Guest lokal| D
    D <-->|Bottom bar| A[Analytics]
    D <-->|Bottom bar| R[Records]
    D <-->|Bottom bar| P[Profile]
    A <-->|Bottom bar| R
    R <-->|Bottom bar| P
    P -->|Konfirmasi keluar| W
    D -->|Tambah| F[Form Tambah / Ubah]
    A -->|Tambah| F
    R -->|Tambah| F
    P -->|Tambah| F
    D -->|Pilih catatan| T[Detail]
    R -->|Pilih catatan| T
    T -->|Ubah| F
    F -.->|Simpan atau batal: kembali| B[Back stack]
    T -.->|Kembali atau hapus berhasil| B
```

| Layar | Route |
| --- | --- |
| Dashboard | `dashboard` |
| Analytics | `analytics` |
| Records | `riwayat` |
| Profile | `profile` |
| Form | `form?recordId={recordId}` (0 = tambah, ID positif = ubah) |
| Detail | `detail/{id}` |

Welcome, Login, Register dan Forgot Password menggunakan state halaman di `AuthScreens`, bukan route baru pada `HydraNavGraph`. `AuthRoot` memilih UI berdasarkan sesi. Bottom bar tampil pada empat tab utama dan tidak tampil pada Form/Detail maupun autentikasi. Semua tab utama dapat diakses melalui bottom bar; diagram menyederhanakan hubungan antar-tab.

## 2. Rancangan database

```mermaid
erDiagram
    hydration_records {
        int id PK
        string tanggal
        string waktu
        int jumlahMl
        string jenisMinuman
        int targetPribadi
        string catatan
    }
```

Setiap file Room (versi skema 1) menggunakan satu tabel `hydration_records` dengan struktur yang sama. Guest memakai `hydratrack_database` (file lama). Akun Firebase memakai `hydratrack_account_` diikuti hash SHA-256 UID dari `AppDatabase.databaseName(uid)`. Tidak ada foreign key atau kolom UID pada tabel karena pemisahan dilakukan per file database. Hash nama file bukan enkripsi.

```mermaid
flowchart TD
    M[AuthRoot] -->|Guest: UID null| V1[HydrationViewModel Guest]
    M -->|UID akun A| V2[HydrationViewModel akun A]
    M -->|UID akun B| V3[HydrationViewModel akun B]
    V1 --> DB1[(hydratrack_database)]
    V2 --> DB2[(Room hash UID A)]
    V3 --> DB3[(Room hash UID B)]
```

Diagram menggambarkan alternatif sesi, bukan tiga ViewModel aktif sekaligus. `AuthRoot` memakai key sesi dan `ViewModelStore` terpisah yang dibersihkan ketika sesi keluar. Catatan lama Guest tidak dimigrasikan ke akun; logout tidak menghapus file. Data tidak dikirim ke Firebase dan tidak tersinkron antarperangkat.

| Atribut | Kotlin | SQLite | Aturan |
| --- | --- | --- | --- |
| id | Int | INTEGER | PK autoGenerate |
| tanggal | String | TEXT | yyyy-MM-dd |
| waktu | String | TEXT | HH:mm |
| jumlahMl | Int | INTEGER | 1–2000 mL |
| jenisMinuman | String | TEXT | Pilihan yang tersedia |
| targetPribadi | Int | INTEGER | 500–5000 mL |
| catatan | String | TEXT | Opsional, default kosong, maksimal 100 karakter |

DAO: `insert`, `getAllRecords`, `getRecordById`, `update`, `delete`, `getRecordsByDate`, `getRecordsByDrinkType`, `getFilteredRecords`. Validasi rentang dilakukan pada logika aplikasi, bukan diklaim sebagai constraint SQL. Urutan dasar query adalah tanggal, waktu dan ID menurun; sorting tambahan di lapisan data/logika.

## 3. Wireframe skematis

```text
+---------------------+  +---------------------+
| DASHBOARD           |  | RECORDS             |
| Progres / target    |  | Filter tanggal     |
| Grafik periode      |  | Filter jenis       |
| Ringkasan konsumsi  |  | Sorting            |
| Catatan terbaru     |  | Kartu catatan      |
| Home Chart + List Me|  | Home Chart + List Me|
+---------------------+  +---------------------+
+---------------------+  +---------------------+
| < FORM TAMBAH/UBAH  |  | < DETAIL            |
| Tanggal / waktu     |  | Jenis / jumlah     |
| Jenis / volume      |  | Tanggal / waktu    |
| Target / catatan    |  | Target / catatan   |
| Validasi            |  |                     |
| Batal     Simpan    |  | Ubah       Hapus   |
+---------------------+  +---------------------+
+---------------------+  +---------------------+
| ANALYTICS           |  | PROFILE             |
| Grafik konsumsi     |  | Pengaturan tema    |
| Statistik           |  | Data simulasi      |
|                     |  | Informasi aplikasi |
| Home Chart + List Me|  | Home Chart + List Me|
+---------------------+  +---------------------+
```

Form tambah/ubah memakai layar yang sama. Konfirmasi buang perubahan muncul jika isian berubah; konfirmasi hapus muncul sebelum delete. Rujukan tampilan aktual: [Dashboard](screenshots/01_Dashboard.jpeg), [Records](screenshots/03_Records.jpeg), [Form](screenshots/04_Form_Tambah.jpeg), [Detail](screenshots/06_Detail_Catatan.jpeg), [Analytics](screenshots/02_Analytics.jpeg), [Profile](screenshots/07_Profile.jpeg).

### Wireframe autentikasi (skematis)

```text
+---------------------+  +---------------------+
| WELCOME             |  | LOGIN               |
| HydraTrack          |  | Email               |
| Masuk               |  | Kata sandi          |
| Buat akun           |  | Masuk / Buat akun   |
| Masuk dengan Google |  | Lupa kata sandi     |
| Lanjut sebagai tamu |  | Google / Guest      |
+---------------------+  +---------------------+
+---------------------+  +---------------------+
| REGISTER            |  | FORGOT PASSWORD     |
| Email               |  | Email               |
| Kata sandi          |  | Kirim tautan reset  |
| Ulangi kata sandi   |  | Pesan hasil         |
| Daftar              |  | Kembali ke Login    |
+---------------------+  +---------------------+
```

Rujukan: [Welcome](screenshots/09_Welcome.jpeg), [Login](screenshots/10_Login.jpeg), [Register](screenshots/11_Register.jpeg), [Forgot Password](screenshots/12_Forgot_Password.jpeg), [Profile akun](screenshots/13_Profile_Login.jpeg). Profile juga menyediakan konfirmasi keluar sesi.

## 4. Arsitektur autentikasi

| Komponen | Tanggung jawab |
| --- | --- |
| `MainActivity` | Tema aplikasi dan pemanggilan AuthRoot |
| `AuthRoot` | Memantau sesi, menampilkan AuthScreens atau HydraNavGraph, membuat HydrationViewModel per sesi |
| `AuthScreens` | Form dan tombol autentikasi, validasi visual, pesan/loading, navigasi halaman autentikasi |
| `AuthViewModel` | AuthState, validasi email/sandi, FirebaseAuth listener, Credential Manager, Guest preference dan logout |
| `AuthRepository` | Memanggil FirebaseAuth untuk email/password, reset, Google credential dan logout |
| `AppDatabase` | Memilih file Room sesuai UID atau Guest |

Guest disimpan sebagai preferensi lokal `hydratrack_auth`; tidak memakai Firebase Anonymous Authentication. Firebase Authentication menangani akun, bukan penyimpanan data minuman. Register memvalidasi format email, minimal enam karakter kata sandi (kebijakan Firebase dapat lebih ketat) dan kesamaan konfirmasi. Verifikasi email belum diwajibkan. Login awal dan reset membutuhkan internet. Pengujian autentikasi online dan pemisahan database telah diverifikasi secara manual pada 16 Desember 2026 (TC-17–TC-27, 11/11 lulus).
