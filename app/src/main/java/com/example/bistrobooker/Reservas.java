package com.example.bistrobooker;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import adaptadores.ReservasAdapter;
import pojo.Reserva;

public class Reservas extends AppCompatActivity {

    RecyclerView recyclerView;
    ReservasAdapter adapter;
    ArrayList<Reserva> reservasList = new ArrayList<>();
    int usuarioId; // Asumimos que se obtiene de SharedPreferences

    Toolbar toolbar;
    SharedPreferences archivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservas);

        recyclerView = findViewById(R.id.recyclerReservas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Obtener el usuarioId desde SharedPreferences
        usuarioId = getSharedPreferences("sesion", Context.MODE_PRIVATE).getInt("id_usuario", -1);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

        cargarReservas();
    }

    private void cargarReservas() {
        new Thread(() -> {
            try {
                String urlString = "http://192.168.152.240/Proyecto_movil/reservas_usuario.php?usuario_id=" + usuarioId;
                URL url = new URL(urlString);
                Log.d("Reservas", "URL: " + urlString);

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Error en la conexión. Código de respuesta: " + responseCode, Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();

                Log.d("Reservas", "Respuesta: " + result.toString());

                JSONObject response = new JSONObject(result.toString());
                if (response.getString("status").equals("success")) {
                    JSONArray reservas = response.getJSONArray("reservas");

                    reservasList.clear();
                    for (int i = 0; i < reservas.length(); i++) {
                        JSONObject r = reservas.getJSONObject(i);
                        reservasList.add(new Reserva(
                                r.getInt("reserva_id"),
                                r.getInt("restaurante_id"),
                                r.getInt("mesa_id"),
                                r.getString("fecha"),
                                r.getString("hora"),
                                r.getString("estado"),
                                r.getString("codigo"),
                                r.getString("restaurante")
                        ));
                    }

                    runOnUiThread(() -> {
                        if (!isFinishing()) {
                            adapter = new ReservasAdapter(reservasList, Reservas.this);
                            recyclerView.setAdapter(adapter);
                        }
                    });

                } else {
                    runOnUiThread(() -> {
                        try {
                            Toast.makeText(this, response.getString("message"), Toast.LENGTH_SHORT).show();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error al procesar la respuesta", Toast.LENGTH_SHORT).show();
                        }
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    if (!isFinishing()) {
                        Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }

    public void cancelarReserva(int reservaId) {
        new Thread(() -> {
            try {
                String urlString = "http://192.168.152.240/Proyecto_movil/reservas_usuario.php?usuario_id=" + usuarioId + "&cancelar_id=" + reservaId;
                URL url = new URL(urlString);
                Log.d("Cancelar", "URL: " + urlString);

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Error al cancelar la reserva. Código de respuesta: " + responseCode, Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();

                Log.d("Cancelar", "Respuesta: " + result.toString());

                JSONObject response = new JSONObject(result.toString());
                runOnUiThread(() -> {
                    if (!isFinishing()) {
                        Toast.makeText(this, response.optString("message"), Toast.LENGTH_SHORT).show();
                        cargarReservas();  // Recarga las reservas
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    if (!isFinishing()) {
                        Toast.makeText(this, "Error al cancelar reserva", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);//inflate: acceder a informacion que esta fuera del xml principal que es: metodo
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op2) {
            Toast.makeText(this, "Ya estas aqui", Toast.LENGTH_LONG).show();
        }
        if (item.getItemId() == R.id.op1) {
            Intent ver = new Intent(this, MainActivity.class);
            startActivity(ver);
        }
        if (item.getItemId() == R.id.op3) {
            SharedPreferences.Editor editor =archivo.edit();
            editor.remove("id_usuario");
            editor.remove("rol");
            editor.commit();
            Intent x = new Intent(this, InicioSesion.class);
            startActivity(x);
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}
