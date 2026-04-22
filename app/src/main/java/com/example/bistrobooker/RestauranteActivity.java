package com.example.bistrobooker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;

import adaptadores.ComentarioAdapterRes;
import pojo.Comentario;

public class RestauranteActivity extends AppCompatActivity {

    TextView nombre, tipo, descripcion, direccion;
    ImageView imagen;
    RecyclerView listaComentarios;
    List<Comentario> comentarios = new ArrayList<>();
    ComentarioAdapterRes adapter;

    SharedPreferences archivo;

    private Timer timerReservas;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable cargarDatosRunnable;
    Toolbar toolbar;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_restaurante_main);

        nombre = findViewById(R.id.nombre_rest);
        tipo = findViewById(R.id.tipo_comida);
        descripcion = findViewById(R.id.descripcion);
        direccion = findViewById(R.id.direccion);
        imagen = findViewById(R.id.img_rest);
        listaComentarios = findViewById(R.id.rvComentarios);
        listaComentarios.setLayoutManager(new LinearLayoutManager(this));

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);
        int restauranteId = archivo.getInt("id_restaurante", -1);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);



        adapter = new ComentarioAdapterRes(this, comentarios);
        listaComentarios.setAdapter(adapter);

        obtenerDatosRestaurante(restauranteId);
    }

    private void iniciarTareaPeriodica() {
        cargarDatosRunnable = new Runnable() {
            @Override
            public void run() {
                int restauranteId = archivo.getInt("id_restaurante", -1);
                obtenerDatosRestaurante(restauranteId);
                handler.postDelayed(this, 300000); // cada 5 minutos
            }
        };
        handler.post(cargarDatosRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timerReservas != null) {
            timerReservas.cancel();
        }
        handler.removeCallbacks(cargarDatosRunnable);
    }

    private void obtenerDatosRestaurante(int restauranteId) {
        String url = "http://192.168.152.240/Proyecto_movil/restaurante_dashboard.php"
                + "?restaurante_id=" + restauranteId;

        Log.d("DEBUG_HTTP", "URL cargarDatosIniciales: " + url);

        JsonObjectRequest peticion = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("DEBUG_HTTP", "Respuesta cargarDatosIniciales: " + response.toString());
                    try {
                        JSONObject rest = response.getJSONObject("restaurante");
                        nombre.setText(rest.getString("nombre"));
                        tipo.setText("Tipo: " + rest.getString("tipo_comida"));
                        descripcion.setText("Descripcion: " + rest.getString("descripcion"));
                        direccion.setText("Direccion: " + rest.getString("direccion"));

                        // Aquí se usa Glide para cargar la imagen
                        String fotoUrl = "http://192.168.152.240/Proyecto/" + rest.getString("fotos").split(",")[0];
                        Glide.with(this)
                                .load(fotoUrl)
                                .into(imagen); // Usamos Glide para cargar la imagen

                        JSONArray arrayComentarios = response.getJSONArray("comentarios");
                        comentarios.clear();
                        for (int i = 0; i < arrayComentarios.length(); i++) {
                            JSONObject c = arrayComentarios.getJSONObject(i);
                            comentarios.add(new Comentario(
                                    c.getString("usuario_nombre"),
                                    c.getString("comentario"),
                                    c.getDouble("calificacion"),
                                    c.getString("fecha"),
                                    c.getInt("id")
                            ));
                        }
                        adapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(peticion);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_restaurante, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op1) {
            Toast.makeText(this, "Ya estás aquí", Toast.LENGTH_LONG).show();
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
