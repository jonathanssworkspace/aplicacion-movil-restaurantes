package com.example.bistrobooker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Bloqueo extends AppCompatActivity {

    private TextView mensajeBloqueo;
    private Button btnCerrarSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bloque);

        mensajeBloqueo = findViewById(R.id.mensajeBloqueo);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        // Obtener el usuario_id desde SharedPreferences
        int usuarioId = getSharedPreferences("sesion", MODE_PRIVATE).getInt("id_usuario", -1);

        // Verificar el estado del bloqueo
        verificarBloqueo(usuarioId);

        btnCerrarSesion.setOnClickListener(view -> {
            // Cerrar sesión y redirigir a la pantalla de login
            getSharedPreferences("sesion", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(Bloqueo.this, InicioSesion.class));
            finish();
        });
    }

    private void verificarBloqueo(int usuarioId) {
        new Thread(() -> {
            try {
                String urlString = "http://192.168.152.240/Proyecto_movil/bloqueo.php?usuario_id=" + usuarioId;
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();

                JSONObject response = new JSONObject(result.toString());

                runOnUiThread(() -> {
                    try {
                        if (response.getString("status").equals("blocked")) {
                            // Si está bloqueado, mostrar mensaje
                            mensajeBloqueo.setText("Tu cuenta está bloqueada. Puedes realizar reservas en "
                                    + response.getString("dias_restantes") + " días.");
                        } else {
                            // Si no está bloqueado, redirigir a la actividad principal
                            startActivity(new Intent(Bloqueo.this, MainActivity.class));
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(Bloqueo.this, "Error al verificar el estado", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(Bloqueo.this, "Error de conexión", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
