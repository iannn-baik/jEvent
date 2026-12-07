J-EVENT - Project JavaFX Maven

Cara membuka:
1. Ekstrak folder jEvent.
2. Buka NetBeans, pilih File > Open Project, lalu pilih folder jEvent.
3. Jalankan project dengan Run Project.

Jika menjalankan dari terminal di folder project:
- Build: mvn package
- Jalankan: mvn javafx:run

Catatan perbaikan:
Pada pom.xml, maven.clean.skip disetel true untuk melewati tahap penghapusan folder target.
Ini merupakan workaround untuk error maven-clean-plugin saat Windows/OneDrive mengunci
folder target. Source code Java tidak perlu diubah untuk error tersebut.
Jika ingin clean build sungguhan, tutup proses Java/NetBeans dan pastikan folder target
tidak sedang dipakai, lalu ubah maven.clean.skip menjadi false atau hapus properti tersebut.
