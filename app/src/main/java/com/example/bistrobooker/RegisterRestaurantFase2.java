package com.example.bistrobooker;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public class RegisterRestaurantFase2 extends AppCompatActivity {

    private EditText tiempoEstimado, numeroMesas, capacidadMesa, citasTotales;
    private TextView horaApertura, horaCierre;
    private Spinner tipoComida, tipoHorario;
    private Button btnSeleccionarFotos, btnRegistrar;
    private ArrayList<Uri> imagenesSeleccionadas = new ArrayList<>();

    private static final int PICK_IMAGES_REQUEST = 1;

    private static final String TAG = "RegistroFase2";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_restaurant_fase2);

        tiempoEstimado = findViewById(R.id.input_tiempo_estimado);
        numeroMesas = findViewById(R.id.input_numero_mesas);
        capacidadMesa = findViewById(R.id.input_capacidad_mesa);
        citasTotales = findViewById(R.id.input_citas_totales);

        horaApertura = findViewById(R.id.text_hora_apertura);
        horaCierre = findViewById(R.id.text_hora_cierre);

        tipoComida = findViewById(R.id.spinner_tipo_comida);
        tipoHorario = findViewById(R.id.spinner_tipo_horario);

        btnSeleccionarFotos = findViewById(R.id.btn_seleccionar_fotos);
        btnRegistrar = findViewById(R.id.btn_registrar);

        horaApertura.setOnClickListener(v -> mostrarTimePicker(horaApertura));
        horaCierre.setOnClickListener(v -> mostrarTimePicker(horaCierre));

        btnSeleccionarFotos.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            intent.setType("image/*");
            startActivityForResult(Intent.createChooser(intent, "Seleccionar fotos"), PICK_IMAGES_REQUEST);
        });

        btnRegistrar.setOnClickListener(v -> subirDatosAlServidor());
    }

    private void mostrarTimePicker(TextView target) {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);
        new TimePickerDialog(this, (view, hourOfDay, minute1) ->
                target.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute1)), hour, minute, true).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGES_REQUEST && resultCode == RESULT_OK && data != null) {
            imagenesSeleccionadas.clear();
            if (data.getClipData() != null) {
                for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                    imagenesSeleccionadas.add(data.getClipData().getItemAt(i).getUri());
                }
            } else if (data.getData() != null) {
                imagenesSeleccionadas.add(data.getData());
            }
            Toast.makeText(this, imagenesSeleccionadas.size() + " imagen(es) seleccionadas", Toast.LENGTH_SHORT).show();
        }
    }

    private void subirDatosAlServidor() {

        if (tiempoEstimado.getText().toString().trim().isEmpty() ||
                numeroMesas.getText().toString().trim().isEmpty() ||
                capacidadMesa.getText().toString().trim().isEmpty() ||
                citasTotales.getText().toString().trim().isEmpty() ||
                horaApertura.getText().toString().trim().isEmpty() ||
                horaCierre.getText().toString().trim().isEmpty() ||
                tipoComida.getSelectedItem() == null ||
                tipoHorario.getSelectedItem() == null) {

            runOnUiThread(() -> Toast.makeText(this, "Por favor complete todos los campos ", Toast.LENGTH_LONG).show());
            return;
        }else if (imagenesSeleccionadas.isEmpty()) {

            runOnUiThread(() -> Toast.makeText(this, "seleccione al menos una imagen", Toast.LENGTH_LONG).show());
            return;
        }
        new Thread(() -> {
            try {
                String boundary = "===" + System.currentTimeMillis() + "===";
                String lineEnd = "\r\n";
                String twoHyphens = "--";
                URL url = new URL("http://192.168.152.240/Proyecto_movil/registro_fase2_restaurante.php");

                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setReadTimeout(10000);
                connection.setConnectTimeout(15000);
                connection.setRequestMethod("POST");
                connection.setDoInput(true);
                connection.setDoOutput(true);
                connection.setUseCaches(false);
                connection.setRequestProperty("Connection", "Keep-Alive");
                connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

                SharedPreferences sharedPreferences = getSharedPreferences("sesion", MODE_PRIVATE);
                int restauranteId = sharedPreferences.getInt("id_restaurante", -1);

                DataOutputStream request = new DataOutputStream(connection.getOutputStream());
                escribirCampo(request, boundary, "restaurante_id", String.valueOf(restauranteId));
                escribirCampo(request, boundary, "tiempo_estimado", tiempoEstimado.getText().toString());
                escribirCampo(request, boundary, "numero_mesas", numeroMesas.getText().toString());
                escribirCampo(request, boundary, "capacidad_mesa", capacidadMesa.getText().toString());
                escribirCampo(request, boundary, "citas_totales", citasTotales.getText().toString());
                escribirCampo(request, boundary, "horario_apertura", horaApertura.getText().toString());
                escribirCampo(request, boundary, "horario_cierre", horaCierre.getText().toString());
                escribirCampo(request, boundary, "tipo_comida", tipoComida.getSelectedItem().toString());
                escribirCampo(request, boundary, "tipo_horario_comida", tipoHorario.getSelectedItem().toString());

                for (int i = 0; i < imagenesSeleccionadas.size(); i++) {
                    Uri uri = imagenesSeleccionadas.get(i);
                    File file = FileUtils.createTempFileFromUri(RegisterRestaurantFase2.this, uri);
                    if (file != null && file.exists()) {
                        escribirArchivo(request, boundary, "fotos[]", file);
                    }
                }

                request.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);
                request.flush();
                request.close();

                int responseCode = connection.getResponseCode();
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine).append("\n");
                }
                in.close();
                String serverResponse = response.toString();

                Log.d(TAG, "Respuesta del servidor (" + responseCode + "): " + serverResponse);

                JSONObject jsonObject = new JSONObject(serverResponse);
                String status = jsonObject.getString("status");
                String mensaje = jsonObject.getString("mensaje");

                runOnUiThread(() -> {
                    if (!status.equals("error")) {
                        Toast.makeText(this, "Registro completado con éxito", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(this, InicioSesion.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Error: " + mensaje, Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void escribirCampo(DataOutputStream request, String boundary, String name, String value) throws Exception {
        String lineEnd = "\r\n";
        String twoHyphens = "--";
        Log.d(TAG, "Campo enviado: " + name + " = " + value);
        request.writeBytes(twoHyphens + boundary + lineEnd);
        request.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"" + lineEnd);
        request.writeBytes("Content-Type: text/plain; charset=UTF-8" + lineEnd);
        request.writeBytes(lineEnd);
        request.writeBytes(value + lineEnd);
    }

    private void escribirArchivo(DataOutputStream request, String boundary, String name, File file) throws Exception {
        String lineEnd = "\r\n";
        String twoHyphens = "--";
        Log.d(TAG, "Archivo enviado: " + file.getAbsolutePath());
        String fileName = file.getName();

        request.writeBytes(twoHyphens + boundary + lineEnd);
        request.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"; filename=\"" + fileName + "\"" + lineEnd);
        request.writeBytes("Content-Type: image/jpeg" + lineEnd);
        request.writeBytes("Content-Transfer-Encoding: binary" + lineEnd);
        request.writeBytes(lineEnd);

        FileInputStream inputStream = new FileInputStream(file);
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            request.write(buffer, 0, bytesRead);
        }
        inputStream.close();
        request.writeBytes(lineEnd);
    }
}
