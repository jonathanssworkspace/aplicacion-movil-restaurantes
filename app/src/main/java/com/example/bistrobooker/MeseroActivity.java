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

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class MeseroActivity extends AppCompatActivity {

    EditText editCodigoReserva;
    Button btnConfirmar;

    Toolbar toolbar;
    SharedPreferences archivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mesero);

        editCodigoReserva = findViewById(R.id.editCodigoReserva);
        btnConfirmar = findViewById(R.id.btnConfirmarReserva);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

        btnConfirmar.setOnClickListener(v -> {
            String codigo = editCodigoReserva.getText().toString().trim();
            if (!codigo.isEmpty()) {
                confirmarReserva(codigo);
            } else {
                Toast.makeText(this, "Por favor ingresa el código", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmarReserva(String codigoReserva) {
        new Thread(() -> {
            try {
                SharedPreferences prefs = getSharedPreferences("sesion", MODE_PRIVATE);
                int meseroId = prefs.getInt("id_usuario", -1);

                URL url = new URL("http://192.168.152.240/Proyecto_movil/mesero_confirmar.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setDoOutput(true);



                String datos = "codigo_reserva=" + codigoReserva + "&usuario_id=" + meseroId;
                Log.d("MeseroRequest", "Enviando datos: " + datos);

                OutputStream os = conn.getOutputStream();
                os.write(datos.getBytes());
                os.flush();
                os.close();

                Scanner sc = new Scanner(conn.getInputStream());
                StringBuilder result = new StringBuilder();
                while (sc.hasNext()) result.append(sc.nextLine());

                String respuesta = result.toString();
                Log.d("MeseroResponse", "Respuesta del servidor: " + respuesta);

                runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(result.toString());
                        Toast.makeText(this, obj.getString("mensaje"), Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(this, "Error de formato de respuesta", Toast.LENGTH_LONG).show();
                    }
                });

                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error en la conexión", Toast.LENGTH_LONG).show());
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
        if (item.getItemId() == R.id.op1) {
            startActivity(new Intent(this, ReservasM.class));
        }
        if (item.getItemId() == R.id.op2) {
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
