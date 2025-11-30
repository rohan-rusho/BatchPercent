package com.gorillastudio.astrojumper;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextValue, editTextBasePercent;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textBatchPercentResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextValue = findViewById(R.id.editTextValue);
        editTextBasePercent = findViewById(R.id.editTextBasePercent);
        btnCalc = findViewById(R.id.btnCalculateBatchPercent);
        btnCopy = findViewById(R.id.btnCopyBatchPercent);
        btnShare = findViewById(R.id.btnShareBatchPercent);
        btnReset = findViewById(R.id.btnResetBatchPercent);
        resultCard = findViewById(R.id.resultCardBatchPercent);
        textBatchPercentResult = findViewById(R.id.textBatchPercentResult);

        resultCard.setVisibility(View.VISIBLE);
        textBatchPercentResult.setText("Batch %s will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBatchPercent();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateBatchPercent() {
        String valueStr = editTextValue.getText().toString().trim();
        String baseStr = editTextBasePercent.getText().toString().trim();

        if (valueStr.isEmpty() || baseStr.isEmpty()) {
            Toast.makeText(this, "Enter value and base %.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double value = Double.parseDouble(valueStr);
            double base = Double.parseDouble(baseStr);

            if (base <= 0 || value <= 0) {
                Toast.makeText(this, "Value and % must be positive.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Show percentages: base%, 2×, 3×,... up to 5×base (10-50), e.g., 10%, 20%, ...50%
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i <= 5; i++) {
                double percent = base * i;
                double result = value * (percent / 100.0);
                sb.append(format.format(percent)).append("%: ")
                        .append(format.format(result)).append("\n");
            }
            resultText = sb.toString().trim();
            textBatchPercentResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            // Do not clear input on calculate

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("BatchPercent Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextValue.setText("");
        editTextBasePercent.setText("");
        resultText = "";
        textBatchPercentResult.setText("Batch %s will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}