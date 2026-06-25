package com.registro_e_atendimento_dechamados.app;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.parse.GetCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.registro_e_atendimento_dechamados.app.data.Call;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CallHandlingActivity extends AppCompatActivity {

    private TextView tvReadOnlyTitle, tvReadOnlyDate, tvReadOnlyLocation, tvReadOnlyType, tvReadOnlyDescription;
    private Spinner spinnerStatus;
    private TextInputEditText etSolution;
    private Button btnUpdateCall;

    private String callObjectId;
    private ParseObject currentParseCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_handling);

        tvReadOnlyTitle = findViewById(R.id.tvReadOnlyTitle);
        tvReadOnlyDate = findViewById(R.id.tvReadOnlyDate);
        tvReadOnlyLocation = findViewById(R.id.tvReadOnlyLocation);
        tvReadOnlyType = findViewById(R.id.tvReadOnlyType);
        tvReadOnlyDescription = findViewById(R.id.tvReadOnlyDescription);

        spinnerStatus = findViewById(R.id.spinnerStatus);
        etSolution = findViewById(R.id.etSolution);
        btnUpdateCall = findViewById(R.id.btnUpdateCall);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        callObjectId = getIntent().getStringExtra("CALL_OBJECT_ID");
        if (callObjectId != null) {
            loadCallData();
        }

        btnUpdateCall.setOnClickListener(v -> updateCall());
    }

    private void loadCallData() {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("Call");
        query.getInBackground(callObjectId, (GetCallback<ParseObject>) (object, e) -> {
            if (e == null && object != null) {
                currentParseCall = object;

                tvReadOnlyTitle.setText("Título: " + object.getString("title"));

                if (object.getCreatedAt() != null) {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                    tvReadOnlyDate.setText("Data: " + sdf.format(object.getCreatedAt()));
                }

                tvReadOnlyLocation.setText("Localização: " + object.getString("location"));
                tvReadOnlyType.setText("Tipo: " + object.getString("type"));
                tvReadOnlyDescription.setText("Descrição:\n" + object.getString("description"));

                if (object.getString("solution") != null) {
                    etSolution.setText(object.getString("solution"));
                }

                String status = object.getString("status");
                if (status != null) {
                    ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) spinnerStatus.getAdapter();
                    int spinnerPosition = adapter.getPosition(status);
                    if (spinnerPosition == -1) {
                        if (status.equals("Aberto")) spinnerPosition = 0;
                        else if (status.equals("Em Atendimento")) spinnerPosition = 1;
                        else if (status.equals("Concluído")) spinnerPosition = 2;
                    }
                    spinnerStatus.setSelection(spinnerPosition);
                }
            } else {
                Toast.makeText(this, "Erro ao carregar chamado", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void updateCall() {
        if (currentParseCall == null) return;

        String solution = etSolution.getText() != null ? etSolution.getText().toString().trim() : "";
        String status = spinnerStatus.getSelectedItem().toString();

        currentParseCall.put("solution", solution);
        currentParseCall.put("status", status);

        currentParseCall.saveInBackground(e -> {
            if (e == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, getString(R.string.call_updated_success), Toast.LENGTH_SHORT).show();
                    finish();
                });
            } else {
                runOnUiThread(() -> Toast.makeText(this, "Erro ao atualizar chamado", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
