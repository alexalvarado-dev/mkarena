-- MKArena · V2 (Sprint 1): landing pública, cupo de torneo y estilo de luchador.
-- Migración aditiva y compatible con datos existentes (se despliega junto a las entidades).

ALTER TABLE luchadores ADD COLUMN estilo VARCHAR(40) NOT NULL DEFAULT 'Equilibrado';

ALTER TABLE torneos ADD COLUMN fecha_inicio DATE;
ALTER TABLE torneos ADD COLUMN arena_id BIGINT;
ALTER TABLE torneos ADD COLUMN cupo_max INT NOT NULL DEFAULT 16;
ALTER TABLE torneos ADD CONSTRAINT fk_torneo_arena FOREIGN KEY (arena_id) REFERENCES arenas(id);
ALTER TABLE torneos ADD CONSTRAINT ck_torneo_cupo CHECK (cupo_max BETWEEN 2 AND 128);
CREATE INDEX ix_torneo_estado_fecha ON torneos (estado, fecha_inicio);

-- Backfill de torneos existentes (idempotente).
UPDATE torneos SET fecha_inicio = CURRENT_DATE + 14 WHERE fecha_inicio IS NULL;
UPDATE torneos SET arena_id = (SELECT MIN(id) FROM arenas) WHERE arena_id IS NULL
  AND EXISTS (SELECT 1 FROM arenas);

-- Normalización de la semilla antigua: sustituye nombres de franquicias por datos originales.
-- En una base nueva estas sentencias no afectan filas; en una base ya sembrada evitan material con copyright.
UPDATE luchadores SET nombre = 'Kael Vandor', estilo = 'Bruiser', descripcion = 'Forjado entre ceniza y hierro; avanza sin retroceder.'
 WHERE nombre = 'Scorpion';
UPDATE luchadores SET nombre = 'Nyra Voss', estilo = 'Ágil', descripcion = 'Danza entre sombras y golpea antes de ser vista.'
 WHERE nombre = 'Sub-Zero';
UPDATE luchadores SET nombre = 'Orin Tal', estilo = 'Defensivo', descripcion = 'Guardián de marea; resiste y contraataca.'
 WHERE nombre = 'Raiden';
UPDATE luchadores SET nombre = 'Sera Ilyan', estilo = 'Técnico', descripcion = 'Precisión solar en cada movimiento.'
 WHERE nombre = 'Liu Kang';

UPDATE movimientos SET nombre = 'Especial de Kael' WHERE nombre = 'Especial de Scorpion';
UPDATE movimientos SET nombre = 'Especial de Nyra' WHERE nombre = 'Especial de Sub-Zero';
UPDATE movimientos SET nombre = 'Especial de Orin' WHERE nombre = 'Especial de Raiden';
UPDATE movimientos SET nombre = 'Especial de Sera' WHERE nombre = 'Especial de Liu Kang';

UPDATE arenas SET nombre = 'Coliseo Umbra', descripcion = 'Anfiteatro de piedra negra bajo luces de eclipse.'
 WHERE nombre = 'El Templo';
UPDATE arenas SET nombre = 'Foso de Cristal', descripcion = 'Plataforma de cristal sobre una fosa profunda.'
 WHERE nombre = 'La Fosa';

UPDATE torneos SET nombre = 'Copa Ascenso', descripcion = 'Round-robin: todos se enfrentan una vez y clasifica quien más puntos sume.',
       formato = 'ROUND_ROBIN', estado = 'ABIERTO', fecha_inicio = CURRENT_DATE + 7
 WHERE nombre = 'Cuadrangular · Todos contra todos';
UPDATE torneos SET nombre = 'Reto de las Cenizas', descripcion = 'Eliminación directa: perder una vez deja fuera del torneo.',
       formato = 'ELIMINACION_SIMPLE', estado = 'ABIERTO', fecha_inicio = CURRENT_DATE + 14
 WHERE nombre = 'Copa Mortal Kombat · Eliminación simple';
UPDATE torneos SET nombre = 'Liga del Eclipse', descripcion = 'Doble eliminación con llave de ganadores y de perdedores.',
       formato = 'DOBLE_ELIMINACION', estado = 'CERRADO', fecha_inicio = CURRENT_DATE - 10
 WHERE nombre = 'Liga de Campeones · Doble eliminación';
