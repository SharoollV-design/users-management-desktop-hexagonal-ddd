# users-management-desktop-hexagonal-ddd

Aplicación de consola en Java 17 con arquitectura hexagonal (Ports and Adapters) y enfoque Domain-Driven Design (DDD) para gestión de usuarios, consultas académicas del Caso de Estudio Asignado (CEA), exportación de reportes en múltiples formatos y notificación por correo electrónico mediante SMTP.

## Arquitectura y módulos

- **Dominio (`domain`):** modelos y excepciones del negocio (incluyendo `EmailDestinationModel`).
- **Aplicación (`application`):** casos de uso, puertos de entrada/salida (`EmailSenderPort`, `ReportExportStrategy`, consultas CEA) y servicios (`ReportEmailNotificationService`).
- **Infraestructura (`infrastructure`):** adaptadores de consola (`MenuConsultasCea`, `ExportacionYNotificacionCea`), persistencia JDBC contra base de datos relacional remota (sin ORM), estrategias de exportación (`JSON`, `XLSX`, `PDF`) y adaptador de correo (`JavaMailEmailSenderAdapter`).

## Base de datos remota y scripts SQL

La aplicación se conecta mediante JDBC (`PreparedStatement`) a una base de datos relacional externa MySQL en Aiven.

- **Scripts DDL y DML:** DDL: sql/01_ddl_cea.sql  y DML: sql/02_dml_cea.sql

## Consultas implementadas del CEA

| # | Consulta / Enunciado original | Filtros de entrada | Tipo de consulta (JDBC) | Resultado esperado (datos de prueba) |
| --- | --- | --- | --- | --- |
| 1 | Resultados y calificaciones registradas por alumno en el CEA | Código del alumno (ej. `ALU008`) | Filtro parametrizado (`PreparedStatement`) | Para `ALU008` se retornan 3 registros: `4.50` (`Parcial 1` / `Hexagonal y Puertos`), `4.20` (`Taller Practico` / `Consultas SQL y Joins`) y `3.80` (`Examen Final` / `Modelado y Agregaciones`). |
| 2 | Prácticas asociadas a una asignatura y su profesor diseñador | Código o ID de asignatura (ej. `BDA-202` / `id_asignatura = 2`) | Cruce entre tablas (`JOIN`) | Para `BDA-202` (`Bases de Datos Avanzadas`) se obtienen `Consultas SQL y Joins` (`35.00%`) y `Modelado y Agregaciones` (`35.00%`), diseñadas por `Carlos Alberto Mendoza Rios`. |
| 3 | Temas vinculados a una práctica específica del CEA | ID o nombre de práctica (ej. `id_practica = 3` / `Modelado y Agregaciones`) | Cruce entre tablas (`JOIN`) | Para `Modelado y Agregaciones` (`id_practica = 3`) se devuelven los temas `PreparedStatement JDBC` y `Agregaciones SQL`. |
| 4 | Promedio de notas y cantidad de resultados por alumno | Código del alumno (ej. `ALU008`) | Agregación (`AVG`, `COUNT`) | Para `ALU008` se obtienen `3` resultados y promedio `4.17`. |
| 5 | Conteo de prácticas y controles por asignatura o profesor | ID de profesor o asignatura (ej. `id_profesor = 1` / `id_asignatura = 2`) | Agregación con cruce (`COUNT`, `GROUP BY`) | Para el profesor `1` (`Carlos Alberto Mendoza Rios`) se reflejan las asignaturas `1` y `2`, sus prácticas y los controles registrados. |

## Exportación y notificaciones por correo

- **Formatos soportados (patrón Strategy):** JSON (`.json`), Excel (`.xlsx`) y PDF (`.pdf`), guardados en el directorio de reportes.
- **Notificación SMTP:** envía el asunto, fecha, formato y cantidad de registros, adjuntando el archivo generado cuando exista, sin incluir contraseñas ni secretos en el mensaje.
- **Manejo de fallos:**
  - Si falla la conexión a la base de datos remota, se informa el error y se permite volver al menú.
  - Si falla el envío del correo, se conserva el archivo exportado y se informa por separado el estado de la exportación y el de la notificación.

## Variables de entorno

Configura estas variables fuera del repositorio antes de ejecutar la aplicación (no subas contraseñas ni claves reales a Git):

- `AIVEN_DB_URL`: cadena JDBC de conexión a la base de datos remota.
- `AIVEN_DB_USER`: usuario de la base de datos.
- `AIVEN_DB_PASSWORD`: contraseña de la base de datos.
- `SMTP_HOST`: servidor SMTP (por ejemplo, `smtp.gmail.com` o `smtp-relay.brevo.com`).
- `SMTP_PORT`: puerto SMTP (por ejemplo, `587`).
- `SMTP_USERNAME`: usuario o cuenta SMTP.
- `SMTP_PASSWORD`: contraseña o contraseña de aplicación SMTP.
- `SMTP_FROM_ADDRESS`: dirección de correo remitente.
- `SMTP_FROM_NAME`: nombre visible del remitente.
- `CEA_REPORT_EMAIL_TO`: correo electrónico destinatario de prueba.
- `CEA_REPORT_EMAIL_NAME`: nombre del destinatario de prueba.
