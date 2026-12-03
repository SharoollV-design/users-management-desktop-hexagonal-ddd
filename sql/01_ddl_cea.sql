CREATE TABLE IF NOT EXISTS alumno (
    id_codigo VARCHAR(20) NOT NULL PRIMARY KEY,
    primer_nombre VARCHAR(50),
    segundo_nombre VARCHAR(50),
    primer_apellido VARCHAR(50),
    segundo_apellido VARCHAR(50),
    correo VARCHAR(100),
    identificacion VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS asignatura (
    id_asignatura BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    creditos INT
);

CREATE TABLE IF NOT EXISTS evaluacion (
    id_evaluacion BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tipo_evaluacion VARCHAR(50) NOT NULL,
    fecha DATE NOT NULL,
    ponderacion_componente1 DECIMAL(5,2),
    ponderacion_componente2 DECIMAL(5,2)
);

CREATE TABLE IF NOT EXISTS practica (
    id_practica BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    porcentaje DECIMAL(5,2),
    fecha_entrega DATE,
    id_asignatura BIGINT,
    CONSTRAINT fk_practica_asignatura
        FOREIGN KEY (id_asignatura) REFERENCES asignatura(id_asignatura)
);

CREATE TABLE IF NOT EXISTS tema (
    id_tema BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS practica_tema (
    id_practica BIGINT NOT NULL,
    id_tema BIGINT NOT NULL,
    PRIMARY KEY (id_practica, id_tema),
    CONSTRAINT fk_pt_practica
        FOREIGN KEY (id_practica) REFERENCES practica(id_practica),
    CONSTRAINT fk_pt_tema
        FOREIGN KEY (id_tema) REFERENCES tema(id_tema)
);

CREATE TABLE IF NOT EXISTS profesor (
    id_profesor BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    primer_nombre VARCHAR(50),
    segundo_nombre VARCHAR(50),
    primer_apellido VARCHAR(50),
    segundo_apellido VARCHAR(50),
    correo VARCHAR(150),
    identificacion VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS disena (
    id_profesor BIGINT NOT NULL,
    id_asignatura BIGINT NOT NULL,
    PRIMARY KEY (id_profesor, id_asignatura),
    CONSTRAINT fk_disena_profesor
        FOREIGN KEY (id_profesor) REFERENCES profesor(id_profesor),
    CONSTRAINT fk_disena_asignatura
        FOREIGN KEY (id_asignatura) REFERENCES asignatura(id_asignatura)
);

CREATE TABLE IF NOT EXISTS control (
    id_control BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_profesor BIGINT,
    id_practica BIGINT,
    observacion VARCHAR(255),
    fecha_control DATE,
    CONSTRAINT fk_control_profesor
        FOREIGN KEY (id_profesor) REFERENCES profesor(id_profesor),
    CONSTRAINT fk_control_practica
        FOREIGN KEY (id_practica) REFERENCES practica(id_practica)
);

CREATE TABLE IF NOT EXISTS resultado (
    id_resultado BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nota DECIMAL(3,2),
    id_alumno VARCHAR(20),
    id_evaluacion BIGINT,
    id_practica BIGINT,
    nota_componente1 DECIMAL(3,2),
    nota_componente2 DECIMAL(3,2),
    CONSTRAINT fk_resultado_alumno
        FOREIGN KEY (id_alumno) REFERENCES alumno(id_codigo),
    CONSTRAINT fk_resultado_evaluacion
        FOREIGN KEY (id_evaluacion) REFERENCES evaluacion(id_evaluacion),
    CONSTRAINT fk_resultado_practica
        FOREIGN KEY (id_practica) REFERENCES practica(id_practica)
);