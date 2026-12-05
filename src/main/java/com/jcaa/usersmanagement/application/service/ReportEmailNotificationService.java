package com.jcaa.usersmanagement.application.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.nio.file.Path;


import com.jcaa.usersmanagement.application.model.ResultadoConsultaCea;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;

public class ReportEmailNotificationService {
    
private static final DateTimeFormatter FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final EmailSenderPort emailSenderPort;

  public ReportEmailNotificationService(final EmailSenderPort emailSenderPort) {
    this.emailSenderPort = emailSenderPort;
  }

  public void notifyReportGenerated(
      final String destinationEmail,
      final String destinationName,
      final ResultadoConsultaCea resultado,
      final String format) {
    notifyReportGenerated(destinationEmail, destinationName, resultado, format, null);
  }

  public void notifyReportGenerated(
      final String destinationEmail,
      final String destinationName,
      final ResultadoConsultaCea resultado,
      final String format,
      final Path attachmentPath) {
    final String fecha = LocalDateTime.now().format(FORMATTER);
    final int cantidadRegistros = resultado.totalRegistros();
    final String subject =
        "Reporte CEA generado: " + resultado.tituloConsulta() + " [" + format + "]";
    final String body =
        "<h3>Reporte CEA Generado</h3>"
            + "<ul>"
            + "<li><b>Consulta:</b> " + escapeHtml(resultado.tituloConsulta()) + "</li>"
            + "<li><b>Fecha:</b> " + fecha + "</li>"
            + "<li><b>Formato:</b> " + escapeHtml(format) + "</li>"
            + "<li><b>Cantidad de registros:</b> " + cantidadRegistros + "</li>"
            + "</ul>";

    final EmailDestinationModel destination =
        new EmailDestinationModel(
            destinationEmail, destinationName, subject, body, attachmentPath);
    emailSenderPort.send(destination);
  }

  private static String escapeHtml(final String text) {
    if (text == null) {
      return "";
    }
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }
}
