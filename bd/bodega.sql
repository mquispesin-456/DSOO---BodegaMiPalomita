CREATE TABLE IF NOT EXISTS productos (
    codigo            VARCHAR(10)  PRIMARY KEY,
    nombre            VARCHAR(100) NOT NULL,
    precio            NUMERIC(8,2) NOT NULL CHECK (precio >= 0),
    stock             INTEGER      NOT NULL CHECK (stock >= 0),
    stock_minimo      INTEGER      NOT NULL CHECK (stock_minimo >= 0),
    tipo              VARCHAR(15)  NOT NULL
                      CHECK (tipo IN ('PERECIBLE', 'NO_PERECIBLE')),
    fecha_vencimiento DATE
);

INSERT INTO productos (codigo, nombre, precio, stock, stock_minimo, tipo, fecha_vencimiento)
VALUES
    ('A01', 'Arroz',    4.50, 30, 10, 'NO_PERECIBLE', NULL),
    ('F01', 'Fideos',   3.00, 12, 10, 'NO_PERECIBLE', NULL),
    ('G01', 'Galletas', 1.50, 40, 10, 'NO_PERECIBLE', NULL),
    ('L01', 'Leche',    4.20,  5,  8, 'PERECIBLE', CURRENT_DATE + 3)
ON CONFLICT (codigo) DO NOTHING;