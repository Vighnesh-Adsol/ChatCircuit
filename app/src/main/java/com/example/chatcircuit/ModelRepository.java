package com.example.chatcircuit;

import android.content.Context;

import androidx.annotation.Nullable;

import com.google.mediapipe.tasks.genai.llminference.LlmInference;

/**
 * Holds {@link LlmInference} loaded from a file path (MediaPipe reads weights from disk via native
 * code; no full model buffer is held in the Java heap). Release with {@link #release()} when the
 * owning {@link androidx.lifecycle.ViewModel} is cleared so native memory is not retained for the
 * whole process.
 */
public final class ModelRepository {

    private final Object lock = new Object();
    @Nullable
    private LlmInference llmInference;
    @Nullable
    private String loadedPath;

    /**
     * Loads the model from {@code modelPath}, or returns the existing instance if already loaded
     * for the same path. Pass {@code null} to only retrieve an already-loaded instance.
     */
    @Nullable
    public LlmInference getOrLoad(@Nullable Context context, @Nullable String modelPath) {
        synchronized (lock) {
            if (modelPath == null || modelPath.isEmpty()) {
                return llmInference;
            }
            if (llmInference != null && modelPath.equals(loadedPath)) {
                return llmInference;
            }
            releaseLocked();
            if (context == null) {
                return null;
            }
            try {
                LlmInference.LlmInferenceOptions options = LlmInference.LlmInferenceOptions.builder()
                        .setModelPath(modelPath)
                        .build();
                llmInference = LlmInference.createFromOptions(context.getApplicationContext(), options);
                loadedPath = modelPath;
                return llmInference;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    @Nullable
    public LlmInference getInference() {
        synchronized (lock) {
            return llmInference;
        }
    }

    public void release() {
        synchronized (lock) {
            releaseLocked();
        }
    }

    private void releaseLocked() {
        if (llmInference != null) {
            try {
                llmInference.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            llmInference = null;
            loadedPath = null;
        }
    }
}
