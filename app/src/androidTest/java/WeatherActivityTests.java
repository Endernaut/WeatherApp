package edu.uiuc.cs427app;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import org.hamcrest.Matchers;
import org.junit.Rule;
import org.junit.Test;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withClassName;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import android.widget.EditText;

public class WeatherActivityTests {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityScenarioRule = new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void testSignUpAndAddCities() {
        Espresso.onView(withId(R.id.editTextUsername)).perform(ViewActions.typeText("test"), ViewActions.closeSoftKeyboard());

        Espresso.onView(withId(R.id.editTextPassword)).perform(ViewActions.typeText("test"), ViewActions.closeSoftKeyboard());

        Espresso.onView(withId(R.id.buttonSignUp)).perform(ViewActions.click());

        Espresso.onView(withId(R.id.titleText)).check(ViewAssertions.matches(isDisplayed()));

        Espresso.onView(withId(R.id.buttonAddLocation)).perform(ViewActions.click());

        Espresso.onView(withClassName(Matchers.equalTo(EditText.class.getName()))).perform(ViewActions.typeText("Chicago"), ViewActions.closeSoftKeyboard());

        Espresso.onView(withText("Add")).perform(ViewActions.click());

        Espresso.onView(withText("Show Weather")).perform(ViewActions.click());

        Espresso.onView(withId(R.id.weatherTitle)).check(ViewAssertions.matches(isDisplayed()));

        Espresso.pressBack();

        Espresso.onView(withId(R.id.titleText)).check(ViewAssertions.matches(isDisplayed()));

        Espresso.onView(withText("Delete")).perform(ViewActions.click());

        Espresso.onView(withText("Show Weather")).check(ViewAssertions.doesNotExist());

        Espresso.onView(withId(R.id.buttonAddLocation)).perform(ViewActions.click());

        Espresso.onView(withClassName(Matchers.equalTo(EditText.class.getName()))).perform(ViewActions.typeText("London"), ViewActions.closeSoftKeyboard());

        Espresso.onView(withText("Add")).perform(ViewActions.click());

        Espresso.onView(withText("Show Weather")).perform(ViewActions.click());

        Espresso.onView(withId(R.id.weatherTitle)).check(ViewAssertions.matches(isDisplayed()));
    }
}
