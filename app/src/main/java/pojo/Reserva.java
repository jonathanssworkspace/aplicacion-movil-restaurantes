package pojo;

public class Reserva {
    private int id, restauranteId, mesaId;
    private String fecha, hora, estado, codigo, restaurante;

    public Reserva(int id, int restauranteId, int mesaId, String fecha, String hora, String estado, String codigo, String restaurante) {
        this.id = id;
        this.restauranteId = restauranteId;
        this.mesaId = mesaId;
        this.fecha = fecha;
        this.hora = hora;
        this.estado = estado;
        this.codigo = codigo;
        this.restaurante = restaurante;
    }

    public int getId() { return id; }
    public int getRestauranteId() { return restauranteId; }
    public int getMesaId() { return mesaId; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public String getEstado() { return estado; }
    public String getCodigo() { return codigo; }

    public String getRestaurante() { return restaurante; }
}