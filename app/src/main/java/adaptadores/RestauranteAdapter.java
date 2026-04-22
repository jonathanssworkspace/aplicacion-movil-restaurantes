package adaptadores;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import androidx.recyclerview.widget.RecyclerView;

import com.example.bistrobooker.DetalleRestauranteActivity;
import com.example.bistrobooker.R;

import java.util.List;

import pojo.Restaurante; // Asegúrate de que la clase Restaurante esté en el paquete correcto

public class RestauranteAdapter extends RecyclerView.Adapter<RestauranteAdapter.ViewHolder> {
    private List<Restaurante> restauranteList;
    private Context context;

    public RestauranteAdapter(Context context, List<Restaurante> list) {
        this.context = context;
        this.restauranteList = list;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflar el layout item_restaurante.xml para cada item en el RecyclerView
        View view = LayoutInflater.from(context).inflate(R.layout.item_restaurante, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Restaurante r = restauranteList.get(position);
        holder.nombre.setText(r.getNombre());
        Glide.with(context).load(r.getFoto()).into(holder.imagen);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetalleRestauranteActivity.class);
            intent.putExtra("restaurante_id", r.getId()); // PASAS EL ID
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return restauranteList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nombre, direccion, calificacion;
        ImageView imagen;

        public ViewHolder(View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.textNombre);  // Asegúrate de que estos IDs coincidan con tu XML
            imagen = itemView.findViewById(R.id.imageRestaurante);
        }
    }
}
