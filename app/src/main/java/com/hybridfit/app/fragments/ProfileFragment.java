package com.hybridfit.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.hybridfit.app.R;
import com.hybridfit.app.databinding.FragmentProfileBinding;
import com.hybridfit.app.models.UserProfile;
import com.hybridfit.app.receivers.ReminderScheduler;
import com.hybridfit.app.utils.Format;
import com.hybridfit.app.utils.Units;
import com.hybridfit.app.utils.ValidationUtils;

import java.util.Locale;

/** Profil sportif local et préférences (unités, rappels). */
public class ProfileFragment extends BaseFragment {

    private FragmentProfileBinding binding;
    private int reminderHour = 18;
    private int reminderMinute = 0;
    private boolean loaded;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        loaded = false;
        repo().observeProfile().observe(getViewLifecycleOwner(), p -> {
            UserProfile profile = p != null ? p : new UserProfile();
            if (!loaded) {
                fill(profile);
                loaded = true;
            }
            renderHeader(profile);
        });

        binding.switchReminders.setOnCheckedChangeListener((b, checked) ->
                binding.buttonReminderTime.setEnabled(checked));
        binding.buttonReminderTime.setOnClickListener(v -> pickTime());
        binding.buttonSave.setOnClickListener(v -> save());

        binding.buttonDemo.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.demo_title)
                .setMessage(R.string.demo_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_load, (d, w) ->
                        repo().loadDemoData(() -> toast(R.string.demo_loaded)))
                .show());
        binding.buttonClear.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.clear_title)
                .setMessage(R.string.clear_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) ->
                        repo().clearWorkouts(() -> toast(R.string.data_cleared)))
                .show());
    }

    private void fill(UserProfile p) {
        binding.editName.setText(p.name != null ? p.name : "");
        binding.editAge.setText(p.age > 0 ? String.valueOf(p.age) : "");

        if (UserProfile.LEVEL_BEGINNER.equals(p.level)) binding.toggleLevel.check(R.id.button_level_beginner);
        else if (UserProfile.LEVEL_ADVANCED.equals(p.level)) binding.toggleLevel.check(R.id.button_level_advanced);
        else binding.toggleLevel.check(R.id.button_level_intermediate);

        if (UserProfile.GOAL_STRENGTH.equals(p.goal)) binding.toggleGoal.check(R.id.button_goal_strength);
        else if (UserProfile.GOAL_ENDURANCE.equals(p.goal)) binding.toggleGoal.check(R.id.button_goal_endurance);
        else binding.toggleGoal.check(R.id.button_goal_hybrid);

        binding.toggleWeightUnit.check("lb".equals(p.weightUnit) ? R.id.button_lb : R.id.button_kg);
        binding.toggleDistanceUnit.check("mi".equals(p.distanceUnit) ? R.id.button_mi : R.id.button_km);

        reminderHour = p.reminderHour;
        reminderMinute = p.reminderMinute;
        binding.switchReminders.setChecked(p.remindersEnabled);
        binding.buttonReminderTime.setEnabled(p.remindersEnabled);
        updateReminderLabel();
    }

    private void renderHeader(UserProfile p) {
        String name = p.name != null && !p.name.trim().isEmpty() ? p.name.trim() : getString(R.string.profile_default_name);
        binding.textName.setText(name);
        binding.textAvatar.setText(Format.initials(p.name));
        binding.textSubtitle.setText(getString(R.string.profile_subtitle, levelLabel(p.level), goalLabel(p.goal)));
    }

    private String levelLabel(String level) {
        if (UserProfile.LEVEL_BEGINNER.equals(level)) return getString(R.string.level_beginner);
        if (UserProfile.LEVEL_ADVANCED.equals(level)) return getString(R.string.level_advanced);
        return getString(R.string.level_intermediate);
    }

    private String goalLabel(String goal) {
        if (UserProfile.GOAL_STRENGTH.equals(goal)) return getString(R.string.goal_strength).toLowerCase(Locale.FRANCE);
        if (UserProfile.GOAL_ENDURANCE.equals(goal)) return getString(R.string.goal_endurance).toLowerCase(Locale.FRANCE);
        return getString(R.string.goal_hybrid).toLowerCase(Locale.FRANCE);
    }

    private void updateReminderLabel() {
        binding.buttonReminderTime.setText(getString(R.string.profile_reminder_time,
                String.format(Locale.FRANCE, "%02d:%02d", reminderHour, reminderMinute)));
    }

    private void pickTime() {
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(reminderHour)
                .setMinute(reminderMinute)
                .build();
        picker.addOnPositiveButtonClickListener(v -> {
            reminderHour = picker.getHour();
            reminderMinute = picker.getMinute();
            updateReminderLabel();
        });
        picker.show(getChildFragmentManager(), "reminder_time");
    }

    private void save() {
        String name = ValidationUtils.text(binding.editName);
        int age = ValidationUtils.isEmpty(binding.editAge) ? 0 : ValidationUtils.intValue(binding.editAge);
        if (age != 0 && !ValidationUtils.inRange(age, 10, 99)) {
            binding.inputAge.setError(getString(R.string.error_range));
            return;
        }
        binding.inputAge.setError(null);

        UserProfile p = new UserProfile();
        p.name = name;
        p.age = age;
        int level = binding.toggleLevel.getCheckedButtonId();
        p.level = level == R.id.button_level_beginner ? UserProfile.LEVEL_BEGINNER
                : level == R.id.button_level_advanced ? UserProfile.LEVEL_ADVANCED : UserProfile.LEVEL_INTERMEDIATE;
        int goal = binding.toggleGoal.getCheckedButtonId();
        p.goal = goal == R.id.button_goal_strength ? UserProfile.GOAL_STRENGTH
                : goal == R.id.button_goal_endurance ? UserProfile.GOAL_ENDURANCE : UserProfile.GOAL_HYBRID;
        p.weightUnit = binding.toggleWeightUnit.getCheckedButtonId() == R.id.button_lb ? "lb" : "kg";
        p.distanceUnit = binding.toggleDistanceUnit.getCheckedButtonId() == R.id.button_mi ? "mi" : "km";
        p.remindersEnabled = binding.switchReminders.isChecked();
        p.reminderHour = reminderHour;
        p.reminderMinute = reminderMinute;

        Units.apply(p);
        repo().saveProfile(p, () -> toast(R.string.profile_saved));
        ReminderScheduler.scheduleDaily(requireContext().getApplicationContext(),
                p.remindersEnabled, p.reminderHour, p.reminderMinute);
    }

    private void toast(int res) {
        if (isAdded()) Toast.makeText(requireContext(), res, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
