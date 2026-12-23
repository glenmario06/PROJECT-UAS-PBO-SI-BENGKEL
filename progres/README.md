# Progres per hari

Folder `H-1` sampai `H-5` menyimpan salinan proyek di akhir tiap hari. Versi terbaru ada di folder utama (`../src`). Setiap hari juga punya commit sendiri di riwayat Git (`hari-1` sampai `hari-5`).

| Hari | Isi | Commit |
|---|---|---|
| [H-1](H-1) | Proyek Maven, Class Diagram, ERD, class model, demo polymorphism | `hari-1` |
| [H-2](H-2) | Script SQL 5 tabel, Koneksi, Dao<T>, login, menu utama, CRUD Pelanggan | `hari-2` |
| [H-3](H-3) | CRUD Item Servis, validasi, kode duplikat, pencarian | `hari-3` |
| [H-4](H-4) | Transaksi servis master-detail dengan commit/rollback | `hari-4` |
| [H-5](H-5) | Laporan L1 dan L2, exception handling, pengujian, refactoring, tampilan baru | `hari-5` |

## [H-1](H-1): Fondasi proyek dan class model

Kebutuhan modul: T1, D1, F1-F4. Commit: `hari-1`.

| No | Tugas | Hasil |
|---|---|---|
| 1 | Menyiapkan proyek Maven Java 17 | `pom.xml` |
| 2 | Membuat Class Diagram dan ERD 5 tabel | `docs/class-diagram.png`, `docs/erd.png` |
| 3 | Menulis hierarki pelanggan | `model/Pelanggan`, `Reguler`, `Member` |
| 4 | Menulis hierarki item servis | `model/ItemServis`, `Jasa`, `Sparepart` |
| 5 | Menulis transaksi | `model/Servis`, `DetailServis`, `Petugas` |
| 6 | Menjalankan contoh polymorphism di konsol | `DemoPolymorphism` |

## [H-2](H-2): Database, login, menu, dan CRUD pelanggan

Kebutuhan modul: F5, D2, D3. Commit: `hari-2`.

| No | Tugas | Hasil |
|---|---|---|
| 1 | Membuat script 5 tabel dan data contoh | `sql/db_sibengkel.sql` |
| 2 | Membuat koneksi JDBC dari file pengaturan | `util/Koneksi`, `db.properties` |
| 3 | Membuat interface dan DAO | `dao/Dao<T>`, `PelangganDao`, `PetugasDao` |
| 4 | Membuat form login dan menu utama | `view/FormLogin`, `MenuUtama` |
| 5 | Membuat CRUD pelanggan | `view/FormPelanggan` |

## [H-3](H-3): CRUD item servis, validasi, dan pencarian

Kebutuhan modul: D3, F2. Commit: `hari-3`.

| No | Tugas | Hasil |
|---|---|---|
| 1 | Membuat DAO item servis | `dao/ItemServisDao` |
| 2 | Membuat CRUD jasa dan sparepart | `view/FormItemServis` |
| 3 | Menambah pemeriksaan kode duplikat | `kodeSudahAda()` di kedua DAO |
| 4 | Menambah pencarian kode/nama dan filter jenis | `cari(String)`, `cari(String, String)` |
| 5 | Menguji pesan validasi | setter pada package `model` |

## [H-4](H-4): Transaksi servis master-detail

Kebutuhan modul: D4, F4. Commit: `hari-4`.

| No | Tugas | Hasil |
|---|---|---|
| 1 | Menyimpan header, detail, dan stok dalam satu transaksi | `dao/ServisDao.simpan()` |
| 2 | Memeriksa batas item dan stok | `service/ServisService` |
| 3 | Menghitung biaya dan diskon secara polimorfis | `Servis.getTotalBiaya()`, `getDiskon()` |
| 4 | Membuat form servis baru dan daftar servis | `view/FormServis` |
| 5 | Membatalkan servis dan mengembalikan stok | `dao/ServisDao.batalkan()` |

## [H-5](H-5): Laporan, exception handling, pengujian, dan refactoring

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
| 8 | Menjalankan kasus uji | `../docs/hasil-uji.txt` |
| 9 | Merancang tampilan di Figma | [desain Figma](https://www.figma.com/design/p1u1a7Wk5LRdCNWYrB1IJp) |
| 10 | Mengganti tampilan: sidebar, dashboard, kartu, label status | `view/Tema`, `Kartu`, `Ikon`, `Pilihan`, `PanelDashboard`, `dao/DashboardDao` |
| 11 | Menggambar ulang Class Diagram dan ERD di StarUML | `../docs/staruml/SIBengkel.mdj`, `../docs/class-diagram.png`, `../docs/erd.png` |
| 12 | Menambah data contoh: 500 pelanggan, 100 item, 1.000 servis | `sql/db_sibengkel.sql` |
