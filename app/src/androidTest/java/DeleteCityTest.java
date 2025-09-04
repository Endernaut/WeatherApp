package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.withClassName;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.CoreMatchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.content.Intent;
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

@RunWith(AndroidJUnit4.class)
public class DeleteCityTest {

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
    public void testDeleteCity() {
        onView(withId(R.id.buttonAddLocation)).perform(click());

        onView(withClassName(Matchers.equalTo(EditText.class.getName())))
                .perform(ViewActions.typeText("Chicago"), ViewActions.closeSoftKeyboard());

        onView(withText("Add")).perform(click());

        activityRule.getScenario().onActivity(activity -> {
            assertNotNull(activity.locationList);
            assertEquals(1, activity.locationList.size());
            assertEquals("Chicago", activity.locationList.get(0));
        });

        onView(withId(R.id.locationLayout))
                .check(matches(hasDescendant(withText("Chicago"))));

        onView(withText("Delete")).perform(click());

        activityRule.getScenario().onActivity(activity -> {
            assertNotNull(activity.locationList);
            assertEquals(0, activity.locationList.size());
        });

        onView(withId(R.id.locationLayout))
                .check(matches(not(hasDescendant(withText("Chicago")))));
    }
}
