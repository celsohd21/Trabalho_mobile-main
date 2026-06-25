package com.registro_e_atendimento_dechamados.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.registro_e_atendimento_dechamados.app.data.Call;

import java.util.ArrayList;
import java.util.List;

public class CallListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CallAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_list);

        recyclerView = findViewById(R.id.recyclerViewCalls);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CallAdapter(this, call -> {
            Intent intent = new Intent(CallListActivity.this, CallHandlingActivity.class);
            intent.putExtra("CALL_OBJECT_ID", call.getObjectId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        loadCalls();
    }

    private void loadCalls() {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("Call");
        query.addDescendingOrder("createdAt");
        query.findInBackground((FindCallback<ParseObject>) (objects, e) -> {
            if (e == null) {
                List<Call> calls = new ArrayList<>();
                for (ParseObject obj : objects) {
                    Call call = new Call();
                    call.setObjectId(obj.getObjectId());
                    call.setTitle(obj.getString("title"));
                    call.setDate(obj.getDate("createdAt") != null ? obj.getDate("createdAt").getTime() : 0);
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
                Toast.makeText(this, "Erro ao carregar chamados", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
