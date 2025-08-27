package com.example.shoppinglist;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ShoppingAdapter extends RecyclerView.Adapter<ShoppingAdapter.VH> {

    public interface Callbacks {
        void onDelete(int position);
        void onToggleDone(int position, boolean done);
    }

    private final List<ShoppingItem> list;
    private final Context ctx;
    private final Callbacks callbacks;

    public ShoppingAdapter(Context ctx, List<ShoppingItem> list, Callbacks callbacks) {
        this.ctx = ctx;
        this.list = list;
        this.callbacks = callbacks;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_shopping, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        ShoppingItem item = list.get(position);
        holder.tvName.setText(item.getName());
        holder.tvQty.setText(item.getQty() > 0 ? "(" + item.getQty() + ")" : "");
        holder.checkDone.setChecked(item.isDone());

        holder.checkDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            callbacks.onToggleDone(position, isChecked);
        });

        holder.btnDelete.setOnClickListener(v -> callbacks.onDelete(position));

        // strike-through if done
        holder.tvName.setPaintFlags(item.isDone()
                ? (holder.tvName.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG)
                : (holder.tvName.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG)));
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox checkDone;
        TextView tvName, tvQty;
        ImageButton btnDelete;

        VH(@NonNull View itemView) {
            super(itemView);
            checkDone = itemView.findViewById(R.id.checkDone);
            tvName = itemView.findViewById(R.id.tvName);
            tvQty = itemView.findViewById(R.id.tvQty);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
