# SIBengkel

Sistem Informasi Bengkel Servis Motor. Proyek UAS Praktek Pemrograman Berorientasi Objek (SOB213), Sistem Informasi, Universitas Muria Kudus. Varian NIM akhiran 9.

Teknologi: Java 17+, Swing (FlatLaf), MySQL lewat JDBC, OpenPDF, Maven.

## Menjalankan

1. Buka XAMPP, lalu Start **MySQL**.
2. Database `db_sibengkel` dibuat otomatis saat login pertama. Bila ingin mengembalikan data contoh, impor `sql/db_sibengkel.sql` lewat phpMyAdmin.
3. Bila user atau password MySQL bukan bawaan XAMPP, ubah `src/main/resources/db.properties`.
4. Di VS Code buka file `SIBengkel02.code-workspace` (atau **File > Open Folder** ke folder ini, yang berisi `pom.xml`), buka `Main.java`, lalu klik **Run**.

Login: `admin` / `admin123` atau `petugas` / `petugas123`.

Lewat terminal: `mvn package`, lalu `java -jar target/SIBengkel.jar`.

## Data contoh

Script `sql/db_sibengkel.sql` berisi 2 petugas, 500 pelanggan (325 Reguler, 175 Member), 100 item servis (20 jasa dan 80 sparepart), 1.000 transaksi servis Januari-Desember 2026, dan 2.685 detail servis. Total biaya, diskon member 10%, dan ongkos pasang sparepart Rp5.000 per unit dihitung dengan aturan yang sama seperti di program.

Untuk mengembalikan data ke kondisi awal, impor ulang script tersebut (script menghapus dan membuat ulang `db_sibengkel`).

## Struktur folder

```
github/
├── SIBengkel02.code-workspace   buka file ini di VS Code
├── pom.xml                      konfigurasi Maven (Java 17, FlatLaf, MySQL Connector/J, OpenPDF)
├── src/main/java/id/ac/umk/sibengkel/
│   ├── Main.java, DemoPolymorphism.java
│   ├── model/     Pelanggan, Reguler, Member, ItemServis, Jasa, Sparepart, Servis, DetailServis, Petugas
│   ├── dao/       Dao<T>, PelangganDao, ItemServisDao, PetugasDao, ServisDao, LaporanDao, DashboardDao
│   ├── service/   ServisService, LaporanService
│   ├── view/      FormLogin, MenuUtama, PanelDashboard, FormPelanggan, FormItemServis, FormServis, FormLaporan
│   └── util/      Koneksi, Format, Pesan, LaporanPdf
├── src/main/resources/db.properties   pengaturan koneksi MySQL
├── sql/db_sibengkel.sql         DDL 5 tabel dan data contoh
├── docs/                        Class Diagram, ERD, file StarUML, hasil uji, hasil cetak L1 dan L2
└── progres/H-1 ... H-5          salinan proyek di akhir tiap hari
```

## Progres per hari

Rincian tugas per hari ada di [progres/README.md](progres/README.md).

| Hari | Isi | Commit |
|---|---|---|
| [H-1](progres/H-1) | Proyek Maven, Class Diagram, ERD, class model, demo polymorphism | `hari-1` |
| [H-2](progres/H-2) | Script SQL 5 tabel, Koneksi, Dao<T>, login, menu utama, CRUD Pelanggan | `hari-2` |
| [H-3](progres/H-3) | CRUD Item Servis, validasi, kode duplikat, pencarian | `hari-3` |
| [H-4](progres/H-4) | Transaksi servis master-detail dengan commit/rollback | `hari-4` |
| [H-5](progres/H-5) | Laporan L1 dan L2, exception handling, pengujian, refactoring, tampilan baru | `hari-5` |

Desain antarmuka: [Figma](https://www.figma.com/design/p1u1a7Wk5LRdCNWYrB1IJp).

Penyusunan kode dibantu asisten AI (Claude) dan dicantumkan di laporan Bagian 8.
