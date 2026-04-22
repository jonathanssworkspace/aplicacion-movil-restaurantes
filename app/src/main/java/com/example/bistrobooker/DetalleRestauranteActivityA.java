package com.example.bistrobooker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.bistrobooker.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class DetalleRestauranteActivityA extends AppCompatActivity {

    Button btnVerDocumento, btnOtroDocumento, btnAprobar, btnRechazar;
    int restauranteId;
    String documentoUrl, otroDocumentoUrl;

    TextView tvNombre, tvDireccion, tvCorreo, tvDescripcion, tvTipoComida, tvComentarios;

    Toolbar toolbar;

    SharedPreferences archivo;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.detalle_restaurante);

        restauranteId = getIntent().getIntExtra("restaurante_id", -1);
        if (restauranteId == -1) {
            Toast.makeText(this, "ID inválido", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnVerDocumento = findViewById(R.id.btnVerDocumento);
        btnOtroDocumento = findViewById(R.id.btnOtroDocumento);
        btnAprobar = findViewById(R.id.btnAprobar);
        btnRechazar = findViewById(R.id.btnRechazar);

        tvNombre = findViewById(R.id.tvNombre);
        tvDireccion = findViewById(R.id.tvDireccion);
        tvCorreo = findViewById(R.id.tvCorreo);
        tvDescripcion = findViewById(R.id.tvDescripcion);
        tvTipoComida = findViewById(R.id.tvTipoComida);
        tvComentarios = findViewById(R.id.tvComentarios);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

        cargarDatos();

        btnAprobar.setOnClickListener(v -> procesarAccion("aprobar"));
        btnRechazar.setOnClickListener(v -> {
            // Mostrar diálogo para ingresar motivo de rechazo
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("Motivo del rechazo");

            final android.widget.EditText input = new android.widget.EditText(this);
            input.setHint("Escribe el motivo");
            builder.setView(input);

            builder.setPositiveButton("Enviar", (dialog, which) -> {
                String motivo = input.getText().toString().trim();
                if (!motivo.isEmpty()) {
                    procesarAccionE("rechazar", motivo);
                } else {
                    Toast.makeText(this, "Debe ingresar un motivo.", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());

            builder.show();
        });

        btnVerDocumento.setOnClickListener(v -> abrirDocumento(documentoUrl));
        btnOtroDocumento.setOnClickListener(v -> abrirDocumento(otroDocumentoUrl));
    }

    private void cargarDatos() {
        String url = "http://192.168.152.240/Proyecto_movil/ver_restaurante.php?restaurante_id=" + restauranteId;

        new Thread(() -> {
            try {
                URL direccion = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) direccion.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    response.append(linea);
                }
                reader.close();

                JSONObject obj = new JSONObject(response.toString());

                runOnUiThread(() -> {
                    try {
                        JSONArray documentosArray = obj.getJSONArray("documentos");

                        if (documentosArray.length() > 0) {
                            documentoUrl = documentosArray.getString(0);
                        }
                        if (documentosArray.length() > 1) {
                            otroDocumentoUrl = documentosArray.getString(1);
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error al cargar los datos", Toast.LENGTH_SHORT).show();
                    }

                    tvNombre.setText(obj.optString("nombre", "N/A"));
                    tvDireccion.setText("Dirección: " + obj.optString("direccion", "N/A"));
                    tvCorreo.setText("Correo: " + obj.optString("correo", "N/A"));
                    tvDescripcion.setText("Descripción: " + obj.optString("descripcion", "N/A"));
                    tvTipoComida.setText("Tipo de comida: " + obj.optString("tipo_comida", "N/A"));
                    tvComentarios.setText("Comentarios: " + obj.optString("comentarios", "N/A"));
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void procesarAccion(String accion) {
        String url = "http://192.168.152.240/Proyecto_movil/ver_restaurante.php?restaurante_id=" + restauranteId + "&accion=" + accion;

        new Thread(() -> {
            try {
                URL direccion = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) direccion.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    response.append(linea);
                }
                reader.close();

                JSONObject resp = new JSONObject(response.toString());

                runOnUiThread(() -> {
                    if (resp.has("success")) {
                        Toast.makeText(this, resp.optString("success"), Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(this, resp.optString("error", "Error desconocido"), Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error al procesar: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void procesarAccionE(String accion, String motivo) {
        String url = "http://192.168.152.240/Proyecto_movil/ver_restaurante.php?restaurante_id=" + restauranteId + "&accion=" + accion + "&motivo=" + motivo;

        new Thread(() -> {
            try {
                URL direccion = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) direccion.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    response.append(linea);
                }
                reader.close();

                JSONObject resp = new JSONObject(response.toString());

                runOnUiThread(() -> {
                    if (resp.has("success")) {
                        Toast.makeText(this, resp.optString("success"), Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(this, resp.optString("error", "Error desconocido"), Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error al procesar: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void abrirDocumento(String urlDocumento) {
        // Verifica si la URL no es nula o vacía antes de intentar abrir el documento
        if (urlDocumento != null && !urlDocumento.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(urlDocumento));
            startActivity(intent);
        } else {
            Toast.makeText(this, "URL del documento no disponible", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.op1) {
            startActivity(new Intent(this, SolicitudesActivity.class));
        }
        if (item.getItemId() == R.id.op2) {
            startActivity(new Intent(this, ReportedCommentsActivity.class));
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
