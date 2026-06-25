package com.registro_e_atendimento_dechamados.app;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.parse.FindCallback;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.registro_e_atendimento_dechamados.app.data.Call;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FilterSearchActivity extends AppCompatActivity {

    private Button btnStartDate, btnEndDate, btnApplyFilter;
    private CheckBox cbOpen, cbHandling, cbCompleted;
    private RecyclerView recyclerView;
    private CallAdapter adapter;

    private Long startDate = null;
    private Long endDate = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter_search);

        btnStartDate = findViewById(R.id.btnStartDate);
        btnEndDate = findViewById(R.id.btnEndDate);
        btnApplyFilter = findViewById(R.id.btnApplyFilter);

        cbOpen = findViewById(R.id.cbOpen);
        cbHandling = findViewById(R.id.cbHandling);
        cbCompleted = findViewById(R.id.cbCompleted);

        recyclerView = findViewById(R.id.recyclerViewFilteredCalls);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CallAdapter(this, call -> {
            Intent intent = new Intent(FilterSearchActivity.this, CallHandlingActivity.class);
            intent.putExtra("CALL_OBJECT_ID", call.getObjectId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        btnStartDate.setOnClickListener(v -> showDatePicker(true));
        btnEndDate.setOnClickListener(v -> showDatePicker(false));

        btnApplyFilter.setOnClickListener(v -> applyFilters());

        applyFilters();
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar selectedDate = Calendar.getInstance();
            selectedDate.set(year, month, dayOfMonth, 0, 0, 0);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            if (isStartDate) {
                startDate = selectedDate.getTimeInMillis();
                btnStartDate.setText(sdf.format(selectedDate.getTime()));
            } else {
                selectedDate.set(year, month, dayOfMonth, 23, 59, 59);
                endDate = selectedDate.getTimeInMillis();
                btnEndDate.setText(sdf.format(selectedDate.getTime()));
            }
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void applyFilters() {
        List<String> statuses = new ArrayList<>();
        if (cbOpen.isChecked()) statuses.add("Aberto");
        if (cbHandling.isChecked()) statuses.add("Em Atendimento");
        if (cbCompleted.isChecked()) statuses.add("Concluído");

        boolean hasDateFilter = startDate != null && endDate != null;
        if ((startDate != null && endDate == null) || (startDate == null && endDate != null)) {
            hasDateFilter = false;
        }

        ParseQuery<ParseObject> query = ParseQuery.getQuery("Call");
        query.addDescendingOrder("createdAt");

        if (hasDateFilter) {
            query.whereGreaterThanOrEqualTo("createdAt", new Date(startDate));
            query.whereLessThanOrEqualTo("createdAt", new Date(endDate));
        }

        if (!statuses.isEmpty()) {
            query.whereContainedIn("status", statuses);
        }

        query.findInBackground((FindCallback<ParseObject>) (objects, e) -> {
            if (e == null) {
                List<Call> calls = new ArrayList<>();
                for (ParseObject obj : objects) {
                    Call call = new Call();
                    call.setObjectId(obj.getObjectId());
                    call.setTitle(obj.getString("title"));
                    call.setDate(obj.getCreatedAt() != null ? obj.getCreatedAt().getTime() : 0);
                    call.setDescription(obj.getString("description"));
                    call.setLocation(obj.getString("location"));
                    call.setType(obj.getString("type"));
                    call.setStatus(obj.getString("status"));
                    call.setSolution(obj.getString("solution"));

                    ParseFile imageFile = obj.getParseFile("image");
                    if (imageFile != null) {
                        call.setImageUrl(imageFile.getUrl());
                    }

                    calls.add(call);
                }
                adapter.setCalls(calls);
            } else {
                Toast.makeText(this, "Erro ao filtrar chamados", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
