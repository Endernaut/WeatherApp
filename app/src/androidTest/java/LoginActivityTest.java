package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;

import android.content.Intent;
import android.content.SharedPreferences;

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
public class LoginActivityTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(new Intent(ApplicationProvider.getApplicationContext(), LoginActivity.class));

    private SharedPreferences sharedPreferences;

    @Before
    public void setup() {
        Intents.init();
        // Get SharedPreferences instance
        sharedPreferences = ApplicationProvider.getApplicationContext()
                .getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        // Clear any existing data
        sharedPreferences.edit().clear().commit();
    }

    @After
    public void tearDown() {
        Intents.release();
        // Clean up after tests
        sharedPreferences.edit().clear().commit();
    }

    @Test
    public void testSuccessfulLogin() {
        // First create a test user
        sharedPreferences.edit()
                .putString("testUser", "testPassword")
                .commit();

        // Attempt login
        onView(withId(R.id.editTextUsername))
                .perform(typeText("testUser"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText("testPassword"), closeSoftKeyboard());
        onView(withId(R.id.buttonLogin))
                .perform(click());

        // Verify that MainActivity was launched
        intended(hasComponent(MainActivity.class.getName()));
    }

    @Test
    public void testInvalidPassword() {
        // First create a test user
        sharedPreferences.edit()
                .putString("testUser", "correctPassword")
                .commit();

        // Attempt login with wrong password
        onView(withId(R.id.editTextUsername))
                .perform(typeText("testUser"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText("wrongPassword"), closeSoftKeyboard());
        onView(withId(R.id.buttonLogin))
                .perform(click());

        // Verify we're still in LoginActivity (MainActivity wasn't launched)
        activityRule.getScenario().onActivity(activity -> {
            assertTrue(activity instanceof LoginActivity);
        });
    }

    @Test
    public void testNonExistentUser() {
        // Attempt login with non-existent user
        onView(withId(R.id.editTextUsername))
                .perform(typeText("nonExistentUser"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText("anyPassword"), closeSoftKeyboard());
        onView(withId(R.id.buttonLogin))
                .perform(click());

        // Verify user doesn't exist in SharedPreferences
        assertFalse(sharedPreferences.contains("nonExistentUser"));

        // Verify we're still in LoginActivity
        activityRule.getScenario().onActivity(activity -> {
            assertTrue(activity instanceof LoginActivity);
        });
    }

    @Test
    public void testSuccessfulSignUp() {
        // Sign up new user
        onView(withId(R.id.editTextUsername))
                .perform(typeText("newUser"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText("newPassword"), closeSoftKeyboard());
        onView(withId(R.id.buttonSignUp))
                .perform(click());

        // Verify user was created in SharedPreferences
        assertTrue(sharedPreferences.contains("newUser"));
        assertEquals("newPassword", sharedPreferences.getString("newUser", null));

        // Verify MainActivity was launched
        intended(hasComponent(MainActivity.class.getName()));
    }

    @Test
    public void testSignUpExistingUser() {
        // First create a test user
        sharedPreferences.edit()
                .putString("existingUser", "password123")
                .commit();

        // Attempt to sign up with same username
        onView(withId(R.id.editTextUsername))
                .perform(typeText("existingUser"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText("newPassword"), closeSoftKeyboard());
        onView(withId(R.id.buttonSignUp))
                .perform(click());

        // Verify original password wasn't changed
        assertEquals("password123", sharedPreferences.getString("existingUser", null));

        // Verify we're still in LoginActivity
        activityRule.getScenario().onActivity(activity -> {
            assertTrue(activity instanceof LoginActivity);
        });
    }
}