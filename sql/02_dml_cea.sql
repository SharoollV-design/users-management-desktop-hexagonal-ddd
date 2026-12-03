INSERT IGNORE INTO asignatura (id_asignatura, nombre, codigo, creditos) VALUES
(1, 'Arquitectura de Software', 'ARQ-101', 4),
(2, 'Bases de Datos Avanzadas', 'BDA-202', 3),
(3, 'Ingenieria de Requisitos', 'IDR-303', 3);

INSERT IGNORE INTO evaluacion (id_evaluacion, tipo_evaluacion, fecha, ponderacion_componente1, ponderacion_componente2) VALUES
(1, 'Parcial 1', '2026-10-15', 50.00, 50.00),
(2, 'Taller Practico', '2026-11-05', 40.00, 60.00),
(3, 'Examen Final', '2026-11-25', 50.00, 50.00);

INSERT IGNORE INTO practica (id_practica, nombre, porcentaje, fecha_entrega, id_asignatura) VALUES
(1, 'Hexagonal y Puertos', 30.00, '2026-10-20', 1),
(2, 'Consultas SQL y Joins', 35.00, '2026-11-10', 2),
(3, 'Modelado y Agregaciones', 35.00, '2026-11-20', 2),
(4, 'Matriz de Requisitos', 40.00, '2026-11-15', 3);

INSERT IGNORE INTO tema (id_tema, nombre, descripcion) VALUES
(1, 'Arquitectura Hexagonal', 'Separacion de dominio, puertos y adaptadores'),
(2, 'PreparedStatement JDBC', 'Consultas parametrizadas seguras contra inyeccion SQL'),
(3, 'Agregaciones SQL', 'Uso de GROUP BY, COUNT, AVG y SUM en reportes'),
(4, 'Trazabilidad de Requisitos', 'Relacion entre requisitos funcionales y no funcionales');

INSERT IGNORE INTO practica_tema (id_practica, id_tema) VALUES
(1, 1),
(2, 2),
(3, 2),
(3, 3),
(4, 4);

INSERT IGNORE INTO profesor (id_profesor, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, correo, identificacion) VALUES
(1, 'Carlos', 'Alberto', 'Mendoza', 'Rios', 'cmendoza@cea.edu.co', '1045001'),
(2, 'Diana', 'Marcela', 'Castro', 'Paz', 'dcastro@cea.edu.co', '1045002');

INSERT IGNORE INTO disena (id_profesor, id_asignatura) VALUES
(1, 1),
(1, 2),
(2, 3);

INSERT IGNORE INTO control (id_profesor, id_practica, observacion, fecha_control) VALUES
(1, 1, 'Entrega verificada en repositorio', '2026-10-21'),
(1, 2, 'Pruebas de conexion verificadas', '2026-11-11'),
(2, 4, 'Revision de criterios completada', '2026-11-16');

INSERT IGNORE INTO resultado (id_resultado, nota, id_alumno, id_evaluacion, id_practica, nota_componente1, nota_componente2) VALUES
(1, 4.50, 'ALU008', 1, 1, 4.40, 4.60),
(2, 4.20, 'ALU008', 2, 2, 4.00, 4.33),
(3, 3.80, 'ALU008', 3, 3, 3.70, 3.90);