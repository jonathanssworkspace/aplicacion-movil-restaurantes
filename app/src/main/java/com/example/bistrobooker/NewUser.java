package com.example.bistrobooker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log; // <--- IMPORTANTE: importar Log
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class NewUser extends AppCompatActivity {

    private EditText etNombre, etCorreo, etContrasena;
    private Button btnRegistrar;
    private final String URL_REGISTRO = "http://192.168.152.240/Proyecto_movil/nuevo_usuario.php"; // Cambia si es necesario

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.new_usuario);

        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();

        if (nombre.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos.", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                URL url = new URL(URL_REGISTRO);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String data = "nombre=" + URLEncoder.encode(nombre, "UTF-8") +
                        "&correo=" + URLEncoder.encode(correo, "UTF-8") +
                        "&contrasena=" + URLEncoder.encode(contrasena, "UTF-8");

                OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream());
                writer.write(data);
                writer.flush();
                writer.close();

                // Leer la respuesta del servidor
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                conn.disconnect();

                String response = result.toString();

                // Escribir en Logcat
                Log.d("RegistroUsuario", "Respuesta del servidor: " + response);

                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        String mensaje = json.getString("message");
                        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();

                        if (json.getString("status").equals("success")) {
                            startActivity(new Intent(NewUser.this, InicioSesion.class));
                            finish();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Error al procesar respuesta del servidor.", Toast.LENGTH_LONG).show();
                        Log.e("RegistroUsuario", "Error parseando JSON: " + e.getMessage());
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                Log.e("RegistroUsuario", "Error: " + e.getMessage()); // Log de error
            }
        }).start();
    }
}
