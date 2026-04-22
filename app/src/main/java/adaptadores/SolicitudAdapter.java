package adaptadores;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.example.bistrobooker.DetalleRestauranteActivityA;
import com.example.bistrobooker.R;

import java.util.List;

import pojo.Solicitud;

public class SolicitudAdapter extends RecyclerView.Adapter<SolicitudAdapter.ViewHolder> {
    private List<Solicitud> solicitudes;

    public SolicitudAdapter(List<Solicitud> solicitudes) {
        this.solicitudes = solicitudes;
    }

    @NonNull
    @Override
    public SolicitudAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_solicitud, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SolicitudAdapter.ViewHolder holder, int position) {
        Solicitud solicitud = solicitudes.get(position);
        holder.tvNombre.setText(solicitud.getNombre());
        holder.tvDireccion.setText(solicitud.getDireccion());
        holder.tvCorreo.setText(solicitud.getCorreo());

        holder.itemView.setOnClickListener(v -> {
            int restauranteId = solicitud.getId();

            Intent intent = new Intent(v.getContext(), DetalleRestauranteActivityA.class);
            intent.putExtra("restaurante_id", restauranteId);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return solicitudes.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDireccion, tvCorreo;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDireccion = itemView.findViewById(R.id.tvDireccion);
            tvCorreo = itemView.findViewById(R.id.tvCorreo);
        }
    }
}
