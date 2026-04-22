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
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import global.info;
import pojo.Restaurante;

public class InicioSesion extends AppCompatActivity {

    Button Ingresar, Nuevo;
    EditText User, Password;
    SharedPreferences archivo;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;

    Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio);
        User = findViewById(R.id.user);
        Password = findViewById(R.id.contra);
        Ingresar = findViewById(R.id.ingre);
        Nuevo = findViewById(R.id.Nuev);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        Ingresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickIngr();
            }
        });

        Nuevo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickNew();
            }
        });

        if (archivo.contains("id_usuario") && "Usuario".equals(archivo.getString("rol", ""))) {
            Intent ini = new Intent(this, MainActivity.class);
            startActivity(ini);
            finish();
        }

        if (archivo.contains("id_restaurante") && "estado".equals(archivo.getString("Aprobado", ""))) {
            Intent ini = new Intent(this, RestauranteActivity.class);
            startActivity(ini);
            finish();
        }

        if (archivo.contains("id_usuario") && "Mesero".equals(archivo.getString("rol", ""))) {
            Intent ini = new Intent(this, MeseroActivity.class);
            startActivity(ini);
            finish();
        }

        if (archivo.contains("id_usuario") && "Administrador".equals(archivo.getString("rol", ""))) {
            Intent ini = new Intent(this, SolicitudesActivity.class);
            startActivity(ini);
            finish();
        }
    }

    private void onClickNew() {
        Intent i = new Intent(InicioSesion.this, NewUser.class);
        startActivity(i);
    }

    private void onClickIngr() {

        String usuario = User.getText().toString().trim();
        String contrasena = Password.getText().toString().trim();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "Todos los campos deben estar llenos", Toast.LENGTH_LONG).show();
            return;
        }
        String url = "http://192.168.152.240/Proyecto_movil/ingreso.php?usr=" +
                User.getText().toString() +
                "&pass=" +
                Password.getText().toString();

        Log.d("LOGIN_URL", url);

        JsonObjectRequest peti = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d("LOGIN_RESPONSE", response.toString());
                try {
                    int idUsuario = response.optInt("id", -1);
                    if (idUsuario != -1) {
                        SharedPreferences.Editor editor = archivo.edit();
                        editor.putInt("id_usuario", response.getInt("id"));
                        editor.putString("rol", response.getString("rol"));
                        editor.apply();


                        String rol = response.getString("rol");

                        if (rol.equals("Usuario")) {
                            obtenerUbicacionYDatos();
                        } else if (rol.equals("Mesero")) {
                            Intent intent = new Intent(InicioSesion.this, MeseroActivity.class);
                            startActivity(intent);
                            finish();
                            Toast.makeText(InicioSesion.this, "Bienvenido", Toast.LENGTH_LONG).show();
                        } else if (rol.equals("Administrador")) {
                            Intent intent = new Intent(InicioSesion.this, SolicitudesActivity.class);
                            startActivity(intent);
                            finish();
                            Toast.makeText(InicioSesion.this, "Bienvenido", Toast.LENGTH_LONG).show();
                        }else if (rol.equals("Restaurante")) {
                            String url = "http://192.168.152.240/Proyecto_movil/ingresoRestaurante.php?usr=" +
                                    User.getText().toString() +
                                    "&pass=" +
                                    Password.getText().toString();

                            Log.d("LOGIN_URL", url);

                            JsonObjectRequest peti = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
                                @Override
                                public void onResponse(JSONObject response) {
                                    Log.d("LOGIN_RESPONSE", response.toString());
                                    try {
                                        if (response.getInt("id") != -1) {
                                            SharedPreferences.Editor editor = archivo.edit();
                                            editor.putInt("id_restaurante", response.getInt("id"));
                                            editor.putString("codigo_unico", response.getString("codigo_unico"));
                                            editor.putString("estado", response.getString("estado"));
                                            editor.apply();

                                            String estado = response.getString("estado");
                                            String tiempo = response.getString("tiempo_estimado");

                                            if(estado.equals("Pendiente")){
                                                Intent intent = new Intent(InicioSesion.this, Pendiente.class);
                                                startActivity(intent);
                                                finish();
                                            }else if(estado.equals("Aprobado") && tiempo.equals("0")){
                                                Intent intent = new Intent(InicioSesion.this, RegisterRestaurantFase2.class);
                                                startActivity(intent);
                                                finish();
                                            }else if(estado.equals("Aprobado")) {
                                                Intent intent = new Intent(InicioSesion.this, RestauranteActivity.class);
                                                startActivity(intent);
                                                finish();
                                                Toast.makeText(InicioSesion.this, "Bienvenido", Toast.LENGTH_LONG).show();
                                            }
                                        } else {
                                            User.setText("");
                                            Password.setText("");
                                            Toast.makeText(InicioSesion.this, "Contraseña o usuario incorrectos", Toast.LENGTH_LONG).show();
                                        }
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    Log.d("yo", error.getMessage());
                                }
                            });

                            RequestQueue LanzarPeticion = Volley.newRequestQueue(InicioSesion.this);
                            LanzarPeticion.add(peti);
                        }
                    }else {
                            User.setText("");
                            Password.setText("");
                            Toast.makeText(InicioSesion.this, "Contraseña o usuario incorrectos", Toast.LENGTH_LONG).show();
                        }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("yo", error.getMessage());
            }
        });

        RequestQueue LanzarPeticion = Volley.newRequestQueue(this);
        LanzarPeticion.add(peti);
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

                cargarDatosIniciales(lat, lon, idUsuario);
            } else {
                Toast.makeText(this, "Ubicación no disponible", Toast.LENGTH_SHORT).show();
                // Si no hay ubicación, igual puedes seguir
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void cargarDatosIniciales(double lat, double lon, int idUsuario) {
        Thread thread = new Thread(() -> {
            try {
                String urlString = "http://192.168.152.240/Proyecto_movil/get_restaurantes.php"
                        + "?lat=" + lat
                        + "&lon=" + lon
                        + "&id_usuario=" + idUsuario;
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

                Log.d("JSONResponse", result.toString());

                JSONObject jsonObject = new JSONObject(result.toString());

                info.listaBusqueda.clear();
                info.listaPreferencias.clear();
                info.listaProximidad.clear();

                JSONArray busqueda = jsonObject.getJSONArray("busqueda");
                for (int i = 0; i < busqueda.length(); i++) {
                    info.listaBusqueda.add(parsearRestaurante(busqueda.getJSONObject(i)));
                }

                JSONArray preferencias = jsonObject.getJSONArray("preferencias");
                for (int i = 0; i < preferencias.length(); i++) {
                    info.listaPreferencias.add(parsearRestaurante(preferencias.getJSONObject(i)));
                }

                JSONArray proximidad = jsonObject.getJSONArray("proximidad");
                for (int i = 0; i < proximidad.length(); i++) {
                    info.listaProximidad.add(parsearRestaurante(proximidad.getJSONObject(i)));
                }

                runOnUiThread(() -> {
                    // Una vez cargado todo, vamos al MainActivity
                    Intent intent = new Intent(this, MainActivity.class);
                    startActivity(intent);
                    finish();
                });

            } catch (Exception e) {
                Log.e("ERROR_HTTP", e.getMessage(), e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error cargando datos", Toast.LENGTH_SHORT).show();
                    // En caso de error igual avanza
                    Intent intent = new Intent(this, MainActivity.class);
                    startActivity(intent);
                    finish();
                });
            }
        });

        thread.start();
    }

    private Restaurante parsearRestaurante(JSONObject r) throws Exception {
        String latString = r.getString("latitud");
        String lonString = r.getString("longitud");

        double lat = Double.parseDouble(latString);
        double lon = Double.parseDouble(lonString);

        String foto = r.getString("fotos").split(",")[0];
        foto = "http://192.168.152.240/Proyecto/" + foto;

        return new Restaurante(
                r.getInt("id"),
                r.getString("nombre"),
                r.getString("direccion"),
                r.getString("tipo_comida"),
                r.getDouble("calificacion"),
                foto,
                lat,
                lon
        );
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_ini, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op6) {
            Toast.makeText(this, "Ya estás aquí", Toast.LENGTH_LONG).show();
        }
        if (item.getItemId() == R.id.op5) {
            startActivity(new Intent(this, InicioRestaurante.class));
        }
        return super.onOptionsItemSelected(item);
    }
}
