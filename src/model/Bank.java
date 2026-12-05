package model;

public class Bank implements Pembayaran {
    private String idBank;

    public Bank(String idBank) {
        this.idBank = idBank;
    }

    @Override
    public String prosesPembayaran(double nominal) {
        return "Memproses transfer Bank (" + idBank + ") sebesar Rp" + nominal;
    }

    @Override
    public String getJenisPembayaran() { return "Transfer Bank"; }
}