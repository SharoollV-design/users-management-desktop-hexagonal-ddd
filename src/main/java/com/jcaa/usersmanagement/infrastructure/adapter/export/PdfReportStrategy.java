package com.jcaa.usersmanagement.infrastructure.adapter.export;

import java.io.IOException;
import java.io.OutputStream;

import com.jcaa.usersmanagement.application.model.ResultadoConsultaCea;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import com.lowagie.text.Document;


public class PdfReportStrategy implements ReportExportStrategy{
    @Override
  public String formatKey() {
    return "PDF";
  }

  @Override
  public String fileExtension() {
    return ".pdf";
  }

  @Override
  public Path export(final ResultadoConsultaCea resultado, final Path outputDirectory) {
    try {
      Files.createDirectories(outputDirectory);
      final Path target =
          outputDirectory.resolve(buildFileName(resultado.tituloConsulta()) + fileExtension());
      final Document document = new Document();

      try (OutputStream out = Files.newOutputStream(target)) {
        PdfWriter.getInstance(document, out);
        document.open();

        final Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
        final Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
        final Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
        final Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

        document.add(new Paragraph(resultado.tituloConsulta(), titleFont));
        document.add(new Paragraph("Total de registros: " + resultado.totalRegistros(), metaFont));
        document.add(new Paragraph(" "));

        final List<String> cols = resultado.columnas();
        final PdfPTable table = new PdfPTable(Math.max(1, cols.size()));
        table.setWidthPercentage(100f);

        for (final String col : cols) {
          table.addCell(new PdfPCell(new Phrase(col, headerFont)));
        }

        for (final List<String> fila : resultado.filas()) {
          for (int c = 0; c < cols.size(); c++) {
            final String val = c < fila.size() ? fila.get(c) : "";
            table.addCell(new PdfPCell(new Phrase(val, cellFont)));
          }
        }

        document.add(table);
        document.close();
      }

      return target;
    } catch (final IOException | DocumentException e) {
      throw new IllegalStateException("Error exportando reporte a PDF: " + e.getMessage(), e);
    }
  }

  private static String buildFileName(final String titulo) {
    final String safe =
        titulo == null ? "reporte_cea" : titulo.toLowerCase().replaceAll("[^a-z0-9]+", "_");
    return safe.replaceAll("^_+|_+$", "");
  }
}
