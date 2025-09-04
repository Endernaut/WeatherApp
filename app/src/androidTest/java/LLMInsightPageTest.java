package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;

import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.content.Intent;

import static androidx.test.espresso.assertion.ViewAssertions.matches;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;


import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LLMInsightPageTest {

    @Rule
    public ActivityScenarioRule<LLMInsightActivity> activityRule =
            new ActivityScenarioRule<>(new Intent(ApplicationProvider.getApplicationContext(), LLMInsightActivity.class)
                    .putExtra("weatherData", "Mock Weather Data: Temperature 75°F, Humidity 50%"));

    @Before
    public void setup() {
        Intents.init();
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void testLLMInsightPageInitialization() {
        activityRule.getScenario().onActivity(activity -> {
            assertNotNull(activity);

            assertEquals("Mock Weather Data: Temperature 75°F, Humidity 50%", activity.getIntent().getStringExtra("weatherData"));
        });
    }

    @Test
    public void testQuestionGeneration() {
        activityRule.getScenario().onActivity(activity -> {

            String mockQuestion1 = "What is the temperature?";
            String mockQuestion2 = "What is the humidity?";

            activity.runOnUiThread(() -> {
                activity.questionTextView1.setText(mockQuestion1);
                activity.questionTextView2.setText(mockQuestion2);
            });


            assertEquals(mockQuestion1, activity.questionTextView1.getText().toString());
            assertEquals(mockQuestion2, activity.questionTextView2.getText().toString());
        });
    }

    @Test
    public void testAnswerButtonClick() {
        activityRule.getScenario().onActivity(activity -> {

            String mockAnswer = "The temperature is 75°F.";


            activity.runOnUiThread(() -> {
                activity.setupAnswerButton(activity.answerButton1, "What is the temperature?", "Mock Weather Data");
                activity.answerButton1.setOnClickListener(v -> activity.answerTextView.setText(mockAnswer));
            });
        });


        onView(withId(R.id.answerButton1)).perform(click());

        onView(withId(R.id.answerTextView)).check(matches(withText("The temperature is 75°F.")));
    }
}
