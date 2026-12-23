package id.ac.umk.sibengkel;

import id.ac.umk.sibengkel.model.*;
import java.util.List;

/** Contoh polymorphism di konsol (target Hari 1), berjalan tanpa database. */
public class DemoPolymorphism {
    public static void main(String[] args) {
        Petugas petugas = new Petugas(1, "admin", "rahasia", "Admin Bengkel");
        List<Pelanggan> daftarPelanggan = List.of( // upcasting
                new Reguler(1, "PLG001", "Budi Santoso", "081234567890", "K 1234 AB", "Jl. Mawar 1 Kudus"),
                new Member(2, "PLG002", "Siti Aminah", "081298765432", "K 5678 CD", "MBR-001"));
        List<ItemServis> daftarItem = List.of( // upcasting
                new Jasa(1, "JS001", "Servis Ringan", 50_000, 45),
                new Sparepart(2, "SP001", "Oli Mesin", 55_000, 10, "Federal"));

        for (Pelanggan p : daftarPelanggan) {
            Servis servis = new Servis(p, petugas, "Servis rutin");
            servis.tambahDetail(daftarItem.get(0));    // overloading: jumlah = 1
            servis.tambahDetail(daftarItem.get(1), 2); // overloading: jumlah = 2
            System.out.println("Pelanggan   : " + p);
            for (DetailServis d : servis.getDaftarDetail()) {
                System.out.printf("  %-13s x%d = Rp%,d%n",
                        d.getItem().getNama(), d.getJumlah(), d.getSubtotal());
            }
            System.out.printf("Total biaya : Rp%,d%n", servis.getTotalBiaya());
            System.out.printf("Diskon      : Rp%,d%n", servis.getDiskon());
            System.out.printf("Total bayar : Rp%,d%n", servis.getTotalBayar());
            System.out.printf("Batas item  : %d, garansi %d hari%n%n", p.getBatasItem(), p.getLamaGaransi());
        }

        try {
            new Sparepart(3, "SP002", "Busi", 20_000, -1, "NGK");
        } catch (IllegalArgumentException e) {
            System.out.println("Setter menolak data salah: " + e.getMessage());
        }
    }
}
