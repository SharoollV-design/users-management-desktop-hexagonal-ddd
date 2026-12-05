package com.jcaa.usersmanagement.infrastructure.adapter.persistence;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.sql.ResultSetMetaData;

import com.jcaa.usersmanagement.application.model.ResultadoConsultaCea;
import com.jcaa.usersmanagement.application.port.out.CeaConsultasPort;

public class JdbcCeaConsultasAdapter implements CeaConsultasPort {
    private final Supplier<Connection> connectionSupplier;

    public JdbcCeaConsultasAdapter(Supplier<Connection> connectionSupplier) {
        this.connectionSupplier = connectionSupplier;
    }

    @Override
    public ResultadoConsultaCea consultarResultadosPorAlumno(String idCodigoAlumno) {
        String sql = """
                SELECT
                    a.id_codigo AS codigo_alumno,
                    CONCAT_WS(' ', a.primer_nombre, a.primer_apellido) AS alumno,
                    COALESCE(e.tipo_evaluacion, 'Sin evaluacion') AS tipo_evaluacion,
                    COALESCE(CAST(e.fecha AS CHAR), '-') AS fecha,
                    COALESCE(p.nombre, 'Sin practica') AS practica,
                    COALESCE(CAST(r.nota_componente1 AS CHAR), '-') AS comp1,
                    COALESCE(CAST(r.nota_componente2 AS CHAR), '-') AS comp2,
                    COALESCE(CAST(r.nota AS CHAR), '-') AS nota
                FROM resultado r
                INNER JOIN alumno a ON r.id_alumno = a.id_codigo
                LEFT JOIN evaluacion e ON r.id_evaluacion = e.id_evaluacion
                LEFT JOIN practica p ON r.id_practica = p.id_practica
                WHERE a.id_codigo = ?
                ORDER BY r.id_resultado DESC
                """;
        return ejecutarConsulta(
                "1. Resultados por alumno (" + idCodigoAlumno + ")",
                sql,
                ps -> ps.setString(1, idCodigoAlumno.trim())
        );
    }

    @Override
    public ResultadoConsultaCea consultarPromedioPorAsignatura(BigDecimal notaMinima) {
        String sql = """
                SELECT
                    asig.codigo AS codigo_asignatura,
                    asig.nombre AS asignatura,
                    COUNT(r.id_resultado) AS total_resultados,
                    COALESCE(CAST(ROUND(AVG(r.nota), 2) AS CHAR), '0.00') AS promedio_nota,
                    COALESCE(CAST(MAX(r.nota) AS CHAR), '-') AS nota_maxima,
                    COALESCE(CAST(MIN(r.nota) AS CHAR), '-') AS nota_minima
                FROM asignatura asig
                LEFT JOIN practica p ON p.id_asignatura = asig.id_asignatura
                LEFT JOIN resultado r ON r.id_practica = p.id_practica
                GROUP BY asig.id_asignatura, asig.codigo, asig.nombre
                HAVING COALESCE(AVG(r.nota), 0) >= ?
                ORDER BY AVG(r.nota) DESC, asig.nombre ASC
                """;
        return ejecutarConsulta(
                "2. Promedio por asignatura (minimo " + notaMinima + ")",
                sql,
                ps -> ps.setBigDecimal(1, notaMinima)
        );
    }

    @Override
    public ResultadoConsultaCea consultarTemasPorAsignatura(String codigoAsignatura) {
        String sql = """
                SELECT
                    asig.codigo AS codigo_asignatura,
                    asig.nombre AS asignatura,
                    p.nombre AS practica,
                    COALESCE(CAST(p.porcentaje AS CHAR), '-') AS porcentaje,
                    t.nombre AS tema,
                    COALESCE(t.descripcion, '') AS descripcion
                FROM practica p
                INNER JOIN asignatura asig ON p.id_asignatura = asig.id_asignatura
                INNER JOIN practica_tema pt ON pt.id_practica = p.id_practica
                INNER JOIN tema t ON t.id_tema = pt.id_tema
                WHERE asig.codigo = ?
                ORDER BY p.id_practica, t.id_tema
                """;
        return ejecutarConsulta(
                "3. Temas por practica en asignatura (" + codigoAsignatura + ")",
                sql,
                ps -> ps.setString(1, codigoAsignatura.trim())
        );
    }

