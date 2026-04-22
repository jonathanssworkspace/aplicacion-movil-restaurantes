package com.example.bistrobooker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import org.json.*;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class RestauranteReservas extends AppCompatActivity {

    ListView listView;
    ArrayAdapter<String> adapter;
    ArrayList<String> reservasList = new ArrayList<>();
    ArrayList<Integer> reservasIds = new ArrayList<>();
    int restauranteId;
    Toolbar toolbar;

    SharedPreferences archivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurante_reservas);

        listView = findViewById(R.id.listViewReservas);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        restauranteId = getSharedPreferences("sesion", Context.MODE_PRIVATE).getInt("id_restaurante", -1);

        adapter = new ArrayAdapter<String>(this, R.layout.simple_list_item_2, R.id.text1, reservasList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                // Si la vista está vacía, infla el layout
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.simple_list_item_2, parent, false);
                }

                TextView text1 = convertView.findViewById(R.id.text1);
                TextView text2 = convertView.findViewById(R.id.text2);
                Button btnEliminar = convertView.findViewById(R.id.btnEliminar);

                String reserva = reservasList.get(position);
                text1.setText(reserva);
                text2.setText("Fecha y hora: " + reservasList.get(position).split(" - ")[1]);

                // Configurar el botón de eliminar
                btnEliminar.setOnClickListener(v -> confirmarEliminarReserva(reservasIds.get(position)));

                return convertView;
            }
        };

        listView.setAdapter(adapter);

        if (restauranteId != -1) {
            cargarReservas();
        } else {
            Toast.makeText(this, "ID de restaurante no encontrado.", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarReservas() {
        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.152.240/Proyecto_movil/obtener_reservas.php?restaurante_id=" + restauranteId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                Log.d("RestauranteReservas", "URL: " + url.toString());

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                Log.d("RestauranteReservas", "Respuesta: " + result.toString());

                JSONObject response = new JSONObject(result.toString());
                if (response.getBoolean("success")) {
                    JSONArray reservas = response.getJSONArray("reservas");
                    reservasList.clear();
                    reservasIds.clear();
                    for (int i = 0; i < reservas.length(); i++) {
                        JSONObject r = reservas.getJSONObject(i);
                        reservasList.add(r.getString("usuario_nombre") + " - " + r.getString("fecha") + " " + r.getString("hora"));
                        reservasIds.add(r.getInt("id"));
                    }

                    runOnUiThread(() -> adapter.notifyDataSetChanged());
                }

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error al cargar reservas: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void confirmarEliminarReserva(int reservaId) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Eliminar Reserva")
                .setMessage("¿Seguro que deseas eliminar esta reserva?")
                .setPositiveButton("Sí", (dialog, which) -> eliminarReserva(reservaId))
                .setNegativeButton("No", null)
                .show();
    }

    private void eliminarReserva(int reservaId) {
        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.152.240/Proyecto_movil/eliminar_reserva.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                Log.d("RestauranteReservas", "URL: " + url.toString());

                String data = "reserva_id=" + reservaId;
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
                Log.d("RestauranteReservas", "Respuesta: " + result.toString());

                JSONObject response = new JSONObject(result.toString());
                String message = response.optString("message", "Respuesta sin mensaje");
                boolean success = response.optBoolean("success", false);
                runOnUiThread(() -> {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    if (success) {
                        cargarReservas();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show());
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
        if (item.getItemId() == R.id.op5) {
            Toast.makeText(this, "Ya estás aquí", Toast.LENGTH_LONG).show();
        }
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
            startActivity(new Intent(this, RestauranteGestionM.class));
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
