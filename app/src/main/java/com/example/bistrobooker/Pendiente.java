package com.example.bistrobooker;


import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;



public class Pendiente extends AppCompatActivity {
    private Button btncerrar;

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pendiente);
        sharedPreferences = getSharedPreferences("sesion", Context.MODE_PRIVATE);

        btncerrar = findViewById(R.id.btncerrar);


        btncerrar.setOnClickListener(v -> Cerrar());
    }

    private void Cerrar() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("id_restaurante");
        editor.remove("codigo_unico");
        editor.apply();
        startActivity(new Intent(this, InicioSesion.class));
        finish();
    }
}
