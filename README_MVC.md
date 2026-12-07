# J-EVENT Lampung - Struktur MVC

Project ini disusun dengan pemisahan package Model, View, dan Controller.

## Struktur

- `com.mycompany.jevent.App`: titik awal aplikasi JavaFX.
- `com.mycompany.jevent.model`: class data/domain dan penyimpanan.
- `com.mycompany.jevent.view`: seluruh tampilan JavaFX.
- `com.mycompany.jevent.controller`: pengelolaan data dan pembuatan objek event.
- `src/main/resources/com/mycompany/jevent/view/style.css`: stylesheet tampilan.

## Pembagian class

### Model
- `Event`: class dasar event.
- `CosplayEvent`, `AnimeGathering`, `FestivalJepang`, `KompetisiCosplay`, `EventUmum`: jenis event.
- `Admin`: data dan verifikasi admin.
- `Peserta`: data peserta.
- `Penyimpanan`: membaca/menulis data lokal dan menyalin poster.

### View
- `LoginView`, `AdminView`, `BerandaView`, `JelajahView`, `KalenderView`: halaman aplikasi.
- `DashboardTab`, `EventTab`, `KategoriTab`, `PesertaTab`: tab pada halaman admin.
- `FormPendaftaran`, `DetailEventDialog`: dialog/form.
- `UiUtil`: komponen bantu tampilan dan stylesheet.

### Controller
- `EventManager`: operasi pengelolaan event dan peserta.
- `EventFactory`: membuat objek event berdasarkan kategori.

## Menjalankan
1. Ekstrak ZIP.
2. Buka folder `jEvent` melalui NetBeans: File > Open Project.
3. Tunggu Maven memuat dependency JavaFX.
4. Jalankan project dengan Run Project.

Jika Maven gagal menghapus folder `target`, tutup aplikasi yang sedang berjalan dan hapus folder `target` secara manual sebelum build ulang.
