package com.jcaa.usersmanagement.infrastructure.adapter.in.console;

import java.util.ArrayList;
import java.util.List;

import com.jcaa.usersmanagement.application.model.ResultadoConsultaCea;

public class ConsolaCeaPrinter {
    
    public void imprimir(ResultadoConsultaCea resultado) {
        System.out.println();
        System.out.println("=== " + resultado.tituloConsulta() + " ===");

        List<String> columnas = resultado.columnas();
        List<List<String>> filas = resultado.filas();

        if (columnas == null || columnas.isEmpty()) {
            System.out.println("(Sin columnas para mostrar)");
            return;
        }

        List<Integer> anchos = new ArrayList<>();
        for (int c = 0; c < columnas.size(); c++) {
            int max = columnas.get(c).length();
            for (List<String> fila : filas) {
                if (c < fila.size() && fila.get(c) != null) {
                    max = Math.max(max, fila.get(c).length());
                }
            }
            anchos.add(Math.min(max, 45));
        }

        imprimirSeparador(anchos);
        imprimirFila(columnas, anchos);
        imprimirSeparador(anchos);

        if (filas.isEmpty()) {
            System.out.println("| (Sin registros que coincidan con el filtro) |");
        } else {
            for (List<String> fila : filas) {
                imprimirFila(fila, anchos);
            }
        }

        imprimirSeparador(anchos);
        System.out.println("Total de registros: " + resultado.totalRegistros());
    }

    private void imprimirSeparador(List<Integer> anchos) {
        StringBuilder sb = new StringBuilder("+");
        for (int ancho : anchos) {
            sb.append("-".repeat(ancho + 2)).append("+");
        }
        System.out.println(sb);
    }

    private void imprimirFila(List<String> celdas, List<Integer> anchos) {
        StringBuilder sb = new StringBuilder("|");
        for (int c = 0; c < anchos.size(); c++) {
            String valor = c < celdas.size() && celdas.get(c) != null ? celdas.get(c) : "";
            int ancho = anchos.get(c);
            if (valor.length() > ancho) {
                valor = valor.substring(0, ancho - 3) + "...";
            }
            sb.append(" ").append(String.format("%-" + ancho + "s", valor)).append(" |");
        }
        System.out.println(sb);
    }
}
