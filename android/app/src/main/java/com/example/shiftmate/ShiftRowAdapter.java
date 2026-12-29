package com.example.shiftmate;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;

final class ShiftRowAdapter extends ArrayAdapter<ShiftRowAdapter.Row> {
    static final class Row {
        final long id;
        final String title;
        final String summary;
        final String badge;
        final int badgeBackground;

        Row(long id, String title, String summary, String badge, int badgeBackground) {
            this.id = id;
            this.title = title;
            this.summary = summary;
            this.badge = badge;
            this.badgeBackground = badgeBackground;
        }
    }

    ShiftRowAdapter(Context context, List<Row> rows) {
        super(context, R.layout.item_shift_row, rows);
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_shift_row, parent, false);
        }
        Row row = getItem(position);
        if (row == null) return view;
        ((TextView) view.findViewById(R.id.tvRowTitle)).setText(row.title);
        ((TextView) view.findViewById(R.id.tvRowSummary)).setText(row.summary);
        TextView badge = view.findViewById(R.id.tvRowBadge);
        badge.setVisibility(row.badge.isEmpty() ? View.GONE : View.VISIBLE);
        badge.setText(row.badge);
        if (row.badgeBackground != 0) badge.setBackgroundResource(row.badgeBackground);
        return view;
    }
}
