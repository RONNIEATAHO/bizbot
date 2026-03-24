package com.example.tiktokcomment;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class AccountManager {
    private static final String PREF_NAME = "tiktok_accounts";
    private static final String KEY_ACCOUNTS = "accounts";
    private SharedPreferences sharedPreferences;
    private Gson gson;

    public AccountManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void addAccount(Account account) {
        List<Account> accounts = getAccounts();
        // Remove if exists
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getUsername().equals(account.getUsername())) {
                accounts.remove(i);
                break;
            }
        }
        accounts.add(account);
        saveAccounts(accounts);
    }

    public List<Account> getAccounts() {
        String json = sharedPreferences.getString(KEY_ACCOUNTS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Account>>() {}.getType();
        return gson.fromJson(json, type);
    }

    private void saveAccounts(List<Account> accounts) {
        String json = gson.toJson(accounts);
        sharedPreferences.edit().putString(KEY_ACCOUNTS, json).apply();
    }
}
