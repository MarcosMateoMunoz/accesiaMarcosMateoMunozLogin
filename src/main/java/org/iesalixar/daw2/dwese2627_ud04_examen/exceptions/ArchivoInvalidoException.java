package org.iesalixar.daw2.dwese2627_ud04_examen.exceptions;

public class ArchivoInvalidoException extends RuntimeException {

    private final String recurso;

    private final String campo;

    private final Object valor;

    public ArchivoInvalidoException(String recurso, String campo, Object valor) {
        super("No válido: file for " + recurso + " (" + campo + "=" + valor + ")");
        this.recurso = recurso;
        this.campo = campo;
        this.valor = valor;
    }

    public ArchivoInvalidoException(String recurso, String campo, Object valor, String detalle) {
        super("No válido: file for " + recurso + " (" + campo + "=" + valor + "): " + detalle);
        this.recurso = recurso;
        this.campo = campo;
        this.valor = valor;
    }
}
