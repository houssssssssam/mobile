package com.hybridfit.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hybridfit.app.R;
import com.hybridfit.app.activities.WorkoutDetailActivity;
import com.hybridfit.app.activities.WorkoutFormActivity;
import com.hybridfit.app.adapters.WorkoutAdapter;
import com.hybridfit.app.database.HybridFitRepository;
import com.hybridfit.app.databinding.FragmentWorkoutsBinding;
import com.hybridfit.app.models.ExerciseRecord;
import com.hybridfit.app.models.Workout;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Liste des séances avec filtres par type et par période. */
public class WorkoutsFragment extends BaseFragment {

    private FragmentWorkoutsBinding binding;
    private final WorkoutAdapter adapter = new WorkoutAdapter();
    private HybridFitRepository.History history;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentWorkoutsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.listWorkouts.setAdapter(adapter);
        binding.listWorkouts.setOnItemClickListener((parent, v, position, id) ->
                startActivity(WorkoutDetailActivity.intent(requireContext(), id)));

        binding.empty.emptyIcon.setImageResource(R.drawable.ic_list);
        binding.empty.emptyTitle.setText(R.string.workouts_empty_title);
        binding.empty.emptyMessage.setText(R.string.workouts_empty_message);

        binding.chipsType.setOnCheckedStateChangeListener((group, ids) -> applyFilters());
        binding.chipsPeriod.setOnCheckedStateChangeListener((group, ids) -> applyFilters());
        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), WorkoutFormActivity.class)));

        // Le bouton se réduit quand on fait défiler la liste
        binding.listWorkouts.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(android.widget.AbsListView v, int state) {
            }

            @Override
            public void onScroll(android.widget.AbsListView v, int first, int visible, int total) {
                if (binding == null) return;
                if (first > 0) binding.fabAdd.shrink();
                else binding.fabAdd.extend();
            }
        });

        repo().observeWorkouts().observe(getViewLifecycleOwner(), list ->
                repo().loadHistory(h -> {
                    history = h;
                    applyFilters();
                }));
    }

    private void applyFilters() {
        if (binding == null || history == null) return;
        String type = null;
        int typeChip = binding.chipsType.getCheckedChipId();
        if (typeChip == R.id.chip_type_strength) type = Workout.TYPE_STRENGTH;
        else if (typeChip == R.id.chip_type_endurance) type = Workout.TYPE_ENDURANCE;
        else if (typeChip == R.id.chip_type_hybrid) type = Workout.TYPE_HYBRID;

        LocalDate today = LocalDate.now();
        LocalDate from = null;
        int periodChip = binding.chipsPeriod.getCheckedChipId();
        if (periodChip == R.id.chip_period_week) from = today.with(DayOfWeek.MONDAY);
        else if (periodChip == R.id.chip_period_month) from = today.withDayOfMonth(1);
        long fromMillis = from != null ? from.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() : Long.MIN_VALUE;

        List<Workout> filtered = new ArrayList<>();
        for (int i = history.workouts.size() - 1; i >= 0; i--) {
            Workout w = history.workouts.get(i);
            if (type != null && !type.equals(w.type)) continue;
            if (w.date < fromMillis) continue;
            filtered.add(w);
        }
        Map<Long, Integer> counts = new HashMap<>();
        for (ExerciseRecord r : history.records) {
            Integer c = counts.get(r.workoutId);
            counts.put(r.workoutId, c == null ? 1 : c + 1);
        }
        adapter.setItems(filtered, counts);
        binding.textCount.setText(getString(R.string.workouts_count, filtered.size()));
        binding.empty.getRoot().setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
