package com.example.bistrobooker;

import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Pago extends AppCompatActivity {

    TextView infoRestaurante, infoFecha, infoHora, infoMonto;
    String restaurante, fecha, hora;
    int reservaId;
    double monto = 1.00; // Monto fijo
    Button payPalButton,cancelarReservaButton;

    String accessToken = ""; // Guardar access token globalmente

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pago);

        // Inicializar componentes de la UI
        infoRestaurante = findViewById(R.id.info_restaurante);
        infoFecha = findViewById(R.id.info_fecha);
        infoHora = findViewById(R.id.info_hora);
        infoMonto = findViewById(R.id.info_monto);
        payPalButton = findViewById(R.id.paypalButton);

        cancelarReservaButton = findViewById(R.id.cancelarReservaButton);
        cancelarReservaButton.setOnClickListener(view -> cancelarReserva());

        // Recibir datos de la reserva desde el Intent
        Intent intent = getIntent();
        reservaId = intent.getIntExtra("reserva_id", -1);

        // Obtener Access Token y después la reserva
        obtenerAccessToken();

        // Configurar botón
        payPalButton.setOnClickListener(view -> crearPagoPayPal());
    }

    private void obtenerAccessToken() {
        new AsyncTask<Void, Void, String>() {
            @Override
            protected String doInBackground(Void... voids) {
                try {
                    URL url = new URL("http://192.168.152.240/Proyecto_movil/get_access_token.php");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");

                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    return response.toString();
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            }

            @Override
            protected void onPostExecute(String result) {
                if (result != null) {
                    try {
                        JSONObject json = new JSONObject(result);
                        if (json.has("access_token")) {
                            accessToken = json.getString("access_token");
                            obtenerReserva();
                        } else {
                            Toast.makeText(Pago.this, "Error al obtener token", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(Pago.this, "Error al procesar token", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Pago.this, "Error en conexión", Toast.LENGTH_SHORT).show();
                }
            }
        }.execute();
    }

    private void obtenerReserva() {
        new AsyncTask<Void, Void, String>() {
            @Override
            protected String doInBackground(Void... voids) {
                try {
                    String urlStr = "http://192.168.152.240/Proyecto_movil/get_reservas.php?reserva_id=" + reservaId;
                    Log.d("DEBUG_PAGO", "URL obtenerReserva: " + urlStr); // <-- LOG de URL

                    URL url = new URL(urlStr);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");

                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    Log.d("DEBUG_PAGO", "Respuesta obtenerReserva: " + response.toString()); // <-- LOG de RESPUESTA

                    return response.toString();
                } catch (Exception e) {
                    e.printStackTrace();
                    Log.e("DEBUG_PAGO", "Error en obtenerReserva: " + e.getMessage()); // <-- LOG de ERROR
                    return null;
                }
            }

            @Override
            protected void onPostExecute(String result) {
                // Tu mismo código
                if (result != null) {
                    try {
                        JSONObject json = new JSONObject(result);
                        if (json.has("status") && json.getString("status").equals("success")){
                            JSONObject reservaJson = json.getJSONObject("reserva");
                            restaurante = reservaJson.getString("restaurante");
                            fecha = reservaJson.getString("fecha");
                            hora = reservaJson.getString("hora");

                            infoRestaurante.setText("Restaurante: " + restaurante);
                            infoFecha.setText("Fecha: " + fecha);
                            infoHora.setText("Hora: " + hora);
                            infoMonto.setText(String.format("Monto: $%.2f MXN", monto));
                        } else {
                            Toast.makeText(Pago.this, "No se encontró la reserva", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(Pago.this, "Error al procesar reserva", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Pago.this, "Error en conexión", Toast.LENGTH_SHORT).show();
                }
            }
        }.execute();
    }


    private void crearPagoPayPal() {
        new AsyncTask<Void, Void, String>() {
            @Override
            protected String doInBackground(Void... voids) {
                try {
                    // Construir la URL con los parámetros necesarios
                    String urlStr = "http://192.168.152.240/Proyecto_movil/crear_pago_paypal.php?reserva_id=" + reservaId + "&access_token=" + accessToken + "&restaurante=" + restaurante + "&monto=" + monto;
                    Log.d("DEBUG_PAGO", "URL crearPagoPayPal: " + urlStr); // Log de URL

                    // Realizar la solicitud HTTP
                    URL url = new URL(urlStr);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");

                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    Log.d("DEBUG_PAGO", "Respuesta crearPagoPayPal: " + response.toString()); // Log de respuesta

                    return response.toString();
                } catch (Exception e) {
                    e.printStackTrace();
                    Log.e("DEBUG_PAGO", "Error en crearPagoPayPal: " + e.getMessage()); // Log de error
                    return null;
                }
            }

            @Override
            protected void onPostExecute(String result) {
                if (result != null) {
                    try {
                        JSONObject json = new JSONObject(result);

                        // Verificar si la respuesta contiene la URL de aprobación
                        if (json.has("approval_url")) {
                            String approvalUrl = json.getString("approval_url");

                            if (approvalUrl != null && !approvalUrl.isEmpty()) {
                                // Redirigir al usuario al navegador para pagar en PayPal
                                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(approvalUrl));
                                startActivity(browserIntent);
                            } else {
                                Toast.makeText(Pago.this, "URL de aprobación vacía", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(Pago.this, "No se pudo obtener la URL de aprobación", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(Pago.this, "Error al procesar la respuesta de PayPal", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Pago.this, "Error en conexión", Toast.LENGTH_SHORT).show();
                }
            }
        }.execute();
    }

    private void cancelarReserva() {
        new Thread(() -> {
            try {
                String urlStr = "http://192.168.152.240/Proyecto_movil/cancelar_reserva.php?reserva_id=" + reservaId;

                Log.d("DEBUG_CANCELAR", "URL cancelarReserva: " + urlStr); // <-- Agregado el log

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                runOnUiThread(() -> {
                    if (json.has("status") && json.optString("status").equals("success")) {
                        Toast.makeText(Pago.this, "Reserva cancelada con éxito", Toast.LENGTH_SHORT).show();
                        finish(); // Cierra la actividad
                    } else {
                        Toast.makeText(Pago.this, "Error al cancelar la reserva", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(Pago.this, "Error en conexión al cancelar", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }



}
