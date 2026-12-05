package model;

public class QRIS implements Pembayaran {
    @Override
    public String prosesPembayaran(double nominal) {
        return "Memproses pembayaran QRIS sebesar Rp" + nominal + " (Menunggu Scan Barcode...)";
    }

    @Override
    public String getJenisPembayaran() { return "QRIS"; }
}