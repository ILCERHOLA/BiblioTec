-- ---------------------------------------------------------------------
-- BiblioTec - Migración: tabla de avisos por correo (RF-12, RN-12)
-- Ejecutar UNA vez en la base ya existente (local y TiDB Cloud). No borra datos.
--   mysql -u root -p bd_bibliotec < db/migracion_notificaciones.sql
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notificacion (
  id_notificacion  INT         NOT NULL AUTO_INCREMENT,
  tipo             VARCHAR(30) NOT NULL,             -- vencimiento_prestamo | recojo_reserva
  id_referencia    INT         NOT NULL,             -- id del préstamo o de la reserva avisada
  id_usuario       INT         NOT NULL,
  fecha_envio      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  modo             VARCHAR(10) NOT NULL,             -- smtp | simulado
  PRIMARY KEY (id_notificacion),
  UNIQUE KEY uq_notificacion (tipo, id_referencia),  -- un solo aviso por préstamo o reserva
  KEY idx_notificacion_usuario (id_usuario),
  CONSTRAINT fk_notificacion_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;
