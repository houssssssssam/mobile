package com.hybridfit.app.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.core.content.ContextCompat;

import com.hybridfit.app.R;
import com.hybridfit.app.databinding.ItemWorkoutBinding;
import com.hybridfit.app.models.Workout;
import com.hybridfit.app.utils.Format;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Adaptateur de la ListView des séances. */
public class WorkoutAdapter extends BaseAdapter {

    private final List<Workout> items = new ArrayList<>();
    private Map<Long, Integer> exerciseCounts = new HashMap<>();

    public void setItems(List<Workout> workouts, Map<Long, Integer> counts) {
        items.clear();
        if (workouts != null) items.addAll(workouts);
        exerciseCounts = counts != null ? counts : new HashMap<>();
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Workout getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemWorkoutBinding b;
        if (convertView == null) {
            b = ItemWorkoutBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            b.getRoot().setTag(b);
        } else {
            b = (ItemWorkoutBinding) convertView.getTag();
        }
        Workout w = getItem(position);
        Integer count = exerciseCounts.get(w.id);
        bind(b, w, count != null ? count : 0);
        return b.getRoot();
    }

    /** Remplit une ligne de séance (réutilisé par l'accueil). */
    public static void bind(ItemWorkoutBinding b, Workout w, int exerciseCount) {
        Context ctx = b.getRoot().getContext();
        int color = ContextCompat.getColor(ctx, Format.typeColor(w.type));
        int bg = ContextCompat.getColor(ctx, typeBackground(w.type));
        b.tile.setBackgroundTintList(ColorStateList.valueOf(bg));
        b.imageType.setImageResource(Format.typeIcon(w.type));
        b.imageType.setImageTintList(ColorStateList.valueOf(color));
        b.textTitle.setText(Format.title(w));
        b.textType.setText(Format.typeLabel(w.type));
        b.textType.setTextColor(color);
        b.textDate.setText("· " + Format.dateTime(w.date));
        b.textSummary.setText(Format.summary(w, exerciseCount));
    }

    public static int typeBackground(String type) {
        if (Workout.TYPE_ENDURANCE.equals(type)) return R.color.type_endurance_bg;
        if (Workout.TYPE_HYBRID.equals(type)) return R.color.type_hybrid_bg;
        return R.color.type_strength_bg;
    }
}
