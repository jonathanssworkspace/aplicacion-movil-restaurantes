package pojo;

public class Solicitud {
    private int id;
    private String nombre;
    private String direccion;
    private String correo;

    public Solicitud(int id, String nombre, String direccion, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.correo = correo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public String getCorreo() { return correo; }
}
