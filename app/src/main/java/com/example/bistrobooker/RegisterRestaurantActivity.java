package com.example.bistrobooker;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class RegisterRestaurantActivity extends AppCompatActivity {

    EditText nombre, direccion, telefono, correo, contrasena, descripcion, comentarios;
    Button btnSubir, btnRegistrar, btnvolver;
    TextView archivosSeleccionados;
    List<Uri> urisSeleccionados = new ArrayList<>();
    ActivityResultLauncher<Intent> filePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register_restaurant);

        nombre = findViewById(R.id.nombre);
        direccion = findViewById(R.id.direccion);
        telefono = findViewById(R.id.telefono);
        correo = findViewById(R.id.correo);
        contrasena = findViewById(R.id.contrasena);
        descripcion = findViewById(R.id.descripcion);
        comentarios = findViewById(R.id.comentarios);
        btnSubir = findViewById(R.id.subirPDF);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        archivosSeleccionados = findViewById(R.id.archivosSeleccionados);
        btnvolver = findViewById(R.id.volver);

        filePicker = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                urisSeleccionados.clear();
                if (result.getData().getClipData() != null) {
                    int count = result.getData().getClipData().getItemCount();
                    for (int i = 0; i < count; i++) {
                        urisSeleccionados.add(result.getData().getClipData().getItemAt(i).getUri());
                    }
                } else {
                    urisSeleccionados.add(result.getData().getData());
                }
                archivosSeleccionados.setText("Archivos seleccionados: " + urisSeleccionados.size());
            }
        });

        btnvolver.setOnClickListener(view ->{
                startActivity(new Intent(RegisterRestaurantActivity.this, InicioRestaurante.class));
        finish();
    });

        btnSubir.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            intent.setType("application/pdf");
            filePicker.launch(intent);
        });

        btnRegistrar.setOnClickListener(v -> {
            if (urisSeleccionados.size() < 2) {
                Toast.makeText(this, "Selecciona al menos 2 archivos PDF", Toast.LENGTH_SHORT).show();
                return;
            }

            if (nombre.getText().toString().trim().isEmpty() ||
                    direccion.getText().toString().trim().isEmpty() ||
                    telefono.getText().toString().trim().isEmpty() ||
                    correo.getText().toString().trim().isEmpty() ||
                    contrasena.getText().toString().trim().isEmpty() ||
                    descripcion.getText().toString().trim().isEmpty()) {

                Toast.makeText(this, "Todos los campos deben estar llenos", Toast.LENGTH_LONG).show();
                return;
            }

            new Thread(() -> {
                try {
                    String url = "http://192.168.152.240/Proyecto_movil/registro_restaurante.php";
                    MultipartUtility multipart = new MultipartUtility(url, "UTF-8");

                    multipart.addFormField("nombre_restaurante", nombre.getText().toString());
                    multipart.addFormField("direccion", direccion.getText().toString());
                    multipart.addFormField("telefono", telefono.getText().toString());
                    multipart.addFormField("correo", correo.getText().toString());
                    multipart.addFormField("contrasena", contrasena.getText().toString());
                    multipart.addFormField("descripcion", descripcion.getText().toString());
                    multipart.addFormField("comentarios", comentarios.getText().toString());

                    // Log de los archivos seleccionados
                    Log.d("RegistroRestaurante", "Archivos seleccionados:");
                    for (Uri uri : urisSeleccionados) {
                        String fileName = getFileName(uri);
                        String fileExtension = getFileExtension(fileName);

                        if (!fileExtension.equals("pdf")) {
                            Log.d("RegistroRestaurante", "Error: Solo se permiten archivos en formato PDF.");
                            runOnUiThread(() -> Toast.makeText(this, "Solo se permiten archivos en formato PDF.", Toast.LENGTH_SHORT).show());
                            return;
                        }

                        Log.d("RegistroRestaurante", "Archivo: " + fileName);
                        InputStream inputStream = getContentResolver().openInputStream(uri);
                        multipart.addFilePart("documentos[]", fileName, inputStream);
                    }

                    Log.d("RegistroRestaurante", "URL de la solicitud: " + url);

                    String response = multipart.finish();

                    Log.d("RegistroRestaurante", "Respuesta del servidor: " + response);

                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String status = jsonResponse.optString("status");
                        String message = jsonResponse.optString("message");

                        runOnUiThread(() -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
                        runOnUiThread(() -> Toast.makeText(this, response, Toast.LENGTH_LONG).show());

                    } catch (JSONException e) {

                        runOnUiThread(() -> Toast.makeText(this, response, Toast.LENGTH_LONG).show());
                    }

                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();
        });
    }

    private String getFileName(Uri uri) {
        String fileName = null;
        String[] projection = { MediaStore.Files.FileColumns.DISPLAY_NAME };
        try (Cursor cursor = getContentResolver().query(uri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME);
                fileName = cursor.getString(columnIndex);
            }
        }
        return fileName != null ? fileName : uri.getLastPathSegment();
    }

    private String getFileExtension(String fileName) {
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }
}

