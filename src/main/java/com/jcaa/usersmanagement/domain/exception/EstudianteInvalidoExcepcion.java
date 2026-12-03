package com.jcaa.usersmanagement.domain.exception;

import javax.management.RuntimeErrorException;

public class EstudianteInvalidoExcepcion extends RuntimeException{
    public EstudianteInvalidoExcepcion(String mensaje) {
        super(mensaje);
    }
}
