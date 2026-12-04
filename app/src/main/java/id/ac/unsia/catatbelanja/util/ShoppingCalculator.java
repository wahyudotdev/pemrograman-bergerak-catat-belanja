package id.ac.unsia.catatbelanja.util;

import java.util.List;
import java.util.Locale;

import id.ac.unsia.catatbelanja.model.Item;

/**
 * Logika murni (tanpa Android API) sehingga bisa diuji dengan local unit test JUnit.
 * Lihat app/src/test/.../ShoppingCalculatorTest.java
 */
public final class ShoppingCalculator {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    private ShoppingCalculator() { }

    /** Total semua barang dalam daftar. */
    public static double total(List<Item> items) {
        double sum = 0;
        for (Item item : items) {
            sum += item.getSubtotal();
        }
        return sum;
    }

    /** Total yang masih harus dibayar (barang yang belum dibeli). */
    public static double totalBelumDibeli(List<Item> items) {
        double sum = 0;
        for (Item item : items) {
            if (!item.isSudahDibeli()) sum += item.getSubtotal();
        }
        return sum;
    }

    /** Diskon dalam persen, contoh: diskon(100000, 10) = 90000. */
    public static double applyDiscount(double amount, double percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Persen diskon harus 0..100");
        }
        return amount - (amount * percent / 100.0);
    }

    /** Format angka ke Rupiah, contoh: 15000 -> "Rp 15.000". */
    public static String formatRupiah(double amount) {
        return "Rp " + String.format(INDONESIA, "%,.0f", amount);
    }

    /** Validasi nama barang: wajib diisi dan maksimal 50 karakter. */
    public static boolean isNamaValid(String nama) {
        return nama != null && !nama.trim().isEmpty() && nama.trim().length() <= 50;
    }

    /** Mengubah teks input harga menjadi angka; -1 jika tidak valid. */
    public static double parseHarga(String text) {
        if (text == null || text.trim().isEmpty()) return -1;
        try {
            double value = Double.parseDouble(text.trim());
            return value < 0 ? -1 : value;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Mengubah teks input jumlah menjadi angka; -1 jika tidak valid (harus >= 1). */
    public static int parseJumlah(String text) {
        if (text == null || text.trim().isEmpty()) return -1;
        try {
            int value = Integer.parseInt(text.trim());
            return value < 1 ? -1 : value;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
