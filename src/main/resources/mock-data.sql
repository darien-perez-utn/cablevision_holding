-- mock-data.sql
-- Datos de prueba optimizados para entorno de desarrollo
-- Evita DROP/CREATE para no borrar datos reales. Usa en BD de desarrollo.

-- ------------------
-- PAISES
-- ------------------
INSERT INTO pais (nombre, capital, numero_habitantes, pib) VALUES
  ('Argentina','Buenos Aires',45000000,487000000000.0),
  ('Brasil','Brasilia',215000000,1920000000000.0),
  ('Chile','Santiago',19000000,317000000000.0),
  ('Uruguay','Montevideo',3500000,60000000000.0)
;

-- ------------------
-- AREAS
-- ------------------
INSERT INTO area (nombre, descripcion) VALUES
  ('Tecnología','Desarrollo y soporte técnico'),
  ('Marketing','Estrategias de mercado'),
  ('Ventas','Gestión comercial'),
  ('Soporte','Atención al cliente')
;

-- ------------------
-- EMPRESAS (usa subconsultas con LIMIT 1 para evitar error si hay duplicados)
-- ------------------
INSERT INTO empresa (nombre, fecha_entrada, facturacion_anual, numero_vendedores, pais_id) VALUES
  ('CableVisión Argentina','2020-01-15',5000000.0,10,(SELECT id FROM pais WHERE nombre='Argentina' ORDER BY id LIMIT 1)),
  ('CableVisión Chile','2021-06-01',2000000.0,6,(SELECT id FROM pais WHERE nombre='Chile' ORDER BY id LIMIT 1)),
  ('CableVisión Uruguay','2022-03-01',1500000.0,5,(SELECT id FROM pais WHERE nombre='Uruguay' ORDER BY id LIMIT 1))
;

-- ------------------
-- VENDEDORES (bulk insert, >= 6)
-- ------------------
INSERT INTO vendedor (codigo_vendedor, nombre, direccion, fecha_captacion, empresa_id) VALUES
  ('VEN-001','Juan Gómez','Calle Falsa 456','2023-06-01',(SELECT id FROM empresa WHERE nombre='CableVisión Argentina' ORDER BY id LIMIT 1)),
  ('VEN-002','Lucía Fernández','Av. Libertad 123','2024-02-10',(SELECT id FROM empresa WHERE nombre='CableVisión Argentina' ORDER BY id LIMIT 1)),
  ('VEN-003','Sofía Ruiz','Calle 123','2023-05-15',(SELECT id FROM empresa WHERE nombre='CableVisión Uruguay' ORDER BY id LIMIT 1)),
  ('VEN-004','Carlos Ramírez','Av. Central 89','2022-11-20',(SELECT id FROM empresa WHERE nombre='CableVisión Chile' ORDER BY id LIMIT 1)),
  ('VEN-005','Mariana López','Pasaje 45','2024-01-05',(SELECT id FROM empresa WHERE nombre='CableVisión Chile' ORDER BY id LIMIT 1)),
  ('VEN-006','Diego Torres','Callejón 7','2023-09-10',(SELECT id FROM empresa WHERE nombre='CableVisión Argentina' ORDER BY id LIMIT 1))
;

-- ------------------
-- ASESORES (bulk insert, >= 6)
-- ------------------
INSERT INTO asesor (codigo_asesor, nombre, direccion, titulacion) VALUES
  ('ASE-001','María Pérez','Av. Siempre Viva 123','Lic. en Ventas'),
  ('ASE-002','Carlos Díaz','Av. Central 89','Ing. Comercial'),
  ('ASE-003','Ana Morales','Calle 10','Lic. en Marketing'),
  ('ASE-004','Pablo Hernández','Av. 9 de Julio 100','Lic. en Soporte'),
  ('ASE-005','Santiago Vega','Calle Real 77','Lic. en Telecom'),
  ('ASE-006','Lucía Blanco','Av. Corrientes 200','Lic. en Gestión')
;

-- ------------------
-- RELACIONES Asesor <-> Empresa
-- Se usan subconsultas con LIMIT 1 para obtener los ids creados arriba
-- ------------------
INSERT INTO asesor_empresa (asesor_id, empresa_id) VALUES
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-001' ORDER BY id LIMIT 1), (SELECT id FROM empresa WHERE nombre='CableVisión Argentina' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-002' ORDER BY id LIMIT 1), (SELECT id FROM empresa WHERE nombre='CableVisión Chile' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-003' ORDER BY id LIMIT 1), (SELECT id FROM empresa WHERE nombre='CableVisión Uruguay' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-004' ORDER BY id LIMIT 1), (SELECT id FROM empresa WHERE nombre='CableVisión Argentina' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-005' ORDER BY id LIMIT 1), (SELECT id FROM empresa WHERE nombre='CableVisión Chile' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-006' ORDER BY id LIMIT 1), (SELECT id FROM empresa WHERE nombre='CableVisión Uruguay' ORDER BY id LIMIT 1))
;

-- ------------------
-- RELACIONES Asesor <-> Area
-- ------------------
INSERT INTO asesor_area (asesor_id, area_id) VALUES
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-001' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Ventas' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-003' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Marketing' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-004' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Soporte' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-005' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Tecnología' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-002' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Ventas' ORDER BY id LIMIT 1)),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-006' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Marketing' ORDER BY id LIMIT 1))
;

-- ------------------
-- RELACIONES Empresa <-> Area
-- ------------------
INSERT INTO empresa_area (empresa_id, area_id) VALUES
  ((SELECT id FROM empresa WHERE nombre='CableVisión Argentina' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Ventas' ORDER BY id LIMIT 1)),
  ((SELECT id FROM empresa WHERE nombre='CableVisión Argentina' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Tecnología' ORDER BY id LIMIT 1)),
  ((SELECT id FROM empresa WHERE nombre='CableVisión Chile' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Marketing' ORDER BY id LIMIT 1)),
  ((SELECT id FROM empresa WHERE nombre='CableVisión Uruguay' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Soporte' ORDER BY id LIMIT 1))
;

-- ------------------
-- ASIGNACIONES
-- ------------------
INSERT INTO asignacion (asesor_id, empresa_id, area_id, fecha_inicio) VALUES
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-001' ORDER BY id LIMIT 1), (SELECT id FROM empresa WHERE nombre='CableVisión Argentina' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Ventas' ORDER BY id LIMIT 1),'2024-01-10'),
  ((SELECT id FROM asesor WHERE codigo_asesor='ASE-003' ORDER BY id LIMIT 1), (SELECT id FROM empresa WHERE nombre='CableVisión Uruguay' ORDER BY id LIMIT 1), (SELECT id FROM area WHERE nombre='Marketing' ORDER BY id LIMIT 1),'2024-02-01')
;

-- ------------------
-- EJEMPLO: Asignar captador (vendedor.captador_id)
-- ------------------
UPDATE vendedor
SET captador_id = (SELECT id FROM vendedor WHERE codigo_vendedor='VEN-001' ORDER BY id LIMIT 1)
WHERE codigo_vendedor = 'VEN-006'
;

-- ------------------
-- COMPROBACIONES RÁPIDAS
-- ------------------
-- SELECT COUNT(*) FROM pais;
-- SELECT id, nombre FROM pais;
-- SELECT id, nombre FROM empresa;
-- SELECT id, codigo_vendedor, nombre FROM vendedor;

-- FIN
