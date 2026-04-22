package com.example.bistrobooker;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import adaptadores.CommentsAdapter;
import pojo.ReportedComment;

public class ReportedCommentsActivity extends AppCompatActivity {

    private ListView listView;
    private CommentsAdapter adapter;
    private ArrayList<ReportedComment> commentsList;

    Toolbar toolbar;

    SharedPreferences archivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reported_comments);

        listView = findViewById(R.id.commentsListView);
        commentsList = new ArrayList<>();
        adapter = new CommentsAdapter(this, commentsList);
        listView.setAdapter(adapter);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        archivo = this.getSharedPreferences("sesion", Context.MODE_PRIVATE);

        loadReportedComments();
    }

    private void loadReportedComments() {
        if (android.os.Build.VERSION.SDK_INT > 9) {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
        }

        String urlString = "http://192.168.152.240/Proyecto_movil/get_reported_comments.php";
        String response = "";

        try {
            URL url = new URL(urlString);
            HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.setConnectTimeout(15000);
            urlConnection.setReadTimeout(15000);

            InputStreamReader reader = new InputStreamReader(urlConnection.getInputStream());
            int inputStreamData = reader.read();
            StringBuilder responseBuilder = new StringBuilder();
            while (inputStreamData != -1) {
                char current = (char) inputStreamData;
                responseBuilder.append(current);
                inputStreamData = reader.read();
            }
            response = responseBuilder.toString();
            reader.close();

            // Parsear el JSON
            JSONArray jsonArray = new JSONArray(response);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject commentObject = jsonArray.getJSONObject(i);

                String restaurante = commentObject.getString("restaurante_nombre");
                String comentario = commentObject.getString("comentario");
                String razon = commentObject.getString("razon");
                String fechaReporte = commentObject.getString("fecha_reporte");
                String comentarioId = commentObject.getString("comentario_id");

                ReportedComment comment = new ReportedComment(restaurante, comentario, razon, fechaReporte, comentarioId);
                commentsList.add(comment);
            }

            adapter.notifyDataSetChanged();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al cargar los comentarios reportados", Toast.LENGTH_SHORT).show();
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
