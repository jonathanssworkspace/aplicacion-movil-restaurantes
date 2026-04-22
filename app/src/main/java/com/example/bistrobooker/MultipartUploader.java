package com.example.bistrobooker;

import android.util.Log;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class MultipartUploader {

    public static void uploadFiles(String requestURL, List<File> files, String restaurantId) throws IOException {
        String boundary = "===" + System.currentTimeMillis() + "===";
        String LINE_FEED = "\r\n";

        URL url = new URL(requestURL);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setUseCaches(false);
        connection.setDoOutput(true);
        connection.setDoInput(true);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

        DataOutputStream request = new DataOutputStream(connection.getOutputStream());

        // Parámetro adicional: id_restaurante
        request.writeBytes("--" + boundary + LINE_FEED);
        request.writeBytes("Content-Disposition: form-data; name=\"id_restaurante\"" + LINE_FEED);
        request.writeBytes("Content-Type: text/plain; charset=UTF-8" + LINE_FEED);
        request.writeBytes(LINE_FEED);
        request.writeBytes(restaurantId + LINE_FEED);

        // Archivos
        for (int i = 0; i < files.size(); i++) {
            File file = files.get(i);
            String fieldName = "foto" + (i + 1);

            request.writeBytes("--" + boundary + LINE_FEED);
            request.writeBytes("Content-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"" + file.getName() + "\"" + LINE_FEED);
            request.writeBytes("Content-Type: image/jpeg" + LINE_FEED);
            request.writeBytes(LINE_FEED);

            FileInputStream inputStream = new FileInputStream(file);
            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                request.write(buffer, 0, bytesRead);
            }

            request.writeBytes(LINE_FEED);
            inputStream.close();
        }

        request.writeBytes("--" + boundary + "--" + LINE_FEED);
        request.flush();
        request.close();

        // Leer la respuesta
        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }

            in.close();
            Log.d("UPLOAD", "Respuesta del servidor: " + response.toString());
        } else {
            Log.e("UPLOAD", "Error en la subida: Código " + responseCode);
        }
    }
}
