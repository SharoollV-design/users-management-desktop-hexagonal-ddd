package com.jcaa.usersmanagement;

import com.jcaa.usersmanagement.application.port.out.CeaConsultasPort;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.port.out.EstudianteRepositoryPort;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.application.service.RegistrarEstudianteService;
import com.jcaa.usersmanagement.application.service.ReportEmailNotificationService;
import com.jcaa.usersmanagement.infrastructure.adapter.EstudianteCliAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.in.console.ConsolaCeaPrinter;
import com.jcaa.usersmanagement.infrastructure.adapter.in.console.ExportacionYNotificacionCea;
import com.jcaa.usersmanagement.infrastructure.adapter.in.console.MenuConsultasCea;


import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.Path;
import java.util.List;

import com.jcaa.usersmanagement.infrastructure.adapter.persistence.DatabaseConnection;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.DualEstudianteRepositoryAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.JdbcCeaConsultasAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.MySQLEstudianteRepositoryAdapter;

public final class Main {

private static final Logger log = LoggerFactory.getLogger(Main.class);

  public static void main(final String[] args) {
    log.info("Starting Users Management System...");

    try {
      EstudianteRepositoryPort localRepository =
          new MySQLEstudianteRepositoryAdapter(DatabaseConnection::getLocalConnection);
      EstudianteRepositoryPort aivenRepository =
          new MySQLEstudianteRepositoryAdapter(DatabaseConnection::getAivenConnection);
      EstudianteRepositoryPort repositoryPort =
          new DualEstudianteRepositoryAdapter(localRepository, aivenRepository);

      RegistrarEstudianteService registrarService = new RegistrarEstudianteService(repositoryPort);
      EstudianteCliAdapter cliAdapter = new EstudianteCliAdapter(registrarService, repositoryPort);

      CeaConsultasPort ceaConsultasPort =
          new JdbcCeaConsultasAdapter(
              () -> {
                try {
                  return DatabaseConnection.getAivenConnection();
                } catch (Exception e) {
                  throw new IllegalStateException(
                      "No se pudo conectar a la base de datos remota (Aiven). Verifica las"
                          + " variables AIVEN_DB_URL, AIVEN_DB_USER y AIVEN_DB_PASSWORD.",
                      e);
                }
              });

      List<ReportExportStrategy> strategies =
          List.of(
              new JsonReportExportStrategy(),
              new ExcelReportStrategy(),
              new PdfReportStrategy());

      SmtpConfig smtpConfig = SmtpConfig.fromEnv();
      ReportEmailNotificationService emailNotificationService = null;
      if (smtpConfig != null) {
        EmailSenderPort emailSenderPort = new JavaMailEmailSenderAdapter(smtpConfig);
        emailNotificationService = new ReportEmailNotificationService(emailSenderPort);
      }

      String correoDestinoPrueba = System.getenv("CEA_REPORT_EMAIL_TO");
      String nombreDestinoPrueba =
          (System.getenv("CEA_REPORT_EMAIL_NAME") != null
                  && !System.getenv("CEA_REPORT_EMAIL_NAME").isBlank())
              ? System.getenv("CEA_REPORT_EMAIL_NAME")
              : "Pruebas CEA";

      ExportacionYNotificacionCea exportacionHelper =
          new ExportacionYNotificacionCea(
              strategies,
              emailNotificationService,
              Path.of("reportes"),
              correoDestinoPrueba,
              nombreDestinoPrueba);

      ConsolaCeaPrinter printer = new ConsolaCeaPrinter();
      Scanner scanner = new Scanner(System.in);
      MenuConsultasCea menuConsultasCea =
          new MenuConsultasCea(ceaConsultasPort, printer, scanner, exportacionHelper);

      boolean salir = false;
      while (!salir) {
        System.out.println();
        System.out.println("==========================================");
        System.out.println("        SISTEMA DE GESTION Y CONSULTAS");
        System.out.println("==========================================");
        System.out.println("1. Gestion de estudiantes (CRUD)");
        System.out.println("2. Consultas academicas CEA (JDBC)");
        System.out.println("0. Salir");
        System.out.print("Elige una opcion: ");

        String opcion = scanner.nextLine().trim();
        switch (opcion) {
          case "1" -> cliAdapter.mostrarMenu();
          case "2" -> menuConsultasCea.ejecutarMenu();
          case "0" -> salir = true;
          default -> System.out.println("Opcion no valida. Intenta de nuevo.");
        }
      }

    } catch (Exception e) {
      log.error("Error al iniciar la aplicación: {}", e.getMessage(), e);
    }
  }
}