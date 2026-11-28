CREATE TABLE usuario (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  rol VARCHAR(20) NOT NULL,
  carrera VARCHAR(80),
  slug VARCHAR(80) NOT NULL UNIQUE,
  bio VARCHAR(300),
  creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE etiqueta (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE pregunta (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  autor_id BIGINT NOT NULL,
  titulo VARCHAR(200) NOT NULL,
  contenido TEXT NOT NULL,
  resuelta BOOLEAN NOT NULL DEFAULT FALSE,
  creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  actualizado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (autor_id) REFERENCES usuario(id)
);

CREATE TABLE pregunta_etiqueta (
  pregunta_id BIGINT NOT NULL,
  etiqueta_id BIGINT NOT NULL,
  PRIMARY KEY (pregunta_id, etiqueta_id),
  FOREIGN KEY (pregunta_id) REFERENCES pregunta(id) ON DELETE CASCADE,
  FOREIGN KEY (etiqueta_id) REFERENCES etiqueta(id)
);

CREATE TABLE respuesta (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  pregunta_id BIGINT NOT NULL,
  autor_id BIGINT NOT NULL,
  explicacion TEXT NOT NULL,
  codigo TEXT,
  lenguaje VARCHAR(30),
  validada BOOLEAN NOT NULL DEFAULT FALSE,
  validada_por BIGINT,
  validada_en DATETIME,
  creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (pregunta_id) REFERENCES pregunta(id) ON DELETE CASCADE,
  FOREIGN KEY (autor_id) REFERENCES usuario(id),
  FOREIGN KEY (validada_por) REFERENCES usuario(id)
);

CREATE TABLE voto (
  usuario_id BIGINT NOT NULL,
  respuesta_id BIGINT NOT NULL,
  creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (usuario_id, respuesta_id),
  FOREIGN KEY (usuario_id) REFERENCES usuario(id),
  FOREIGN KEY (respuesta_id) REFERENCES respuesta(id) ON DELETE CASCADE
);

CREATE TABLE adjunto (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  clave_s3 VARCHAR(255) NOT NULL UNIQUE,
  nombre_original VARCHAR(255) NOT NULL,
  tipo_mime VARCHAR(80) NOT NULL,
  tamano_bytes BIGINT NOT NULL,
  subido_por BIGINT NOT NULL,
  pregunta_id BIGINT,
  respuesta_id BIGINT,
  creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (subido_por) REFERENCES usuario(id),
  FOREIGN KEY (pregunta_id) REFERENCES pregunta(id) ON DELETE CASCADE,
  FOREIGN KEY (respuesta_id) REFERENCES respuesta(id) ON DELETE CASCADE
);

CREATE INDEX idx_respuesta_autor_validada ON respuesta (autor_id, validada);
CREATE INDEX idx_pregunta_creado ON pregunta (creado_en);

INSERT INTO etiqueta (nombre) VALUES ('Java'), ('Spring Boot'), ('React'),
  ('JavaScript'), ('SQL'), ('MySQL'), ('Python'), ('Git'), ('HTML y CSS'), ('Redes');
