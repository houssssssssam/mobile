package com.hybridfit.app.fragments;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.BarLineChartBase;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.hybridfit.app.R;
import com.hybridfit.app.database.HybridFitRepository;
import com.hybridfit.app.databinding.FragmentStatsBinding;
import com.hybridfit.app.databinding.ItemLegendBinding;
import com.hybridfit.app.databinding.ItemRecordBinding;
import com.hybridfit.app.databinding.ViewMetricBinding;
import com.hybridfit.app.stats.ChartPoint;
import com.hybridfit.app.stats.Period;
import com.hybridfit.app.stats.StatsCalculator;
import com.hybridfit.app.stats.TrainingStats;
import com.hybridfit.app.stats.WeekBucket;
import com.hybridfit.app.utils.Format;
import com.hybridfit.app.utils.Units;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Statistiques descriptives : indicateurs, filtres de période et graphiques. */
public class StatsFragment extends BaseFragment {

    private static final int MAX_RECORDS = 6;

    private FragmentStatsBinding binding;
    private HybridFitRepository.History history;
    private TrainingStats stats;
    private String selectedExercise;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        setupMetric(binding.metricSessions, R.drawable.ic_calendar, R.string.stats_sessions);
        setupMetric(binding.metricTime, R.drawable.ic_time, R.string.stats_time);
        setupMetric(binding.metricVolume, R.drawable.ic_dumbbell, R.string.stats_volume);
        setupMetric(binding.metricDistance, R.drawable.ic_place, R.string.stats_distance);
        setupMetric(binding.metricPace, R.drawable.ic_run, R.string.stats_pace);
        setupMetric(binding.metricFrequency, R.drawable.ic_trend_up, R.string.stats_frequency);

        binding.empty.emptyIcon.setImageResource(R.drawable.ic_chart);
        binding.empty.emptyTitle.setText(R.string.stats_empty_title);
        binding.empty.emptyMessage.setText(R.string.stats_empty_message);

        binding.chipsPeriod.setOnCheckedStateChangeListener((group, ids) -> render());
        binding.editExerciseSelect.setOnItemClickListener((parent, v, position, id) -> {
            selectedExercise = (String) parent.getItemAtPosition(position);
            renderLoad();
        });

