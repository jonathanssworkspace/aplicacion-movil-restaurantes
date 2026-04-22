package com.example.bistrobooker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Scanner;

import adaptadores.ReservaAdapterM;
import pojo.ReservaM;

public class ReservasM extends AppCompatActivity {

    RecyclerView recyclerView;
    ReservaAdapterM adapter;
    ArrayList<ReservaM> reservasList = new ArrayList<>();
    Toolbar toolbar;
    SharedPreferences archivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservas_m);

        recyclerView = findViewById(R.id.recyclerReservas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReservaAdapterM(reservasList);
        recyclerView.setAdapter(adapter);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        cargarReservas();
    }

    private void cargarReservas() {
        new Thread(() -> {
            try {
                String urlStr = "http://192.168.152.240/Proyecto_movil/reservas_mesero.php";
                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                InputStream is = conn.getInputStream();
                Scanner sc = new Scanner(is);
                StringBuilder sb = new StringBuilder();
                while (sc.hasNext()) sb.append(sc.nextLine());
                sc.close();

                String response = sb.toString();
                Log.d("ReservasM", "Respuesta del servidor: " + response);

                JSONObject obj = new JSONObject(response);
                if (obj.getBoolean("success")) {
                    JSONArray arr = obj.getJSONArray("data");
                    reservasList.clear();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject r = arr.getJSONObject(i);
                        reservasList.add(new ReservaM(
                                r.getString("codigo_reserva"),
                                String.valueOf(r.getInt("mesa_id")),
                                r.getString("fecha"),
                                r.getString("hora"),
                                r.getString("estado"),
                                r.getString("fecha_confirmacion")
                        ));
                    }
                    runOnUiThread(() -> adapter.notifyDataSetChanged());
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Sin reservas", Toast.LENGTH_SHORT).show());
                }

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error al cargar", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_mesero, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op2) {
            startActivity(new Intent(this, MeseroActivity.class));
        }
        if (item.getItemId() == R.id.op1) {
            Toast.makeText(this, "Ya estás aquí", Toast.LENGTH_LONG).show();

        }
        if (item.getItemId() == R.id.op3) {
            SharedPreferences.Editor editor = archivo.edit();
            editor.remove("id_usuario");
            editor.remove("rol");
            editor.apply();
            startActivity(new Intent(this, InicioSesion.class));
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}
