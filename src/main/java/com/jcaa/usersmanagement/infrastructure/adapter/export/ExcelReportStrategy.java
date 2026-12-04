package com.jcaa.usersmanagement.infrastructure.adapter.export;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.List;
import java.nio.file.Files;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;


import com.jcaa.usersmanagement.application.model.ResultadoConsultaCea;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;

public class ExcelReportStrategy implements  ReportExportStrategy{

    @Override
  public String formatKey() {
    return "XLSX";
  }

  @Override
  public String fileExtension() {
    return ".xlsx";
  }

  @Override
  public Path export(final ResultadoConsultaCea resultado, final Path outputDirectory) {
    try {
      Files.createDirectories(outputDirectory);
      final Path target =
          outputDirectory.resolve(buildFileName(resultado.tituloConsulta()) + fileExtension());

      try (Workbook workbook = new XSSFWorkbook();
          OutputStream out = Files.newOutputStream(target)) {
        final Sheet sheet = workbook.createSheet("Reporte CEA");
        final List<String> cols = resultado.columnas();

        final Row headerRow = sheet.createRow(0);
        for (int c = 0; c < cols.size(); c++) {
          headerRow.createCell(c).setCellValue(cols.get(c));
        }

        final List<List<String>> rows = resultado.filas();
        for (int r = 0; r < rows.size(); r++) {
          final Row dataRow = sheet.createRow(r + 1);
          final List<String> fila = rows.get(r);
          for (int c = 0; c < cols.size(); c++) {
            dataRow.createCell(c).setCellValue(c < fila.size() ? fila.get(c) : "");
          }
        }

        for (int c = 0; c < cols.size(); c++) {
          sheet.autoSizeColumn(c);
        }

        workbook.write(out);
      }

      return target;
    } catch (final IOException e) {
      throw new IllegalStateException("Error exportando reporte a Excel: " + e.getMessage(), e);
    }
  }

  private static String buildFileName(final String titulo) {
    final String safe =
        titulo == null ? "reporte_cea" : titulo.toLowerCase().replaceAll("[^a-z0-9]+", "_");
    return safe.replaceAll("^_+|_+$", "");
  }
}
