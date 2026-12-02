package com.hybridfit.app.activities;

import android.content.Context;
import android.content.Intent;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.hybridfit.app.R;
import com.hybridfit.app.adapters.ExerciseAdapter;
import com.hybridfit.app.databinding.ActivityExerciseDetailBinding;
import com.hybridfit.app.databinding.ItemStepBinding;
import com.hybridfit.app.models.Exercise;
import com.hybridfit.app.network.ExerciseCatalog;
import com.hybridfit.app.utils.ExerciseMedia;

/** Détail d'un exercice : vidéo de démonstration intégrée, étapes d'exécution, ajout à une séance. */
public class ExerciseDetailActivity extends AppCompatActivity implements TextureView.SurfaceTextureListener {

    public static final String EXTRA_EXERCISE_ID = "exercise_id";

    private ActivityExerciseDetailBinding binding;
    private MediaPlayer player;
    private Surface surface;
    private int videoRes;
    private boolean userPaused;
    private boolean prepared;

    public static Intent intent(Context context, long exerciseId) {
        return new Intent(context, ExerciseDetailActivity.class).putExtra(EXTRA_EXERCISE_ID, exerciseId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExerciseDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        Exercise e = ExerciseCatalog.findById(getIntent().getLongExtra(EXTRA_EXERCISE_ID, 0));
        if (e == null) {
            finish();
            return;
        }

        binding.imageIcon.setImageResource(e.cardio ? R.drawable.ic_run : R.drawable.ic_dumbbell);
        binding.textName.setText(e.name);
        binding.textCategory.setText(e.category);
        binding.textLevel.setText(e.level);
        binding.textLevel.setTextColor(ContextCompat.getColor(this, ExerciseAdapter.levelColor(e.level)));
        binding.textMuscles.setText(e.muscles);
        binding.textEquipment.setText(e.equipment);

        // Image d'attente puis vidéo en boucle
        int poster = ExerciseMedia.image(this, e, 0);
        if (poster != 0) binding.imagePoster.setImageResource(poster);
        videoRes = ExerciseMedia.video(this, e);
        if (videoRes != 0) {
            binding.textureVideo.setVisibility(View.VISIBLE);
            binding.textureVideo.setSurfaceTextureListener(this);
            binding.textDemoLabel.setVisibility(View.VISIBLE);
            binding.buttonPlay.setVisibility(View.VISIBLE);
            binding.buttonPlay.setOnClickListener(v -> togglePlay());
        }
        binding.textCredit.setVisibility(poster != 0 ? View.VISIBLE : View.GONE);

        // Étapes d'exécution numérotées
        for (int i = 0; i < e.steps.length; i++) {
            ItemStepBinding step = ItemStepBinding.inflate(getLayoutInflater(), binding.containerSteps, false);
            step.textNumber.setText(String.valueOf(i + 1));
            step.textStep.setText(e.steps[i]);
            binding.containerSteps.addView(step.getRoot());
        }

        binding.buttonAddToWorkout.setOnClickListener(v ->
                startActivity(WorkoutFormActivity.withExercise(this, e.name)));
    }

    // ------------------------------------------------------------ lecteur

    @Override
    public void onSurfaceTextureAvailable(@NonNull SurfaceTexture texture, int width, int height) {
        surface = new Surface(texture);
        startPlayer();
    }

    private void startPlayer() {
        if (surface == null || videoRes == 0) return;
        releasePlayer();
        try {
            player = new MediaPlayer();
            player.setDataSource(this, ExerciseMedia.videoUri(this, videoRes));
            player.setSurface(surface);
            player.setLooping(true);
            player.setVolume(0f, 0f);
            player.setOnPreparedListener(mp -> {
                prepared = true;
                fitCenterCrop(mp.getVideoWidth(), mp.getVideoHeight());
                if (!userPaused) mp.start();
                binding.imagePoster.animate().alpha(0f).setDuration(200).start();
                updatePlayIcon();
            });
            player.setOnErrorListener((mp, what, extra) -> {
                binding.imagePoster.setAlpha(1f);
                return true;
            });
            player.prepareAsync();
        } catch (Exception ex) {
            binding.imagePoster.setAlpha(1f);
            releasePlayer();
        }
    }

    /** Remplit le cadre en conservant les proportions de la vidéo (équivalent de centerCrop). */
    private void fitCenterCrop(int videoW, int videoH) {
        float viewW = binding.textureVideo.getWidth();
        float viewH = binding.textureVideo.getHeight();
        if (videoW == 0 || videoH == 0 || viewW == 0 || viewH == 0) return;
        float scale = Math.max(viewW / videoW, viewH / videoH);
        Matrix m = new Matrix();
        m.setScale(videoW * scale / viewW, videoH * scale / viewH, viewW / 2f, viewH / 2f);
        binding.textureVideo.setTransform(m);
    }

    private void togglePlay() {
        if (player == null || !prepared) return;
        if (player.isPlaying()) {
            player.pause();
            userPaused = true;
        } else {
            player.start();
            userPaused = false;
        }
        updatePlayIcon();
    }

    private void updatePlayIcon() {
        boolean playing = player != null && prepared && player.isPlaying();
        binding.buttonPlay.setImageResource(playing ? R.drawable.ic_pause : R.drawable.ic_play);
    }

    private void releasePlayer() {
        prepared = false;
        if (player != null) {
            player.release();
            player = null;
        }
    }

    @Override
    public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture texture, int width, int height) {
        if (player != null && prepared) fitCenterCrop(player.getVideoWidth(), player.getVideoHeight());
    }

    @Override
    public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture texture) {
        releasePlayer();
        if (surface != null) {
            surface.release();
            surface = null;
        }
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(@NonNull SurfaceTexture texture) {
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (player != null && prepared && player.isPlaying()) player.pause();
        updatePlayIconSafe();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (player != null && prepared && !userPaused) player.start();
        updatePlayIconSafe();
    }

    private void updatePlayIconSafe() {
        if (binding != null && videoRes != 0) updatePlayIcon();
    }

    @Override
    protected void onDestroy() {
        releasePlayer();
        super.onDestroy();
    }
}
