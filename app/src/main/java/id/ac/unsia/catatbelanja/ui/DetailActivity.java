package id.ac.unsia.catatbelanja.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import id.ac.unsia.catatbelanja.R;
import id.ac.unsia.catatbelanja.data.ItemRepository;
import id.ac.unsia.catatbelanja.model.Item;
import id.ac.unsia.catatbelanja.util.ShoppingCalculator;

/**
 * Detail satu barang.
 * Materi: menerima data dari Intent extra, implicit intent (SEND, VIEW, DIAL),
 * floating context menu, AlertDialog, Up navigation.
 */
public class DetailActivity extends AppCompatActivity {

    private static final String TAG = "DetailActivity";

    private final ItemRepository repository = ItemRepository.getInstance();
    private Item item;
    private int itemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SystemBarInsets.enableEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setSupportActionBar(findViewById(R.id.toolbar));
        SystemBarInsets.padTop(findViewById(R.id.app_bar));
        SystemBarInsets.padBottom(findViewById(R.id.scroll_content));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Ambil data yang dikirim MainActivity lewat extra
        itemId = getIntent().getIntExtra(MainActivity.EXTRA_ITEM_ID, -1);
        Log.d(TAG, "onCreate, itemId = " + itemId);

        // Floating context menu: tekan lama pada nama barang
        registerForContextMenu(findViewById(R.id.text_nama));

        findViewById(R.id.button_bagikan).setOnClickListener(v -> share());
        findViewById(R.id.button_cari).setOnClickListener(v -> searchOnline());
        findViewById(R.id.button_telepon).setOnClickListener(v -> callStore());
        findViewById(R.id.button_edit).setOnClickListener(v -> {
            Intent intent = new Intent(this, FormActivity.class);
            intent.putExtra(MainActivity.EXTRA_ITEM_ID, itemId);
            startActivity(intent);
        });
        findViewById(R.id.button_hapus).setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tampilkan ulang setiap kembali dari FormActivity (setelah edit)
        item = repository.findById(itemId);
        if (item == null) {
            Log.e(TAG, "Barang dengan id " + itemId + " tidak ditemukan");
            finish();
            return;
        }
        showItem();
    }

    private void showItem() {
        ((TextView) findViewById(R.id.text_nama)).setText(item.getNama());
        ((TextView) findViewById(R.id.text_kategori)).setText(item.getKategori());
        ((TextView) findViewById(R.id.text_harga)).setText(ShoppingCalculator.formatRupiah(item.getHarga()));
        ((TextView) findViewById(R.id.text_jumlah)).setText(String.valueOf(item.getJumlah()));
        ((TextView) findViewById(R.id.text_subtotal)).setText(ShoppingCalculator.formatRupiah(item.getSubtotal()));

        String jadwal = (item.getTanggal() + " " + item.getJam()).trim();
        ((TextView) findViewById(R.id.text_jadwal)).setText(
                jadwal.isEmpty() ? getString(R.string.jadwal_kosong) : jadwal);
        ((TextView) findViewById(R.id.text_status)).setText(
                item.isSudahDibeli() ? R.string.status_sudah : R.string.status_belum);
        ((TextView) findViewById(R.id.text_catatan)).setText(
                TextUtils.isEmpty(item.getCatatan()) ? "-" : item.getCatatan());

        ImageView star = findViewById(R.id.image_penting);
        star.setVisibility(item.isPenting() ? View.VISIBLE : View.GONE);
    }

    /** Implicit intent: kirim teks ke aplikasi lain (WhatsApp, email, dll.). */
    private void share() {
        String text = item.getNama() + " - " + item.getJumlah() + " x "
                + ShoppingCalculator.formatRupiah(item.getHarga());
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }

    /** Implicit intent dengan data URI: buka browser untuk mencari barang. */
    private void searchOnline() {
        Uri uri = Uri.parse("https://www.google.com/search?tbm=shop&q=" + Uri.encode(item.getNama()));
        startImplicit(new Intent(Intent.ACTION_VIEW, uri));
    }

    /** Implicit intent: buka aplikasi telepon dengan nomor toko. */
    private void callStore() {
        if (TextUtils.isEmpty(item.getTeleponToko())) {
            Toast.makeText(this, R.string.toast_tidak_ada_telepon, Toast.LENGTH_SHORT).show();
            return;
        }
        startImplicit(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + item.getTeleponToko())));
    }

    /** Cek dulu ada aplikasi yang bisa menangani intent, supaya tidak crash. */
    private void startImplicit(Intent intent) {
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Log.w(TAG, "Tidak ada app untuk " + intent.getAction());
            Toast.makeText(this, R.string.toast_tidak_ada_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_hapus_title)
                .setMessage(getString(R.string.dialog_hapus_message, item.getNama()))
                .setPositiveButton(R.string.dialog_ya, (d, w) -> {
                    repository.delete(itemId);
                    Toast.makeText(this, getString(R.string.toast_dihapus, 1), Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.dialog_batal, null)
                .show();
    }

    // ---------- Floating context menu (Sesi 5: 4.3) ----------

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_context_nama, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.context_salin) {
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            clipboard.setPrimaryClip(ClipData.newPlainText("nama", item.getNama()));
            Toast.makeText(this, R.string.toast_disalin, Toast.LENGTH_SHORT).show();
            return true;
        } else if (menuItem.getItemId() == R.id.context_cari) {
            searchOnline();
            return true;
        }
        return super.onContextItemSelected(menuItem);
    }
}
