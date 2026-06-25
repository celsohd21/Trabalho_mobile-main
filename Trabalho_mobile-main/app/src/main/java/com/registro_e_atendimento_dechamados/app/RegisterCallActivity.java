package com.registro_e_atendimento_dechamados.app;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.parse.ParseFile;
import com.parse.ParseObject;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RegisterCallActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etDescription, etLocation;
    private RadioGroup rgType;
    private Spinner spinnerStatus;
    private Button btnSaveCall;
    private Button btnCaptureImage;
    private ImageView ivCapturedImage;

    private String currentPhotoPath;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_call);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etLocation = findViewById(R.id.etLocation);
        rgType = findViewById(R.id.rgType);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnSaveCall = findViewById(R.id.btnSaveCall);
        btnCaptureImage = findViewById(R.id.btnCaptureImage);
        ivCapturedImage = findViewById(R.id.ivCapturedImage);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        File f = new File(currentPhotoPath);
                        ivCapturedImage.setImageURI(Uri.fromFile(f));
                    }
                });

        btnCaptureImage.setOnClickListener(v -> dispatchTakePictureIntent());

        btnSaveCall.setOnClickListener(v -> saveCall());
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(this, "Erro ao criar arquivo de imagem", Toast.LENGTH_SHORT).show();
            }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        getApplicationContext().getPackageName() + ".fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                cameraLauncher.launch(takePictureIntent);
            }
        }
    }

    private void saveCall() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            etTitle.setError(getString(R.string.title_required_error));
            return;
        }

        if (TextUtils.isEmpty(currentPhotoPath)) {
            Toast.makeText(this, "A captura de imagem é obrigatória.", Toast.LENGTH_SHORT).show();
            return;
        }

        String type = rgType.getCheckedRadioButtonId() == R.id.rbIT ? "TI" : "Infraestrutura";
        String status = spinnerStatus.getSelectedItem().toString();

        syncToBack4App(title, description, location, type, status, currentPhotoPath);
    }

    private void syncToBack4App(String title, String description, String location, String type, String status, String photoPath) {
        ParseObject parseCall = new ParseObject("Call");
        parseCall.put("title", title);
        parseCall.put("description", description);
        parseCall.put("location", location);
        parseCall.put("type", type);
        parseCall.put("status", status);

        File file = new File(photoPath);
        if (file.exists()) {
            ParseFile parseFile = new ParseFile(file);
            parseFile.saveInBackground((com.parse.SaveCallback) e -> {
                if (e == null) {
                    parseCall.put("image", parseFile);
                    parseCall.saveInBackground(e2 -> {
                        if (e2 == null) {
                            runOnUiThread(() -> {
                                Toast.makeText(this, getString(R.string.call_registered_success), Toast.LENGTH_SHORT).show();
                                finish();
                            });
                        } else {
                            runOnUiThread(() -> Toast.makeText(this, "Erro ao salvar chamado", Toast.LENGTH_SHORT).show());
                        }
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Erro ao salvar imagem", Toast.LENGTH_SHORT).show());
                }
            });
        } else {
            parseCall.saveInBackground(e2 -> {
                if (e2 == null) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, getString(R.string.call_registered_success), Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Erro ao salvar chamado", Toast.LENGTH_SHORT).show());
                }
            });
        }
    }
}
