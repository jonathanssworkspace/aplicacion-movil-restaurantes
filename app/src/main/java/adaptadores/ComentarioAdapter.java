package adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.bistrobooker.R;

import org.json.JSONArray;
import org.json.JSONObject;

public class ComentarioAdapter extends RecyclerView.Adapter<ComentarioAdapter.ComentarioViewHolder> {

    private JSONArray comentarios;

    public ComentarioAdapter(JSONArray comentarios) {
        this.comentarios = comentarios;
    }

    @Override
    public ComentarioViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.comentario_item, parent, false);
        return new ComentarioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ComentarioViewHolder holder, int position) {
        try {
            JSONObject comentario = comentarios.getJSONObject(position);
            holder.nombreComentario.setText(comentario.getString("nombre"));
            holder.calificacionComentario.setText(comentario.getInt("calificacion") + "⭐");
            holder.comentarioTexto.setText(comentario.getString("comentario"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return comentarios.length();
    }

    public static class ComentarioViewHolder extends RecyclerView.ViewHolder {

        TextView nombreComentario, calificacionComentario, comentarioTexto;

        public ComentarioViewHolder(View itemView) {
            super(itemView);
            nombreComentario = itemView.findViewById(R.id.nombreComentario);
            calificacionComentario = itemView.findViewById(R.id.calificacionComentario);
            comentarioTexto = itemView.findViewById(R.id.comentarioTexto);
        }
    }
}
