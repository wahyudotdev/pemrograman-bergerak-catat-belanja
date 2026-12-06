package id.ac.unsia.catatbelanja.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import id.ac.unsia.catatbelanja.R;

/**
 * Halaman tentang aplikasi.
 * Materi: clickable ImageView, implicit intent ACTION_VIEW, Activity yang menerima
 * intent implisit lewat intent-filter (lihat AndroidManifest.xml).
 */
public class AboutActivity extends AppCompatActivity {

    private static final String TAG = "AboutActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SystemBarInsets.enableEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setSupportActionBar(findViewById(R.id.toolbar));
        SystemBarInsets.padTop(findViewById(R.id.app_bar));
        SystemBarInsets.padBottom(findViewById(R.id.scroll_content));
        Log.d(TAG, "Dibuka dengan action: " + getIntent().getAction());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Klik logo: buka repository GitHub di browser
        findViewById(R.id.image_logo).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.github_url)));
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, R.string.toast_tidak_ada_app, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
