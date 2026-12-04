package id.ac.unsia.catatbelanja.ui;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.ac.unsia.catatbelanja.R;
import id.ac.unsia.catatbelanja.model.Item;
import id.ac.unsia.catatbelanja.util.ShoppingCalculator;

/**
 * Adapter RecyclerView (Sesi 5: 4.4 RecyclerView).
 * Adapter menghubungkan data (List<Item>) dengan tampilan tiap baris (ViewHolder).
 */
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    /** Callback ke Activity, supaya adapter tidak bergantung pada Activity tertentu. */
    public interface Listener {
        void onItemClick(Item item);
        void onItemMoreClick(Item item, View anchor);
        void onItemCheckedChange(Item item, boolean checked);
    }

    private final List<Item> items = new ArrayList<>();
    private final Listener listener;

    public ItemAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Item> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate layout baris dari XML
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_barang, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ItemViewHolder extends RecyclerView.ViewHolder {
        private final CheckBox checkDibeli;
        private final TextView textNama;
        private final TextView textInfo;
        private final ImageView imagePenting;
        private final ImageButton buttonMore;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            checkDibeli = itemView.findViewById(R.id.check_dibeli);
            textNama = itemView.findViewById(R.id.text_nama);
            textInfo = itemView.findViewById(R.id.text_info);
            imagePenting = itemView.findViewById(R.id.image_penting);
            buttonMore = itemView.findViewById(R.id.button_more);
        }

        void bind(Item item) {
            textNama.setText(item.getNama());
            String info = item.getJumlah() + " x " + ShoppingCalculator.formatRupiah(item.getHarga())
                    + " = " + ShoppingCalculator.formatRupiah(item.getSubtotal())
                    + " · " + item.getKategori();
            textInfo.setText(info);
            imagePenting.setVisibility(item.isPenting() ? View.VISIBLE : View.INVISIBLE);

            // Coret nama barang yang sudah dibeli
            int flags = textNama.getPaintFlags();
            textNama.setPaintFlags(item.isSudahDibeli()
                    ? flags | Paint.STRIKE_THRU_TEXT_FLAG
                    : flags & ~Paint.STRIKE_THRU_TEXT_FLAG);

            // Lepas listener dulu agar setChecked() tidak memicu callback saat view di-recycle
            checkDibeli.setOnCheckedChangeListener(null);
            checkDibeli.setChecked(item.isSudahDibeli());
            checkDibeli.setOnCheckedChangeListener(
                    (button, checked) -> listener.onItemCheckedChange(item, checked));

            itemView.setOnClickListener(v -> listener.onItemClick(item));
            // Tekan lama baris = buka popup menu (sama seperti tombol titik tiga)
            itemView.setOnLongClickListener(v -> {
                listener.onItemMoreClick(item, buttonMore);
                return true;
            });
            buttonMore.setOnClickListener(v -> listener.onItemMoreClick(item, v));
        }
    }
}
