package com.example.bistrobooker;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class Reservar extends AppCompatActivity {

    Button reservar, volver;
    EditText fech, hora;
    TextView avisos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservar); // <- Primero el setContentView

        fech = findViewById(R.id.fech);
        hora = findViewById(R.id.hor);
        avisos = findViewById(R.id.avi);
        reservar = findViewById(R.id.reservar);
        volver = findViewById(R.id.btVolver);

        reservar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                reservOnClick();
            }
        });

        fech.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                seleccionarFecha();
            }
        });

        hora.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                seleccionarHora();
            }
        });

        volver.setOnClickListener(view -> {
            onBackPressed();
        });
    }

    private void reservOnClick() {
        String fecha = fech.getText().toString();
        String horaReserva = hora.getText().toString();
        int restauranteId = getIntent().getIntExtra("restaurante_id", -1);

        // Obtener el usuario_id desde SharedPreferences
        SharedPreferences prefs = getSharedPreferences("sesion", MODE_PRIVATE);
        int usuarioId = prefs.getInt("id_usuario", -1);

        if (fecha.isEmpty() || horaReserva.isEmpty() || restauranteId == -1 || usuarioId == -1) {
            avisos.setText("Por favor completa todos los campos.");
            return;
        }

        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    java.net.URL url = new java.net.URL("http://192.168.152.240/Proyecto_movil/reservar.php");
                    java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setDoOutput(true);
                    conn.setDoInput(true);
                    conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                    String params = "fecha=" + java.net.URLEncoder.encode(fecha, "UTF-8") +
                            "&hora=" + java.net.URLEncoder.encode(horaReserva, "UTF-8") +
                            "&restaurante_id=" + restauranteId +
                            "&usuario_id=" + usuarioId;

                    // Log el URL y parámetros que se mandan
                    android.util.Log.d("Reservar", "URL: " + url.toString());
                    android.util.Log.d("Reservar", "Params: " + params);

                    java.io.OutputStream os = conn.getOutputStream();
                    os.write(params.getBytes());
                    os.flush();
                    os.close();

                    int responseCode = conn.getResponseCode();
                    if (responseCode == java.net.HttpURLConnection.HTTP_OK) {
                        java.io.InputStream is = conn.getInputStream();
                        java.util.Scanner s = new java.util.Scanner(is).useDelimiter("\\A");
                        final String response = s.hasNext() ? s.next() : "";

                        android.util.Log.d("Reservar", "Respuesta del servidor: " + response);

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    org.json.JSONObject json = new org.json.JSONObject(response);
                                    String status = json.getString("status");
                                    String message = json.getString("message");

                                    if (status.equals("success")) {
                                        int reservaId = json.getInt("reserva_id");
                                        // Lanzar pantalla de pago
                                        Intent intent = new Intent(Reservar.this, Pago.class);
                                        intent.putExtra("reserva_id", reservaId);
                                        startActivity(intent);
                                        finish();
                                    }

                                    // Mostrar mensaje en pantalla siempre
                                    avisos.setText(message);

                                } catch (Exception e) {
                                    avisos.setText("Error al procesar respuesta.");
                                    android.util.Log.e("Reservar", "Error procesando la respuesta: ", e);
                                }
                            }
                        });

                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                avisos.setText("Error de conexión. Código: " + responseCode);
                            }
                        });
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            avisos.setText("Error: " + e.getMessage());
                            android.util.Log.e("Reservar", "Error en la conexión: ", e);
                        }
                    });
                }
            }
        });
        thread.start();
    }


    private void seleccionarHora() {
        Calendar actual = Calendar.getInstance();
        int horaActual = actual.get(Calendar.HOUR_OF_DAY);
        int minutoActual = actual.get(Calendar.MINUTE);

        TimePickerDialog tpd = new TimePickerDialog(this, new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker timePicker, int horaDia, int minutos) {
                // Actualizar el EditText con la hora seleccionada
                hora.setText(String.format("%02d:%02d", horaDia, minutos));
            }
        }, horaActual, minutoActual, true);

        tpd.show();
    }

    private void seleccionarFecha() {
        Calendar actual = Calendar.getInstance();
        int diaActual = actual.get(Calendar.DAY_OF_MONTH);
        int mesActual = actual.get(Calendar.MONTH);
        int anoActual = actual.get(Calendar.YEAR);

        DatePickerDialog dpd = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int dayOfMonth) {
                // Actualizar el EditText con la fecha seleccionada
                fech.setText(String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth));
            }
        }, anoActual, mesActual, diaActual);

        dpd.show();
    }
}
