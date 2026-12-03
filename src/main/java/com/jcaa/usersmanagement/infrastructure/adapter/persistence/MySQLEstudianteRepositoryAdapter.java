package com.jcaa.usersmanagement.infrastructure.adapter.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.jcaa.usersmanagement.domain.model.Estudiante;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.entity.EstudianteEntity;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper.EstudianteMapper;
import com.jcaa.usersmanagement.application.port.out.EstudianteRepositoryPort;

public class MySQLEstudianteRepositoryAdapter implements  EstudianteRepositoryPort{

   @FunctionalInterface
    public interface ConnectionProvider {
        Connection openConnection() throws SQLException;
    }

    private final ConnectionProvider connectionProvider;

    public MySQLEstudianteRepositoryAdapter() {
        this(DatabaseConnection::getConnection);
    }

    public MySQLEstudianteRepositoryAdapter(final ConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider, "connectionProvider no puede ser nulo");
    }

    @Override
    public void save(Estudiante estudiante) {
        EstudianteEntity entity = EstudianteMapper.toEntity(estudiante);

        String sql = "INSERT INTO alumno (id_codigo, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, correo, identificacion) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE " +
                     "primer_nombre = VALUES(primer_nombre), " +
                     "segundo_nombre = VALUES(segundo_nombre), " +
                     "primer_apellido = VALUES(primer_apellido), " +
                     "segundo_apellido = VALUES(segundo_apellido), " +
                     "correo = VALUES(correo), " +
                     "identificacion = VALUES(identificacion)";

        try (Connection conn = connectionProvider.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, entity.getId());
            pstmt.setString(2, entity.getNombre());
            pstmt.setString(3, "");
            pstmt.setString(4, entity.getApellido());
            pstmt.setString(5, "");
            pstmt.setString(6, entity.getEmail());
            pstmt.setString(7, entity.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Estudiante> findById(String id) {
        String sql = "SELECT id_codigo, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, correo, identificacion " +
                     "FROM alumno WHERE id_codigo = ?";

        try (Connection conn = connectionProvider.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String cleanId = id == null ? "" : id.trim();
            pstmt.setString(1, cleanId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String nombreCompleto = rs.getString("primer_nombre");
                String apellidoCompleto = rs.getString("primer_apellido");

                EstudianteEntity entity = new EstudianteEntity(
                    rs.getString("id_codigo"),
                    nombreCompleto,
                    apellidoCompleto,
                    rs.getString("correo"),
                    "General"
                );
                return Optional.of(EstudianteMapper.toDomain(entity));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar por ID en MySQL: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Estudiante> findByEmail(String email) {
        String sql = "SELECT id_codigo, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, correo, identificacion " +
                     "FROM alumno WHERE correo = ?";

        try (Connection conn = connectionProvider.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                EstudianteEntity entity = new EstudianteEntity(
                    rs.getString("id_codigo"),
                    rs.getString("primer_nombre"),
                    rs.getString("primer_apellido"),
                    rs.getString("correo"),
                    "General"
                );
                return Optional.of(EstudianteMapper.toDomain(entity));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar por correo en MySQL: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Estudiante> findAll() {
        List<Estudiante> lista = new ArrayList<>();
        String sql = "SELECT id_codigo, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, correo, identificacion FROM alumno";

        try (Connection conn = connectionProvider.openConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                EstudianteEntity entity = new EstudianteEntity(
                    rs.getString("id_codigo"),
                    rs.getString("primer_nombre"),
                    rs.getString("primer_apellido"),
                    rs.getString("correo"),
                    "General"
                );
                lista.add(EstudianteMapper.toDomain(entity));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar alumnos desde MySQL: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void deleteById(String id) {
        String sql = "DELETE FROM alumno WHERE id_codigo = ?";

        try (Connection conn = connectionProvider.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String cleanId = id == null ? "" : id.trim();
            pstmt.setString(1, cleanId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar alumno en MySQL: " + e.getMessage(), e);
        }
    }
}
