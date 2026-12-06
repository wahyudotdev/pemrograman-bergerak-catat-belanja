package id.ac.unsia.catatbelanja.ui;

import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Android 15+ menggambar app sampai ke belakang status bar dan navigation bar (edge-to-edge).
 * Kelas ini menambah padding supaya toolbar tidak tertutup status bar dan konten bawah
 * tidak tertutup navigation bar atau keyboard.
 */
public final class SystemBarInsets {

    private SystemBarInsets() {
    }

    /** Panggil sebelum setContentView(): ikon status bar putih di atas toolbar hijau. */
    public static void enableEdgeToEdge(ComponentActivity activity) {
        EdgeToEdge.enable(activity, SystemBarStyle.dark(Color.TRANSPARENT));
    }

    /** Padding atas untuk app bar (setinggi status bar). */
    public static void padTop(View appBar) {
        final int start = appBar.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(appBar, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, start + bars.top, bars.right, v.getPaddingBottom());
            return insets;
        });
    }

    /** Padding bawah untuk konten (setinggi navigation bar, atau keyboard saat muncul). */
    public static void padBottom(View content) {
        final int start = content.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(content, (v, insets) -> {
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(),
                    start + bottomInset(insets));
            return insets;
        });
    }

    /** Geser margin bawah (mis. FAB) setinggi navigation bar. */
    public static void marginBottom(View view) {
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        final int start = lp.bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            p.bottomMargin = start + bottomInset(insets);
            v.setLayoutParams(p);
            return insets;
        });
    }

    private static int bottomInset(WindowInsetsCompat insets) {
        int nav = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
        int ime = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
        return Math.max(nav, ime);
    }
}