    @Override
    public ResultadoConsultaCea consultarDisenoDocente(String filtroApellido) {
        String sql = """
                SELECT
                    COALESCE(prof.identificacion, '-') AS identificacion,
                    CONCAT_WS(' ', prof.primer_nombre, prof.primer_apellido) AS profesor,
                    COUNT(asig.id_asignatura) AS cantidad_asignaturas,
                    COALESCE(SUM(asig.creditos), 0) AS total_creditos,
                    COALESCE(GROUP_CONCAT(asig.nombre ORDER BY asig.nombre SEPARATOR ', '), 'Ninguna') AS asignaturas
                FROM profesor prof
                LEFT JOIN disena d ON d.id_profesor = prof.id_profesor
                LEFT JOIN asignatura asig ON asig.id_asignatura = d.id_asignatura
                WHERE prof.primer_apellido LIKE ?
                GROUP BY prof.id_profesor, prof.identificacion, prof.primer_nombre, prof.primer_apellido
                ORDER BY total_creditos DESC, prof.primer_apellido ASC
                """;
        String patron = "%" + filtroApellido.trim() + "%";
        return ejecutarConsulta(
                "4. Diseno docente por apellido (" + filtroApellido.trim() + ")",
                sql,
                ps -> ps.setString(1, patron)
        );
    }

    @Override
    public ResultadoConsultaCea consultarResumenDesempenoAlumnos(BigDecimal promedioMinimo) {
        String sql = """
                SELECT
                    a.id_codigo AS codigo_alumno,
                    COALESCE(a.identificacion, '-') AS identificacion,
                    CONCAT_WS(' ', a.primer_nombre, a.primer_apellido) AS alumno,
                    COALESCE(a.correo, '-') AS correo,
                    COUNT(r.id_resultado) AS cantidad_evaluaciones,
                    CAST(ROUND(AVG(r.nota), 2) AS CHAR) AS promedio_general
                FROM alumno a
                INNER JOIN resultado r ON r.id_alumno = a.id_codigo
                GROUP BY a.id_codigo, a.identificacion, a.primer_nombre, a.primer_apellido, a.correo
                HAVING AVG(r.nota) >= ?
                ORDER BY AVG(r.nota) DESC, a.primer_apellido ASC
                """;
        return ejecutarConsulta(
                "5. Resumen de desempeno de alumnos (promedio >= " + promedioMinimo + ")",
                sql,
                ps -> ps.setBigDecimal(1, promedioMinimo)
        );
    }

    private ResultadoConsultaCea ejecutarConsulta(String titulo, String sql, ParamBinder binder) {
        List<String> columnas = new ArrayList<>();
        List<List<String>> filas = new ArrayList<>();

        try (Connection conn = connectionSupplier.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            binder.bind(ps);

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int numColumnas = meta.getColumnCount();

                for (int i = 1; i <= numColumnas; i++) {
                    columnas.add(meta.getColumnLabel(i));
                }

                while (rs.next()) {
                    List<String> fila = new ArrayList<>();
                    for (int i = 1; i <= numColumnas; i++) {
                        String val = rs.getString(i);
                        fila.add(val == null ? "" : val);
                    }
                    filas.add(fila);
                }
            }
            return new ResultadoConsultaCea(titulo, columnas, filas);
        } catch (SQLException e) {
            throw new IllegalStateException("Error ejecutando consulta JDBC [" + titulo + "]: " + e.getMessage(), e);
        }
    }

    @FunctionalInterface
    private interface ParamBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }
}
