package com.example.budgetapp.util;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {

    private static final String NAME = "budget_prefs";

    private static final String KEY_USER_ID = "user_id";

    private static final String KEY_MONTHLY_BUDGET = "monthly_budget";
    private static final String KEY_CURRENCY = "currency";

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
    }


    /**
     * Месячный бюджет.
     * Храним как long (битовое представление double), чтобы не терять точность.
     */
    public void setMonthlyBudget(double value) {
        prefs.edit()
                .putLong(KEY_MONTHLY_BUDGET, Double.doubleToLongBits(value))
                .apply();
    }

    public double getMonthlyBudget() {
        long bits = prefs.getLong(KEY_MONTHLY_BUDGET, Double.doubleToLongBits(0.0));
        return Double.longBitsToDouble(bits);
    }

    /**
     * Валюта. По умолчанию "₽".
     */
    public void setCurrency(String currency) {
        prefs.edit()
                .putString(KEY_CURRENCY, currency)
                .apply();
    }

    public String getCurrency() {
        return prefs.getString(KEY_CURRENCY, "₽");
    }
}
