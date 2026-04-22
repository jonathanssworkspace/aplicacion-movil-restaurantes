package pojo;

public class ReportedComment {

    private String restaurante;
    private String comentario;
    private String razon;
    private String fechaReporte;
    private String comentarioId;

    public ReportedComment(String restaurante, String comentario, String razon, String fechaReporte, String comentarioId) {
        this.restaurante = restaurante;
        this.comentario = comentario;
        this.razon = razon;
        this.fechaReporte = fechaReporte;
        this.comentarioId = comentarioId;
    }

    public String getRestaurante() {
        return restaurante;
    }

    public String getComentario() {
        return comentario;
    }

    public String getRazon() {
        return razon;
    }

    public String getFechaReporte() {
        return fechaReporte;
    }

    public String getComentarioId() {
        return comentarioId;
    }
}