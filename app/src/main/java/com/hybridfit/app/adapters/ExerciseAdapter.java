package com.hybridfit.app.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.core.content.ContextCompat;

import com.hybridfit.app.R;
import com.hybridfit.app.databinding.ItemExerciseBinding;
import com.hybridfit.app.models.Exercise;
import com.hybridfit.app.utils.ExerciseMedia;

import java.util.ArrayList;
import java.util.List;

/** Adaptateur de la ListView de la bibliothèque d'exercices. */
public class ExerciseAdapter extends BaseAdapter {

    private final List<Exercise> items = new ArrayList<>();

    public void setItems(List<Exercise> exercises) {
        items.clear();
        if (exercises != null) items.addAll(exercises);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Exercise getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemExerciseBinding b;
        if (convertView == null) {
            b = ItemExerciseBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            b.getRoot().setTag(b);
        } else {
            b = (ItemExerciseBinding) convertView.getTag();
        }
        Exercise e = getItem(position);
        Context ctx = parent.getContext();
        int color = ContextCompat.getColor(ctx, e.cardio ? R.color.type_endurance : R.color.type_strength);
        int bg = ContextCompat.getColor(ctx, e.cardio ? R.color.type_endurance_bg : R.color.type_strength_bg);
        b.tile.setBackgroundTintList(ColorStateList.valueOf(bg));
        b.imageIcon.setImageResource(e.cardio ? R.drawable.ic_run : R.drawable.ic_dumbbell);
        b.imageIcon.setImageTintList(ColorStateList.valueOf(color));
        // Miniature : photo intégrée, l'icône reste visible pour les exercices sans photo
        int thumb = ExerciseMedia.image(ctx, e, 0);
        if (thumb != 0) b.imageThumb.setImageResource(thumb);
        else b.imageThumb.setImageDrawable(null);
        b.textName.setText(e.name);
        b.textMuscles.setText(e.muscles);
        b.textCategory.setText(e.category);
        b.textLevel.setText(e.level);
        b.textLevel.setTextColor(ContextCompat.getColor(ctx, levelColor(e.level)));
        return b.getRoot();
    }

    public static int levelColor(String level) {
        if ("Avancé".equals(level)) return R.color.danger;
        if ("Intermédiaire".equals(level)) return R.color.type_hybrid;
        return R.color.type_strength;
    }
}
