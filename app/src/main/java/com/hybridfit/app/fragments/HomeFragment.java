package com.hybridfit.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.hybridfit.app.R;
import com.hybridfit.app.activities.WorkoutDetailActivity;
import com.hybridfit.app.activities.WorkoutFormActivity;
import com.hybridfit.app.adapters.WorkoutAdapter;
import com.hybridfit.app.database.HybridFitRepository;
import com.hybridfit.app.databinding.FragmentHomeBinding;
import com.hybridfit.app.databinding.ItemDayBinding;
import com.hybridfit.app.databinding.ItemWorkoutBinding;
import com.hybridfit.app.models.ExerciseRecord;
import com.hybridfit.app.models.Workout;
import com.hybridfit.app.stats.StatsCalculator;
import com.hybridfit.app.stats.WeekSummary;
import com.hybridfit.app.utils.Format;
import com.hybridfit.app.utils.Units;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends BaseFragment {

    private static final String[] DAY_LETTERS = {"L", "M", "M", "J", "V", "S", "D"};
    private static final int RECENT_COUNT = 3;

    private FragmentHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.textDate.setText(Format.dateLong(System.currentTimeMillis()));
        setupMetric(binding.metricTime.metricIcon, R.drawable.ic_time);
        setupMetric(binding.metricVolume.metricIcon, R.drawable.ic_dumbbell);
        setupMetric(binding.metricDistance.metricIcon, R.drawable.ic_place);
        binding.metricTime.metricLabel.setText(R.string.metric_time);
        binding.metricVolume.metricLabel.setText(R.string.metric_volume);
        binding.metricDistance.metricLabel.setText(R.string.metric_distance);

        binding.buttonNewWorkout.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), WorkoutFormActivity.class)));
        binding.buttonLibrary.setOnClickListener(v -> goToTab(R.id.nav_library));
        binding.buttonStats.setOnClickListener(v -> goToTab(R.id.nav_stats));
        binding.buttonSeeAll.setOnClickListener(v -> goToTab(R.id.nav_workouts));
        binding.textAvatar.setOnClickListener(v -> goToTab(R.id.nav_profile));

        repo().observeProfile().observe(getViewLifecycleOwner(), p -> {
            String name = p != null && p.name != null && !p.name.trim().isEmpty() ? p.name.trim() : null;
            binding.textGreeting.setText(name != null
                    ? getString(R.string.home_greeting, name.split("\\s+")[0])
                    : getString(R.string.home_greeting_default));
            binding.textAvatar.setText(Format.initials(name));
            Units.apply(p);
            refresh();
        });
        repo().observeWorkouts().observe(getViewLifecycleOwner(), list -> refresh());
    }

    private void setupMetric(android.widget.ImageView icon, int res) {
        icon.setImageResource(res);
    }

    private void refresh() {
        repo().loadHistory(this::render);
    }

    private void render(HybridFitRepository.History h) {
        if (binding == null) return;
        long now = System.currentTimeMillis();
        WeekSummary w = StatsCalculator.week(h.workouts, h.records, now, ZoneId.systemDefault());

        // Bande des jours
        LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
        DateTimeFormatter range = DateTimeFormatter.ofPattern("d MMM", Locale.FRANCE);
        binding.textWeekRange.setText(monday.format(range) + " – " + monday.plusDays(6).format(range));
        binding.containerDays.removeAllViews();
        for (int i = 0; i < 7; i++) {
            ItemDayBinding day = ItemDayBinding.inflate(getLayoutInflater(), binding.containerDays, false);
            day.dayLetter.setText(DAY_LETTERS[i]);
            day.dayNumber.setText(String.valueOf(monday.plusDays(i).getDayOfMonth()));
            if (w.trainedDays[i]) {
                day.dayNumber.setBackgroundResource(R.drawable.bg_day_done);
                day.dayNumber.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_accent));
            } else if (i == w.todayIndex) {
                day.dayNumber.setBackgroundResource(R.drawable.bg_day_today);
            } else if (i > w.todayIndex) {
                day.dayNumber.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_tertiary));
            }
            if (i == w.todayIndex) day.dayLetter.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent));
            binding.containerDays.addView(day.getRoot());
        }

        binding.textWeekSessions.setText(String.valueOf(w.sessions));
        binding.textWeekCompare.setText(w.avgPreviousSessions >= 0
                ? getString(R.string.home_compare, Format.decimal(w.avgPreviousSessions) + " séances")
                : getString(R.string.home_compare_none));

        binding.metricTime.metricValue.setText(Format.duration(w.minutes).equals("-") ? "0 min" : Format.duration(w.minutes));
        binding.metricVolume.metricValue.setText(Units.volume(w.volumeKg));
        binding.metricDistance.metricValue.setText(Units.distance(w.distanceKm));

        // Séances récentes
        Map<Long, Integer> counts = new HashMap<>();
        for (ExerciseRecord r : h.records) {
            Integer c = counts.get(r.workoutId);
            counts.put(r.workoutId, c == null ? 1 : c + 1);
        }
        binding.containerRecent.removeAllViews();
        List<Workout> all = h.workouts;
        int shown = 0;
        for (int i = all.size() - 1; i >= 0 && shown < RECENT_COUNT; i--) {
            Workout wk = all.get(i);
            if (wk.date > now) continue;
            ItemWorkoutBinding item = ItemWorkoutBinding.inflate(getLayoutInflater(), binding.containerRecent, false);
            Integer c = counts.get(wk.id);
            WorkoutAdapter.bind(item, wk, c != null ? c : 0);
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) item.getRoot().getLayoutParams();
            lp.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            item.getRoot().setClickable(true);
            item.getRoot().setOnClickListener(v -> startActivity(WorkoutDetailActivity.intent(requireContext(), wk.id)));
            binding.containerRecent.addView(item.getRoot());
            shown++;
        }
        binding.textRecentEmpty.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
