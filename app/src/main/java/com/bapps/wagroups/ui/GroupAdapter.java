package com.bapps.wagroups.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bapps.wagroups.R;
import com.bapps.wagroups.data.Catalog;
import com.bapps.wagroups.data.Group;

import java.util.ArrayList;
import java.util.List;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.VH> {

    public interface OnGroupClick { void onClick(Group g); }

    private final List<Group> items = new ArrayList<>();
    private final OnGroupClick cb;
    private int animatedUpTo = -1;

    public GroupAdapter(OnGroupClick cb) { this.cb = cb; }

    public void submit(List<Group> list, boolean resetAnimation) {
        items.clear();
        items.addAll(list);
        if (resetAnimation) animatedUpTo = -1;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_group, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Group g = items.get(position);
        h.name.setText(g.name);
        h.cat.setText(Catalog.label(g.cat));
        h.meta.setText(Ui.ago(g.verified));
        Ui.paintAvatar(h.itemView.getContext(), h.letter, g.cat, g.letter());
        h.itemView.setOnClickListener(v -> { if (cb != null) cb.onClick(g); });
        h.join.setOnClickListener(v -> { if (cb != null) cb.onClick(g); });
        if (position > animatedUpTo) {
            Ui.animateIn(h.itemView, position);
            animatedUpTo = position;
        }
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView name, cat, meta, letter, join;
        VH(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.name);
            cat = v.findViewById(R.id.cat);
            meta = v.findViewById(R.id.meta);
            letter = v.findViewById(R.id.letter);
            join = v.findViewById(R.id.join);
        }
    }
}
