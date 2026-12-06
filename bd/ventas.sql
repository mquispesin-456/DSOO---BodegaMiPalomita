CREATE TABLE IF NOT EXISTS ventas (
    numero INTEGER  PRIMARY KEY,
    fecha TIMESTAMP  NOT NULL,
    metodo_pago  VARCHAR(15)  NOT NULL  CHECK (metodo_pago IN ('Efectivo', 'Yape')),
    monto_pagado NUMERIC(10,2) NOT NULL CHECK (monto_pagado >= 0),
    total NUMERIC(10,2)  NOT NULL CHECK (total >= 0),
    vuelto NUMERIC(10,2)  NOT NULL CHECK (vuelto >= 0)
);

CREATE TABLE IF NOT EXISTS detalle_venta (
    numero_venta INTEGER  NOT NULL,
    codigo_producto VARCHAR(10) NOT NULL,
    cantidad  INTEGER  NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(8,2)  NOT NULL CHECK (precio_unitario >= 0),
    PRIMARY KEY (numero_venta, codigo_producto),
    FOREIGN KEY (numero_venta) REFERENCES ventas(numero),
    FOREIGN KEY (codigo_producto) REFERENCES productos(codigo)
);