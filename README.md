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

## Análisis de violaciones SOLID

La tabla se elaboró sobre el código base, antes de aplicar la refactorización. Se identifican violaciones de los cinco principios. Cada fila indica el principio, la clase y el método donde se manifiesta la violación, el problema identificado y el cambio futuro que esa estructura vuelve difícil.

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|---|---|---|---|
| **SRP — Responsabilidad única** | `ParqueaderoService` (`registrarEntrada`, `registrarSalida`, `cerrarCaja`, `generarReporteMensual`, `enviarCorreoPromocional`) | Una sola clase calcula permanencia y tarifas, aplica descuentos, procesa medios de pago, imprime tiquetes, notifica por correo, acumula la caja, genera el reporte y envía promociones. Además crea el repositorio y el notificador. | Cambiar el formato del tiquete, el canal de notificación, la persistencia o una tarifa obliga a modificar la misma clase y arriesga romper otros flujos; las pruebas de una responsabilidad arrastran las demás. |
| **OCP — Abierto/cerrado** | `ParqueaderoService.registrarEntrada` y `ParqueaderoService.registrarSalida` | Los cupos se deciden con un `switch` sobre `vehiculo.getTipo()` y las tarifas con `if/else` sobre `registro.tipo`. Agregar un tipo de vehículo obliga a editar los condicionales existentes. | Agregar la camioneta exige tocar entrada, salida y reporte; si se olvida una rama, el vehículo se registra con tarifa cero o sin cupo, y la salida deja de coincidir. |
| **OCP — Abierto/cerrado** | `ParqueaderoService.registrarSalida` y `ParqueaderoService.cerrarCaja` | El medio de pago se resuelve con un `switch` sobre `medioPago`; los totales de caja son campos fijos (`totalEfectivo`, `totalTarjeta`, `totalNequi`) y el cierre imprime solo esos tres. | Agregar Daviplata obliga a crear otro campo, otra rama del `switch`, otra línea del cierre y otra validación; el código existente se modifica en varios puntos y es fácil dejar el total inconsistente. |
| **OCP — Abierto/cerrado** | `ParqueaderoService.registrarSalida` (`isEstudiante` e `instanceof ClienteMensualidad`) | Las reglas de cobro por tipo de cliente están en condicionales del servicio: el descuento de estudiante y la exención de mensualidad. | Agregar una categoría de cliente (convenio, empleado, cortesía) obliga a modificar el cobro y la impresión del tiquete; la regla de cada cliente queda dispersa y es fácil cobrar de más o de menos. |
| **LSP — Sustitución de Liskov** | `Bicicleta.getPlaca` | `Bicicleta` hereda de `Vehiculo`, pero `getPlaca()` lanza `UnsupportedOperationException` porque una bicicleta no tiene placa. `registrarEntrada` necesita un `instanceof Bicicleta` para usar `getCodigoFicha()`. | Cualquier cliente que reciba un `Vehiculo` no puede confiar en `getPlaca()`; agregar otro vehículo sin placa multiplica los `instanceof` y cambiar el contrato de identificación rompe a las subclases. |
| **LSP — Sustitución de Liskov** | `ClienteMensualidad.pagar` | `ClienteMensualidad` hereda de `Cliente`, pero `pagar(double)` lanza `UnsupportedOperationException`. El servicio pregunta con `instanceof ClienteMensualidad` antes de cobrar y antes de imprimir el valor. | Un cliente exento nuevo (por ejemplo, convenio empresarial) obliga a repetir el `instanceof` en el cobro y en la impresión; el contrato `Cliente.pagar` deja de ser confiable y el código se llena de casos especiales. |
| **ISP — Segregación de interfaces** | `OperacionesParqueadero`, `Taquillero` y `Administrador` | La interfaz agrupa entrada, salida, caja, reporte y notificación. `Taquillero` se ve obligado a implementar `cerrarCaja` (lanza excepción), `generarReporteMensual` y `enviarCorreoPromocional` (vacíos); `Administrador` implementa `registrarEntrada` y `registrarSalida` con excepciones. | Agregar una operación a la interfaz obliga a todos los roles a implementarla aunque no la usen; separar taquillero y administrador, o crear un auditor, exige modificar clases que no tienen relación con la nueva capacidad. |
| **DIP — Inversión de dependencias** | `ParqueaderoService` (atributos `repositorio` y `notificador`) | El servicio crea sus dependencias con `new RepositorioMemoria()` y `new NotificadorCorreo()` y depende de esas clases concretas; no hay interfaces para repositorio ni notificador, y la impresión está dentro del servicio. | Cambiar a persistencia en base de datos, a otro canal de notificación o a otra forma de imprimir obliga a modificar el servicio; no se pueden sustituir fakes en pruebas y el ensamblaje queda repartido entre `Main` y el servicio. |

Las violaciones se concentran en `ParqueaderoService`: reúne responsabilidades, decide por tipo con condicionales y crea sus dependencias. Las jerarquías de vehículos y clientes tampoco cumplen los contratos que heredan. La refactorización corrige estos puntos sin cambiar el escenario ni la salida.
