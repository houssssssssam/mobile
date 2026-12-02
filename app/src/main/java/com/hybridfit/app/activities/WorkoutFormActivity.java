package com.hybridfit.app.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.hybridfit.app.HybridFitApp;
import com.hybridfit.app.R;
import com.hybridfit.app.database.HybridFitRepository;
import com.hybridfit.app.databinding.ActivityWorkoutFormBinding;
import com.hybridfit.app.databinding.DialogAddExerciseBinding;
import com.hybridfit.app.databinding.ItemExerciseLineBinding;
import com.hybridfit.app.models.Exercise;
import com.hybridfit.app.models.Workout;
import com.hybridfit.app.models.WorkoutExercise;
import com.hybridfit.app.network.ExerciseCatalog;
import com.hybridfit.app.utils.ExerciseMedia;
import com.hybridfit.app.utils.Format;
import com.hybridfit.app.utils.Units;
import com.hybridfit.app.utils.ValidationUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Création et modification d'une séance (Strength, Endurance ou Hybrid). */
public class WorkoutFormActivity extends AppCompatActivity {

    public static final String EXTRA_WORKOUT_ID = "workout_id";
    public static final String EXTRA_EXERCISE_NAME = "exercise_name";

    private ActivityWorkoutFormBinding binding;
    private HybridFitRepository repo;
    private final List<WorkoutExercise> exercises = new ArrayList<>();
    private final List<String> exerciseNames = new ArrayList<>();
    private long dateMillis = System.currentTimeMillis();
    private long editingId;

    public static Intent edit(Context context, long workoutId) {
        return new Intent(context, WorkoutFormActivity.class).putExtra(EXTRA_WORKOUT_ID, workoutId);
    }

