package id.ac.umk.sibengkel.model;

/** Pelanggan member: diskon 10%, maksimal 10 item, garansi 30 hari. */
public class Member extends Pelanggan {
    private static final int PERSEN_DISKON = 10;

    private String noMember;

    public Member() {
        super();
    }

    public Member(int id, String kode, String nama, String noHp, String noPolisi, String noMember) {
        super(id, kode, nama, noHp, noPolisi);
        setNoMember(noMember);
    }

    @Override
    public String getJenis() {
        return "MEMBER";
    }

    @Override
    public long hitungDiskon(long totalBiaya) {
        return totalBiaya * PERSEN_DISKON / 100;
    }

    @Override
    public int getBatasItem() {
        return 10;
    }

    @Override
    public int getLamaGaransi() {
        return 30;
    }

    @Override
    public String getInfoKhusus() {
        return getNoMember();
    }

    @Override
    public void setInfoKhusus(String info) {
        setNoMember(info);
    }

    public String getNoMember() {
        return noMember;
    }

    public void setNoMember(String noMember) {
        this.noMember = Validasi.wajib(noMember, "No. member");
    }
}
