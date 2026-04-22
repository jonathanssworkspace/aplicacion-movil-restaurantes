package adaptadores;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bistrobooker.R;

import java.util.List;

import pojo.Comentario;

public class ComentarioAdapterRes extends RecyclerView.Adapter<ComentarioAdapterRes.ComentarioViewHolder> {

    private List<Comentario> comentarios;
    private Context context;

    SharedPreferences archivo;

    public ComentarioAdapterRes(Context context, List<Comentario> comentarios) {
        this.context = context;
        this.comentarios = comentarios;
        archivo = context.getSharedPreferences("sesion", Context.MODE_PRIVATE);
    }

    @NonNull
    @Override
    public ComentarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comentario, parent, false);
        return new ComentarioViewHolder(vista);

    }

    @Override
    public void onBindViewHolder(@NonNull ComentarioViewHolder holder, int position) {
        Comentario c = comentarios.get(position);
        holder.tvUsuario.setText(c.getUsuario());
        holder.tvComentario.setText(c.getContenido());
        holder.tvFecha.setText(c.getFecha());
        holder.tvCalificacion.setText("⭐ " + c.getCalificacion() + "/5");

        holder.btnReportar.setOnClickListener(v -> {
            EditText input = new EditText(context);
            input.setHint("Motivo del reporte");

            new androidx.appcompat.app.AlertDialog.Builder(context)
                    .setTitle("Reportar Comentario")
                    .setMessage("Indica el motivo del reporte:")
                    .setView(input)
                    .setPositiveButton("Enviar", (dialog, which) -> {
                        String razon = input.getText().toString().trim();
                        if (!razon.isEmpty()) {
                            int restauranteId = archivo.getInt("id_restaurante", -1);
                            reportarComentario(c.getId(), razon, restauranteId);
                        } else {
                            Toast.makeText(context, "Debe ingresar una razón", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return comentarios.size();
    }

    private void reportarComentario(int comentarioId, String razon, int restauranteId) {
        String url = "http://192.168.152.240/Proyecto_movil/reportar_comentario.php";

        com.android.volley.RequestQueue queue = com.android.volley.toolbox.Volley.newRequestQueue(context);

        org.json.JSONObject parametros = new org.json.JSONObject();
        try {

            parametros.put("comentario_id", comentarioId);
            parametros.put("razon", razon);
            parametros.put("restaurante_id", restauranteId);

            Log.d("REPORTE", "URL: " + url);
            Log.d("REPORTE", "Datos enviados: " + parametros.toString());
        } catch (org.json.JSONException e) {
            e.printStackTrace();
            return;
        }

        com.android.volley.toolbox.JsonObjectRequest request = new com.android.volley.toolbox.JsonObjectRequest(
                com.android.volley.Request.Method.POST,
                url,
                parametros,
                response -> {
                    Log.d("REPORTE", "Respuesta del servidor: " + response.toString());
                    Toast.makeText(context, "Comentario reportado correctamente", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("REPORTE", "Error en la petición: " + error.toString());
                    Toast.makeText(context, "Error al reportar", Toast.LENGTH_SHORT).show();
                }
        );

        queue.add(request);
    }

    public static class ComentarioViewHolder extends RecyclerView.ViewHolder {

        TextView tvUsuario, tvComentario, tvFecha, tvCalificacion;
        Button btnReportar;

        public ComentarioViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsuario = itemView.findViewById(R.id.tvUsuario);
            tvComentario = itemView.findViewById(R.id.tvComentario);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvCalificacion = itemView.findViewById(R.id.tvCalificacion);
            btnReportar = itemView.findViewById(R.id.btnReportar);
        }
    }
}
