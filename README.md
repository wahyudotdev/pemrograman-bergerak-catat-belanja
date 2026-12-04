# CatatBelanja

Aplikasi Android pencatat daftar belanja harian. Tugas 1 (Individu) mata kuliah
Pemrograman Bergerak (IF702), Universitas Siber Asia.

- Bahasa: Java, layout XML (View system)
- Android Studio, minSdk 26, targetSdk 36, AndroidX
- Data disimpan di memori (`ItemRepository`), sesuai cakupan materi sesi 1 sampai 5

## Fitur

- Daftar belanja dengan total dan sisa yang belum dibayar
- Filter Semua / Belum Dibeli / Sudah Dibeli (tab)
- Tambah dan edit barang: nama, harga, jumlah, kategori, penting, status, tanggal, jam, telepon toko, catatan
- Detail barang: bagikan, cari online, telepon toko, edit, hapus
- Navigation drawer: Daftar, Bagikan Daftar, Tentang

## Peta materi ke source code

| Sesi | Materi | Lokasi |
|---|---|---|
| 1 | Struktur app Android | `AndroidManifest.xml`, `app/build.gradle`, folder `res/` |
| 2 | LinearLayout | `activity_main.xml` (bar total), `activity_form.xml` |
| 2 | RelativeLayout | `item_barang.xml`, `activity_detail.xml`, `activity_about.xml` |
| 2 | Resources | `values/strings.xml`, `colors.xml`, `dimens.xml`, `drawable/`, `values-night/` |
| 2 | ScrollView | `activity_form.xml`, `activity_detail.xml`, `activity_about.xml` |
| 3 | 4 Activity + deklarasi Manifest | `ui/*Activity.java`, `AndroidManifest.xml` |
| 3 | Explicit intent + extras | `MainActivity.onItemClick`, `DetailActivity.onCreate` |
| 3 | Mengembalikan hasil | `MainActivity.formLauncher` dan `FormActivity.save` (`setResult`) |
| 3 | Implicit intent | `DetailActivity.share/searchOnline/callStore`, `MainActivity.shareList`, `AboutActivity` |
| 3 | Menerima implicit intent (intent filter) | `AboutActivity` di Manifest, dipanggil dari `MainActivity.onOptionsItemSelected` |
| 3 | Lifecycle callbacks + Log | `MainActivity` (onCreate s.d. onDestroy) |
| 3 | Simpan state saat rotasi | `MainActivity.onSaveInstanceState` (tab), `FormActivity.onSaveInstanceState` (tanggal/jam) |
| 3 | Up navigation | `android:parentActivityName` di Manifest |
| 4 | Logging (Logcat) | `Log.d/i/w/e` di semua Activity, filter tag `MainActivity` |
| 4 | Debugger | pasang breakpoint di `FormActivity.save()` lalu Debug app |
| 4 | Unit test JUnit | `app/src/test/.../ShoppingCalculatorTest.java` (9 test) |
| 4 | Support library (AndroidX) | `app/build.gradle` |
| 5 | Button, ImageView klik, FAB | `FormActivity` (Simpan), `AboutActivity` (logo), `MainActivity` (FAB) |
| 5 | Input controls | `activity_form.xml`: EditText (text, number, phone, multiline), RadioButton, CheckBox, Switch |
| 5 | Options menu | `menu_main.xml`, `MainActivity.onCreateOptionsMenu/onOptionsItemSelected` |
| 5 | Popup menu | `menu_item_popup.xml`, `MainActivity.onItemMoreClick` |
| 5 | Floating context menu | `menu_context_nama.xml`, `DetailActivity.onCreateContextMenu` (tekan lama nama) |
| 5 | AlertDialog | `MainActivity.confirmDelete`, `DetailActivity.confirmDelete` |
| 5 | DatePicker, TimePicker | `FormActivity.showDatePicker/showTimePicker` |
| 5 | Back navigation | `MainActivity` (OnBackPressedCallback menutup drawer) |
| 5 | Navigation drawer, tabs | `activity_main.xml`, `MainActivity.setupDrawer/setupTabs` |
| 5 | RecyclerView | `ItemAdapter.java`, `MainActivity.setupRecyclerView` |

Catatan: modul memakai `startActivityForResult()` dan `onBackPressed()`. Keduanya sudah deprecated,
jadi kode ini memakai penggantinya: `registerForActivityResult()` dan `OnBackPressedCallback`.

## Menjalankan

1. Buka folder `CatatBelanja` di Android Studio
2. Run `app` di emulator atau HP
3. Unit test: klik kanan `ShoppingCalculatorTest` > Run, atau `./gradlew test`
