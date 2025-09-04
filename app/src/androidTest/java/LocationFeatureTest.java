package edu.uiuc.cs427app;


import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withClassName;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.intent.Intents;
import static org.junit.Assert.assertEquals;
import android.content.Intent;
import android.widget.EditText;


import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.hamcrest.Matchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LocationFeatureTest {
    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class)
                    .putExtra("username", "testUser"));

    @Before
    public void setup() {
        Intents.init();
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void testCityChicago() throws InterruptedException {
        onView(withId(R.id.buttonAddLocation)).perform(click());
        onView(withClassName(Matchers.equalTo(EditText.class.getName())))
                .perform(ViewActions.typeText("Chicago"), ViewActions.closeSoftKeyboard());

        onView(withText("Add")).perform(click());
        onView(withText("Show Weather")).perform(click());
        onView(withText("Show Map")).perform(click());
        Thread.sleep(5000);
        Intents.intending(hasComponent(MapActivity.class.getName())).respondWithFunction(intent -> {
            assertEquals("Chicago", intent.getStringExtra("cityName"));
            assertEquals(41.8781, intent.getDoubleExtra("latitude", 0.0), 0.01);
            assertEquals(-87.6298, intent.getDoubleExtra("longitude", 0.0), 0.01);
            return null;
        });
    }
    @Test
    public void testCityOrlando() throws InterruptedException {
        onView(withId(R.id.buttonAddLocation)).perform(click());
        onView(withClassName(Matchers.equalTo(EditText.class.getName())))
                .perform(ViewActions.typeText("Orlando"), ViewActions.closeSoftKeyboard());

        onView(withText("Add")).perform(click());
        onView(withText("Show Weather")).perform(click());
        onView(withText("Show Map")).perform(click());
        Thread.sleep(5000);
        Intents.intending(hasComponent(MapActivity.class.getName())).respondWithFunction(intent -> {
            assertEquals("Orlando", intent.getStringExtra("cityName"));
            assertEquals(28.5384, intent.getDoubleExtra("latitude", 0.0), 0.01);
            assertEquals(-81.3789, intent.getDoubleExtra("longitude", 0.0), 0.01);
            return null;
        });
    }

}