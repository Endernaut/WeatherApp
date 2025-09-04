package edu.uiuc.cs427app;

import android.os.Bundle;
import android.widget.TextView;
import android.view.View;
import android.widget.Button;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import edu.uiuc.cs427app.R;
import edu.uiuc.cs427app.network.LLMAPIService;

public class LLMInsightActivity extends AppCompatActivity {

    // Initialize LLM API service and UI elements
    private LLMAPIService llmService;
    TextView questionTextView1;
    TextView questionTextView2;
    TextView answerTextView;
    Button answerButton1;
    private Button answerButton2;
    private Executor executor = Executors.newSingleThreadExecutor();
    private String question1, question2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_llm_insight);

        // Get the weather data passed from the previous activity
        String weatherData = getIntent().getStringExtra("weatherData");

        // Check if weather data is valid; if empty, display error and exit method
        if (weatherData == null || weatherData.trim().isEmpty()) {
            Log.e("LLMInsightActivity", "Error: Weather data is empty.");
            answerTextView.setText("Error: Weather data is required to generate questions.");
            return;
        }

        // Initialize LLM service and UI elements
        llmService = new LLMAPIService();
        questionTextView1 = findViewById(R.id.questionTextView1);
        questionTextView2 = findViewById(R.id.questionTextView2);
        answerTextView = findViewById(R.id.answerTextView);
        answerButton1 = findViewById(R.id.answerButton1);
        answerButton2 = findViewById(R.id.answerButton2);

        // Start generating questions based on the provided weather data
        generateFirstQuestion(weatherData);
    }

    /**
     * Generates the first question based on the weather data.
     * Calls the LLMAPIService to generate a single question.
     */
    private void generateFirstQuestion(String weatherData) {
        ListenableFuture<GenerateContentResponse> response = llmService.generateSingleQuestion(weatherData, 1);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                // Get and trim the generated question text
                question1 = result.getText().trim();

                // Update the first question TextView and set up the answer button
                runOnUiThread(() -> {
                    questionTextView1.setText(question1);
                    setupAnswerButton(answerButton1, question1, weatherData);

                    // Start generating the second question after the first is completed
                    generateSecondQuestion(weatherData);
                });
            }

            @Override
            public void onFailure(Throwable t) {
                // Handle failure in generating the first question
                runOnUiThread(() -> answerTextView.setText("Failed to generate the first question."));
                Log.e("LLMInsightActivity", "Error generating the first question.", t);
            }
        }, executor);
    }

    /**
     * Generates the second question based on the weather data.
     * Calls the LLMAPIService to generate a second single question.
     */
    private void generateSecondQuestion(String weatherData) {
        ListenableFuture<GenerateContentResponse> response = llmService.generateSingleQuestion(weatherData, 2);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                // Get and trim the generated question text
                question2 = result.getText().trim();

                // Update the second question TextView and set up the answer button
                runOnUiThread(() -> {
                    questionTextView2.setText(question2);
                    setupAnswerButton(answerButton2, question2, weatherData);
                });
            }

            @Override
            public void onFailure(Throwable t) {
                // Handle failure in generating the second question
                runOnUiThread(() -> answerTextView.setText("Failed to generate the second question."));
                Log.e("LLMInsightActivity", "Error generating the second question.", t);
            }
        }, executor);
    }

    /**
     * Sets up the answer button to generate a response based on the selected question and weather data.
     * @param answerButton The button that will trigger the answer generation.
     * @param question The question to be answered.
     * @param weatherData The weather data context for generating the answer.
     */
    void setupAnswerButton(Button answerButton, String question, String weatherData) {
        answerButton.setOnClickListener(v -> {
            // Call LLM service to generate an answer for the given question and weather data
            ListenableFuture<GenerateContentResponse> response = llmService.generateAnswer(question, weatherData);

            Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
                @Override
                public void onSuccess(GenerateContentResponse result) {
                    // Display the generated answer in the answer TextView
                    runOnUiThread(() -> answerTextView.setText(result.getText()));
                }

                @Override
                public void onFailure(Throwable t) {
                    // Handle failure in generating the answer
                    runOnUiThread(() -> answerTextView.setText("Failed to generate an answer."));
                    Log.e("LLMInsightActivity", "Error generating the answer.", t);
                }
            }, executor);
        });
    }
}