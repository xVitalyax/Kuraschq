package com.example.budgetapp.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import com.example.budgetapp.R;

public class Prefs {

    private static final String NAME = "budget_prefs";

    private static final String KEY_USER_ID = "user_id";

    private static final String KEY_MONTHLY_BUDGET = "monthly_budget_";
    private static final String KEY_CURRENCY = "currency_";

    private static final String KEY_DARK_THEME = "dark_theme";

    private static final String KEY_PIN = "pin_code";

    private static boolean pinSessionUnlocked = false;

    private final SharedPreferences prefs;

    public Prefs(Context ctx) {
        prefs = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }


    public void setCurrentUserId(long id) {
        prefs.edit().putLong(KEY_USER_ID, id).apply();
    }

    public long getCurrentUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    public boolean isLoggedIn() {
        return getCurrentUserId() != -1;
    }

    public void logout() {
        prefs.edit()
                .remove(KEY_USER_ID)
                .apply();
        pinSessionUnlocked = false;
    }



    /** Внутренний ключ для бюджета конкретного пользователя */
    private String getBudgetKeyForUser() {
        long userId = getCurrentUserId();
        return KEY_MONTHLY_BUDGET + userId;
    }

    /** Внутренний ключ для валюты конкретного пользователя */
    private String getCurrencyKeyForUser() {
        long userId = getCurrentUserId();
        return KEY_CURRENCY + userId;
    }

    public void setMonthlyBudget(double value) {

        prefs.edit()
                .putFloat(getBudgetKeyForUser(), (float) value)
                .apply();
    }

    public double getMonthlyBudget() {
        return (double) prefs.getFloat(getBudgetKeyForUser(), 0f);
    }

    public void setCurrency(String currency) {
        prefs.edit()
                .putString(getCurrencyKeyForUser(), currency)
                .apply();
    }

    public String getCurrency() {
        String v = prefs.getString(getCurrencyKeyForUser(), "₽");
        return v != null ? v : "₽";
    }



    public void setDarkTheme(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply();
    }

    public boolean isDarkTheme() {
        return prefs.getBoolean(KEY_DARK_THEME, false);
    }


    public boolean isDarkThemeEnabled() {
        return isDarkTheme();
    }

    public void setDarkThemeEnabled(boolean enabled) {
        setDarkTheme(enabled);
    }


    public static void applyTheme(Context ctx) {
        Prefs p = new Prefs(ctx);
        int themeId = p.isDarkTheme()
                ? R.style.Theme_BudgetApp_Dark
                : R.style.Theme_BudgetApp_Light;

        if (ctx instanceof Activity) {
            ((Activity) ctx).setTheme(themeId);
        }
    }



    public void setPin(String pin) {
        prefs.edit().putString(KEY_PIN, pin).apply();
        pinSessionUnlocked = false;
    }

    public boolean hasPin() {
        String p = prefs.getString(KEY_PIN, null);
        return p != null && !p.isEmpty();
    }

    public boolean checkPin(String pinInput) {
        String real = prefs.getString(KEY_PIN, null);
        return real != null && real.equals(pinInput);
    }


    public void setPinUnlocked(boolean unlocked) {
        pinSessionUnlocked = unlocked;
    }


    public boolean isPinUnlocked() {
        return pinSessionUnlocked;
    }
}
