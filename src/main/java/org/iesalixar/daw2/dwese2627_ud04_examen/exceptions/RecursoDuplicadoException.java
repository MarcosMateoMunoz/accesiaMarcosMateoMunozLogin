package org.iesalixar.daw2.dwese2627_ud04_examen.exceptions;

public class RecursoDuplicadoException extends RuntimeException {

    private final String recurso;

    private final String campo;

    private final Object valor;

    public RecursoDuplicadoException(String recurso, String campo, Object valor) {
        super("Duplicado: " + recurso + " (" + campo + "=" + valor + ")");
        this.recurso = recurso;
        this.campo = campo;
        this.valor = valor;
    }
}
