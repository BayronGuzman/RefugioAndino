USE andes;

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
 ('12345678-5', 'Ana Rojas Soto', '912345678'),
 ('11111111-1', 'Luis Pérez Díaz', '922222222'),
 ('15234567-4', 'Camila Vera Núñez', '933333333');

INSERT INTO equipo (id_tipo, codigo, marca, dias_arriendo, estado, id_cliente, personas, temporada, higienizado) VALUES
 (1, 'CAR-0012', 'Quechua', 3, 'En arriendo', 1, 4, 'Invierno', FALSE),
 (1, 'CAR-0013', 'MSR', 7, 'Reservado', 3, 2, 'Verano', FALSE);
INSERT INTO equipo (id_tipo, codigo, marca, dias_arriendo, estado, id_cliente, confort, relleno, higienizado) VALUES
 (2, 'SAC-0001', 'Marmot', 3, 'Devuelto', 1, -15, 'Pluma', TRUE),
 (2, 'SAC-0002', 'Coleman', 2, 'Reservado', 2, 5, 'Sintético', FALSE);
INSERT INTO equipo (id_tipo, codigo, marca, dias_arriendo, estado, id_cliente, litros, uso) VALUES
 (3, 'MOC-0001', 'Osprey', 3, 'Reservado', 1, 60, 'Alta montaña'),
 (3, 'MOC-0002', 'Deuter', 5, 'En arriendo', 2, 35, 'Trekking');
