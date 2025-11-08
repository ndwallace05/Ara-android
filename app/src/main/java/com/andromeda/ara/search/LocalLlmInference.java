package com.andromeda.ara.search;

import android.content.Context;

import com.andromeda.ara.util.ModelDownloader;
import com.google.mediapipe.tasks.genai.llminference.LlmInference;
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceOptions;

public class LocalLlmInference {
    private LlmInference llmInference;

    public LocalLlmInference(Context context) {
        LlmInferenceOptions taskOptions =
                LlmInferenceOptions.builder()
                        .setModelPath(ModelDownloader.getModelPath(context))
                        .setMaxTopK(64)
                        .build();

        llmInference = LlmInference.createFromOptions(context, taskOptions);
    }

    public String generateResponse(String prompt) {
        return llmInference.generateResponse(prompt);
    }
}
