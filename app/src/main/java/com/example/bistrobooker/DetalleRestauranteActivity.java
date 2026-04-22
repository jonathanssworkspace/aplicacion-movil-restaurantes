package com.example.bistrobooker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import adaptadores.ComentarioAdapter;

public class DetalleRestauranteActivity extends AppCompatActivity implements OnMapReadyCallback {

    Button vol,reserv;
    private RecyclerView recyclerComentarios;
    private ComentarioAdapter comentarioAdapter;
    private int restauranteId;
    private ImageView imagenRestaurante;
    private TextView nombreRestaurante, tipoComida, horario, promedio, direccion;
    private GoogleMap mMap;
    private double latitudRestaurante = 0.0;
    private double longitudRestaurante = 0.0;

    Toolbar toolbar;

    SharedPreferences archivo;

    EditText etComentario;
    RatingBar ratingBar;
    Button btnEnviarComentario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_restaurante);

        etComentario = findViewById(R.id.etComentario);
        ratingBar = findViewById(R.id.ratingBar);
        btnEnviarComentario = findViewById(R.id.btnEnviarComentario);
        btnEnviarComentario.setOnClickListener(v -> {
            String comentario = etComentario.getText().toString().trim();
            int calificacion = (int) ratingBar.getRating();
            int usuarioId = archivo.getInt("id_usuario", -1);

            if (comentario.isEmpty() || calificacion == 0) {
                Toast.makeText(this, "Completa el comentario y calificación", Toast.LENGTH_SHORT).show();
                return;
            }

            Thread enviarComentario = new Thread(() -> {
                try {
                    URL url = new URL("http://192.168.152.240/Proyecto_movil/guardar_comentario.php");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setDoOutput(true);

                    String data = "usuario_id=" + usuarioId +
                            "&restaurante_id=" + restauranteId +
                            "&calificacion=" + calificacion +
                            "&comentario=" + comentario;

                    Log.d("ComentarioPOST", "URL: " + url.toString());
                    Log.d("ComentarioPOST", "Datos enviados: " + data);

                    conn.getOutputStream().write(data.getBytes("UTF-8"));

                    int responseCode = conn.getResponseCode();
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Comentario enviado", Toast.LENGTH_SHORT).show();
                            etComentario.setText("");
                            ratingBar.setRating(0);
                            cargarDetallesRestaurante(restauranteId); // Recargar para ver el nuevo comentario
                        });
                    } else {
                        runOnUiThread(() -> Toast.makeText(this, "Error al enviar comentario", Toast.LENGTH_SHORT).show());
                    }
                } catch (Exception e) {
                    Log.e("Comentario", "Error: " + e.getMessage());
                    runOnUiThread(() -> Toast.makeText(this, "Error en la red", Toast.LENGTH_SHORT).show());
                }
            });

            enviarComentario.start();
        });


        vol = findViewById(R.id.volver);

        vol.setOnClickListener(view -> volverOnClick());

        reserv = findViewById(R.id.reservar);

        reserv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                reservOnClick();
            }
        });

        recyclerComentarios = findViewById(R.id.recyclerComentarios);
        imagenRestaurante = findViewById(R.id.imagenRestaurante);
        nombreRestaurante = findViewById(R.id.nombreRestaurante);
        tipoComida = findViewById(R.id.tipoComida);
        horario = findViewById(R.id.horarioRestaurante);
        promedio = findViewById(R.id.promedioCalificacion);
        direccion = findViewById(R.id.direccionRestaurante);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

        // Configurar el RecyclerView
        recyclerComentarios.setLayoutManager(new LinearLayoutManager(this));
        recyclerComentarios.setHasFixedSize(true);

        restauranteId = getIntent().getIntExtra("restaurante_id", -1);

        // Inicializar el mapa
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapaRestaurante);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        if (restauranteId != -1) {
            cargarDetallesRestaurante(restauranteId);
        } else {
            Toast.makeText(this, "Error al cargar el restaurante", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void reservOnClick() {
        Intent i = new Intent(DetalleRestauranteActivity.this, Reservar.class);
        i.putExtra("restaurante_id", restauranteId); // Le pasas el ID
        startActivity(i);
    }

    private void volverOnClick() {
        Intent i = new Intent(DetalleRestauranteActivity.this, MainActivity.class);
        startActivity(i);
    }

    private void cargarDetallesRestaurante(int id) {
        Thread thread = new Thread(() -> {
            try {
                URL url = new URL("http://192.168.152.240/Proyecto_movil/obtener_info_restaurante.php?id=" + id);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {

                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    Log.d("DetalleRestaurante", "Respuesta del servidor: " + response.toString());

                    JSONObject jsonResponse = new JSONObject(response.toString());

                    if (jsonResponse.getBoolean("success")) {
                        JSONObject restaurante = jsonResponse.getJSONObject("restaurante");

                        runOnUiThread(() -> {
                            try {
                                // Mostrar nombre, tipo, horario
                                nombreRestaurante.setText(restaurante.getString("nombre"));
                                tipoComida.setText(restaurante.getString("tipo_comida"));
                                horario.setText("Horario: " + restaurante.getString("horario_apertura") + " - " + restaurante.getString("horario_cierre"));
                                promedio.setText("Calificaion: " + restaurante.getString("promedio"));
                                direccion.setText("Direccion: " + restaurante.getString("direccion"));

                                // Cargar imagen
                                JSONArray fotosArray = restaurante.getJSONArray("fotos");
                                if (fotosArray.length() > 0) {
                                    String urlImagen = fotosArray.getString(0);
                                    Log.d("DetalleRestaurante", "URL Imagen: " + urlImagen);
                                    Glide.with(this)
                                            .load("http://192.168.152.240/Proyecto/" + urlImagen)
                                            .into(imagenRestaurante);
                                }

                                // Cargar comentarios
                                JSONArray comentariosArray = restaurante.getJSONArray("comentarios");
                                comentarioAdapter = new ComentarioAdapter(comentariosArray);
                                recyclerComentarios.setAdapter(comentarioAdapter);

                                // Obtener latitud y longitud
                                latitudRestaurante = restaurante.getDouble("latitud");
                                longitudRestaurante = restaurante.getDouble("longitud");

                                if (mMap != null) {
                                    actualizarMapa();
                                }

                            } catch (Exception e) {
                                Log.e("DetalleRestaurante", "Error en UI: " + e.getMessage(), e);
                            }
                        });

                    } else {
                        runOnUiThread(() -> Toast.makeText(this, "No se encontró el restaurante", Toast.LENGTH_SHORT).show());
                    }

                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error en la conexión", Toast.LENGTH_SHORT).show());
                }

            } catch (Exception e) {
                Log.e("DetalleRestaurante", "Error: " + e.getMessage(), e);
                runOnUiThread(() -> Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show());
            }
        });

        thread.start();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (latitudRestaurante != 0.0 && longitudRestaurante != 0.0) {
            actualizarMapa();
        }
    }

    private void actualizarMapa() {
        LatLng ubicacionRestaurante = new LatLng(latitudRestaurante, longitudRestaurante);
        mMap.clear();
        mMap.addMarker(new MarkerOptions().position(ubicacionRestaurante).title(nombreRestaurante.getText().toString()));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ubicacionRestaurante, 15f));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);//inflate: acceder a informacion que esta fuera del xml principal que es: metodo
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op1) {
            Intent ver = new Intent(this, MainActivity.class);
            startActivity(ver);
        }
        if (item.getItemId() == R.id.op2) {
            Intent ver = new Intent(this, Reservas.class);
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
