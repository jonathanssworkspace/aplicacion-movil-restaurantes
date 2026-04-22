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


public class InicioRestaurante extends AppCompatActivity {

    Button Ingresar, Nuevo;
    EditText User, Password;
    SharedPreferences archivo;

    Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio_restaurante);
        User = findViewById(R.id.user);
        Password = findViewById(R.id.contra);
        Ingresar = findViewById(R.id.ingre);
        Nuevo = findViewById(R.id.Nuev);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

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
    }

    private void onClickNew() {
        Intent i = new Intent(InicioRestaurante.this, RegisterRestaurantActivity.class);
        startActivity(i);
    }

    private void onClickIngr() {

        String usuario = User.getText().toString().trim();
        String contrasena = Password.getText().toString().trim();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "Todos los campos deben estar llenos", Toast.LENGTH_LONG).show();
            return;
        }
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
                        if(estado.equals("Pendiente")){
                            Intent intent = new Intent(InicioRestaurante.this, RegisterRestaurantFase2.class);
                            startActivity(intent);
                            finish();
                        }
                        if(estado.equals("Aprobado")) {
                            Intent intent = new Intent(InicioRestaurante.this, RestauranteActivity.class);
                            startActivity(intent);
                            finish();
                            Toast.makeText(InicioRestaurante.this, "Bienvenido", Toast.LENGTH_LONG).show();
                        }
                        } else {
                            User.setText("");
                            Password.setText("");
                            Toast.makeText(InicioRestaurante.this, "Contraseña o usuario incorrectos", Toast.LENGTH_LONG).show();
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_ini, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op5) {
            Toast.makeText(this, "Ya estás aquí", Toast.LENGTH_LONG).show();
        }
        if (item.getItemId() == R.id.op6) {
            startActivity(new Intent(this, InicioSesion.class));
        }
        return super.onOptionsItemSelected(item);
    }
}
