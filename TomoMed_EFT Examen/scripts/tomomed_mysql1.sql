CREATE DATABASE IF NOT EXISTS tomomed CHARACTER SET utf8mb4;
USE tomomed;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS muestra;
DROP TABLE IF EXISTS paciente;
DROP TABLE IF EXISTS centro;
DROP TABLE IF EXISTS prevision;

CREATE TABLE centro (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE prevision (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(10) NOT NULL UNIQUE
);

INSERT INTO centro (nombre) VALUES
  ('Santiago Centro'),('Providencia'),('Las Condes'),('Ñuñoa'),('Maipú'),('La Florida'),
  ('Puente Alto'),('Valparaíso'),('Viña del Mar'),('Quilpué'),('Villa Alemana'),('San Antonio');

INSERT INTO prevision (nombre) VALUES ('Fonasa'),('Isapre'),('Particular');

CREATE TABLE paciente (
  id INT AUTO_INCREMENT PRIMARY KEY,
  rut VARCHAR(10) NOT NULL UNIQUE,
  nombre VARCHAR(100) NOT NULL,
  nacimiento DATE NOT NULL,
  telefono CHAR(9) NOT NULL
);

CREATE TABLE muestra (
  codigo CHAR(8) PRIMARY KEY,
  tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('Sangre','Orina','Molecular')),
  fecha_toma DATE NOT NULL,
  id_centro INT NOT NULL,
  id_prevision INT NOT NULL,
  ayuno BOOLEAN NOT NULL,
  estado VARCHAR(15) NOT NULL CHECK (estado IN ('RECEPCIONADA','EN_ANALISIS','VALIDADA','ENTREGADA')),
  id_paciente INT NOT NULL,
  volumen DECIMAL(6,1) CHECK (volumen IS NULL OR volumen > 0),
  tubo VARCHAR(10) CHECK (tubo IS NULL OR tubo IN ('LILA','ROJA','CELESTE')),
  recoleccion VARCHAR(15) CHECK (recoleccion IS NULL OR recoleccion IN ('PRIMERA_ORINA','AISLADA','HORAS_24')),
  hisopado VARCHAR(15) CHECK (hisopado IS NULL OR hisopado IN ('NASOFARINGEO','FARINGEO','CULTIVO')),
  urgencia VARCHAR(10) CHECK (urgencia IS NULL OR urgencia IN ('NORMAL','URGENTE')),
  FOREIGN KEY (id_paciente) REFERENCES paciente(id),
  FOREIGN KEY (id_centro) REFERENCES centro(id),
  FOREIGN KEY (id_prevision) REFERENCES prevision(id)
);
