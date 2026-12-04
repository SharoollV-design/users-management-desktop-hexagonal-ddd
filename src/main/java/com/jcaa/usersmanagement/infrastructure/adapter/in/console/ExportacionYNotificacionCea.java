package com.jcaa.usersmanagement.infrastructure.adapter.in.console;

import java.util.Objects;
import java.util.Scanner;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import com.jcaa.usersmanagement.application.model.ResultadoConsultaCea;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.application.service.ReportEmailNotificationService;

public class ExportacionYNotificacionCea {

 private final List<ReportExportStrategy> strategies;
  private final ReportEmailNotificationService emailNotificationService;
  private final Path outputDirectory;
  private final String correoPruebaDestino;
  private final String nombrePruebaDestino;

  public ExportacionYNotificacionCea(
      final List<ReportExportStrategy> strategies,
      final ReportEmailNotificationService emailNotificationService,
      final Path outputDirectory,
      final String correoPruebaDestino,
      final String nombrePruebaDestino) {
    this.strategies = Objects.requireNonNull(strategies, "strategies es requerido");
    this.emailNotificationService = emailNotificationService;
    this.outputDirectory =
        Objects.requireNonNull(outputDirectory, "outputDirectory es requerido");
    this.correoPruebaDestino = correoPruebaDestino;
    this.nombrePruebaDestino =
        (nombrePruebaDestino == null || nombrePruebaDestino.isBlank())
            ? "Destinatario CEA"
            : nombrePruebaDestino;
  }

  public void ofrecerExportacionYNotificacion(
      final ResultadoConsultaCea resultado, final Scanner scanner) {
    if (resultado == null) {
      return;
    }

    System.out.println();
    System.out.println("--- Exportar y notificar resultado ---");
    System.out.println("1. Exportar a JSON (.json)");
    System.out.println("2. Exportar a Excel (.xlsx)");
    System.out.println("3. Exportar a PDF (.pdf)");
    System.out.println("0. Omitir exportacion");
    System.out.print("Elige formato: ");

    final String opcion = scanner.nextLine().trim();
    final String formato =
        switch (opcion) {
          case "1" -> "JSON";
          case "2" -> "XLSX";
          case "3" -> "PDF";
          default -> null;
        };

    if (formato == null) {
      return;
    }

    final ReportExportStrategy elegida = buscarEstrategia(formato);
    final Path archivoGenerado = elegida.export(resultado, outputDirectory);
    System.out.println("Archivo generado en: " + archivoGenerado.toAbsolutePath());

    if (emailNotificationService != null
        && correoPruebaDestino != null
        && !correoPruebaDestino.isBlank()) {
      emailNotificationService.notifyReportGenerated(
          correoPruebaDestino, nombrePruebaDestino, resultado, formato, archivoGenerado);
      System.out.println("Notificacion enviada por correo a: " + correoPruebaDestino);
    } else {
      System.out.println("Notificacion por correo omitida.");
    }
  }

  private ReportExportStrategy buscarEstrategia(final String formato) {
    final String objetivo = formato.trim().toUpperCase(Locale.ROOT);
    for (final ReportExportStrategy strategy : strategies) {
      if (strategy != null
          && strategy.formatKey() != null
          && strategy.formatKey().trim().toUpperCase(Locale.ROOT).equals(objetivo)) {
        return strategy;
      }
    }
    throw new IllegalArgumentException("No se encontro estrategia para el formato: " + formato);
  }
}
