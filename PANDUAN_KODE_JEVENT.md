# Panduan Kode J-EVENT

Dokumen ini dibuat supaya alur program dan fungsi setiap class lebih gampang dipelajari. Kode program tetap mempertahankan fitur yang sudah ada. Komentar penjelas ditambahkan tanpa mengubah alur utama aplikasi.

## 1. Gambaran aplikasi

J-EVENT adalah aplikasi desktop JavaFX untuk menampilkan informasi event Jejepangan di Lampung. Pengunjung bisa melihat event melalui Beranda, Jelajahi Event, dan Kalender. Admin bisa login untuk mengelola event dan kategori.

Data disimpan ke file lokal, bukan database. Folder penyimpanan dibuat otomatis di:

`C:\Users\NamaUser\.jevent\`

Isi folder:
- `events.tsv`: data event.
- `kategori.txt`: daftar kategori.
- `poster/`: gambar poster event.

## 2. Fungsi setiap class

| Class | Fungsi sederhana |
|---|---|
| `App` | Menjalankan aplikasi, membuat menu, dan berpindah halaman. |
| `Admin` | Menyimpan username dan password admin serta memeriksa login. |
| `Event` | Class induk yang menyimpan data umum event. Dibuat abstract. |
| `CosplayEvent` | Class event kategori Cosplay. |
| `AnimeGathering` | Class event kategori Anime Gathering. |
| `FestivalJepang` | Class event kategori Festival Jepang. |
| `KompetisiCosplay` | Class event kategori Kompetisi Cosplay. |
| `EventUmum` | Class untuk kategori event tambahan yang dibuat admin. |
| `EventFactory` | Membuat objek event sesuai kategori yang dipilih. |
| `EventManager` | Mengelola daftar event dan kategori, seperti tambah, ubah, hapus, cari, dan hitung statistik. |
| `Penyimpanan` | Membaca dan menulis data event serta kategori ke file lokal, juga menyalin poster. |
| `LoginView` | Membuat halaman login admin. |
| `AdminView` | Membuat halaman admin, form event, tabel event, dan pengelolaan kategori. |
| `BerandaView` | Membuat halaman beranda dan menampilkan ringkasan event. |
| `JelajahView` | Membuat halaman pencarian dan filter event. |
| `KalenderView` | Membuat tampilan kalender dan daftar event per tanggal. |
| `DetailEventDialog` | Menampilkan detail event saat event dipilih. |
| `UiUtil` | Menyediakan komponen tampilan yang dipakai beberapa halaman, seperti kartu event, poster, dan alert. |

## 3. Alur program yang paling penting

### A. Saat aplikasi dibuka

1. `App.java` menjalankan JavaFX.
2. `App` membuat objek `EventManager` dan `Admin`.
3. `EventManager.java` meminta `Penyimpanan.java` membaca data yang sudah tersimpan.
4. Jika file belum tersedia, `EventManager` mengisi data contoh lalu menyimpannya.
5. `App` menampilkan halaman Beranda.

### B. Saat admin login

1. Pengunjung memilih menu Admin.
2. `App.java` menampilkan `LoginView.java`.
3. `LoginView.java` mengambil username dan password dari form.
4. `Admin.java`, melalui method `verifikasi()`, memeriksa kecocokan data login.
5. Jika benar, `App.java` menampilkan `AdminView.java`.

Akun bawaan yang tertulis di `App.java`:
- Username: `aku admin kau member`
- Password: `admin123`

### C. Saat admin menambah event

1. Admin mengisi form di `AdminView.java`.
2. Admin memilih kategori dan tanggal, lalu bisa memilih poster.
3. `AdminView` memeriksa kelengkapan dan format input.
4. `EventFactory.java` membuat objek sesuai kategori.
5. `EventManager.java` menambahkan objek ke daftar event.
6. `EventManager` memanggil `Penyimpanan.java` untuk menyimpan data ke file.
7. Halaman pengunjung membaca daftar yang sama melalui `EventManager`.

### D. Saat poster dipilih

1. `AdminView.java` menggunakan `FileChooser` agar admin bisa memilih gambar.
2. `EventManager.java` meneruskan file ke `Penyimpanan.java`.
3. `Penyimpanan.java` menyalin gambar ke folder `.jevent/poster/`.
4. Lokasi file poster disimpan sebagai bagian dari data event.
5. `UiUtil.java` menampilkan poster tersebut pada kartu atau detail event.

## 4. Penerapan OOP

### Encapsulation (Enkapsulasi)

Lokasi: `Event.java` dan `Admin.java`.

Contoh pada `Event.java`:

```java
private String nama;

