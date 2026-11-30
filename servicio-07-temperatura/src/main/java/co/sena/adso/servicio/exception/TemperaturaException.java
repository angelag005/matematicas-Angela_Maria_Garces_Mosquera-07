package co.sena.adso.servicio.exception;

public class TemperaturaException extends RuntimeException {

    private final String codigo;

    public TemperaturaException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}