package org.fox.ttrss;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import org.junit.Test;
import org.mockito.MockedStatic;

public class ThemeSelectionTest {
    private CommonActivity activity() {
        CommonActivity activity = mock(CommonActivity.class, CALLS_REAL_METHODS);
        doNothing().when(activity).setTheme(anyInt());
        doNothing().when(activity).recreate();
        return activity;
    }

    private void assertTheme(String choice, boolean dynamic, int style, int mode) {
        CommonActivity activity = activity();
        SharedPreferences prefs = mock(SharedPreferences.class);
        when(prefs.getString("theme", CommonActivity.THEME_DEFAULT)).thenReturn(choice);
        when(prefs.getBoolean("enable_dynamic_colors", false)).thenReturn(dynamic);

        try (MockedStatic<AppCompatDelegate> delegate = mockStatic(AppCompatDelegate.class)) {
            activity.setAppTheme(prefs);
            delegate.verify(() -> AppCompatDelegate.setDefaultNightMode(mode));
            verify(activity).setTheme(style);
        }
    }

    @Test
    public void personalThemesStayLightEvenWhenDynamicColorsWereEnabled() {
        assertTheme("THEME_PAPER_BLUE", true, R.style.AppTheme_PaperBlue, AppCompatDelegate.MODE_NIGHT_NO);
        assertTheme("THEME_FOX_CLASSIC", true, R.style.AppTheme_FoxClassic, AppCompatDelegate.MODE_NIGHT_NO);
    }

    @Test
    public void personalThemesDoNotNeedDynamicColors() {
        assertTheme("THEME_PAPER_BLUE", false, R.style.AppTheme_PaperBlue, AppCompatDelegate.MODE_NIGHT_NO);
        assertTheme("THEME_FOX_CLASSIC", false, R.style.AppTheme_FoxClassic, AppCompatDelegate.MODE_NIGHT_NO);
    }

    @Test
    public void existingLightAndDarkChoicesKeepWorking() {
        assertTheme("THEME_LIGHT", false, R.style.AppTheme, AppCompatDelegate.MODE_NIGHT_NO);
        assertTheme("THEME_DARK", false, R.style.AppTheme, AppCompatDelegate.MODE_NIGHT_YES);
    }

    @Test
    public void systemThemeAndDynamicColorsKeepWorking() {
        assertTheme(CommonActivity.THEME_DEFAULT, false, R.style.AppTheme, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        assertTheme(CommonActivity.THEME_DEFAULT, true, R.style.AppTheme_Dynamic, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    @Test
    public void changingBetweenTwoLightPalettesRecreatesTheActivity() {
        CommonActivity activity = activity();
        activity.onSharedPreferenceChanged(mock(SharedPreferences.class), "theme");
        verify(activity).recreate();
        verify(activity, never()).setTheme(anyInt());
    }

    @Test
    public void changingDynamicColorsRecreatesTheActivity() {
        CommonActivity activity = activity();
        activity.onSharedPreferenceChanged(mock(SharedPreferences.class), "enable_dynamic_colors");
        verify(activity).recreate();
    }

    @Test
    public void onlyTheTwoPersonalChoicesOverrideDynamicColors() {
        assertTrue(CommonActivity.isPersonalTheme("THEME_PAPER_BLUE"));
        assertTrue(CommonActivity.isPersonalTheme("THEME_FOX_CLASSIC"));
        assertFalse(CommonActivity.isPersonalTheme("THEME_LIGHT"));
        assertFalse(CommonActivity.isPersonalTheme("THEME_DARK"));
        assertFalse(CommonActivity.isPersonalTheme(CommonActivity.THEME_DEFAULT));
        assertFalse(CommonActivity.isPersonalTheme(null));
    }
}
