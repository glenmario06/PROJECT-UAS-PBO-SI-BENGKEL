# H-4: Transaksi servis master-detail

Kondisi proyek lengkap di akhir hari ke-4.

Kebutuhan modul: D4, F4. Commit: `hari-4`.

## Pembagian tugas

| No | Tugas | Hasil |
|---|---|---|
| 1 | Menyimpan header, detail, dan stok dalam satu transaksi | `dao/ServisDao.simpan()` |
| 2 | Memeriksa batas item dan stok | `service/ServisService` |
| 3 | Menghitung biaya dan diskon secara polimorfis | `Servis.getTotalBiaya()`, `getDiskon()` |
| 4 | Membuat form servis baru dan daftar servis | `view/FormServis` |
| 5 | Membatalkan servis dan mengembalikan stok | `dao/ServisDao.batalkan()` |

## Yang bisa dicoba

Simpan servis berisi sparepart lalu lihat stoknya berkurang. Batalkan servis itu dan stok kembali.
