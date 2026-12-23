# SIBengkel

Sistem Informasi Bengkel Servis Motor. Proyek UAS Praktek Pemrograman Berorientasi Objek (SOB213), Sistem Informasi, Universitas Muria Kudus. Varian NIM akhiran 9.

Teknologi: Java 17+, Swing (FlatLaf), MySQL lewat JDBC, OpenPDF, Maven.

## Menjalankan

1. Buka XAMPP, lalu Start **MySQL**.
2. Database `db_sibengkel` dibuat otomatis saat login pertama. Bila ingin mengembalikan data contoh, impor `sql/db_sibengkel.sql` lewat phpMyAdmin.
3. Bila user atau password MySQL bukan bawaan XAMPP, ubah `src/main/resources/db.properties`.
4. Di VS Code pilih **File > Open Folder** ke folder `github` ini (folder yang berisi `pom.xml`), buka `Main.java`, lalu klik **Run**.

Login: `admin` / `admin123` atau `petugas` / `petugas123`.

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

### [H-2](H-2): Database, login, menu, dan CRUD pelanggan

Kebutuhan modul: F5, D2, D3. Commit: `hari-2`.

| No | Tugas | Hasil |
|---|---|---|
| 1 | Membuat script 5 tabel dan data contoh | `sql/db_sibengkel.sql` |
| 2 | Membuat koneksi JDBC dari file pengaturan | `util/Koneksi`, `db.properties` |
| 3 | Membuat interface dan DAO | `dao/Dao<T>`, `PelangganDao`, `PetugasDao` |
| 4 | Membuat form login dan menu utama | `view/FormLogin`, `MenuUtama` |
| 5 | Membuat CRUD pelanggan | `view/FormPelanggan` |

### [H-3](H-3): CRUD item servis, validasi, dan pencarian

Kebutuhan modul: D3, F2. Commit: `hari-3`.

| No | Tugas | Hasil |
|---|---|---|
| 1 | Membuat DAO item servis | `dao/ItemServisDao` |
| 2 | Membuat CRUD jasa dan sparepart | `view/FormItemServis` |
| 3 | Menambah pemeriksaan kode duplikat | `kodeSudahAda()` di kedua DAO |
| 4 | Menambah pencarian kode/nama dan filter jenis | `cari(String)`, `cari(String, String)` |
| 5 | Menguji pesan validasi | setter pada package `model` |

### [H-4](H-4): Transaksi servis master-detail

Kebutuhan modul: D4, F4. Commit: `hari-4`.

| No | Tugas | Hasil |
|---|---|---|
| 1 | Menyimpan header, detail, dan stok dalam satu transaksi | `dao/ServisDao.simpan()` |
| 2 | Memeriksa batas item dan stok | `service/ServisService` |
| 3 | Menghitung biaya dan diskon secara polimorfis | `Servis.getTotalBiaya()`, `getDiskon()` |
| 4 | Membuat form servis baru dan daftar servis | `view/FormServis` |
| 5 | Membatalkan servis dan mengembalikan stok | `dao/ServisDao.batalkan()` |

### [H-5](H-5): Laporan, exception handling, pengujian, dan refactoring

Kebutuhan modul: L1, L2, Q1-Q3. Commit: `hari-5`.

| No | Tugas | Hasil |
|---|---|---|
| 1 | Membuat nota servis (L1) | `service/LaporanService.buatNota()` |
| 2 | Membuat rekap per periode (L2) | `dao/LaporanDao.rekapPelanggan()` |
| 3 | Membuat preview, cetak, dan ekspor PDF | `view/PreviewLaporan`, `util/LaporanPdf` |
| 4 | Menyatukan penanganan kesalahan | `util/Pesan` |
| 5 | Membuat database otomatis bila belum ada | `dao/PersiapanDatabase` |
| 6 | Memperbaiki diskon nota lama | `Servis.muatDiskon()` |
| 7 | Menghilangkan SQL stok yang berulang | `ServisDao.ubahStok()` |
| 8 | Menjalankan kasus uji | `docs/hasil-uji.txt` |
| 9 | Merancang tampilan di Figma | [desain Figma](https://www.figma.com/design/p1u1a7Wk5LRdCNWYrB1IJp) |
| 10 | Mengganti tampilan: sidebar, dashboard, kartu, label status | `view/Tema`, `Kartu`, `Ikon`, `Pilihan`, `PanelDashboard`, `dao/DashboardDao` |
| 11 | Menggambar ulang Class Diagram dan ERD di StarUML | `docs/staruml/SIBengkel.mdj`, `docs/class-diagram.png`, `docs/erd.png` |

Penyusunan kode dibantu asisten AI (Claude) dan dicantumkan di laporan Bagian 8.
