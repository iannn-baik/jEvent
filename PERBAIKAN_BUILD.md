# Perbaikan Build J-EVENT MVC

Perbaikan berdasarkan log Maven:

1. `Penyimpanan.java` mengimpor `EventFactory` dari package controller.
2. `UiUtil.java` ditambahkan helper `info`, `peringatan`, `kesalahan`, `konfirmasi`, dan `tambahKolom`.
3. `EventManager.java` ditambahkan pengelolaan peserta: `getDaftarPeserta`, `jumlahPeserta`, `daftarkan`, dan `hapusPeserta`.
4. Saat event diedit, data peserta yang terkait dipindahkan ke nama/tanggal event baru. Saat event dihapus, peserta event tersebut ikut dihapus.

Catatan: daftar peserta saat ini hanya disimpan di memori (RAM). Penyimpanan permanen peserta belum dibuat.

## Cara menjalankan

1. Ekstrak ZIP.
2. Buka folder `jEvent` di NetBeans.
3. Jalankan **Build** atau **Run**.
4. Jika NetBeans masih memakai source lama, tutup project lama dan buka folder hasil ekstrak ini sebagai project baru.
