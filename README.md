# J-EVENT - Sistem Informasi Jadwal Event Jejepangan di Lampung

Aplikasi desktop JavaFX (Maven) untuk melihat dan mengelola jadwal event jejepangan
(cosplay, anime gathering, festival Jepang, dan sejenisnya) di Provinsi Lampung.

## Fitur Pengunjung
- **Beranda**: event akan datang, event populer, dan yang baru ditambahkan
- **Jelajahi Event**: pencarian + filter kategori, tanggal, dan lokasi
- **Kalender Event**: kalender bulanan, klik tanggal untuk melihat event
- **Detail Event**: poster, tanggal, waktu, lokasi, harga, deskripsi, jumlah peserta
- **Daftar Jadi Peserta**: form pendaftaran (nama, email, no. HP) di halaman detail event.
  Pendaftaran ditutup otomatis kalau event sudah selesai, dan satu email hanya bisa
  mendaftar satu kali per event.

## Fitur Admin
Menu **Admin** -> login (username `aku admin kau member`, sandi `admin123`; diubah di `App.java`)
- **Dashboard**: statistik event, kategori, lokasi, dan total peserta
- **Tambah / Kelola Event**: tambah, edit, hapus event (termasuk upload poster)
- **Peserta Event**: lihat peserta per event (atau semua), dan hapus peserta
- **Manajemen Kategori**: tambah / hapus kategori

## Penyimpanan data
Data tersimpan otomatis di folder `.jevent` pada home user:
`events.tsv`, `kategori.txt`, `peserta.tsv`, dan folder `poster/`.
Hapus folder itu untuk mengembalikan data contoh.

## Struktur kode (`src/main/java/com/mycompany/jevent`)
| Peran | File |
|---|---|
| Model | `Event` (abstract), `CosplayEvent`, `AnimeGathering`, `FestivalJepang`, `KompetisiCosplay`, `EventUmum`, `Peserta`, `Admin` |
| Logika & data | `EventManager`, `EventFactory`, `Penyimpanan` |
| Tampilan pengunjung | `App`, `BerandaView`, `JelajahView`, `KalenderView`, `DetailEventDialog`, `FormPendaftaran` |
| Tampilan admin | `LoginView`, `AdminView` (kerangka), `DashboardTab`, `EventTab`, `PesertaTab`, `KategoriTab` |
| Pembantu | `UiUtil` |

## Konsep OOP
- **Encapsulation**: atribut `private` + getter/setter (`Event`, `Peserta`, `Admin`)
- **Inheritance**: `CosplayEvent`, `AnimeGathering`, `FestivalJepang`, `KompetisiCosplay`, `EventUmum` extends `Event`
- **Abstraction & Polymorphism**: `Event.getKategori()` abstract, di-override tiap subclass
- **Factory**: `EventFactory.buat(...)`

## Prinsip pemrograman yang diterapkan

### Pilar OOP
| Prinsip | Penerapan di kode |
|---|---|
| **Encapsulation** | Atribut `private` + getter/setter di `Event`, `Peserta`, `Admin`. Password `Admin` tidak punya getter; dicek lewat `verifikasi()`. |
| **Inheritance** | `CosplayEvent`, `AnimeGathering`, `FestivalJepang`, `KompetisiCosplay`, `EventUmum` mewarisi `Event` (`extends`, `super(...)`). |
| **Abstraction** | `Event` adalah `abstract class`; `getKategori()` abstract sehingga tiap jenis event wajib mendefinisikannya. |
| **Polymorphism** | `getKategori()` di-override tiap subclass. Satu daftar `List<Event>` bisa berisi berbagai jenis event dan tetap dipakai dengan cara yang sama. |

### Desain & kualitas kode
| Prinsip | Penerapan di kode |
|---|---|
| **Single Responsibility** | Satu class satu tugas: `Event` (data), `EventManager` (mengelola data), `Penyimpanan` (file), `*View` / `*Tab` (tampilan), `Peserta.cekInput` (aturan validasi pendaftaran). |
| **Factory Pattern** | `EventFactory.buat(...)` memilih subclass yang tepat dari nama kategori. |
| **Composition (has-a)** | `EventManager` memiliki `Penyimpanan`; semua view menerima `EventManager` lewat constructor. |
| **Separation of Concerns** | Pembagian lapisan: data/model, logika (`EventManager`, `EventFactory`), dan tampilan (JavaFX). Catatan: belum ada class Controller terpisah. |
| **DRY** | Kode yang dipakai berulang ada di satu tempat: `UiUtil` (alert, konfirmasi, kolom tabel, kartu event). |
| **KISS** | Pencarian dan filter memakai `for` + `if` biasa, method pendek, nama method berbahasa Indonesia yang jelas. |
| **Tanpa magic number** | Angka penting dijadikan konstanta bernama: `JAM_MAKSIMAL`, `MENIT_MAKSIMAL`, `JUMLAH_PER_SEKSI`, `JUMLAH_AKAN_DATANG`. |
| **Defensive programming** | Input divalidasi sebelum dipakai; error file/angka ditangani `try-catch`; baris data rusak dilewati, bukan membuat program berhenti. |

### Konsep JavaFX
- **Event handling**: `setOnAction` pada tombol dan pilihan.
- **Observer (bawaan JavaFX)**: `ObservableList` membuat tabel ikut berubah otomatis saat data berubah.

## Validasi & penanganan error
- Kolom kosong, format jam, harga bukan angka/negatif, dan event duplikat -> `Alert`
- Form pendaftaran: nama wajib, format email, format nomor HP, email ganda per event -> `Alert`
- `try-catch` untuk `NumberFormatException` (harga) dan `IOException` (poster dan file data)

## Menjalankan
Butuh JDK 17+ dan Maven.

    mvn clean javafx:run

Di NetBeans: klik kanan project -> **Run**.

## Pengujian (Unit Test)
Unit test memakai **JUnit 5** dan ada di `src/test/java/com/mycompany/jevent/`.

| File test | Yang diuji |
|---|---|
| `EventTest` | status event (kemarin / hari ini / besok), format harga, poster kosong, polimorfisme kategori, getter/setter |
| `EventFactoryTest` | pembuatan event tiap kategori, `normalisasiWaktu` (termasuk batas 00:00 dan 23:59), konstanta kategori & kota |
| `PesertaTest` | validasi nama, email, dan nomor HP (termasuk batas panjang nomor), `untukEvent`, `pindahKe` |
| `AdminTest` | login benar/salah, huruf besar-kecil, input kosong |
| `PenyimpananTest` | simpan dan baca ulang event/kategori/peserta, karakter khusus, baris data rusak dilewati, salin poster, `IOException` |
| `EventManagerTest` | tambah/ubah/hapus event, peserta ikut pindah/terhapus, email ganda, event mendatang/populer/terbaru, statistik, kategori |

Setiap tes mengikuti pola **Arrange-Act-Assert** dan mencakup skenario normal, kasus batas, dan exception.
Tes yang menyentuh file memakai folder sementara (`user.home` dialihkan), jadi **data asli di `~/.jevent` tidak tersentuh**.

### Menjalankan tes
    mvn test

Di NetBeans: klik kanan project -> **Test** (atau `Alt+F6`). Hasil hijau (Passed) muncul di panel *Test Results*.
