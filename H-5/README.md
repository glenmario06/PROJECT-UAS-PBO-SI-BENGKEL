# H-5: Laporan, exception handling, pengujian, dan refactoring

Kondisi proyek lengkap di akhir hari ke-5.

Kebutuhan modul: L1, L2, Q1-Q3. Commit: `hari-5`.

## Pembagian tugas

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

## Yang bisa dicoba

Buka menu Laporan. Isi nomor `SRV-20261221-001` untuk nota, atau pilih rentang tanggal untuk rekap.
