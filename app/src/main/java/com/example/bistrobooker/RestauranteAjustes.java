package com.example.bistrobooker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class RestauranteAjustes extends AppCompatActivity {

    private EditText etNombre, etTipoComida, etDescripcion, etDireccion;
    private Button btnGuardar, btnEliminar;
    private SharedPreferences sharedPreferences;

    Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurante_ajustes);

        etNombre = findViewById(R.id.etNombre);
        etTipoComida = findViewById(R.id.etTipoComida);
        etDescripcion = findViewById(R.id.etDescripcion);
        etDireccion = findViewById(R.id.etDireccion);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        sharedPreferences = getSharedPreferences("sesion", Context.MODE_PRIVATE);
        int restauranteId = sharedPreferences.getInt("id_restaurante", -1);

        // Cargar datos actuales del restaurante
        cargarDatosRestaurante(restauranteId);

        // Guardar cambios
        btnGuardar.setOnClickListener(v -> actualizarRestaurante());

        // Eliminar restaurante
        btnEliminar.setOnClickListener(v ->{
            new android.app.AlertDialog.Builder(RestauranteAjustes.this)
                    .setTitle("Confirmar eliminación")
                    .setMessage("¿Estás seguro de que deseas eliminar este Restaurante?")
                    .setPositiveButton("Sí", (dialog, which) -> eliminarRestaurante())
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void cargarDatosRestaurante(int restauranteId) {
        String url = "http://192.168.152.240/Proyecto_movil/restaurante_dashboard.php?restaurante_id=" + restauranteId;

        JsonObjectRequest peticion = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject rest = response.getJSONObject("restaurante");
                        etNombre.setText(rest.getString("nombre"));
                        etTipoComida.setText(rest.getString("tipo_comida"));
                        etDescripcion.setText(rest.getString("descripcion"));
                        etDireccion.setText(rest.getString("direccion"));
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error al procesar datos", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error al cargar datos del restaurante", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(peticion);
    }

    private void actualizarRestaurante() {
        String nombre = etNombre.getText().toString();
        String tipoComida = etTipoComida.getText().toString();
        String descripcion = etDescripcion.getText().toString();
        String direccion = etDireccion.getText().toString();

        int restauranteId = sharedPreferences.getInt("id_restaurante", -1);

        String url = "http://192.168.152.240/Proyecto_movil/actualizar_restaurante.php";
        JSONObject parametros = new JSONObject();
        try {
            parametros.put("restaurante_id", restauranteId);
            parametros.put("nombre", nombre);
            parametros.put("tipo_comida", tipoComida);
            parametros.put("descripcion", descripcion);
            parametros.put("direccion", direccion);

            Log.d("REPORTE", "URL: " + url);
            Log.d("REPORTE", "Datos enviados: " + parametros.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, parametros,
                response -> {
                Toast.makeText(this, "Restaurante actualizado correctamente", Toast.LENGTH_SHORT).show();
                Log.d("REPORTE", "Respuesta del servidor: " + response.toString());
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                    Log.e("REPORTE", "Error en la petición: " + error.toString());
                });

        queue.add(request);
    }

    private void eliminarRestaurante() {

        int restauranteId = sharedPreferences.getInt("id_restaurante", -1);

        String url = "http://192.168.152.240/Proyecto_movil/eliminar_restaurante.php";

        JSONObject parametros = new JSONObject();

        try {
            parametros.put("restaurante_id", restauranteId);
            parametros.put("restaurante_id", restauranteId);
            Log.d("REPORTE", "URL: " + url);
            Log.d("REPORTE", "Datos enviados: " + parametros.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, parametros,
                response -> {
                    Toast.makeText(this, "Restaurante eliminado correctamente", Toast.LENGTH_SHORT).show();
                    Log.d("REPORTE", "Respuesta del servidor: " + response.toString());
                    finish(); // Cierra esta actividad
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                    Log.e("REPORTE", "Error en la petición: " + error.toString());
                });

        queue.add(request);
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
            Toast.makeText(this, "Ya estás aquí", Toast.LENGTH_LONG).show();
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
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.remove("id_restaurante");
            editor.remove("codigo_unico");
            editor.apply();
            startActivity(new Intent(this, InicioSesion.class));
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}
