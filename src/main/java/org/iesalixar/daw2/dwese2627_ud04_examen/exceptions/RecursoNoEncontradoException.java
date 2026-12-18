package org.iesalixar.daw2.dwese2627_ud04_examen.exceptions;

public class RecursoNoEncontradoException extends RuntimeException {

    private final String recurso;

    private final String campo;

    private final Object valor;

    public RecursoNoEncontradoException(String recurso, String campo, Object valor) {
        super(recurso + " no encontrado (" + campo + "=" + valor + ")");
        this.recurso = recurso;
        this.campo = campo;
        this.valor = valor;
    }

}
