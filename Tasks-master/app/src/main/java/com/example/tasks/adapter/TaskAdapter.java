package com.example.tasks.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.example.tasks.R;
import java.util.ArrayList;

/** Adaptateur personnalisé pour la ListView : une case à cocher + le nom de la tâche (barré si terminée). */
public class TaskAdapter extends ArrayAdapter<String> {
    public interface OnToggleListener { void onToggle(int position, boolean checked); }

    private final ArrayList<Boolean> doneList;
    private final OnToggleListener listener;

    public TaskAdapter(Context context, ArrayList<String> names, ArrayList<Boolean> doneList, OnToggleListener listener) {
        super(context, 0, names);
        this.doneList = doneList;
        this.listener = listener;
    }

    @NonNull @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_task, parent, false);
        TextView name = convertView.findViewById(R.id.item_task_name);
        CheckBox box = convertView.findViewById(R.id.item_checkBox);
        boolean done = doneList.get(position);

        name.setText(getItem(position));
        if (done) name.setPaintFlags(name.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        else name.setPaintFlags(name.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        name.setAlpha(done ? 0.5f : 1f);

        box.setOnCheckedChangeListener(null); // évite un faux déclenchement quand la vue est recyclée
        box.setChecked(done);
        box.setOnCheckedChangeListener((button, checked) -> listener.onToggle(position, checked));
        return convertView;
    }
}
