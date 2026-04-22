package com.example.bistrobooker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import org.json.JSONObject;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class RestauranteAgregarM extends AppCompatActivity {

    EditText etNombre, etCorreo, etPassword;
    Button btnAgregar;

    Toolbar toolbar;
    SharedPreferences archivo;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurante_agregar_m);

        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        btnAgregar = findViewById(R.id.btnAgregarMesero);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        btnAgregar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String correo = etCorreo.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            int restauranteId = getSharedPreferences("sesion", MODE_PRIVATE).getInt("id_restaurante", -1);

            if (!nombre.isEmpty() && !correo.isEmpty() && !password.isEmpty() && restauranteId != -1) {
                agregarMesero(nombre, correo, password, restauranteId);
            } else {
                Toast.makeText(this, "Todos los campos son obligatorios.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void agregarMesero(String nombre, String correo, String password, int restauranteId) {
        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.152.240/Proyecto_movil/agregar_mesero.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String params = "nombre=" + URLEncoder.encode(nombre, "UTF-8") +
                        "&correo=" + URLEncoder.encode(correo, "UTF-8") +
                        "&password=" + URLEncoder.encode(password, "UTF-8") +
                        "&restaurante_id=" + restauranteId;

                OutputStream os = conn.getOutputStream();
                os.write(params.getBytes(StandardCharsets.UTF_8));
                os.flush();
                os.close();

                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String inputLine;

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                String jsonString = response.toString();

                runOnUiThread(() -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(jsonString);
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                        if (jsonResponse.getBoolean("success")) {
                            etNombre.setText("");
                            etCorreo.setText("");
                            etPassword.setText("");
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Error al procesar respuesta JSON: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_restaurante, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op1) {
            startActivity(new Intent(this, RestauranteActivity.class));

        }
        if (item.getItemId() == R.id.op2) {
            startActivity(new Intent(this, RestauranteAjustes.class));
        }
        if (item.getItemId() == R.id.op3) {
            Toast.makeText(this, "Ya estás aquí", Toast.LENGTH_LONG).show();
        }
        if (item.getItemId() == R.id.op4) {
            startActivity(new Intent(this, RestauranteGestionM.class));
        }
        if (item.getItemId() == R.id.op5) {
            startActivity(new Intent(this, RestauranteReservas.class));
        }
        if (item.getItemId() == R.id.op6) {
            SharedPreferences.Editor editor = archivo.edit();
            editor.remove("id_restaurante");
            editor.remove("codigo_unico");
            editor.apply();
            startActivity(new Intent(this, InicioSesion.class));
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}
