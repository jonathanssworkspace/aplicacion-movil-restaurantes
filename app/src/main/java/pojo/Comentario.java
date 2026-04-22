package pojo;

public class Comentario {

    private String usuario;
    private String contenido;
    private double calificacion;
    private String fecha;
    private int id;  // Asegúrate de tener el campo id

    // Constructor
    public Comentario(String usuario, String contenido, double calificacion, String fecha, int id) {
        this.usuario = usuario;
        this.contenido = contenido;
        this.calificacion = calificacion;
        this.fecha = fecha;
        this.id = id;
    }

    // Métodos getters y setters
    public String getUsuario() {
        return usuario;
    }

    public String getContenido() {
        return contenido;
    }

    public double getCalificacion() {
        return calificacion;
    }

    public String getFecha() {
        return fecha;
    }

    public int getId() {
        return id;
    }

    // Setters (si es necesario)
    public void setId(int id) {
        this.id = id;
    }
}
