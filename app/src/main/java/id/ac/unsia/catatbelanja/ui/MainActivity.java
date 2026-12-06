package id.ac.unsia.catatbelanja.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

import id.ac.unsia.catatbelanja.R;
import id.ac.unsia.catatbelanja.data.ItemRepository;
import id.ac.unsia.catatbelanja.model.Item;
import id.ac.unsia.catatbelanja.util.ShoppingCalculator;

/**
 * Layar utama: daftar belanja.
 * Materi: RecyclerView, FAB, options menu, popup menu, AlertDialog, Navigation Drawer, Tabs,
 * explicit intent + extras, menerima hasil dari Activity lain, lifecycle + Log, simpan state.
 */
public class MainActivity extends AppCompatActivity implements ItemAdapter.Listener {

    // TAG untuk Logcat (Sesi 4: 3.1 debugging dengan Log)
    private static final String TAG = "MainActivity";
    private static final String STATE_TAB = "state_tab";

    // Key extra dipakai bersama oleh Activity lain
    public static final String EXTRA_ITEM_ID = "id.ac.unsia.catatbelanja.EXTRA_ITEM_ID";

    private final ItemRepository repository = ItemRepository.getInstance();
    private ItemAdapter adapter;
    private DrawerLayout drawerLayout;
    private TabLayout tabLayout;
    private TextView textTotal;
    private TextView textSisa;
    private TextView textEmpty;
    private int currentFilter = ItemRepository.FILTER_SEMUA;

