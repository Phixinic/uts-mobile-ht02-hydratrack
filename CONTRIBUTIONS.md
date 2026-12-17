# Kontribusi Anggota — HydraTrack (HT-02)

## Farid Heka Magfirio — 322410004

Peran utama: **kerangka aplikasi, model data, logika dan validasi**

| Commit                                                      | Kontribusi                                                                                                                                              |
| ----------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `chore initial project setup`                               | Membuat project Android Studio dan repository GitHub; model data `CatatanMinum`, fungsi validasi dan perhitungan di `HydraLogic.kt`, layar awal Compose |
| `clear error message when input changes`                    | Pesan error hilang saat input diperbaiki                                                                                                                |
| `add average drink to summary`                              | Menambahkan rata-rata per minum                                                                                                                         |
| `show remaining volume to target`                           | Menambahkan sisa mL menuju target                                                                                                                       |
| `refactor: use CatatanMinum and HydraLogic in MainActivity` | Menyatukan layar dengan model data dan logika, menyamakan batas validasi, memperbaiki tombol Reset, menghapus layout XML yang tidak dipakai             |

## Lucas Vincent Kurniawan Obedius Nobel — 322410010

Peran utama: **UI Jetpack Compose**

| Commit                                                                  | Kontribusi                                                               |
| ----------------------------------------------------------------------- | ------------------------------------------------------------------------ |
| `setup awal layout xml dan penambahan dependensi recyclerview ...`      | Eksplorasi awal tampilan                                                 |
| `menambahkan dependensi appcompat dan merampungkan logika MainActivity` | Menambahkan dependensi tema dan merapikan layar utama                    |
| `memperbaiki dependensi recycleview hydratrack`                         | Perbaikan dependensi                                                     |
| `menambahkan fitur dark and light mode`                                 | Tema gelap/cerah                                                         |
| `implement HydraTrack dashboard with theme switching ...`               | Kartu target, ringkasan, Switch tema, tombol Jam Saat Ini dan TimePicker |
| `menambahkan ikon utama aplikasi dengan logo HydraTrack`                | Ikon aplikasi                                                            |
| `implementasi LazyRow untuk opsi pilihan cepat jumlah minuman`          | Tombol pilihan cepat jumlah air                                          |
| `Menambahkan ExposedDropdownMenuBox untuk opsi catatan otomatis`        | Dropdown catatan cepat                                                   |

## Dikerjakan Bersama

- Analisis masalah dan batas keselamatan aplikasi
- Perancangan wireframe dan model data
- Pengujian dan perbaikan defect
- Dokumentasi dan persiapan presentasi

Kedua anggota bertanggung jawab memahami dan mampu menjelaskan source code; kemampuan tersebut ditunjukkan pada defense.

## Kontribusi tahap UAS

### Lucas Vincent Kurniawan Obedius Nobel

| Commit | Kontribusi |
| --- | --- |
| `4d72f14`, `d005422`, `1eed183` | Baseline changelog, konfigurasi Navigation Compose/Room/KSP, Entity, DAO dan AppDatabase |
| `986ff3c`, `b36bc85`, `e51fba1` | Design system Poppins, Dashboard, NavGraph, bottom bar dan pengaturan tema tersimpan |
| `85c727e` | Integrasi catatan, form CRUD, filter dan detail dengan kontrak ViewModel |
| `058f34e`, `9cf3a03` | UI navigation test dan penanganan lifecycle Activity |
| `c468a26`, `0a0bd3c` | Grafik, circular progress, ikon minuman, Dashboard dan navigasi bawah |
| `03ca140` | Penyempurnaan Material 3, spacing, tipografi dan layout enam file UI |
| `8d558f1` | Screenshot aplikasi dan bukti pengujian |
| `9fed5f4`, `070c571`, `ad9360f` | Penyempurnaan rancangan, README, catatan pengujian dan dokumentasi |
| `d2158e5`, `e0abd04` | Integrasi Firebase berbantuan AI, Guest Mode, database per akun, penyesuaian UI test dan bukti pengujian |
| `8d940e0` | Merge autentikasi ke master dan verifikasi build |

### Farid Heka Magfirio

| Commit | Kontribusi |
| --- | --- |
| `61169aa`, `a5c7310`, `f8d0ac8`, `1eeab95` | Repository, ViewModel, validasi dan ringkasan, pengujian Room/logika, kontrak ViewModel |
| `55b1437` | Konfirmasi batal dan pencegahan simpan ganda |
| `06cd84c` | Generator data simulasi dan pengujian terkait |
| `551b42e` | Sorting riwayat dan pengujian terkait |
| `0b63dde`, `2218fab`, `b955073` | Test case UAS, catatan penggunaan AI dan changelog |
| `f5164a1` | Konfirmasi retest 16 skenario inti dan pembaruan catatan AI |
| (16 Des 2026) | Test case autentikasi TC-17–TC-27 dan pengujian manual Firebase 11/11, pembaruan README, CHANGELOG dan laporan UAS |

### Integrasi bersama

Lucas mengintegrasikan tampilan dengan state dan fungsi yang disediakan Heka. Pembagian ini tidak menghilangkan kontribusi fondasi Room oleh Lucas maupun kontribusi form dan sorting oleh Heka. Heka mencatat retest 16/16 pada 16 Desember 2026 untuk commit `ad9360f` (sebelum Firebase). Lucas mencatat 13/13 instrumented test setelah penambahan Firebase, sebelum merge. Build dan task unit test setelah merge berhasil. Verifikasi manual autentikasi dan isolasi akun (TC-17–TC-27) dilakukan Heka pada 16 Desember 2026 pada commit `1cb89a9` dan seluruhnya lulus; instrumented test tidak diulang setelah merge.

### Rekap Git

Snapshot pada commit `8d558f1` (15 Desember 2026), sejak tag `v1.0-uts`: Lucas (`Lucasnbl`) 13 commit, Heka 10 commit, total 23 commit. Jumlah minimum 8 per anggota dan 20 per kelompok telah terpenuhi pada snapshot tersebut. Riwayat tanggal dan substansi commit dapat diperiksa melalui Git. Snapshot master `8d940e0` pada 16 Desember 2026: Lucas 20, Heka 11, total 31 commit (termasuk merge). Angka dapat berubah setelah dokumentasi final; periksa substansi dan tanggal commit secara terpisah.

```powershell
git --no-pager shortlog -sn v1.0-uts..HEAD
git --no-pager log --format="%h %ad %an %s" --date=short v1.0-uts..HEAD
```
