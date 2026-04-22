package pojo;

public class ReservaM {
    public String codigo;
    public String mesa;
    public String fecha;
    public String hora;
    public String estado;
    public String fechaConfirmacion;

    public ReservaM(String codigo, String mesa, String fecha, String hora, String estado, String fechaConfirmacion) {
        this.codigo = codigo;
        this.mesa = mesa;
        this.fecha = fecha;
        this.hora = hora;
        this.estado = estado;
        this.fechaConfirmacion = fechaConfirmacion;
    }
}
