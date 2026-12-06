package id.ac.unsia.catatbelanja.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

import id.ac.unsia.catatbelanja.R;
import id.ac.unsia.catatbelanja.data.ItemRepository;
import id.ac.unsia.catatbelanja.model.Item;
import id.ac.unsia.catatbelanja.util.ShoppingCalculator;

/**
 * Form tambah / edit barang.
 * Materi: input controls (EditText, RadioButton, CheckBox, Switch), DatePicker & TimePicker,
 * mengembalikan hasil ke Activity pemanggil (setResult), simpan state saat rotasi, Up navigation.
 */
public class FormActivity extends AppCompatActivity {

    private static final String TAG = "FormActivity";
    private static final String STATE_TANGGAL = "state_tanggal";
    private static final String STATE_JAM = "state_jam";

    private final ItemRepository repository = ItemRepository.getInstance();

    private TextInputLayout layoutNama, layoutHarga, layoutJumlah;
    private TextInputEditText editNama, editHarga, editJumlah, editTelepon, editCatatan;
    private RadioGroup radioKategori;
    private CheckBox checkPenting;
    private SwitchMaterial switchDibeli;
    private Button buttonTanggal, buttonJam;

    private String tanggal = "";
    private String jam = "";
    private Item editingItem;   // null = mode tambah

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SystemBarInsets.enableEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);
        setSupportActionBar(findViewById(R.id.toolbar));
        SystemBarInsets.padTop(findViewById(R.id.app_bar));
        SystemBarInsets.padBottom(findViewById(R.id.scroll_content));
        Log.d(TAG, "onCreate");

        // Tombol Up di app bar (parent diatur di AndroidManifest)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        bindViews();

        // Mode edit jika ada extra ID dari MainActivity / DetailActivity
        int id = getIntent().getIntExtra(MainActivity.EXTRA_ITEM_ID, -1);
        editingItem = repository.findById(id);
        if (editingItem != null) {
            setTitle(R.string.title_form_edit);
            if (savedInstanceState == null) fillForm(editingItem);
        }

        // Restore tanggal/jam setelah rotasi. EditText, CheckBox, dll. otomatis disimpan sistem
        // karena punya android:id, tapi variabel biasa harus disimpan manual.
        if (savedInstanceState != null) {
            tanggal = savedInstanceState.getString(STATE_TANGGAL, "");
            jam = savedInstanceState.getString(STATE_JAM, "");
        }
        updatePickerButtons();

        buttonTanggal.setOnClickListener(v -> showDatePicker());
        buttonJam.setOnClickListener(v -> showTimePicker());
        findViewById(R.id.button_simpan).setOnClickListener(v -> save());
    }

    private void bindViews() {
        layoutNama = findViewById(R.id.layout_nama);
        layoutHarga = findViewById(R.id.layout_harga);
        layoutJumlah = findViewById(R.id.layout_jumlah);
        editNama = findViewById(R.id.edit_nama);
        editHarga = findViewById(R.id.edit_harga);
        editJumlah = findViewById(R.id.edit_jumlah);
        editTelepon = findViewById(R.id.edit_telepon);
        editCatatan = findViewById(R.id.edit_catatan);
        radioKategori = findViewById(R.id.radio_kategori);
        checkPenting = findViewById(R.id.check_penting);
        switchDibeli = findViewById(R.id.switch_dibeli);
        buttonTanggal = findViewById(R.id.button_tanggal);
        buttonJam = findViewById(R.id.button_jam);
    }

    private void fillForm(Item item) {
        editNama.setText(item.getNama());
        editHarga.setText(String.valueOf((long) item.getHarga()));
        editJumlah.setText(String.valueOf(item.getJumlah()));
        editTelepon.setText(item.getTeleponToko());
        editCatatan.setText(item.getCatatan());
        checkPenting.setChecked(item.isPenting());
        switchDibeli.setChecked(item.isSudahDibeli());
        tanggal = item.getTanggal();
        jam = item.getJam();
        for (int i = 0; i < radioKategori.getChildCount(); i++) {
            RadioButton rb = (RadioButton) radioKategori.getChildAt(i);
            if (rb.getText().toString().equals(item.getKategori())) {
                rb.setChecked(true);
            }
        }
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            tanggal = String.format(Locale.US, "%02d/%02d/%04d", day, month + 1, year);
            Log.d(TAG, "Tanggal dipilih: " + tanggal);
            updatePickerButtons();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            jam = String.format(Locale.US, "%02d:%02d", hour, minute);
            Log.d(TAG, "Jam dipilih: " + jam);
            updatePickerButtons();
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void updatePickerButtons() {
        buttonTanggal.setText(TextUtils.isEmpty(tanggal) ? getString(R.string.btn_pilih_tanggal) : tanggal);
        buttonJam.setText(TextUtils.isEmpty(jam) ? getString(R.string.btn_pilih_jam) : jam);
    }

    private String textOf(TextInputEditText edit) {
        return edit.getText() == null ? "" : edit.getText().toString().trim();
    }

    private void save() {
        String nama = textOf(editNama);
        double harga = ShoppingCalculator.parseHarga(textOf(editHarga));
        int jumlah = ShoppingCalculator.parseJumlah(textOf(editJumlah));

        // Validasi input; tampilkan error di field yang salah
        boolean valid = true;
        layoutNama.setError(null);
        layoutHarga.setError(null);
        layoutJumlah.setError(null);
        if (!ShoppingCalculator.isNamaValid(nama)) {
            layoutNama.setError(getString(R.string.error_nama));
            valid = false;
        }
        if (harga < 0) {
            layoutHarga.setError(getString(R.string.error_harga));
            valid = false;
        }
        if (jumlah < 1) {
            layoutJumlah.setError(getString(R.string.error_jumlah));
            valid = false;
        }
        if (!valid) {
            Log.w(TAG, "Validasi gagal: nama=" + nama + ", harga=" + harga + ", jumlah=" + jumlah);
            return;
        }

        RadioButton selected = findViewById(radioKategori.getCheckedRadioButtonId());
        String kategori = selected.getText().toString();

        Item item = editingItem != null ? editingItem : new Item(nama, harga, jumlah, kategori);
        item.setNama(nama);
        item.setHarga(harga);
        item.setJumlah(jumlah);
        item.setKategori(kategori);
        item.setPenting(checkPenting.isChecked());
        item.setSudahDibeli(switchDibeli.isChecked());
        item.setTanggal(tanggal);
        item.setJam(jam);
        item.setTeleponToko(textOf(editTelepon));
        item.setCatatan(textOf(editCatatan));
        if (editingItem == null) {
            repository.add(item);
        }
        Log.i(TAG, "Barang disimpan, id = " + item.getId());

        // Kembalikan hasil ke Activity pemanggil
        Intent result = new Intent();
        result.putExtra(MainActivity.EXTRA_ITEM_ID, item.getId());
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_TANGGAL, tanggal);
        outState.putString(STATE_JAM, jam);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }
}
