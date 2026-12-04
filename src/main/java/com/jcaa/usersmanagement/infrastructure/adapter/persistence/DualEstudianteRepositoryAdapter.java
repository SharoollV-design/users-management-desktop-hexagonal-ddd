package com.jcaa.usersmanagement.infrastructure.adapter.persistence;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jcaa.usersmanagement.application.port.out.EstudianteRepositoryPort;
import com.jcaa.usersmanagement.domain.model.Estudiante;

public class DualEstudianteRepositoryAdapter implements EstudianteRepositoryPort {
    private static final Logger log = LoggerFactory.getLogger(DualEstudianteRepositoryAdapter.class);

    private final EstudianteRepositoryPort localRepository;
    private final EstudianteRepositoryPort aivenRepository;

    public DualEstudianteRepositoryAdapter(
            final EstudianteRepositoryPort localRepository,
            final EstudianteRepositoryPort aivenRepository) {
        this.localRepository = Objects.requireNonNull(localRepository, "localRepository no puede ser nulo");
        this.aivenRepository = Objects.requireNonNull(aivenRepository, "aivenRepository no puede ser nulo");
    }

    @Override
    public void save(final Estudiante estudiante) {
        aivenRepository.save(estudiante);
        try {
            localRepository.save(estudiante);
        } catch (RuntimeException ex) {
            log.warn("Guardado en Aiven exitoso, pero fallo en MySQL local: {}", ex.getMessage());
        }
    }

    @Override
    public Optional<Estudiante> findById(final String id) {
        try {
            return aivenRepository.findById(id);
        } catch (RuntimeException ex) {
            log.warn("Fallo al buscar por ID en Aiven, consultando MySQL local: {}", ex.getMessage());
            return localRepository.findById(id);
        }
    }

    @Override
    public Optional<Estudiante> findByEmail(final String email) {
        try {
            return aivenRepository.findByEmail(email);
        } catch (RuntimeException ex) {
            log.warn("Fallo al buscar por correo en Aiven, consultando MySQL local: {}", ex.getMessage());
            return localRepository.findByEmail(email);
        }
    }

    @Override
    public List<Estudiante> findAll() {
        try {
            return aivenRepository.findAll();
        } catch (RuntimeException ex) {
            log.warn("Fallo al listar en Aiven, consultando MySQL local: {}", ex.getMessage());
            return localRepository.findAll();
        }
    }

    @Override
    public void deleteById(final String id) {
        aivenRepository.deleteById(id);
        try {
            localRepository.deleteById(id);
        } catch (RuntimeException ex) {
            log.warn("Eliminado en Aiven, pero fallo al eliminar en MySQL local: {}", ex.getMessage());
        }
    }
}