    public static Intent withExercise(Context context, String exerciseName) {
        return new Intent(context, WorkoutFormActivity.class).putExtra(EXTRA_EXERCISE_NAME, exerciseName);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        repo = ((HybridFitApp) getApplication()).getRepository();

        editingId = getIntent().getLongExtra(EXTRA_WORKOUT_ID, 0);
        binding.toolbar.setTitle(editingId > 0 ? R.string.form_edit_title : R.string.form_new_title);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.toggleType.addOnButtonCheckedListener((group, id, checked) -> {
            if (checked) updateSections();
        });
        binding.buttonDate.setOnClickListener(v -> pickDate());
        binding.buttonTime.setOnClickListener(v -> pickTime());
        binding.buttonAddExercise.setOnClickListener(v -> showAddExercise(null));
        binding.buttonSave.setOnClickListener(v -> save());
        binding.inputDistance.setSuffixText(Units.distanceUnit());

        TextWatcher paceWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updatePace();
            }
        };
        binding.editDistance.addTextChangedListener(paceWatcher);
        binding.editEnduranceTime.addTextChangedListener(paceWatcher);

        // Suggestions : catalogue + exercices déjà utilisés
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Exercise e : ExerciseCatalog.all()) names.add(e.name);
        exerciseNames.addAll(names);
        repo.getExerciseNames(used -> {
            names.addAll(used);
            exerciseNames.clear();
            exerciseNames.addAll(names);
        });

        if (editingId > 0) {
            repo.getWorkout(editingId, this::fill);
        } else {
            String fromLibrary = getIntent().getStringExtra(EXTRA_EXERCISE_NAME);
            if (fromLibrary != null) prefillFromLibrary(fromLibrary);
        }
        updateDateButtons();
        updateSections();
        renderExercises();
    }

    // ------------------------------------------------------------ état

    private String selectedType() {
        int id = binding.toggleType.getCheckedButtonId();
        if (id == R.id.button_type_endurance) return Workout.TYPE_ENDURANCE;
        if (id == R.id.button_type_hybrid) return Workout.TYPE_HYBRID;
        return Workout.TYPE_STRENGTH;
    }

    private void updateSections() {
        String type = selectedType();
        boolean strength = !Workout.TYPE_ENDURANCE.equals(type);
        boolean endurance = !Workout.TYPE_STRENGTH.equals(type);
        binding.sectionStrength.setVisibility(strength ? View.VISIBLE : View.GONE);
        binding.sectionEndurance.setVisibility(endurance ? View.VISIBLE : View.GONE);
    }

    private void updateDateButtons() {
        binding.buttonDate.setText(Format.date(dateMillis));
        binding.buttonTime.setText(Format.time(dateMillis));
    }

    private void updatePace() {
        double dist = ValidationUtils.doubleValue(binding.editDistance);
        int min = ValidationUtils.intValue(binding.editEnduranceTime);
        if (dist > 0 && min > 0) {
            double km = Units.distanceToKm(dist);
            binding.textPace.setText(getString(R.string.form_pace, Units.pace(min / km)));
        } else {
            binding.textPace.setText("");
        }
    }

    private void fill(HybridFitRepository.WorkoutWithExercises data) {
        if (data.workout == null) {
            finish();
            return;
        }
        Workout w = data.workout;
        dateMillis = w.date;
        binding.editTitle.setText(w.title);
        binding.editDuration.setText(w.durationMin > 0 ? String.valueOf(w.durationMin) : "");
        binding.editNotes.setText(w.notes);
        if (Workout.TYPE_ENDURANCE.equals(w.type)) binding.toggleType.check(R.id.button_type_endurance);
        else if (Workout.TYPE_HYBRID.equals(w.type)) binding.toggleType.check(R.id.button_type_hybrid);
        else binding.toggleType.check(R.id.button_type_strength);

        if (w.distanceKm > 0) binding.editDistance.setText(Format.decimal(Units.displayDistance(w.distanceKm)).replace(',', '.'));
        if (w.enduranceMin > 0) binding.editEnduranceTime.setText(String.valueOf(w.enduranceMin));
        binding.chipsActivity.check(chipFor(w.activity));

        exercises.clear();
        if (data.exercises != null) exercises.addAll(data.exercises);
        updateDateButtons();
        updateSections();
        renderExercises();
    }

    private void prefillFromLibrary(String name) {
        Exercise e = ExerciseCatalog.findByName(name);
        if (e != null && e.cardio && activityFor(e.name) != null) {
            binding.toggleType.check(R.id.button_type_endurance);
            binding.chipsActivity.check(chipFor(activityFor(e.name)));
            binding.editTitle.setText(e.name);
        } else {
            binding.toggleType.check(R.id.button_type_strength);
            binding.getRoot().post(() -> showAddExercise(name));
        }
    }

    private static String activityFor(String exerciseName) {
        switch (exerciseName) {
            case "Course à pied":
                return Workout.ACTIVITY_RUN;
            case "Vélo":
                return Workout.ACTIVITY_BIKE;
            case "Natation":
                return Workout.ACTIVITY_SWIM;
            case "Rameur":
                return Workout.ACTIVITY_ROW;
            default:
                return null;
        }
    }

    private int chipFor(String activity) {
        if (Workout.ACTIVITY_BIKE.equals(activity)) return R.id.chip_bike;
        if (Workout.ACTIVITY_SWIM.equals(activity)) return R.id.chip_swim;
        if (Workout.ACTIVITY_ROW.equals(activity)) return R.id.chip_row;
        if (Workout.ACTIVITY_OTHER.equals(activity)) return R.id.chip_other;
        return R.id.chip_run;
    }

    private String selectedActivity() {
        int id = binding.chipsActivity.getCheckedChipId();
        if (id == R.id.chip_bike) return Workout.ACTIVITY_BIKE;
        if (id == R.id.chip_swim) return Workout.ACTIVITY_SWIM;
        if (id == R.id.chip_row) return Workout.ACTIVITY_ROW;
        if (id == R.id.chip_other) return Workout.ACTIVITY_OTHER;
        return Workout.ACTIVITY_RUN;
    }

    // -------------------------------------------------------- exercices

    private void renderExercises() {
        binding.containerExercises.removeAllViews();
        for (int i = 0; i < exercises.size(); i++) {
            WorkoutExercise e = exercises.get(i);
            ItemExerciseLineBinding line = ItemExerciseLineBinding.inflate(getLayoutInflater(),
                    binding.containerExercises, false);
            bindLine(this, line, e, i + 1);
            final int index = i;
            line.buttonRemove.setOnClickListener(v -> {
                exercises.remove(index);
                renderExercises();
            });
            binding.containerExercises.addView(line.getRoot());
        }
        binding.textExerciseCount.setText(getString(R.string.form_exercise_count, exercises.size()));
    }

    /** Remplit une ligne d'exercice (réutilisé par le détail de séance). */
    public static void bindLine(Context ctx, ItemExerciseLineBinding line, WorkoutExercise e, int position) {
        line.textPosition.setText(String.valueOf(position));
        int thumb = ExerciseMedia.image(ctx, ExerciseCatalog.findByName(e.exerciseName), 0);
        line.imageThumb.setVisibility(thumb != 0 ? View.VISIBLE : View.GONE);
        if (thumb != 0) line.imageThumb.setImageResource(thumb);
        line.textName.setText(e.exerciseName);
        String load = e.weightKg > 0 ? Units.weight(e.weightKg) : ctx.getString(R.string.detail_bodyweight);
        line.textDetail.setText(ctx.getString(R.string.detail_exercise_line, e.sets, e.reps, load));
        line.textVolume.setText(e.weightKg > 0 ? Units.volume(e.volume()) : "");
    }

    private void showAddExercise(String presetName) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        DialogAddExerciseBinding d = DialogAddExerciseBinding.inflate(getLayoutInflater());
        dialog.setContentView(d.getRoot());

        d.editExercise.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_1, exerciseNames));
        d.inputWeight.setHint(getString(R.string.form_weight, Units.weightUnit()));
        if (presetName != null) d.editExercise.setText(presetName, false);
        d.editSets.setText("3");

        d.buttonConfirm.setOnClickListener(v -> {
            String name = ValidationUtils.text(d.editExercise);
            int sets = ValidationUtils.intValue(d.editSets);
            int reps = ValidationUtils.intValue(d.editReps);
            double weight = ValidationUtils.isEmpty(d.editWeight) ? 0 : ValidationUtils.doubleValue(d.editWeight);

            boolean ok = true;
            d.inputExercise.setError(name.isEmpty() ? getString(R.string.error_required) : null);
            if (name.isEmpty()) ok = false;
            boolean setsOk = ValidationUtils.inRange(sets, 1, ValidationUtils.MAX_SETS);
            d.inputSets.setError(setsOk ? null : getString(sets < 0 ? R.string.error_required : R.string.error_range));
            boolean repsOk = ValidationUtils.inRange(reps, 1, ValidationUtils.MAX_REPS);
            d.inputReps.setError(repsOk ? null : getString(reps < 0 ? R.string.error_required : R.string.error_range));
            double kg = Units.weightToKg(weight);
            boolean weightOk = ValidationUtils.inRange(kg, 0, ValidationUtils.MAX_WEIGHT_KG);
            d.inputWeight.setError(weightOk ? null : getString(R.string.error_range));
            if (!ok || !setsOk || !repsOk || !weightOk) return;

            Exercise ref = ExerciseCatalog.findByName(name);
            exercises.add(new WorkoutExercise(ref != null ? ref.name : name,
                    ref != null ? ref.category : null, sets, reps, Math.round(kg * 10) / 10.0));
            renderExercises();
            dialog.dismiss();
        });
        dialog.show();
    }

    // ------------------------------------------------------ date / heure

    private void pickDate() {
        LocalDate date = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalDate();
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setSelection(date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .build();
        picker.addOnPositiveButtonClickListener(sel -> {
            LocalDate picked = Instant.ofEpochMilli(sel).atZone(ZoneOffset.UTC).toLocalDate();
            LocalTime time = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalTime();
            dateMillis = LocalDateTime.of(picked, time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            updateDateButtons();
        });
        picker.show(getSupportFragmentManager(), "date");
    }

    private void pickTime() {
        LocalDateTime current = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalDateTime();
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(current.getHour())
                .setMinute(current.getMinute())
                .build();
        picker.addOnPositiveButtonClickListener(v -> {
            dateMillis = current.withHour(picker.getHour()).withMinute(picker.getMinute())
                    .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            updateDateButtons();
        });
        picker.show(getSupportFragmentManager(), "time");
    }

    // ----------------------------------------------------------- sauvegarde

    private void save() {
        String type = selectedType();
        boolean valid = true;

        String title = ValidationUtils.text(binding.editTitle);
        binding.inputTitle.setError(title.isEmpty() ? getString(R.string.error_required) : null);
        if (title.isEmpty()) valid = false;

        int duration = ValidationUtils.intValue(binding.editDuration);
        boolean durationOk = ValidationUtils.inRange(duration, 1, ValidationUtils.MAX_DURATION_MIN);
        binding.inputDuration.setError(durationOk ? null
                : getString(duration < 0 ? R.string.error_required : R.string.error_range));
        if (!durationOk) valid = false;

        Workout w = new Workout();
        w.id = editingId;
        w.title = title;
        w.type = type;
        w.date = dateMillis;
        w.durationMin = Math.max(duration, 0);
        w.notes = ValidationUtils.text(binding.editNotes);

        if (w.hasEndurance()) {
            double dist = ValidationUtils.isEmpty(binding.editDistance) ? 0 : ValidationUtils.doubleValue(binding.editDistance);
            int effort = ValidationUtils.isEmpty(binding.editEnduranceTime) ? 0 : ValidationUtils.intValue(binding.editEnduranceTime);
            double km = Units.distanceToKm(dist);
            boolean distOk = ValidationUtils.inRange(km, 0, ValidationUtils.MAX_DISTANCE_KM);
            boolean effortOk = ValidationUtils.inRange(effort, 0, ValidationUtils.MAX_DURATION_MIN);
            binding.inputDistance.setError(distOk ? null : getString(R.string.error_range));
            binding.inputEnduranceTime.setError(effortOk ? null : getString(R.string.error_range));
            if (!distOk || !effortOk) valid = false;
            if (Workout.TYPE_ENDURANCE.equals(type) && valid && km == 0 && effort == 0) {
                Toast.makeText(this, R.string.error_no_distance, Toast.LENGTH_SHORT).show();
                valid = false;
            }
            w.activity = selectedActivity();
            w.distanceKm = Math.round(km * 100) / 100.0;
            w.enduranceMin = Workout.TYPE_ENDURANCE.equals(type) && effort == 0 ? Math.max(duration, 0) : effort;
        }

        if (w.hasStrength() && exercises.isEmpty() && valid) {
            Toast.makeText(this, R.string.error_no_exercise, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (!valid) return;

        binding.buttonSave.setEnabled(false);
        List<WorkoutExercise> toSave = w.hasStrength() ? new ArrayList<>(exercises) : new ArrayList<>();
        repo.saveWorkout(w, toSave, id -> {
            Toast.makeText(this, editingId > 0 ? R.string.workout_updated : R.string.workout_saved,
                    Toast.LENGTH_SHORT).show();
            if (editingId == 0) startActivity(WorkoutDetailActivity.intent(this, id));
            finish();
        });
    }
}
