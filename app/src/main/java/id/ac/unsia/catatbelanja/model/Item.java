package id.ac.unsia.catatbelanja.model;

/**
 * Model satu barang belanjaan.
 * Disimpan di memori (ArrayList) karena database (Room) baru dibahas di sesi 14-15.
 */
public class Item {
    private int id;
    private String nama;
    private double harga;
    private int jumlah;
    private String kategori;
    private String tanggal;   // diisi lewat DatePickerDialog
    private String jam;       // diisi lewat TimePickerDialog
    private String teleponToko;
    private String catatan;
    private boolean penting;
    private boolean sudahDibeli;

    public Item(String nama, double harga, int jumlah, String kategori) {
        this.nama = nama;
        this.harga = harga;
        this.jumlah = jumlah;
        this.kategori = kategori;
        this.tanggal = "";
        this.jam = "";
        this.teleponToko = "";
        this.catatan = "";
    }

    /** Subtotal = harga x jumlah. */
    public double getSubtotal() {
        return harga * jumlah;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
    public String getJam() { return jam; }
    public void setJam(String jam) { this.jam = jam; }
    public String getTeleponToko() { return teleponToko; }
    public void setTeleponToko(String teleponToko) { this.teleponToko = teleponToko; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public boolean isPenting() { return penting; }
    public void setPenting(boolean penting) { this.penting = penting; }
    public boolean isSudahDibeli() { return sudahDibeli; }
    public void setSudahDibeli(boolean sudahDibeli) { this.sudahDibeli = sudahDibeli; }
}
