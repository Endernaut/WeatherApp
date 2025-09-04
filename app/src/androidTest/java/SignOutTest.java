package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasFlags;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.withClassName;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.EditText;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.hamcrest.Matchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Set;

@RunWith(AndroidJUnit4.class)
public class SignOutTest {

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
    public void testSignOut() {
        onView(withId(R.id.buttonAddLocation)).perform(click());
        onView(withClassName(equalTo(EditText.class.getName())))
                .perform(typeText("Chicago"), closeSoftKeyboard());
        onView(withText("Add")).perform(click());

        onView(withId(R.id.buttonAddLocation)).perform(click());
        onView(withClassName(equalTo(EditText.class.getName())))
                .perform(typeText("New York"), closeSoftKeyboard());
        onView(withText("Add")).perform(click());

        activityRule.getScenario().onActivity(activity -> {
            assertNotNull(activity.locationList);
            assertEquals(2, activity.locationList.size());
            assertTrue(activity.locationList.contains("Chicago"));
            assertTrue(activity.locationList.contains("New York"));
        });

        onView(withId(R.id.locationLayout))
                .check(matches(hasDescendant(withText("Chicago"))));
        onView(withId(R.id.locationLayout))
                .check(matches(hasDescendant(withText("New York"))));

        onView(withId(R.id.buttonSignOut)).perform(click());

        SharedPreferences cityPrefs = ApplicationProvider.getApplicationContext()
                .getSharedPreferences("cityPrefs", Context.MODE_PRIVATE);
        Set<String> cities = cityPrefs.getStringSet("cityList_testUser", null);

        assertNotNull(cities);
        assertEquals(2, cities.size());
        assertTrue(cities.contains("Chicago"));
        assertTrue(cities.contains("New York"));

        SharedPreferences userPrefs = ApplicationProvider.getApplicationContext()
                .getSharedPreferences("userPrefs", Context.MODE_PRIVATE);
        String loggedInUser = userPrefs.getString("username", null);
        boolean isLoggedIn = userPrefs.getBoolean("loggedIn", false);

        assertNull(loggedInUser);
        assertEquals(false, isLoggedIn);


        Intents.intended(allOf(
                hasComponent(LoginActivity.class.getName()),
                hasFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK)
        ));
    }
}
