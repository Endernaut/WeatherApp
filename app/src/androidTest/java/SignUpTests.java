package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.content.Context;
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
public class SignUpTests {

    private SharedPreferences sharedPreferences;

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(new Intent(ApplicationProvider.getApplicationContext(), LoginActivity.class));

    @Before
    public void setup() {
        // Initialize Intents
        Intents.init();

        // Get SharedPreferences instance and clear existing data
        sharedPreferences = ApplicationProvider.getApplicationContext()
                .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        sharedPreferences.edit().clear().commit();
    }

    @After
    public void tearDown() {
        // Clean up Intents
        Intents.release();

        // Clear SharedPreferences
        sharedPreferences.edit().clear().commit();
    }

    @Test
    public void testSuccessfulSignUp() {
        // Arrange - prepare test data
        String username = "newTestUser";
        String password = "testPassword123";

        // Act - perform signup
        onView(withId(R.id.editTextUsername))
                .perform(typeText(username), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.buttonSignUp))
                .perform(click());

        // Assert
        // Verify user was created in SharedPreferences
        assertTrue("User should exist in SharedPreferences",
                sharedPreferences.contains(username));
        assertEquals("Password should be stored correctly",
                password, sharedPreferences.getString(username, ""));

        // Verify navigation to MainActivity
        intended(hasComponent(MainActivity.class.getName()));
    }

    @Test
    public void testSignUpWithExistingUsername() {
        // Arrange - create existing user
        String username = "existingUser";
        String originalPassword = "password123";
        sharedPreferences.edit()
                .putString(username, originalPassword)
                .commit();

        // Act - attempt to sign up with same username
        onView(withId(R.id.editTextUsername))
                .perform(typeText(username), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText("newPassword"), closeSoftKeyboard());
        onView(withId(R.id.buttonSignUp))
                .perform(click());

        // Assert
        // Verify original password wasn't changed
        assertEquals("Original password should remain unchanged",
                originalPassword, sharedPreferences.getString(username, ""));

        // Verify we're still in LoginActivity
        activityRule.getScenario().onActivity(activity -> {
            assertTrue(activity instanceof LoginActivity);
        });
    }

    @Test
    public void testSignUpWithEmptyFields() {
        // Act - attempt to sign up with empty fields
        onView(withId(R.id.buttonSignUp))
                .perform(click());

        // Assert
        // Verify no changes in SharedPreferences
        assertEquals("No users should be added to SharedPreferences",
                0, sharedPreferences.getAll().size());

        // Verify we're still in LoginActivity
        activityRule.getScenario().onActivity(activity -> {
            assertTrue(activity instanceof LoginActivity);
        });
    }

    @Test
    public void testSignUpWithEmptyUsername() {
        // Act - attempt to sign up with empty username
        onView(withId(R.id.editTextPassword))
                .perform(typeText("somePassword"), closeSoftKeyboard());
        onView(withId(R.id.buttonSignUp))
                .perform(click());

        // Assert
        // Verify no changes in SharedPreferences
        assertEquals("No users should be added to SharedPreferences",
                0, sharedPreferences.getAll().size());

        // Verify we're still in LoginActivity
        activityRule.getScenario().onActivity(activity -> {
            assertTrue(activity instanceof LoginActivity);
        });
    }

    @Test
    public void testSignUpWithEmptyPassword() {
        String username = "testUser";

        // Act - attempt to sign up with empty password
        onView(withId(R.id.editTextUsername))
                .perform(typeText(username), closeSoftKeyboard());
        onView(withId(R.id.buttonSignUp))
                .perform(click());

        // Assert
        // Verify no user was created
        assertFalse("User should not exist in SharedPreferences",
                sharedPreferences.contains(username));

        // Verify we're still in LoginActivity
        activityRule.getScenario().onActivity(activity -> {
            assertTrue(activity instanceof LoginActivity);
        });
    }

    @Test
    public void testSuccessfulSignUpAndImmediateLogin() {
        // Arrange
        String username = "newUser";
        String password = "password123";

        // Act - Sign up
        onView(withId(R.id.editTextUsername))
                .perform(typeText(username), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword))
                .perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.buttonSignUp))
                .perform(click());

        // Assert
        // Verify user creation and navigation
        assertTrue("User should exist in SharedPreferences",
                sharedPreferences.contains(username));
        assertEquals("Password should be stored correctly",
                password, sharedPreferences.getString(username, ""));
        intended(hasComponent(MainActivity.class.getName()));
    }
}