# El Parque Park

Sistema de parqueadero **El Parque** desarrollado en Java 21. Gestiona la entrada y salida de carros, motos y bicicletas, calcula el valor a pagar, recibe pagos en efectivo, con tarjeta y por Nequi, imprime los tiquetes, notifica a los clientes por correo, cierra la caja y genera el reporte mensual.

El objetivo del repositorio es refactorizar el sistema aplicando los principios SOLID, sin frameworks ni librerías externas.

## Requisitos

- JDK 21 o superior.
- `javac` y `java` disponibles en el `PATH`.
- Bash para ejecutar el script de verificación.

## Estructura del proyecto

```text
.
├── src/
│   └── parqueadero/
│       ├── app/            # Punto de entrada y escenario
│       ├── modelo/         # Clientes, vehículos y registros
│       ├── notificacion/   # Notificación por correo
│       ├── repositorio/    # Almacenamiento en memoria
│       ├── roles/          # Taquillero y administrador
│       └── servicio/       # Lógica del parqueadero
├── scripts/
│   └── verificar.sh        # Compila, ejecuta y compara la salida
├── salida-esperada.txt     # Salida de referencia del escenario base
└── README.md
```

## Compilar y ejecutar

```bash
javac --release 21 -d out $(find src -name "*.java")
java -cp out parqueadero.app.Main
```

## Verificar la salida

`scripts/verificar.sh` compila el proyecto, ejecuta `Main` y compara la salida con el archivo de referencia:

```bash
./scripts/verificar.sh
```

Por defecto compara con `salida-esperada.txt`. También se puede indicar otro archivo:

```bash
./scripts/verificar.sh salida-esperada.txt
```

Si la salida coincide, el script termina con:

```text
OK: la salida coincide con salida-esperada.txt
```

Si hay diferencias, `diff` muestra las líneas que no coinciden y el script termina con error.

## Escenario

La clase `Main` registra el escenario del parqueadero: entradas, salidas, cierre de caja, reporte mensual y envío de promociones. El orden de los clientes, vehículos, horas y medios de pago se conserva para poder comparar la salida con la referencia.
