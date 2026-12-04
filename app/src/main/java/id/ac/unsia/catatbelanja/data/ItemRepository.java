package id.ac.unsia.catatbelanja.data;

import java.util.ArrayList;
import java.util.List;

import id.ac.unsia.catatbelanja.model.Item;

/**
 * Penyimpanan data di memori (Singleton) agar semua Activity memakai daftar yang sama.
 * Antar-Activity cukup mengirim ID barang lewat Intent extra.
 */
public class ItemRepository {

    public static final int FILTER_SEMUA = 0;
    public static final int FILTER_BELUM = 1;
    public static final int FILTER_SUDAH = 2;

    private static ItemRepository instance;
    private final List<Item> items = new ArrayList<>();
    private int nextId = 1;

    private ItemRepository() {
        // Data contoh supaya daftar tidak kosong saat pertama dibuka
        Item beras = new Item("Beras 5 kg", 72000, 1, "Makanan");
        beras.setPenting(true);
        beras.setTanggal("06/12/2026");
        add(beras);
        Item telur = new Item("Telur ayam", 2500, 10, "Makanan");
        add(telur);
        Item sabun = new Item("Sabun cuci piring", 15500, 2, "Kebutuhan Rumah");
        sabun.setSudahDibeli(true);
        add(sabun);
        add(new Item("Air mineral galon", 21000, 1, "Minuman"));
    }

    public static synchronized ItemRepository getInstance() {
        if (instance == null) {
            instance = new ItemRepository();
        }
        return instance;
    }

    public void add(Item item) {
        item.setId(nextId++);
        items.add(item);
    }

    public Item findById(int id) {
        for (Item item : items) {
            if (item.getId() == id) return item;
        }
        return null;
    }

    public boolean delete(int id) {
        Item item = findById(id);
        return item != null && items.remove(item);
    }

    /** Menghapus semua barang yang sudah dibeli, mengembalikan jumlah yang dihapus. */
    public int deletePurchased() {
        int before = items.size();
        items.removeIf(Item::isSudahDibeli);
        return before - items.size();
    }

    public List<Item> getAll() {
        return new ArrayList<>(items);
    }

    public List<Item> getFiltered(int filter) {
        List<Item> result = new ArrayList<>();
        for (Item item : items) {
            if (filter == FILTER_SEMUA
                    || (filter == FILTER_BELUM && !item.isSudahDibeli())
                    || (filter == FILTER_SUDAH && item.isSudahDibeli())) {
                result.add(item);
            }
        }
        return result;
    }
}
