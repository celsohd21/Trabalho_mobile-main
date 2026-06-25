package com.registro_e_atendimento_dechamados.app;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.TextView;

import com.parse.ParseException;
import com.parse.ParseQuery;

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvTotalCalls, tvOpenCalls, tvHandlingCalls, tvCompletedCalls;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        tvTotalCalls = findViewById(R.id.tvTotalCalls);
        tvOpenCalls = findViewById(R.id.tvOpenCalls);
        tvHandlingCalls = findViewById(R.id.tvHandlingCalls);
        tvCompletedCalls = findViewById(R.id.tvCompletedCalls);

        loadStatistics();
    }

    private void loadStatistics() {
        ParseQuery.getQuery("Call").countInBackground((total, e1) -> {
            if (e1 == null) {
                runOnUiThread(() -> tvTotalCalls.setText(String.valueOf(total)));
            }
        });

        ParseQuery.getQuery("Call").whereEqualTo("status", "Aberto").countInBackground((count, e2) -> {
            if (e2 == null) {
                runOnUiThread(() -> tvOpenCalls.setText(String.valueOf(count)));
            }
        });

        ParseQuery.getQuery("Call").whereEqualTo("status", "Em Atendimento").countInBackground((count, e3) -> {
            if (e3 == null) {
                runOnUiThread(() -> tvHandlingCalls.setText(String.valueOf(count)));
            }
        });

        ParseQuery.getQuery("Call").whereEqualTo("status", "Concluído").countInBackground((count, e4) -> {
            if (e4 == null) {
                runOnUiThread(() -> tvCompletedCalls.setText(String.valueOf(count)));
            }
        });
    }
}
