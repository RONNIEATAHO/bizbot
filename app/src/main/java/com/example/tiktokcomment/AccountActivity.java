package com.example.tiktokcomment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AccountActivity extends AppCompatActivity implements AccountAdapter.OnAccountClickListener {

    private RecyclerView recyclerView;
    private AccountAdapter adapter;
    private AccountManager accountManager;
    private List<Account> accountList;
    private TextView tvEmptyAccounts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        accountManager = new AccountManager(this);
        tvEmptyAccounts = findViewById(R.id.tvEmptyAccounts);
        recyclerView = findViewById(R.id.recyclerViewAccounts);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        refreshAccountList();

        Button btnAddAccount = findViewById(R.id.btnAddAccount);
        btnAddAccount.setOnClickListener(v -> {
            Intent intent = new Intent(AccountActivity.this, MainActivity.class);
            intent.putExtra("force_login", true);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAccountList();
    }

    private void refreshAccountList() {
        accountList = accountManager.getAccounts();
        if (accountList == null || accountList.isEmpty()) {
            tvEmptyAccounts.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyAccounts.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter = new AccountAdapter(accountList, this);
            recyclerView.setAdapter(adapter);
        }
    }

    @Override
    public void onAccountClick(Account account) {
        Intent intent = new Intent(this, VideoActivity.class);
        intent.putExtra("access_token", account.getAccessToken());
        // Also pass the username to show in VideoActivity if needed
        intent.putExtra("username", account.getUsername());
        startActivity(intent);
    }
}
