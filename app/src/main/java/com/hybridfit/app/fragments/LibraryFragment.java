package com.hybridfit.app.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.chip.Chip;
import com.hybridfit.app.R;
import com.hybridfit.app.activities.ExerciseDetailActivity;
import com.hybridfit.app.adapters.ExerciseAdapter;
import com.hybridfit.app.databinding.FragmentLibraryBinding;
import com.hybridfit.app.models.Exercise;
import com.hybridfit.app.network.ExerciseCatalog;
import com.hybridfit.app.network.ExerciseService;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Bibliothèque d'exercices : chargement en arrière-plan, recherche et catégories. */
public class LibraryFragment extends BaseFragment {

    private FragmentLibraryBinding binding;
    private final ExerciseAdapter adapter = new ExerciseAdapter();
    private final ExerciseService service = new ExerciseService();
    private List<Exercise> all = new ArrayList<>();
    private String category = ExerciseCatalog.ALL;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLibraryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.listExercises.setAdapter(adapter);
        binding.listExercises.setOnItemClickListener((parent, v, position, id) ->
                startActivity(ExerciseDetailActivity.intent(requireContext(), id)));

        binding.empty.emptyIcon.setImageResource(R.drawable.ic_search);
        binding.empty.emptyTitle.setText(R.string.library_empty_title);
        binding.empty.emptyMessage.setText(R.string.library_empty_message);

        for (String c : ExerciseCatalog.CATEGORIES) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.view_chip, binding.chipsCategory, false);
            chip.setId(View.generateViewId());
            chip.setText(c);
            chip.setChecked(c.equals(category));
            chip.setOnCheckedChangeListener((b, checked) -> {
                if (checked) {
                    category = c;
                    applyFilter();
                }
            });
            binding.chipsCategory.addView(chip);
        }

        binding.editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter();
            }
        });
        binding.buttonRetry.setOnClickListener(v -> load());
        load();
    }

    private void load() {
        showState(State.LOADING);
        service.loadExercises(new ExerciseService.Callback() {
            @Override
            public void onSuccess(List<Exercise> exercises) {
                if (binding == null) return;
                all = exercises;
                binding.textCount.setText(getString(R.string.library_count, all.size()));
                showState(State.CONTENT);
                applyFilter();
            }

            @Override
            public void onError(String message) {
                if (binding == null) return;
                binding.textError.setText(message);
                showState(State.ERROR);
            }
        });
    }

    private void applyFilter() {
        if (binding == null || binding.layoutLoading.getVisibility() == View.VISIBLE
                || binding.layoutError.getVisibility() == View.VISIBLE) return;
        String q = normalize(binding.editSearch.getText() != null ? binding.editSearch.getText().toString() : "");
        List<Exercise> filtered = new ArrayList<>();
        for (Exercise e : all) {
            if (!ExerciseCatalog.ALL.equals(category) && !category.equals(e.category)) continue;
            if (!q.isEmpty() && !normalize(e.name).contains(q) && !normalize(e.muscles).contains(q)) continue;
            filtered.add(e);
        }
        adapter.setItems(filtered);
        binding.empty.getRoot().setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private enum State { LOADING, CONTENT, ERROR }

    private void showState(State s) {
        binding.layoutLoading.setVisibility(s == State.LOADING ? View.VISIBLE : View.GONE);
        binding.layoutError.setVisibility(s == State.ERROR ? View.VISIBLE : View.GONE);
        binding.listExercises.setVisibility(s == State.CONTENT ? View.VISIBLE : View.GONE);
        if (s != State.CONTENT) binding.empty.getRoot().setVisibility(View.GONE);
    }

    /** Minuscules sans accents, pour une recherche tolérante. */
    private static String normalize(String s) {
        String n = Normalizer.normalize(s.trim().toLowerCase(Locale.FRANCE), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
