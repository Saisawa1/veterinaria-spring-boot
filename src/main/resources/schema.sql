
DROP TABLE IF EXISTS mascota_has_veterinario;
DROP TABLE IF EXISTS consulta;
DROP TABLE IF EXISTS historial_medico;
DROP TABLE IF EXISTS veterinario;
DROP TABLE IF EXISTS mascota;

CREATE TABLE mascota (
    idMascota   INT PRIMARY KEY AUTO_INCREMENT,
    nombre      VARCHAR(80)  NOT NULL,
    especie     ENUM('PERRO','GATO','CONEJO','AVE','REPTIL') NOT NULL,
    raza        VARCHAR(80)  NOT NULL,
    edadAnios   INT          NOT NULL,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE historial_medico (
    idHistorial        INT PRIMARY KEY AUTO_INCREMENT,
    fechaApertura      DATE           NOT NULL,
    alergias           VARCHAR(255)   NOT NULL,
    pesoKg             DECIMAL(5,2)   NOT NULL,
    observaciones      VARCHAR(255)   NOT NULL,
    mascotaIdMascota   INT            NOT NULL UNIQUE,
    FOREIGN KEY (mascotaIdMascota) REFERENCES mascota(idMascota)
);

CREATE TABLE consulta (
    idConsulta         INT PRIMARY KEY AUTO_INCREMENT,
    tipoConsulta       ENUM('GENERAL','VACUNACION','CIRUGIA','URGENCIA') NOT NULL,
    fechaConsulta      DATE           NOT NULL,
    costoTotal         DECIMAL(10,2)  NOT NULL,
    diagnostico        VARCHAR(255)   NOT NULL,
    estadoConsulta     ENUM('PENDIENTE','EN_CURSO','COMPLETADA','CANCELADA') NOT NULL DEFAULT 'PENDIENTE',
    mascotaIdMascota   INT            NOT NULL,
    FOREIGN KEY (mascotaIdMascota) REFERENCES mascota(idMascota)
);

CREATE TABLE veterinario (
    idVeterinario   INT PRIMARY KEY AUTO_INCREMENT,
    nombreCompleto  VARCHAR(100) NOT NULL,
    especialidad    ENUM('MEDICINA_GENERAL','CIRUGIA','DERMATOLOGIA','ODONTOLOGIA','EXOTICOS') NOT NULL,
    numeroLicencia  VARCHAR(30)  NOT NULL UNIQUE,
    disponible      BOOLEAN      NOT NULL DEFAULT TRUE,
    telefono        VARCHAR(20)  NOT NULL
);

CREATE TABLE mascota_has_veterinario (
    mascotaIdMascota        INT NOT NULL,
    veterinarioIdVeterinario INT NOT NULL,
    PRIMARY KEY (mascotaIdMascota, veterinarioIdVeterinario),
    FOREIGN KEY (mascotaIdMascota)         REFERENCES mascota(idMascota),
    FOREIGN KEY (veterinarioIdVeterinario) REFERENCES veterinario(idVeterinario)
);