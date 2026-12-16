# Kontrak ViewModel — HydraTrack UAS

Panduan untuk menyambungkan layar Compose ke data Room. Semua layar utama dalam satu sesi memakai **satu** `HydrationViewModel`. Autentikasi ditangani `AuthViewModel` secara terpisah.

## Alur data

```
Layar Compose -> HydrationViewModel (per sesi) -> HydrationRepository -> HydrationDao -> Room (Guest atau akun)
```

Layar **tidak pernah** memanggil DAO atau Repository langsung.

## Cara mengambil ViewModel

Setelah Firebase, `AuthRoot` membentuk `HydrationViewModel(application, session.uid)` melalui `ViewModelProvider.Factory` dengan `ViewModelStoreOwner` terpisah per sesi. ViewModel diteruskan sebagai parameter `vm` ke `HydraNavGraph` dan layar; jangan membuat ViewModel default baru pada setiap layar karena dapat membuka database Guest.

```kotlin
// Di dalam factory AuthRoot; session.uid null hanya untuk Guest.
return HydrationViewModel(app, session.uid) as T
```

Konstruktor satu parameter tetap tersedia untuk Guest/pengujian lama. `AppDatabase.getDatabase(application, accountUid)` memilih file database. `AuthRoot` membuang ViewModelStore saat sesi keluar sehingga state navigasi, form dan cache tidak diteruskan ke sesi baru.

## Yang bisa dibaca layar (StateFlow)

| Nama | Tipe | Dipakai di | Keterangan |
|---|---|---|---|
| `vm.ringkasan` | `StateFlow<RingkasanDashboard>` | Dashboard | Otomatis berubah setiap data ditambah/diubah/dihapus |
| `vm.semuaCatatan` | `StateFlow<List<HydrationRecordEntity>>` | Dashboard (opsional) | Semua catatan, terbaru di atas |
| `vm.riwayat` | `StateFlow<List<HydrationRecordEntity>>` | Riwayat | Sudah tersaring sesuai `filter` dan diurutkan sesuai `urutan` |
| `vm.urutan` | `StateFlow<UrutanRiwayat>` | Riwayat | Terbaru, terlama, volume terbesar |
| `vm.filter` | `StateFlow<FilterRiwayat>` | Riwayat | `tanggal`, `jenis`, `aktif` |
| `vm.catatanById(id)` | `Flow<HydrationRecordEntity?>` | Detail, Form Ubah | `null` jika data sudah dihapus |
| `vm.pesan` | `SharedFlow<String>` | Semua layar (Snackbar) | "Catatan berhasil disimpan", dst. |

Contoh membaca di layar:

```kotlin
val ringkasan by vm.ringkasan.collectAsStateWithLifecycle()
val daftar by vm.riwayat.collectAsStateWithLifecycle()
val catatan by vm.catatanById(id).collectAsStateWithLifecycle(initialValue = null)
```

### Isi `RingkasanDashboard`

| Field | Arti | Wajib di panduan HT-02 |
|---|---|---|
| `totalCairanMl` | Total cairan tercatat (semua data) | ✅ |
| `jumlahCatatan` | Jumlah aktivitas minum (semua data) | ✅ |
| `persenTarget` | Persentase target pribadi **hari ini** | ✅ |
| `jenisTerbanyak` | Jenis minuman paling sering dicatat | ✅ |
| `totalHariIniMl`, `aktivitasHariIni`, `targetHariIniMl`, `sisaHariIniMl` | Detail progres hari ini | tambahan |
| `pesan` | Pesan sesuai progres (dari `pesanProgres` UTS) | tambahan |

Target hari ini = `targetPribadi` pada catatan **terakhir** hari ini; jika belum ada catatan hari ini, 2000 mL.

## Yang bisa dipanggil layar (fungsi)

