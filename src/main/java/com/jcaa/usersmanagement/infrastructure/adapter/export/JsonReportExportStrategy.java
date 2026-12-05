package com.jcaa.usersmanagement.infrastructure.adapter.export;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.jcaa.usersmanagement.application.model.ResultadoConsultaCea;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;

public class JsonReportExportStrategy implements ReportExportStrategy {
@Override
  public String formatKey() {
    return "JSON";
  }

  @Override
  public String fileExtension() {
    return ".json";
  }

  @Override
  public Path export(final ResultadoConsultaCea resultado, final Path outputDirectory) {
    try {
      Files.createDirectories(outputDirectory);
      final Path target =
          outputDirectory.resolve(buildFileName(resultado.tituloConsulta()) + fileExtension());
      final String json = toJson(resultado);
      Files.writeString(target, json, StandardCharsets.UTF_8);
      return target;
    } catch (final IOException e) {
      throw new IllegalStateException("Error exportando reporte a JSON: " + e.getMessage(), e);
    }
  }

  private String toJson(final ResultadoConsultaCea resultado) {
    final List<String> cols = resultado.columnas();
    final List<List<String>> rows = resultado.filas();
    final StringBuilder sb = new StringBuilder();
    sb.append("{\n");
    sb.append("  \"consulta\": \"").append(escape(resultado.tituloConsulta())).append("\",\n");
    sb.append("  \"totalRegistros\": ").append(resultado.totalRegistros()).append(",\n");
    sb.append("  \"registros\": [\n");

    for (int r = 0; r < rows.size(); r++) {
      final List<String> row = rows.get(r);
      sb.append("    {");
      for (int c = 0; c < cols.size(); c++) {
        final String colName = cols.get(c);
        final String val = c < row.size() ? row.get(c) : "";
        sb.append("\"")
            .append(escape(colName))
            .append("\": \"")
            .append(escape(val))
            .append("\"");
        if (c < cols.size() - 1) {
          sb.append(", ");
        }
      }
      sb.append("}");
      if (r < rows.size() - 1) {
        sb.append(",");
      }
      sb.append("\n");
    }

    sb.append("  ]\n");
    sb.append("}\n");
    return sb.toString();
  }

  private static String escape(final String value) {
    if (value == null) {
      return "";
    }
    return value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t");
  }

  private static String buildFileName(final String titulo) {
    final String safe =
        titulo == null ? "reporte_cea" : titulo.toLowerCase().replaceAll("[^a-z0-9]+", "_");
    return safe.replaceAll("^_+|_+$", "");
  }
}
