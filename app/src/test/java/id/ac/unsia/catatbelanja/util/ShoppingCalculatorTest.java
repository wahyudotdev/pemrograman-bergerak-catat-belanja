package id.ac.unsia.catatbelanja.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import id.ac.unsia.catatbelanja.model.Item;

/**
 * Local unit test (Sesi 4: 3.2 App testing).
 * Jalankan: klik kanan file ini > Run, atau ./gradlew test
 */
public class ShoppingCalculatorTest {

    private List<Item> items;

    @Before
    public void setUp() {
        items = new ArrayList<>();
        items.add(new Item("Beras", 72000, 1, "Makanan"));      // 72.000
        items.add(new Item("Telur", 2500, 10, "Makanan"));      // 25.000
        Item sabun = new Item("Sabun", 15500, 2, "Rumah");      // 31.000
        sabun.setSudahDibeli(true);
        items.add(sabun);
    }

    @After
    public void tearDown() {
        items = null;
    }

    @Test
    public void total_menjumlahkanSemuaSubtotal() {
        assertEquals(128000.0, ShoppingCalculator.total(items), 0.001);
    }

    @Test
    public void totalBelumDibeli_mengabaikanBarangYangSudahDibeli() {
        assertEquals(97000.0, ShoppingCalculator.totalBelumDibeli(items), 0.001);
    }

    @Test
    public void total_daftarKosong_hasilNol() {
        assertEquals(0.0, ShoppingCalculator.total(new ArrayList<>()), 0.001);
    }

    @Test
    public void applyDiscount_floatingPoint_pakaiDelta() {
        // Perbandingan double harus memakai delta (materi "Testing floating point")
        assertEquals(29.97, ShoppingCalculator.applyDiscount(33.30, 10), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void applyDiscount_persenTidakValid_throwException() {
        ShoppingCalculator.applyDiscount(1000, 150);
    }

    @Test
    public void formatRupiah_memakaiPemisahRibuanTitik() {
        assertEquals("Rp 15.000", ShoppingCalculator.formatRupiah(15000));
    }

    @Test
    public void isNamaValid_cekKosongDanPanjang() {
        assertTrue(ShoppingCalculator.isNamaValid("Gula"));
        assertFalse(ShoppingCalculator.isNamaValid("   "));
        assertFalse(ShoppingCalculator.isNamaValid(null));
        // Judul yang terlalu panjang ditolak (contoh bug "crash judul panjang" di forum diskusi)
        assertFalse(ShoppingCalculator.isNamaValid("x".repeat(51)));
    }

    @Test
    public void parseHarga_inputTidakValid_hasilMinusSatu() {
        assertEquals(12500.0, ShoppingCalculator.parseHarga("12500"), 0.001);
        assertEquals(-1.0, ShoppingCalculator.parseHarga("abc"), 0.001);
        assertEquals(-1.0, ShoppingCalculator.parseHarga(""), 0.001);
        assertEquals(-1.0, ShoppingCalculator.parseHarga("-5"), 0.001);
    }

    @Test
    public void parseJumlah_minimalSatu() {
        assertEquals(3, ShoppingCalculator.parseJumlah("3"));
        assertEquals(-1, ShoppingCalculator.parseJumlah("0"));
        assertEquals(-1, ShoppingCalculator.parseJumlah("1.5"));
    }
}