public String getNama() {
    return nama;
}

public void setNama(String nama) {
    this.nama = nama;
}
```

Atribut `nama` dibuat `private`. Class lain tidak mengubahnya secara langsung, tetapi menggunakan getter untuk membaca dan setter untuk mengubah.

### Inheritance (Pewarisan)

Lokasi: `CosplayEvent.java`, `AnimeGathering.java`, `FestivalJepang.java`, `KompetisiCosplay.java`, dan `EventUmum.java`.

Contoh:

```java
public class CosplayEvent extends Event
```

`CosplayEvent` mewarisi data dan method umum dari `Event`, jadi tidak perlu membuat ulang semua atribut event.

### Abstraction (Abstraksi)

Lokasi: `Event.java`.

```java
public abstract class Event {
    public abstract String getKategori();
}
```

`Event` menjadi kerangka umum. Class turunan wajib menyediakan isi method `getKategori()`.

### Polymorphism (Polimorfisme)

Lokasi: method `getKategori()` di class turunan dan `EventFactory.java`.

Setiap class turunan memiliki implementasi `getKategori()` yang berbeda. Objek-objek itu tetap bisa dikelola dengan tipe umum `Event`.

Contoh pembuatan objek:

```java
Event event = EventFactory.buat(kategori, nama, tanggal, waktu,
        kota, lokasi, harga, penyelenggara, deskripsi, poster);
```

Hasil objek menyesuaikan nilai `kategori`.

### Class dan Object

Class adalah cetakan, sedangkan object adalah hasil yang dibuat dari class. Contohnya `CosplayEvent` adalah class, dan pemanggilan `new CosplayEvent(...)` membuat object event cosplay.

## 5. Penerapan konsep pemrograman lain

| Konsep | Lokasi | Kegunaan |
|---|---|---|
| JavaFX GUI | `App.java` dan semua class `*View.java` | Membuat tampilan aplikasi. |
| Event handling | `App.java`, `LoginView.java`, `AdminView.java`, `KalenderView.java` | Menjalankan aksi saat tombol atau komponen digunakan. |
| Validasi input | `AdminView.java`, `LoginView.java`, `EventFactory.java` | Memeriksa kolom wajib, harga, waktu, dan login. |
| Error handling | `AdminView.java`, `EventManager.java`, `Penyimpanan.java` | Menangani kesalahan input dan proses file dengan `try-catch`. |
| File handling | `Penyimpanan.java` | Membaca dan menulis file event, kategori, dan poster. |
| Collection | `EventManager.java` | Menampung kumpulan event dan kategori menggunakan `ObservableList`. |
| Search dan filter | `JelajahView.java`, `EventManager.java` | Menemukan event berdasarkan kata kunci dan filter. |
| CSS | `style.css` | Mengatur warna, font, jarak, tombol, dan tampilan komponen. |

## 6. Bagian error handling yang bisa ditunjukkan

- `LoginView.java`: memeriksa username dan password kosong atau salah.
- `AdminView.java`: memeriksa form wajib, format waktu, format harga, dan kegagalan menyalin poster.
- `EventManager.java`: menangani `IOException` ketika proses penyimpanan gagal.
- `Penyimpanan.java`: menangani baris data yang tidak valid saat membaca file agar proses pembacaan bisa lanjut.

## 7. Cara menjalankan di NetBeans

1. Ekstrak ZIP.
2. Buka NetBeans.
3. Pilih `File` > `Open Project`.
4. Pilih folder `jEvent` hasil ekstrak.
5. Tunggu Maven memuat dependency.
6. Jalankan project dengan tombol Run Project.

Project menggunakan Java 17 dan JavaFX 21.0.9 sesuai `pom.xml`.

## 8. Catatan penting untuk presentasi

- Data event tidak disimpan di `Admin.java`. Data dikelola oleh `EventManager.java` dan disimpan oleh `Penyimpanan.java`.
- Aplikasi memakai file lokal, bukan MySQL atau database lain.
- `Admin.java` hanya menangani akun admin dan verifikasi login.
- `EventFactory.java` membantu memilih class event yang sesuai dengan kategori.
- `style.css` mengatur tampilan aplikasi, bukan logika program.
