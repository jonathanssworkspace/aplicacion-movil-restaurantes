package adaptadores;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.bistrobooker.R;
import com.example.bistrobooker.Reservas; // Asegúrate de importar correctamente tu actividad

import java.util.ArrayList;

import pojo.Reserva;

public class ReservasAdapter extends RecyclerView.Adapter<ReservasAdapter.ViewHolder> {

    private ArrayList<Reserva> reservas;
    private Context context;

    public ReservasAdapter(ArrayList<Reserva> reservas, Context context) {
        this.reservas = reservas;
        this.context = context;
    }

    @Override
    public ReservasAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_reservas, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ReservasAdapter.ViewHolder holder, int position) {
        Reserva r = reservas.get(position);

        holder.textRestaurante.setText("Restaurante : " + r.getRestaurante());
        holder.textMesa.setText("Mesa: " + r.getMesaId());
        holder.textFecha.setText("Fecha: " + r.getFecha());
        holder.textHora.setText("Hora: " + r.getHora());
        holder.textCodigo.setText("Código: " + r.getCodigo());
        holder.textEstado.setText("Estado: " + r.getEstado());

        holder.btnCancelar.setOnClickListener(view -> {
            new AlertDialog.Builder(context)
                    .setTitle("Cancelar Reserva")
                    .setMessage("¿Seguro que quieres cancelar esta reserva?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        if (context instanceof Reservas) {
                            ((Reservas) context).cancelarReserva(r.getId());
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return reservas.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textRestaurante, textMesa, textFecha, textHora, textCodigo, textEstado;
        Button btnCancelar;

        public ViewHolder(View itemView) {
            super(itemView);
            textRestaurante = itemView.findViewById(R.id.textRestaurante);
            textMesa = itemView.findViewById(R.id.textMesa);
            textFecha = itemView.findViewById(R.id.textFecha);
            textHora = itemView.findViewById(R.id.textHora);
            textCodigo = itemView.findViewById(R.id.textCodigo);
            textEstado = itemView.findViewById(R.id.textEstado);
            btnCancelar = itemView.findViewById(R.id.btnCancelar);
        }
    }
}
