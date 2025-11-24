package com.mirzagonj.app;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText inputLimit, inputUsage;
    private AppCompatButton btnCalculate, btnCopyResult, btnShareResult, btnReset;
    private CardView resultCardSpendBox;
    private TextView textResult;
    private String spendResult = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputLimit = findViewById(R.id.inputLimit);
        inputUsage = findViewById(R.id.inputUsage);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopyResult = findViewById(R.id.btnCopyResult);
        btnShareResult = findViewById(R.id.btnShareResult);
        btnReset = findViewById(R.id.btnReset);
        resultCardSpendBox = findViewById(R.id.resultCardSpendBox);
        textResult = findViewById(R.id.textResult);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBudget();
            }
        });

        btnCopyResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShareResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });
    }

    private void calculateBudget() {
        String limitStr = inputLimit.getText().toString().trim();
        String usageStr = inputUsage.getText().toString().trim();

        if (TextUtils.isEmpty(limitStr) || TextUtils.isEmpty(usageStr)) {
            Toast.makeText(this, "Please enter both limit and usage!", Toast.LENGTH_SHORT).show();
            return;
        }

        double limit, usage;
        try {
            limit = Double.parseDouble(limitStr);
            usage = Double.parseDouble(usageStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid numbers!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (limit < 0 || usage < 0) {
            Toast.makeText(this, "Enter positive values.", Toast.LENGTH_SHORT).show();
            return;
        }

        double remaining = limit - usage;
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.getDefault());

        String remStr = currency.format(remaining);
        String usageStrFormatted = currency.format(usage);
        String limStr = currency.format(limit);

        if (remaining >= 0) {
            spendResult = "Monthly Limit: " + limStr +
                    "\nUsage: " + usageStrFormatted +
                    "\nRemaining: " + remStr;
        } else {
            spendResult = "Monthly Limit: " + limStr +
                    "\nUsage: " + usageStrFormatted +
                    "\nOverspent: " + currency.format(Math.abs(remaining));
        }

        textResult.setText(spendResult);
        resultCardSpendBox.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (TextUtils.isEmpty(spendResult)) {
            Toast.makeText(this, "Nothing to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SpendBox Result", spendResult);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareResult() {
        if (TextUtils.isEmpty(spendResult)) {
            Toast.makeText(this, "Nothing to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, spendResult + " (via SpendBox!)");
        startActivity(Intent.createChooser(shareIntent, "Share SpendBox Result"));
    }

    private void resetAll() {
        inputLimit.setText("");
        inputUsage.setText("");
        spendResult = "";
        textResult.setText("Budget details will appear here");
        resultCardSpendBox.setVisibility(View.GONE);
    }
}