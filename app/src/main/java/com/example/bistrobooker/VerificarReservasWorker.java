package com.example.bistrobooker;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class VerificarReservasWorker extends Worker {

    SharedPreferences archivo;

    private static final String CHANNEL_ID = "reservas_channel";

    public VerificarReservasWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @Override
    public Result doWork() {

        archivo = getApplicationContext().getSharedPreferences("sesion", Context.MODE_PRIVATE);
        String rol = archivo.getString("rol", "");

        try {
            int usuarioId = getInputData().getInt("usuario_id", -1);
            if (usuarioId != -1 && rol.equals("usuario")) {
                verificarReservasProximas(usuarioId);
            }
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.failure();
        }
    }

    private void verificarReservasProximas(int usuarioId) {

        try {
            String reservasUrlString = "http://192.168.152.240/Proyecto_movil/reservas_confirmadas.php?usuario_id=" + usuarioId;
            URL reservasUrl = new URL(reservasUrlString);
            HttpURLConnection reservasConn = (HttpURLConnection) reservasUrl.openConnection();
            reservasConn.setRequestMethod("GET");

            // Leer la respuesta del servidor
            BufferedReader reservasReader = new BufferedReader(new InputStreamReader(reservasConn.getInputStream()));
            StringBuilder reservasResult = new StringBuilder();
            String line;
            while ((line = reservasReader.readLine()) != null) {
                reservasResult.append(line);
            }
            reservasReader.close();

            // Parseo de la respuesta JSON
            JSONObject reservasJson = new JSONObject(reservasResult.toString());

            if (reservasJson.getString("status").equals("success")) {
                JSONArray reservasArray = reservasJson.getJSONArray("reservas");
                for (int i = 0; i < reservasArray.length(); i++) {
                    JSONObject reserva = reservasArray.getJSONObject(i);
                    String fecha = reserva.getString("fecha");
                    String hora = reserva.getString("hora");
                    String mensaje = "Tienes una reserva próxima a las " + hora + " en el restaurante " + reserva.getString("nombre");

                    // Enviar la notificación
                    mostrarNotificacion(mensaje);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void mostrarNotificacion(String mensaje) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Próxima Reserva")
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager notificationManager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(1, builder.build());
    }
    private void crearCanalNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Reservas",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager notificationManager = getApplicationContext().getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
