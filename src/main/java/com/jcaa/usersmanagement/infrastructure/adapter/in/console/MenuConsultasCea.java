package com.jcaa.usersmanagement.infrastructure.adapter.in.console;

import java.math.BigDecimal;
import java.util.Scanner;

import com.jcaa.usersmanagement.application.model.ResultadoConsultaCea;
import com.jcaa.usersmanagement.application.port.out.CeaConsultasPort;

public class MenuConsultasCea {
   private final CeaConsultasPort consultasPort;
    private final ConsolaCeaPrinter printer;
    private final Scanner scanner;

    public MenuConsultasCea(CeaConsultasPort consultasPort, ConsolaCeaPrinter printer, Scanner scanner) {
        this.consultasPort = consultasPort;
        this.printer = printer;
        this.scanner = scanner;
    }

    public void ejecutarMenu() {
        boolean salir = false;
        while (!salir) {
            System.out.println();
            System.out.println("==========================================");
            System.out.println("       CONSULTAS ACADEMICAS CEA (JDBC)");
            System.out.println("==========================================");
            System.out.println("1. Resultados por alumno");
            System.out.println("2. Promedio por asignatura (nota minima)");
            System.out.println("3. Temas por practica en asignatura");
            System.out.println("4. Diseno docente por apellido");
            System.out.println("5. Resumen de desempeno de alumnos");
            System.out.println("0. Volver / Salir");
            System.out.print("Elige una opcion: ");

            String opcion = scanner.nextLine().trim();
            try {
                switch (opcion) {
                    case "1" -> {
                        System.out.print("Ingresa el codigo del alumno (ej. ALU008): ");
                        String idAlumno = scanner.nextLine().trim();
                        ResultadoConsultaCea res = consultasPort.consultarResultadosPorAlumno(idAlumno);
                        printer.imprimir(res);
                    }
                    case "2" -> {
                        System.out.print("Ingresa la nota minima (ej. 3.00): ");
                        BigDecimal minNota = new BigDecimal(scanner.nextLine().trim().replace(",", "."));
                        ResultadoConsultaCea res = consultasPort.consultarPromedioPorAsignatura(minNota);
                        printer.imprimir(res);
                    }
                    case "3" -> {
                        System.out.print("Ingresa el codigo de asignatura (ej. BDA-202): ");
                        String codAsig = scanner.nextLine().trim();
                        ResultadoConsultaCea res = consultasPort.consultarTemasPorAsignatura(codAsig);
                        printer.imprimir(res);
                    }
                    case "4" -> {
                        System.out.print("Ingresa parte del apellido del profesor (ej. Mendoza): ");
                        String apellido = scanner.nextLine().trim();
                        ResultadoConsultaCea res = consultasPort.consultarDisenoDocente(apellido);
                        printer.imprimir(res);
                    }
                    case "5" -> {
                        System.out.print("Ingresa el promedio minimo (ej. 3.50): ");
                        BigDecimal promMin = new BigDecimal(scanner.nextLine().trim().replace(",", "."));
                        ResultadoConsultaCea res = consultasPort.consultarResumenDesempenoAlumnos(promMin);
                        printer.imprimir(res);
                    }
                    case "0" -> salir = true;
                    default -> System.out.println("Opcion no valida. Intenta de nuevo.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Debes ingresar un numero valido (ejemplo: 3.50).");
            } catch (Exception e) {
                System.out.println("Ocurrio un error al ejecutar la consulta: " + e.getMessage());
            }
        }
    }
 
}
