package model;

public class COD implements Pembayaran {
    @Override
    public String prosesPembayaran(double nominal) {
        return "Pembayaran Cash on Delivery (COD) sebesar Rp" + nominal + " akan ditagihkan saat barang militer tiba.";
    }

    @Override
    public String getJenisPembayaran() { return "COD"; }
}
