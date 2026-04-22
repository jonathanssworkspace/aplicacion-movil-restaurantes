package com.example.bistrobooker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class RestauranteGestionM extends AppCompatActivity {

    ListView listView;
    ArrayAdapter<String> adapter;
    ArrayList<String> meserosList = new ArrayList<>();
    ArrayList<Integer> meserosIds = new ArrayList<>();
    int restauranteId;
    Toolbar toolbar;

    SharedPreferences archivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurante_gestion_m);

        listView = findViewById(R.id.listViewMeseros);

        adapter = new ArrayAdapter<String>(this, R.layout.item_mesero, R.id.tvNombreCorreo, meserosList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_mesero, parent, false);
                }

                // Obtener la vista de cada fila
                TextView tvNombreCorreo = convertView.findViewById(R.id.tvNombreCorreo);
                Button btnEliminar = convertView.findViewById(R.id.btnEliminar);

                // Configuramos el nombre y correo
                tvNombreCorreo.setText(meserosList.get(position));

                // Configuramos el botón de eliminar
                btnEliminar.setOnClickListener(v -> {
                    int usuarioId = meserosIds.get(position);
                    new android.app.AlertDialog.Builder(RestauranteGestionM.this)
                            .setTitle("Confirmar eliminación")
                            .setMessage("¿Estás seguro de que deseas eliminar este mesero?")
                            .setPositiveButton("Sí", (dialog, which) -> eliminarMesero(usuarioId))
                            .setNegativeButton("No", null)
                            .show();
                });

                return convertView;
            }
        };

        listView.setAdapter(adapter);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

        restauranteId = getSharedPreferences("sesion", MODE_PRIVATE).getInt("id_restaurante", -1);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (restauranteId != -1) {
            cargarMeseros();
        } else {
            Toast.makeText(this, "ID del restaurante no encontrado.", Toast.LENGTH_LONG).show();
        }
    }

    private void cargarMeseros() {
        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.152.240/Proyecto_movil/obtener_meseros.php?restaurante_id=" + restauranteId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                Log.d("BistroBooker", "URL: " + url);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                Log.d("BistroBooker", "Respuesta del servidor: " + result);

                JSONArray jsonArray = new JSONArray(result.toString());

                meserosList.clear();
                meserosIds.clear();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    meserosList.add(obj.getString("nombre") + " - " + obj.getString("correo"));
                    meserosIds.add(obj.getInt("id"));
                }

                runOnUiThread(() -> adapter.notifyDataSetChanged());

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void eliminarMesero(int usuarioId) {
        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.152.240/Proyecto_movil/eliminar_mesero.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String data = "usuario_id=" + usuarioId + "&restaurante_id=" + restauranteId;
                Log.d("BistroBooker", "URL: " + url);
                Log.d("BistroBooker", "POST Data: " + data);
                OutputStream os = conn.getOutputStream();
                os.write(data.getBytes(StandardCharsets.UTF_8));
                os.flush();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                Log.d("BistroBooker", "Respuesta del servidor: " + result);

                JSONObject json = new JSONObject(result.toString());
                String message = json.optString("message", "Respuesta sin mensaje");
                boolean success = json.optBoolean("success", false);

                runOnUiThread(() -> {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    if (success) {
                        cargarMeseros();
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
            startActivity(new Intent(this, RestauranteAgregarM.class));
        }
        if (item.getItemId() == R.id.op4) {
            Toast.makeText(this, "Ya estás aquí", Toast.LENGTH_LONG).show();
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
