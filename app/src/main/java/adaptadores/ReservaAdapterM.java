package adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bistrobooker.R;

import java.util.List;

import pojo.ReservaM;

public class ReservaAdapterM extends RecyclerView.Adapter<ReservaAdapterM.ViewHolder> {
    List<ReservaM> lista;

    public ReservaAdapterM(List<ReservaM> lista) {
        this.lista = lista;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCodigo, txtMesa, txtFecha, txtHora, txtEstado, txtConfirmacion;

        public ViewHolder(View itemView) {
            super(itemView);
            txtCodigo = itemView.findViewById(R.id.txtCodigo);
            txtMesa = itemView.findViewById(R.id.txtMesa);
            txtFecha = itemView.findViewById(R.id.txtFecha);
            txtHora = itemView.findViewById(R.id.txtHora);
            txtEstado = itemView.findViewById(R.id.txtEstado);
            txtConfirmacion = itemView.findViewById(R.id.txtConfirmacion);
        }
    }

    @Override
    public ReservaAdapterM.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reserva_m, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        ReservaM r = lista.get(position);
        holder.txtCodigo.setText("Código: " + r.codigo);
        holder.txtMesa.setText("Mesa: " + r.mesa);
        holder.txtFecha.setText("Fecha: " + r.fecha);
        holder.txtHora.setText("Hora: " + r.hora);
        holder.txtEstado.setText("Estado: " + r.estado);
        holder.txtConfirmacion.setText("Confirmación: " + r.fechaConfirmacion);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}