    /**
     * Menjalankan FormActivity dan menerima hasilnya.
     * Ini pengganti modern startActivityForResult() + onActivityResult() di modul.
     */
    private final ActivityResultLauncher<Intent> formLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    int id = result.getData().getIntExtra(EXTRA_ITEM_ID, -1);
                    Item item = repository.findById(id);
                    Log.d(TAG, "Hasil dari FormActivity, id = " + id);
                    if (item != null) {
                        Snackbar.make(findViewById(R.id.fab_tambah),
                                getString(R.string.toast_disimpan) + ": " + item.getNama(),
                                Snackbar.LENGTH_SHORT)
                                .setAnchorView(R.id.fab_tambah)
                                .show();
                    }
                }
                refreshList();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SystemBarInsets.enableEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        SystemBarInsets.padTop(findViewById(R.id.app_bar));
        SystemBarInsets.padBottom(findViewById(R.id.bar_total));
        SystemBarInsets.marginBottom(findViewById(R.id.fab_tambah));
        Log.d(TAG, "onCreate");

        // Kembalikan tab yang dipilih sebelum rotasi layar
        if (savedInstanceState != null) {
            currentFilter = savedInstanceState.getInt(STATE_TAB, ItemRepository.FILTER_SEMUA);
            Log.d(TAG, "Restore state, tab = " + currentFilter);
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        setupDrawer(toolbar);
        setupTabs();
        setupRecyclerView();

        textTotal = findViewById(R.id.text_total);
        textSisa = findViewById(R.id.text_sisa);
        textEmpty = findViewById(R.id.text_empty);

        // FAB: buka form tambah barang (explicit intent)
        FloatingActionButton fab = findViewById(R.id.fab_tambah);
        fab.setOnClickListener(v -> formLauncher.launch(new Intent(this, FormActivity.class)));

        // Tombol Back: tutup drawer dulu jika sedang terbuka
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        });
    }

    private void setupDrawer(Toolbar toolbar) {
        drawerLayout = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navView = findViewById(R.id.nav_view);
        navView.setCheckedItem(R.id.nav_daftar);
        navView.setNavigationItemSelectedListener(menuItem -> {
            int id = menuItem.getItemId();
            if (id == R.id.nav_bagikan) {
                shareList();
            } else if (id == R.id.nav_tentang) {
                startActivity(new Intent(this, AboutActivity.class));
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupTabs() {
        tabLayout = findViewById(R.id.tab_layout);
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_semua));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_belum));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_sudah));
        TabLayout.Tab saved = tabLayout.getTabAt(currentFilter);
        if (saved != null) saved.select();

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentFilter = tab.getPosition();
                Log.d(TAG, "Tab dipilih: " + currentFilter);
                refreshList();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        adapter = new ItemAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    /** Ambil ulang data dari repository sesuai tab, lalu perbarui total. */
    private void refreshList() {
        List<Item> filtered = repository.getFiltered(currentFilter);
        adapter.submit(filtered);
        textEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);

        List<Item> all = repository.getAll();
        textTotal.setText(ShoppingCalculator.formatRupiah(ShoppingCalculator.total(all)));
        textSisa.setText(ShoppingCalculator.formatRupiah(ShoppingCalculator.totalBelumDibeli(all)));
    }

    // ---------- Callback dari ItemAdapter ----------

    @Override
    public void onItemClick(Item item) {
        // Explicit intent + extra: kirim ID barang ke DetailActivity
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(EXTRA_ITEM_ID, item.getId());
        startActivity(intent);
    }

    @Override
    public void onItemMoreClick(Item item, View anchor) {
        // Popup menu (Sesi 5: 4.3)
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_item_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() == R.id.popup_edit) {
                Intent intent = new Intent(this, FormActivity.class);
                intent.putExtra(EXTRA_ITEM_ID, item.getId());
                formLauncher.launch(intent);
                return true;
            } else if (menuItem.getItemId() == R.id.popup_hapus) {
                confirmDelete(item);
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    public void onItemCheckedChange(Item item, boolean checked) {
        item.setSudahDibeli(checked);
        Log.d(TAG, item.getNama() + " sudahDibeli = " + checked);
        // post() agar tidak mengubah RecyclerView saat sedang layout
        findViewById(R.id.recycler_view).post(this::refreshList);
    }

    private void confirmDelete(Item item) {
        // AlertDialog (Sesi 5: 4.3 Dialogs)
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_hapus_title)
                .setMessage(getString(R.string.dialog_hapus_message, item.getNama()))
                .setPositiveButton(R.string.dialog_ya, (dialog, which) -> {
                    repository.delete(item.getId());
                    refreshList();
                    Toast.makeText(this, getString(R.string.toast_dihapus, 1), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.dialog_batal, null)
                .show();
    }

    /** Implicit intent ACTION_SEND: bagikan seluruh daftar sebagai teks. */
    private void shareList() {
        StringBuilder sb = new StringBuilder("Daftar belanja:\n");
        for (Item item : repository.getAll()) {
            sb.append(item.isSudahDibeli() ? "[x] " : "[ ] ")
                    .append(item.getNama()).append(" (").append(item.getJumlah()).append(")\n");
        }
        sb.append("Total: ").append(ShoppingCalculator.formatRupiah(
                ShoppingCalculator.total(repository.getAll())));

        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }

    // ---------- Options menu (Sesi 5: 4.3) ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem menuItem) {
        int id = menuItem.getItemId();
        if (id == R.id.action_hapus_dibeli) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_hapus_dibeli_title)
                    .setMessage(R.string.dialog_hapus_dibeli_message)
                    .setPositiveButton(R.string.dialog_ya, (d, w) -> {
                        int count = repository.deletePurchased();
                        refreshList();
                        Toast.makeText(this, getString(R.string.toast_dihapus, count),
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.dialog_batal, null)
                    .show();
            return true;
        } else if (id == R.id.action_tentang) {
            // Implicit intent ke Activity milik sendiri lewat intent-filter di Manifest
            Intent intent = new Intent("id.ac.unsia.catatbelanja.action.ABOUT");
            intent.setPackage(getPackageName());
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    // ---------- Activity lifecycle (Sesi 3: 2.2) ----------

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        // Data bisa berubah di DetailActivity (hapus/edit), jadi refresh setiap kembali ke layar ini
        refreshList();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB, currentFilter);
        Log.d(TAG, "onSaveInstanceState, tab = " + currentFilter);
    }
}
