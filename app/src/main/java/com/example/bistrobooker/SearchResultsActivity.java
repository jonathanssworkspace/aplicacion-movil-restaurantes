package com.example.bistrobooker;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import adaptadores.RestauranteAdapter;
import pojo.Restaurante;

public class SearchResultsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private RestauranteAdapter adapter;
    private List<Restaurante> restaurantList;

    private FusedLocationProviderClient fusedLocationClient;
    private SharedPreferences archivo;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;

    private String searchTerm;

    Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_results);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

        // Obtener el término de búsqueda
        searchTerm = getIntent().getStringExtra("search_term");

        // Iniciar flujo de obtención de ubicación
        obtenerUbicacionYDatos();

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    private void searchRestaurants(double lat, double lon, int idUsuario) {
        String url = "http://192.168.152.240/Proyecto_movil/search.php?search=" + searchTerm +
                "&lat=" + lat +
                "&lon=" + lon +
                "&user_id=" + idUsuario;

        Log.d("SearchRestaurants", "Request URL: " + url);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("SearchRestaurants", "Response: " + response);
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        restaurantList = new ArrayList<>();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject restaurantJson = jsonArray.getJSONObject(i);


                                    String foto = restaurantJson.getString("fotos").split(",")[0];
                                    foto = "http://192.168.152.240/Proyecto/" + foto;
                            Restaurante restaurant = new Restaurante(
                                    restaurantJson.getInt("id"),
                                    restaurantJson.getString("nombre"),
                                    restaurantJson.getString("direccion"),
                                    restaurantJson.getString("tipo_comida"),
                                    (float) restaurantJson.optDouble("calificacion", 0),
                                    foto,
                                    restaurantJson.getDouble("latitud"),
                                    restaurantJson.getDouble("longitud"));
                            restaurantList.add(restaurant);
                        }
                        adapter = new RestauranteAdapter(SearchResultsActivity.this, restaurantList);
                        recyclerView.setAdapter(adapter);
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error al procesar respuesta del servidor", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            Log.e("Volley", "Error: " + error.getMessage());
            Toast.makeText(this, "Error en la solicitud: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        });

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }

    private void obtenerUbicacionYDatos() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                double lat = location.getLatitude();
                double lon = location.getLongitude();
                int idUsuario = archivo.getInt("id_usuario", -1);

                if (idUsuario != -1 && searchTerm != null && !searchTerm.isEmpty()) {
                    searchRestaurants(lat, lon, idUsuario);
                } else {
                    Toast.makeText(this, "Datos de búsqueda incompletos", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Ubicación no disponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op1) {
            startActivity(new Intent(this, MainActivity.class));
        }
        if (item.getItemId() == R.id.op2) {
            startActivity(new Intent(this, Reservas.class));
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
