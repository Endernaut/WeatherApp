package edu.uiuc.cs427app.network;

import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.ListenableFuture;

import edu.uiuc.cs427app.BuildConfig;

public class LLMAPIService {

    private final GenerativeModelFutures model;

    public LLMAPIService() {
        GenerativeModel gm = new GenerativeModel("gemini-1.5-flash-8b", BuildConfig.GEMINI_API_KEY);
        this.model = GenerativeModelFutures.from(gm);
    }

    public ListenableFuture<GenerateContentResponse> generateSingleQuestion(String weatherData, int questionNumber) {
        String prompt = "Today's weather is " + weatherData + ". Please provide question " + questionNumber + " based on this weather in a short, 1-2 sentence format.";
        Content content = new Content.Builder().addText(prompt).build();
        return model.generateContent(content);
    }

    public ListenableFuture<GenerateContentResponse> generateAnswer(String question, String weatherData) {
        String prompt = "Today's weather is " + weatherData + ". Based on the question: \"" + question + "\", provide a concise answer in 1-2 sentences.";
        Content content = new Content.Builder().addText(prompt).build();
        return model.generateContent(content);
    }
}