        repo().observeWorkouts().observe(getViewLifecycleOwner(), list ->
                repo().loadHistory(h -> {
                    history = h;
                    render();
                }));
        repo().observeProfile().observe(getViewLifecycleOwner(), p -> {
            Units.apply(p);
            render();
        });
    }

    private void setupMetric(ViewMetricBinding m, int icon, int label) {
        m.metricIcon.setImageResource(icon);
        m.metricLabel.setText(label);
    }

    private Period period() {
        int id = binding.chipsPeriod.getCheckedChipId();
        if (id == R.id.chip_weeks_12) return Period.WEEKS_12;
        if (id == R.id.chip_all) return Period.ALL;
        return Period.WEEKS_4;
    }

    private void render() {
        if (binding == null || history == null) return;
        Period period = period();
        stats = StatsCalculator.compute(history.workouts, history.records, period,
                System.currentTimeMillis(), ZoneId.systemDefault());

        DateTimeFormatter f = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRANCE);
        if (period == Period.ALL) binding.textPeriodRange.setText(R.string.stats_range_all);
        else binding.textPeriodRange.setText(getString(R.string.stats_range,
                stats.weeks.get(0).weekStart.format(f), LocalDate.now().format(f)));

        boolean empty = stats.sessionCount == 0;
        binding.empty.getRoot().setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.content.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) return;

        binding.metricSessions.metricValue.setText(String.valueOf(stats.sessionCount));
        binding.metricTime.metricValue.setText(Format.duration(stats.totalMinutes));
        binding.metricVolume.metricValue.setText(Units.volume(stats.strengthVolumeKg));
        binding.metricDistance.metricValue.setText(Units.distance(stats.totalDistanceKm));
        binding.metricPace.metricValue.setText(stats.avgRunPace > 0 ? Units.pace(stats.avgRunPace) : "-");
        binding.metricFrequency.metricValue.setText(
                Format.decimal((double) stats.sessionCount / Math.max(1, stats.weeks.size())));

        renderWeeks();
        renderTypes();
        renderExerciseSelector();
        renderLoad();
        renderDistance();
        renderRecords();
    }

    // -------------------------------------------------------- graphiques

    private int color(int res) {
        return ContextCompat.getColor(requireContext(), res);
    }

    private List<String> weekLabels() {
        List<String> labels = new ArrayList<>();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM", Locale.FRANCE);
        for (WeekBucket w : stats.weeks) labels.add(w.weekStart.format(f));
        return labels;
    }

    private void style(BarLineChartBase<?> chart, List<String> labels) {
        int text = color(R.color.text_tertiary);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setNoDataText(getString(R.string.chart_no_data));
        chart.setNoDataTextColor(text);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);
        chart.setDoubleTapToZoomEnabled(false);
        chart.setHighlightPerTapEnabled(false);
        chart.getAxisRight().setEnabled(false);
        chart.setExtraBottomOffset(4f);

        XAxis x = chart.getXAxis();
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setDrawGridLines(false);
        x.setDrawAxisLine(false);
        x.setTextColor(text);
        x.setGranularity(1f);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setLabelCount(Math.min(labels.size(), 6));

        chart.getAxisLeft().setTextColor(text);
        chart.getAxisLeft().setGridColor(color(R.color.chart_grid));
        chart.getAxisLeft().setDrawAxisLine(false);
        chart.getAxisLeft().setGranularity(1f);
        chart.getAxisLeft().setAxisMinimum(0f);
    }

    private void renderWeeks() {
        BarChart chart = binding.chartWeeks;
        style(chart, weekLabels());
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < stats.weeks.size(); i++) {
            WeekBucket w = stats.weeks.get(i);
            entries.add(new BarEntry(i, new float[]{w.strength, w.endurance, w.hybrid}));
        }
        BarDataSet set = new BarDataSet(entries, "");
        set.setColors(color(R.color.type_strength), color(R.color.type_endurance), color(R.color.type_hybrid));
        set.setDrawValues(false);
        BarData data = new BarData(set);
        data.setBarWidth(0.55f);
        chart.setData(data);
        chart.invalidate();

        binding.containerLegendWeeks.removeAllViews();
        addLegend(binding.containerLegendWeeks, R.color.type_strength, getString(R.string.type_strength));
        addLegend(binding.containerLegendWeeks, R.color.type_endurance, getString(R.string.type_endurance));
        addLegend(binding.containerLegendWeeks, R.color.type_hybrid, getString(R.string.type_hybrid));
    }

    private void renderTypes() {
        PieChart chart = binding.chartTypes;
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setDrawEntryLabels(false);
        chart.setHoleRadius(68f);
        chart.setTransparentCircleRadius(0f);
        chart.setHoleColor(color(R.color.surface));
        chart.setRotationEnabled(false);
        chart.setHighlightPerTapEnabled(false);
        chart.setCenterText(stats.sessionCount + "\nséances");
        chart.setCenterTextColor(color(R.color.text_primary));
        chart.setCenterTextSize(16f);

        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        if (stats.strengthCount > 0) {
            entries.add(new PieEntry(stats.strengthCount));
            colors.add(color(R.color.type_strength));
        }
        if (stats.enduranceCount > 0) {
            entries.add(new PieEntry(stats.enduranceCount));
            colors.add(color(R.color.type_endurance));
        }
        if (stats.hybridCount > 0) {
            entries.add(new PieEntry(stats.hybridCount));
            colors.add(color(R.color.type_hybrid));
        }
        PieDataSet set = new PieDataSet(entries, "");
        set.setColors(colors);
        set.setDrawValues(false);
        set.setSliceSpace(2f);
        chart.setData(new PieData(set));
        chart.invalidate();

        binding.containerLegendTypes.removeAllViews();
        addTypeLegend(R.color.type_strength, R.string.type_strength, stats.strengthCount);
        addTypeLegend(R.color.type_endurance, R.string.type_endurance, stats.enduranceCount);
        addTypeLegend(R.color.type_hybrid, R.string.type_hybrid, stats.hybridCount);
    }

    private void addTypeLegend(int colorRes, int label, int count) {
        int pct = Math.round(100f * count / Math.max(1, stats.sessionCount));
        addLegend(binding.containerLegendTypes, colorRes, getString(R.string.legend_type, getString(label), count, pct));
    }

    private void addLegend(LinearLayout container, int colorRes, String label) {
        ItemLegendBinding l = ItemLegendBinding.inflate(getLayoutInflater(), container, false);
        l.legendDot.setBackgroundTintList(ColorStateList.valueOf(color(colorRes)));
        l.legendLabel.setText(label);
        container.addView(l.getRoot());
    }

    private void renderExerciseSelector() {
        List<String> names = new ArrayList<>(stats.loadHistory.keySet());
        binding.editExerciseSelect.setAdapter(new ArrayAdapter<String>(requireContext(),
                android.R.layout.simple_list_item_1, names));
        if (names.isEmpty()) {
            selectedExercise = null;
            binding.editExerciseSelect.setText("", false);
            return;
        }
        if (selectedExercise == null || !names.contains(selectedExercise)) {
            selectedExercise = names.contains("Squat") ? "Squat" : names.get(0);
        }
        binding.editExerciseSelect.setText(selectedExercise, false);
    }

    private void renderLoad() {
        LineChart chart = binding.chartLoad;
        List<ChartPoint> points = selectedExercise != null ? stats.loadHistory.get(selectedExercise) : null;
        if (points == null || points.isEmpty()) {
            chart.clear();
            binding.textBestLoad.setText("");
            binding.textLoadNote.setVisibility(View.GONE);
            return;
        }
        Double best = stats.bestLoads.get(selectedExercise);
        binding.textBestLoad.setText(getString(R.string.stats_best_load, Units.weight(best != null ? best : 0)));
        binding.textLoadNote.setText(R.string.stats_not_enough);
        binding.textLoadNote.setVisibility(points.size() < 2 ? View.VISIBLE : View.GONE);

        List<String> labels = new ArrayList<>();
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            entries.add(new Entry(i, (float) Units.displayWeight(points.get(i).value)));
            labels.add(Format.shortDate(points.get(i).timeMillis));
        }
        style(chart, labels);
        chart.getAxisLeft().resetAxisMinimum();
        LineDataSet set = new LineDataSet(entries, "");
        int c = color(R.color.accent);
        set.setColor(c);
        set.setCircleColor(c);
        set.setLineWidth(2.5f);
        set.setCircleRadius(3.5f);
        set.setDrawCircleHole(false);
        set.setDrawValues(false);
        set.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        set.setDrawFilled(true);
        set.setFillColor(c);
        set.setFillAlpha(40);
        chart.setData(new LineData(set));
        chart.invalidate();
    }

    private void renderDistance() {
        BarChart chart = binding.chartDistance;
        style(chart, weekLabels());
        chart.getAxisLeft().setGranularity(0f);
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < stats.weeks.size(); i++) {
            entries.add(new BarEntry(i, (float) Units.displayDistance(stats.weeks.get(i).distanceKm)));
        }
        BarDataSet set = new BarDataSet(entries, "");
        set.setColor(color(R.color.type_endurance));
        set.setValueTextColor(color(R.color.text_secondary));
        set.setValueTextSize(10f);
        set.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return value > 0 ? Format.decimal(value) : "";
            }
        });
        BarData data = new BarData(set);
        data.setBarWidth(0.55f);
        chart.setData(data);
        chart.invalidate();
    }

    private void renderRecords() {
        binding.containerRecords.removeAllViews();
        List<Map.Entry<String, Double>> sorted = new ArrayList<>(stats.bestLoads.entrySet());
        sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        int shown = 0;
        for (Map.Entry<String, Double> e : sorted) {
            if (shown++ >= MAX_RECORDS) break;
            ItemRecordBinding r = ItemRecordBinding.inflate(getLayoutInflater(), binding.containerRecords, false);
            r.textName.setText(e.getKey());
            r.textValue.setText(Units.weight(e.getValue()));
            binding.containerRecords.addView(r.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
