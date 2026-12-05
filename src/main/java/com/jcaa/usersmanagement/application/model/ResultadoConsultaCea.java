package com.jcaa.usersmanagement.application.model;

import java.util.List;

public record  ResultadoConsultaCea (
    String tituloConsulta,
    List<String> columnas,
    List<List<String>> filas
){
    public int totalRegistros(){
        return filas == null ? 0 : filas.size();
    }
    
}