package com.hybridfit.app.activities;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.hybridfit.app.HybridFitApp;
import com.hybridfit.app.R;
import com.hybridfit.app.adapters.WorkoutAdapter;
import com.hybridfit.app.database.HybridFitRepository;
import com.hybridfit.app.databinding.ActivityWorkoutDetailBinding;
import com.hybridfit.app.databinding.ItemExerciseLineBinding;
import com.hybridfit.app.databinding.ViewMetricBinding;
import com.hybridfit.app.models.Workout;
import com.hybridfit.app.models.WorkoutExercise;
import com.hybridfit.app.receivers.ReminderScheduler;
import com.hybridfit.app.utils.Format;
import com.hybridfit.app.utils.Units;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/** Détail d'une séance : consultation, modification, suppression, partage et rappel. */
public class WorkoutDetailActivity extends AppCompatActivity {

    public static final String EXTRA_WORKOUT_ID = "workout_id";

    private ActivityWorkoutDetailBinding binding;
    private HybridFitRepository repo;
    private Workout workout;
    private List<WorkoutExercise> exercises = new ArrayList<>();

    public static Intent intent(Context context, long workoutId) {
        return new Intent(context, WorkoutDetailActivity.class).putExtra(EXTRA_WORKOUT_ID, workoutId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        repo = ((HybridFitApp) getApplication()).getRepository();
        long id = getIntent().getLongExtra(EXTRA_WORKOUT_ID, 0);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.inflateMenu(R.menu.menu_workout_detail);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_share) share();
            else if (itemId == R.id.action_edit) edit();
            else if (itemId == R.id.action_delete) confirmDelete();
            return true;
        });
        binding.buttonShare.setOnClickListener(v -> share());
        binding.buttonReminder.setOnClickListener(v -> pickReminder());

        repo.observeWorkout(id).observe(this, w -> {
            if (w == null) {
                finish();
                return;
            }
            workout = w;
            render();
        });
        repo.observeExercises(id).observe(this, list -> {
            exercises = list != null ? list : new ArrayList<>();
            render();
        });
    }

    private void render() {
        if (workout == null) return;
        Workout w = workout;
        int color = ContextCompat.getColor(this, Format.typeColor(w.type));
        binding.textType.setText(Format.typeLabel(w.type));
        binding.textType.setTextColor(color);
        binding.textType.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, WorkoutAdapter.typeBackground(w.type))));
        binding.textTitle.setText(Format.title(w));
        binding.textDate.setText(Format.dateLong(w.date) + " · " + Format.time(w.date));

        double volume = 0;
        for (WorkoutExercise e : exercises) volume += e.volume();

        // Indicateurs selon le type
        metric(binding.metricOne, R.drawable.ic_time, Format.duration(w.durationMin), R.string.metric_duration);
        if (Workout.TYPE_STRENGTH.equals(w.type)) {
            metric(binding.metricTwo, R.drawable.ic_list, String.valueOf(exercises.size()), R.string.metric_exercises);
            metric(binding.metricThree, R.drawable.ic_dumbbell, Units.volume(volume), R.string.metric_volume_short);
        } else if (Workout.TYPE_ENDURANCE.equals(w.type)) {
            metric(binding.metricTwo, R.drawable.ic_place, w.distanceKm > 0 ? Units.distance(w.distanceKm) : "-", R.string.metric_distance);
            metric(binding.metricThree, R.drawable.ic_run, Units.pace(w.paceMinPerKm()), R.string.metric_pace);
        } else {
            metric(binding.metricTwo, R.drawable.ic_dumbbell, Units.volume(volume), R.string.metric_volume_short);
            metric(binding.metricThree, R.drawable.ic_place, w.distanceKm > 0 ? Units.distance(w.distanceKm) : "-", R.string.metric_distance);
        }

        // Exercices
        binding.sectionExercises.setVisibility(w.hasStrength() && !exercises.isEmpty() ? View.VISIBLE : View.GONE);
        binding.containerExercises.removeAllViews();
        for (int i = 0; i < exercises.size(); i++) {
            ItemExerciseLineBinding line = ItemExerciseLineBinding.inflate(getLayoutInflater(),
                    binding.containerExercises, false);
            WorkoutFormActivity.bindLine(this, line, exercises.get(i), i + 1);
            line.buttonRemove.setVisibility(View.GONE);
            binding.containerExercises.addView(line.getRoot());
        }
        binding.textVolumeTotal.setText(getString(R.string.detail_volume_total, Units.volume(volume)));

        // Endurance
        binding.sectionEndurance.setVisibility(w.hasEndurance() ? View.VISIBLE : View.GONE);
        binding.textActivity.setText(Format.activityLabel(w.activity));
        StringBuilder sb = new StringBuilder();
        if (w.distanceKm > 0) sb.append(Units.distance(w.distanceKm));
        if (w.enduranceMin > 0) sb.append(sb.length() > 0 ? " · " : "").append(Format.duration(w.enduranceMin));
        if (w.paceMinPerKm() > 0) sb.append(" · ").append(Units.pace(w.paceMinPerKm()));
        binding.textEnduranceDetail.setText(sb.length() > 0 ? sb.toString() : "-");

        // Notes
        boolean hasNotes = w.notes != null && !w.notes.trim().isEmpty();
        binding.sectionNotes.setVisibility(hasNotes ? View.VISIBLE : View.GONE);
        binding.textNotes.setText(hasNotes ? w.notes : "");
    }

    private void metric(ViewMetricBinding m, int icon, String value, int label) {
        m.metricIcon.setImageResource(icon);
        m.metricValue.setText(value);
        m.metricLabel.setText(label);
    }

    // ------------------------------------------------------------ actions

    private void edit() {
        if (workout != null) startActivity(WorkoutFormActivity.edit(this, workout.id));
    }

    private void confirmDelete() {
        if (workout == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, which) -> repo.deleteWorkout(workout, () -> {
                    Toast.makeText(this, R.string.workout_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                }))
                .show();
    }

    /** Partage du résumé via un Intent implicite ACTION_SEND. */
    private void share() {
        if (workout == null) return;
        Workout w = workout;
        StringBuilder sb = new StringBuilder();
        sb.append(Format.title(w)).append(" (").append(Format.typeLabel(w.type)).append(")\n");
        sb.append(Format.dateLong(w.date)).append('\n');
        sb.append("Durée : ").append(Format.duration(w.durationMin)).append('\n');
        for (WorkoutExercise e : exercises) {
            sb.append("- ").append(e.exerciseName).append(" : ").append(e.sets).append(" x ").append(e.reps);
            if (e.weightKg > 0) sb.append(" à ").append(Units.weight(e.weightKg));
            sb.append('\n');
        }
        if (w.hasEndurance() && w.distanceKm > 0) {
            sb.append(Format.activityLabel(w.activity)).append(" : ").append(Units.distance(w.distanceKm));
            if (w.paceMinPerKm() > 0) sb.append(" à ").append(Units.pace(w.paceMinPerKm()));
            sb.append('\n');
        }
        sb.append("\nEnregistré avec HybridFit");

        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, Format.title(w))
                .putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }

    /** Choix d'une date et d'une heure, puis alarme reçue par le BroadcastReceiver. */
    private void pickReminder() {
        if (workout == null) return;
        long todayUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setSelection(todayUtc)
                .setCalendarConstraints(new CalendarConstraints.Builder()
                        .setValidator(DateValidatorPointForward.from(todayUtc)).build())
                .build();
        datePicker.addOnPositiveButtonClickListener(sel -> {
            LocalDate day = Instant.ofEpochMilli(sel).atZone(ZoneOffset.UTC).toLocalDate();
            MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_24H)
                    .setHour(18)
                    .setMinute(0)
                    .build();
            timePicker.addOnPositiveButtonClickListener(v -> {
                LocalDateTime at = day.atTime(timePicker.getHour(), timePicker.getMinute());
                long millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                if (millis <= System.currentTimeMillis()) {
                    Toast.makeText(this, R.string.reminder_past, Toast.LENGTH_SHORT).show();
                    return;
                }
                ReminderScheduler.scheduleWorkout(getApplicationContext(), workout.id, Format.title(workout), millis);
                Toast.makeText(this, getString(R.string.reminder_set, Format.dateTime(millis)), Toast.LENGTH_LONG).show();
            });
            timePicker.show(getSupportFragmentManager(), "reminder_time");
        });
        datePicker.show(getSupportFragmentManager(), "reminder_date");
    }
}