| Fungsi | Dipakai di | Keterangan |
|---|---|---|
| `vm.formBaru()` | Form Tambah | Isi awal: tanggal & jam sekarang, target terakhir |
| `vm.formDari(catatan)` | Form Ubah | Isi awal dari data lama |
| `vm.simpan(id, form) { navController.popBackStack() }` | Form | `id = 0` tambah, `id > 0` ubah. Mengembalikan `ErrorForm` |
| `vm.hapus(catatan) { navController.popBackStack() }` | Detail | Panggil **setelah** dialog konfirmasi |
| `vm.aturFilterTanggal("2026-12-08")` / `vm.aturFilterTanggal(null)` | Riwayat | `null` = hapus filter tanggal |
| `vm.aturFilterJenis("Teh")` / `vm.aturFilterJenis(null)` | Riwayat | `null` = semua jenis |
| `vm.hapusFilter()` | Riwayat | Reset semua filter |
| `vm.aturUrutan(urutan)` | Riwayat | Mengubah urutan hasil tanpa menghapus filter |
| `vm.isiDataSimulasi { ... }` | Profile | Menambah data contoh tujuh hari, tidak menghapus catatan lama |

## Form: validasi

`FormCatatan` berisi teks dari TextField: `tanggal`, `waktu`, `jumlah`, `jenis`, `target`, `catatan`.
`vm.simpan()` memvalidasi dulu memakai `validasiForm()` di `HydraLogic.kt`, dan **tidak menyimpan** jika ada error.

```kotlin
var form by remember { mutableStateOf(vm.formBaru()) }
var error by remember { mutableStateOf(ErrorForm()) }

Button(onClick = {
    error = vm.simpan(id = 0, form = form) { navController.popBackStack() }
}) { Text("Simpan") }

// di bawah TextField jumlah:
error.jumlah?.let { Text(it, color = MaterialTheme.colorScheme.error) }
```

Format data: tanggal `TTTT-BB-HH` (contoh `2026-12-08`), waktu `JJ:MM`, jumlah 1–2000 mL, target 500–5000 mL, catatan maksimal 100 karakter. Daftar jenis: `daftarJenisMinuman`.

## Snackbar pesan hasil

```kotlin
val snackbar = remember { SnackbarHostState() }
LaunchedEffect(Unit) { vm.pesan.collect { snackbar.showSnackbar(it) } }
Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { ... }
```

## Keputusan tentang `CatatanMinum.kt`

`CatatanMinum` adalah model data versi UTS (disimpan di memori). Di UAS digantikan oleh `HydrationRecordEntity`.
File `CatatanMinum.kt` adalah artefak UTS yang masih terlihat pada ekspor kode. Jangan menghapusnya sebelum memastikan tidak ada referensi yang masih digunakan; model penyimpanan aktif UAS adalah `HydrationRecordEntity`.
Validasi dan rumus ringkasan dari UTS tetap dipakai ulang lewat `HydraLogic.kt`.

## Catatan integrasi

NavGraph menerima satu HydrationViewModel per sesi untuk enam layar (empat utama, Analytics dan Profile). Callback `selesai` pada operasi simpan/hapus/data simulasi dipanggil setelah operasi berhasil. Jika terjadi `SQLiteException`, ViewModel mengirim pesan kegagalan; penanganan status loading pada jalur gagal perlu diverifikasi bersama sebelum rilis.

## Kontrak autentikasi

| API `AuthViewModel` | Fungsi |
| --- | --- |
| `state` | StateFlow berisi `AuthState(session, busy, error, notice)` |
| `login(email, password)` | Login email/password melalui Firebase |
| `register(email, password, confirmation)` | Validasi dan pembuatan akun |
| `reset(email)` | Meminta email reset kata sandi |
| `google(context)` | Credential Manager dengan Context layar dan autentikasi ID token melalui Firebase |
| `guest()` | Sesi Guest lokal tanpa UID Firebase |
| `logout()` | Mengakhiri sesi, menghapus flag Guest dan mencoba membersihkan state Credential Manager, tanpa menghapus catatan |
| `clearMessage()` | Membersihkan error/notice ketika pindah halaman |

`AuthSession.uid == null` berarti Guest; `AuthState.session == null` berarti belum memilih sesi. Profile menerima `accountLabel` dan callback `onLogout`. Kontrak operasi CRUD, validasi, filter, sorting dan ringkasan HydrationViewModel tetap berlaku untuk database sesi yang aktif. Tema tetap preferensi lokal perangkat, bukan preferensi terpisah per akun. Validasi isolasi data dan sesi pada perangkat masih diperlukan.
