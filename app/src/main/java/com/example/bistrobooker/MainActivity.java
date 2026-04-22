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
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

import adaptadores.RestauranteAdapter;
import global.info;
import pojo.Restaurante;

import android.os.Handler;
import android.os.Looper;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Data;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    Toolbar toolbar;
    SharedPreferences archivo;

    private EditText searchEditText;
    private Button searchButton;

    private RecyclerView recyclerBusqueda, recyclerPreferencias, recyclerProximidad;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;

    private static final int REQUEST_NOTIFICATION_PERMISSION = 2001;

    private void verificarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATION_PERMISSION);
            }
        }
    }

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable cargarDatosRunnable;
    private Timer timerReservas;

    private static final String CHANNEL_ID = "reservas_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerBusqueda = findViewById(R.id.recyclerBusqueda);
        recyclerPreferencias = findViewById(R.id.recyclerPreferencias);
        recyclerProximidad = findViewById(R.id.recyclerProximidad);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);

        searchButton.setOnClickListener(v -> {
            String searchTerm = searchEditText.getText().toString().trim();
            if (!searchTerm.isEmpty()) {
                // Llamar a la nueva actividad con el término de búsqueda
                Intent intent = new Intent(MainActivity.this, SearchResultsActivity.class);
                intent.putExtra("search_term", searchTerm);
                startActivity(intent);
            }
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);
        int usuarioId = archivo.getInt("id_usuario", -1);

        if (usuarioId != -1) {
            verificarAmonestaciones(usuarioId);
        } else {
            Toast.makeText(this, "Error: No se encontró el ID de usuario", Toast.LENGTH_SHORT).show();
        }

        verificarPermisoNotificaciones();
        setupRecyclerViews();
        obtenerUbicacionYDatos();
        iniciarTareaPeriodica();
        if (usuarioId != -1) {
            iniciarVerificacionReservasPeriodica(usuarioId);
        }
        crearCanalNotificacion();
    }

    private void iniciarTareaPeriodica() {
        cargarDatosRunnable = new Runnable() {
            @Override
            public void run() {
                obtenerUbicacionYDatos();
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


    private void mostrarNotificacion(String titulo, String mensaje) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(1, builder.build());
    }

    private void crearCanalNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Reservas",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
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
            }
        });
    }

    private void cargarDatosIniciales(double lat, double lon, int idUsuario) {
        new Thread(() -> {
            try {
                String urlString = "http://192.168.152.240/Proyecto_movil/get_restaurantes.php"
                        + "?lat=" + lat
                        + "&lon=" + lon
                        + "&id_usuario=" + idUsuario;
                Log.d("DEBUG_HTTP", "URL cargarDatosIniciales: " + urlString);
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

                Log.d("DEBUG_HTTP", "Respuesta cargarDatosIniciales: " + result.toString());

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
                    recyclerBusqueda.getAdapter().notifyDataSetChanged();
                    recyclerPreferencias.getAdapter().notifyDataSetChanged();
                    recyclerProximidad.getAdapter().notifyDataSetChanged();
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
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

    private void verificarAmonestaciones(int usuarioId) {
        new Thread(() -> {
            try {
                String urlString = "http://192.168.152.240/Proyecto_movil/amonestaciones.php?usuario_id=" + usuarioId;
                Log.d("DEBUG_HTTP", "URL verificarAmonestaciones: " + urlString);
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

                Log.d("DEBUG_HTTP", "Respuesta verificarAmonestaciones: " + result.toString());

                JSONObject response = new JSONObject(result.toString());

                if (response.has("message")) {
                    String message = response.getString("message");
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                    });
                }

                if (response.getString("status").equals("blocked")) {
                    runOnUiThread(() -> {
                        Intent intent = new Intent(MainActivity.this, Bloqueo.class);
                        startActivity(intent);
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error al verificar amonestaciones", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void setupRecyclerViews() {
        recyclerBusqueda.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerBusqueda.setAdapter(new RestauranteAdapter(this, info.listaBusqueda));

        recyclerPreferencias.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerPreferencias.setAdapter(new RestauranteAdapter(this, info.listaPreferencias));

        recyclerProximidad.setLayoutManager(new LinearLayoutManager(this));
        recyclerProximidad.setAdapter(new RestauranteAdapter(this, info.listaProximidad));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op1) {
            Toast.makeText(this, "Ya estás aquí", Toast.LENGTH_LONG).show();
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

    private void iniciarVerificacionReservasPeriodica(int usuarioId) {
        // Crear los datos que se pasan al Worker
        Data inputData = new Data.Builder()
                .putInt("usuario_id", usuarioId)
                .build();

        // Crear la tarea periódica
        PeriodicWorkRequest periodicWorkRequest = new PeriodicWorkRequest.Builder(VerificarReservasWorker.class, 15, TimeUnit.MINUTES)
                .setInputData(inputData)
                .build();

        // Enviar la tarea a WorkManager
        WorkManager.getInstance(this).enqueue(periodicWorkRequest);
    }
}

