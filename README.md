# SIBengkel

Sistem Informasi Bengkel Servis Motor. Proyek UAS Praktek Pemrograman Berorientasi Objek (SOB213), Sistem Informasi, Universitas Muria Kudus. Varian NIM akhiran 9.

Teknologi: Java 17+, Swing (FlatLaf), MySQL lewat JDBC, OpenPDF, Maven.

## Menjalankan

Di VS Code pilih **File > Open Folder** ke folder proyek ini, buka `Main.java`, lalu klik **Run**.

Lewat terminal: `mvn package`, lalu `java -jar target/SIBengkel.jar`.

## Progres per hari

Proyek di folder utama adalah versi terbaru. Folder `H-1` dan seterusnya menyimpan kondisi proyek di akhir tiap hari.

### [H-1](H-1): Fondasi proyek dan class model

Kebutuhan modul: T1, D1, F1-F4. Commit: `hari-1`.

| No | Tugas | Hasil |
|---|---|---|
| 1 | Menyiapkan proyek Maven Java 17 | `pom.xml` |
| 2 | Membuat Class Diagram dan ERD 5 tabel | `docs/class-diagram.png`, `docs/erd.png` |
| 3 | Menulis hierarki pelanggan | `model/Pelanggan`, `Reguler`, `Member` |
| 4 | Menulis hierarki item servis | `model/ItemServis`, `Jasa`, `Sparepart` |
| 5 | Menulis transaksi | `model/Servis`, `DetailServis`, `Petugas` |
| 6 | Menjalankan contoh polymorphism di konsol | `DemoPolymorphism` |

Penyusunan kode dibantu asisten AI (Claude) dan dicantumkan di laporan Bagian 8.
