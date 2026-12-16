# El Parque Park

Sistema de parqueadero **El Parque** desarrollado en Java 21. Gestiona la entrada y salida de
carros, motos, bicicletas y camionetas, calcula el valor a pagar por hora o fracción, recibe pagos
en efectivo, con tarjeta, por Nequi y por Daviplata, imprime los tiquetes, avisa a los clientes por
correo (hoy el envío se simula en consola), cierra la caja, genera el reporte mensual y envía
promociones.

El objetivo del repositorio es refactorizar el sistema aplicando los principios SOLID, sin
frameworks ni librerías externas.

## Requisitos

- JDK 21 o superior.
- `javac` y `java` disponibles en el `PATH`.
- Bash 4.4 o superior para los scripts.
- En Linux: GNU `grep` con soporte de PCRE (`grep -P`), `awk`, `realpath` de GNU coreutils y un
  locale UTF-8 (el script de pruebas fija `LC_ALL=C.UTF-8`).

## Estructura del proyecto

```text
.
├── src/
│   └── parqueadero/
│       ├── app/                    # Punto de entrada y escenario (Main)
│       ├── caja/                   # Acumulación de cobros y cierre de caja
│       ├── formato/                # Formato de valores en pesos
│       ├── impresion/              # Tiquetes de entrada y de salida
│       ├── modelo/                 # Vehículos, clientes y registros
│       ├── notificacion/           # Avisos a los clientes por correo
│       ├── pago/                   # Medios de pago y catálogo de medios
│       ├── promocion/              # Envío de promociones
│       ├── reporte/                # Reporte mensual
│       ├── repositorio/            # Almacenamiento de registros en memoria
│       ├── roles/                  # Taquillero, administrador y sus operaciones
│       ├── servicio/               # Coordinación de entradas y salidas
│       └── tiempo/                 # Horas cobrables por permanencia
├── scripts/
│   ├── pruebas.sh                  # Compila src y test, y ejecuta las pruebas
│   └── verificar.sh                # Compila, ejecuta Main y compara la salida
├── test/
│   └── parqueadero/
│       └── pruebas/                # Pruebas planas, sin frameworks
├── salida-esperada.txt             # Salida de referencia del escenario base
├── salida-esperada-extension.txt   # Salida de referencia con la extensión
├── .gitignore                      # Exclusiones de Git
└── README.md
```

## Compilar y ejecutar

```bash
javac --release 21 -d out $(find src -name "*.java")
java -cp out parqueadero.app.Main
```

## Verificar la salida

`scripts/verificar.sh` compila el proyecto, ejecuta `Main` y compara su salida con una salida de
referencia. Escribe `out/` y `salida-actual.txt`, que `.gitignore` excluye.

Sin argumentos, compara con `salida-esperada-extension.txt`, la salida de referencia del escenario
completo (base, camioneta y Daviplata):

```bash
./scripts/verificar.sh
```

Para comparar con otra salida de referencia, pásala como argumento con su ruta relativa a la raíz
del repositorio. `salida-esperada.txt` es la salida del escenario base, sin la camioneta ni
Daviplata. Con el escenario completo, esa comparación termina con código 1:

```bash
./scripts/verificar.sh salida-esperada.txt
```

Se acepta un solo argumento. Con más de uno, o con un argumento vacío, el script termina con código
2 sin compilar. Tampoco acepta como referencia `salida-actual.txt` ni un archivo dentro de `out/`
(ni un enlace a ellos), porque el script sobrescribe esos archivos antes de comparar. Si
`salida-actual.txt` o `out` son enlaces simbólicos, también termina con código 2 sin escribir.

Si la salida coincide, el script muestra `OK: la salida coincide con <archivo>` y termina con código
0. Si hay diferencias, muestra el `diff` y termina con código 1. Si el archivo de referencia no
existe o no es un archivo, como `--help`, termina con código 2 antes de compilar.

## Pruebas

Las pruebas están en `test/parqueadero/pruebas/`. Se ejecutan con:

```bash
./scripts/pruebas.sh
```

El script compila `src/` y `test/` con `javac --release 21 -Xlint:all -Werror` y ejecuta todas las
clases `Prueba*`, aunque una falle. No acepta argumentos. Muestra cada error y termina con código 1
si alguna clase falla o no imprime ninguna línea `OK:`, si no hay clases `Prueba*`, o si un caso
está definido y no se llama desde su clase. Las pruebas no usan frameworks. Cada clase tiene un
`main`, cada caso es un método estático sin parámetros (privado por convención) y los casos usan
`Afirmar` para sus comprobaciones. `PruebaAfirmar` prueba las propias aserciones. Cuando un caso
pasa, la clase imprime una línea `OK:` con la descripción del caso. Cuando una comprobación falla,
el `AssertionError` sale sin capturar y el script termina con código distinto de cero.

Los casos de negocio que usan el servicio arman su propio parqueadero con `MontajePrueba`, que usa
las mismas clases que `Main`. Solo cambia el comportamiento del notificador: guarda los correos en
memoria en lugar de imprimirlos. Las pruebas de clases sueltas (permanencia, correo, registro,
repositorio, catálogos y aserciones) no pasan por el servicio. Como cada caso empieza con
consecutivos y registros nuevos, el resultado no depende del orden de los casos.

Las pruebas cubren:

- Cupos de carro, moto, bicicleta y camioneta: el vehículo que excede el cupo recibe el aviso y no
  aumenta el número de registros guardados, y la camioneta entra cuando sale la anterior.
- Reingreso: una placa que ya salió puede volver a entrar, y su segunda salida cobra la nueva
  entrada.
- Placa activa: una segunda entrada de la misma placa, también con otro tipo de vehículo, se rechaza
  y no ocupa cupo.
- Catálogo de tipos: el cupo y la tarifa de una entrada salen del representante del tipo en el
  catálogo, no del vehículo que llega. El servicio rechaza tipos repetidos y dependencias nulas.
- Repositorio: guarda por identidad, no duplica el mismo objeto y `listar()` devuelve una copia.
- Registro: se crea activo con los datos de la entrada, se cierra una sola vez con
  `registrarSalida` y rechaza datos nulos o en blanco, tarifa o valor inválidos y una salida
  anterior a la entrada.
- Identificadores: `abc123`, `ABC123` y `ABC 123` son el mismo identificador al entrar, al salir y
  en el tiquete; se quitan espacios, controles e invisibles, incluso fuera del BMP. Un identificador
  nulo o en blanco, al entrar o al salir, se rechaza con excepción y no guarda nada.
- Entradas inválidas: un vehículo, un cliente o una hora nulos, y una placa nula o en blanco, se
  rechazan y no guardan nada. Una entrada válida sigue funcionando. Una placa en blanco se rechaza
  aunque el cupo esté lleno o el tipo no exista.
- Salida de un vehículo que no está en el parqueadero: avisa y no cobra.
- Salida anterior a la entrada: se rechaza antes de cobrar, no consume referencia y el vehículo
  sigue activo. También cubre un segundo antes, la salida igual a la entrada (cobra $0), el cliente
  con correo y Daviplata. El cálculo de horas se prueba sin pasar por el servicio.
- Tipo de vehículo o medio de pago fuera del catálogo: se rechazan. El vehículo rechazado no aumenta
  el número de registros guardados, y el que intentó salir con un medio no válido sigue activo y sin
  cobro.
- Referencias de Nequi y Daviplata: cada medio genera su consecutivo; el servicio cobra con la
  instancia del catálogo aunque reciba otra instancia con el mismo código.
- Catálogo de medios: rechaza la lista vacía y los códigos nulos, en blanco o repetidos, y
  conserva el orden del cierre.
- Recargo de 3 % con tarjeta, y ausencia de recargo en Nequi y Daviplata.
- Redondeo por cobro: un medio peso sube (463,5 pasa a 464; 0,5 pasa a 1), y el cierre, el reporte y
  el total del cliente suman los cobros redondeados.
- Descuento de 10 % para estudiantes.
- Tarifas por tipo de vehículo: cada tipo cobra su tarifa por hora o fracción. 2 h 20 min se
  cobran como 3 h, 1 h 01 min como 2 h, y 30 minutos o 1 segundo de más ya cuentan como una hora.
- Mensualidad: el cliente no paga por evento, y el cierre de caja muestra `Efectivo: $0` cuando ese
  es el único cobro en efectivo.
- Cierre de caja: solo aparecen los medios con cobros. Después de un cierre, el siguiente no repite
  los cobros anteriores.
- Extensión: la camioneta JKL321 aparece en el reporte como `Camionetas: 1`, y el cobro con
  Daviplata aparece en el cierre como `Daviplata: $15.000`.
- Reporte mensual: cuenta los registros activos y cerrados de cada tipo, suma solo los cerrados y
  omite los tipos sin registros.
- Avisos por correo: la salida y la promoción solo llegan a clientes con correo. Un correo vacío o
  en blanco cuenta como ausencia de correo. Si el notificador lanza una excepción, la salida queda
  cobrada y los demás clientes reciben la promoción. Un cliente con varios registros recibe un
  correo por cada uno.
- Correos: se recortan espacios, controles e invisibles al inicio y al final; un formato
  inválido o un correo de más de 254 caracteres se rechaza al crear el cliente.
- Aserciones: `igual`, `verdadero`, `contiene`, `contieneLinea`, `noContiene`, `noContieneLinea` y
  `lanza` fallan cuando la condición no se cumple. `contieneLinea` compara la línea completa, así
  que un monto no acepta otro que solo empieza igual.

No cubren el formato completo de los tiquetes ni el texto completo del cierre de caja y del reporte
mensual. Esas partes solo las compara `./scripts/verificar.sh` con la salida de referencia.

## Escenario

`Main` ejecuta un escenario fijo. El escenario base tiene estos hechos. El orden de la lista no es
el de ejecución: `Main` registra todas las entradas antes de la primera salida:

- Ana Gomez, cliente estándar con correo, entra en el carro ABC123 a las 08:00 y sale a las 10:20 en
  efectivo: 3 h, $12.000.
- Luis Rios, cliente estudiante sin correo, entra en la moto XYZ98F a las 08:15 y sale a las 09:00
  con Nequi: 1 h, $1.800, referencia `NEQUI-1001`. Con la bicicleta B-07 entra a las 08:30 y sale a
  las 12:00 con tarjeta: 4 h, $1.854.
- Marta Lopez, cliente con mensualidad y correo, entra en el carro DEF456 a las 09:00 y sale a las
  17:00 en efectivo. En el tiquete de salida, el valor es la palabra `Mensualidad`.
- Jorge Perez intenta entrar en el carro GHI789 a las 09:10 y no hay cupo para carros.
- Se pide la salida del vehículo ZZZ000, que no está en el parqueadero.

Reglas de cobro: tarifa por hora o fracción de $4.000 para carros, $2.000 para motos, $500 para
bicicletas y $5.000 para camionetas; cupos de 2 carros, 3 motos, 5 bicicletas y 1 camioneta;
descuento de 10 % para estudiantes; recargo de 3 % con tarjeta; Nequi y Daviplata no tienen recargo;
la mensualidad no paga por evento.

Después vienen el cierre de caja, el reporte mensual y la promoción por correo para Ana y Marta.

La extensión agrega la camioneta JKL321 de Jorge Perez. Entra a las 13:00 y sale a las 15:30 pagando
con Daviplata: 3 h × $5.000 = $15.000, con referencia `DAVIPLATA-2001`. Su entrada y su salida van
después de las salidas del escenario base y antes del cierre de caja.

El escenario base se mantuvo igual durante toda la refactorización: cada cambio produjo exactamente
la salida de `salida-esperada.txt`. `salida-esperada-extension.txt` agrega a esa salida los tiquetes
de la camioneta, la línea `Daviplata:` en el cierre, la línea `Camionetas:` en el reporte y los
totales nuevos. El total del cierre y los ingresos del reporte pasan de $15.654 a $30.654.

## Análisis de violaciones SOLID

La tabla se elaboró sobre el código base, antes de aplicar la refactorización. Se identifican
violaciones de los cinco principios. Cada fila indica el principio, la clase y el método donde se
manifiesta la violación, el problema identificado y el cambio futuro que esa estructura vuelve
difícil.

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|---|---|---|---|
| **SRP — Responsabilidad única** | `ParqueaderoService` (`registrarEntrada`, `registrarSalida`, `cerrarCaja`, `generarReporteMensual`, `enviarCorreoPromocional`) | Una sola clase calcula permanencia y tarifas, aplica descuentos, procesa medios de pago, imprime tiquetes, notifica por correo, acumula la caja, genera el reporte y envía promociones. Además crea el repositorio y el notificador. | Cambiar el formato del tiquete, el canal de notificación, la persistencia o una tarifa obliga a modificar la misma clase y arriesga romper otros flujos; las pruebas de una responsabilidad arrastran las demás. |
| **OCP — Abierto/cerrado** | `ParqueaderoService.registrarEntrada` y `ParqueaderoService.registrarSalida` | Los cupos se deciden con un `switch` sobre `vehiculo.getTipo()` y las tarifas con `if/else` sobre `registro.tipo`. Agregar un tipo de vehículo obliga a editar los condicionales existentes. | Agregar la camioneta exige tocar entrada, salida y reporte; si se olvida una rama de la tarifa, el vehículo se registra con valor cero, y si se olvida una rama del cupo, el vehículo se rechaza como tipo no soportado. |
| **OCP — Abierto/cerrado** | `ParqueaderoService.registrarSalida` y `ParqueaderoService.cerrarCaja` | El medio de pago se resuelve con un `switch` sobre `medioPago`; los totales de caja son campos fijos (`totalEfectivo`, `totalTarjeta`, `totalNequi`) y el cierre imprime solo esos tres. | Agregar Daviplata obliga a crear otro campo, otra rama del `switch`, otra línea del cierre y otra validación; el código existente se modifica en varios puntos y es fácil dejar el total inconsistente. |
| **OCP — Abierto/cerrado** | `ParqueaderoService.registrarSalida` (`isEstudiante` e `instanceof ClienteMensualidad`) | Las reglas de cobro por tipo de cliente están en condicionales del servicio: el descuento de estudiante y la exención de mensualidad. | Agregar una categoría de cliente (convenio, empleado, cortesía) obliga a modificar el cobro y la impresión del tiquete; la regla de cada cliente queda dispersa y es fácil cobrar de más o de menos. |
| **LSP — Sustitución de Liskov** | `Bicicleta.getPlaca` | `Bicicleta` hereda de `Vehiculo`, pero `getPlaca()` lanza `UnsupportedOperationException` porque una bicicleta no tiene placa. `registrarEntrada` necesita un `instanceof Bicicleta` para usar `getCodigoFicha()`. | Cualquier cliente que reciba un `Vehiculo` no puede confiar en `getPlaca()`; agregar otro vehículo sin placa multiplica los `instanceof` y cambiar el contrato de identificación rompe a las subclases. |
| **LSP — Sustitución de Liskov** | `ClienteMensualidad.pagar` | `ClienteMensualidad` hereda de `Cliente`, pero `pagar(double)` lanza `UnsupportedOperationException`. El servicio pregunta con `instanceof ClienteMensualidad` antes de cobrar y antes de imprimir el valor. | Un cliente exento nuevo (por ejemplo, convenio empresarial) obliga a repetir el `instanceof` en el cobro y en la impresión; el contrato `Cliente.pagar` deja de ser confiable y el código se llena de casos especiales. |
| **ISP — Segregación de interfaces** | `OperacionesParqueadero`, `Taquillero` y `Administrador` | La interfaz agrupa entrada, salida, caja, reporte y notificación. `Taquillero` se ve obligado a implementar `cerrarCaja` (lanza excepción), `generarReporteMensual` y `enviarCorreoPromocional` (vacíos); `Administrador` implementa `registrarEntrada` y `registrarSalida` con excepciones. | Agregar una operación a la interfaz obliga a todos los roles a implementarla aunque no la usen; separar taquillero y administrador, o crear un auditor, exige modificar clases que no tienen relación con la nueva capacidad. |
| **DIP — Inversión de dependencias** | `ParqueaderoService` (atributos `repositorio` y `notificador`) | El servicio crea sus dependencias con `new RepositorioMemoria()` y `new NotificadorCorreo()` y depende de esas clases concretas; no hay interfaces para repositorio ni notificador, y la impresión está dentro del servicio. | Cambiar a persistencia en base de datos, a otro canal de notificación o a otra forma de imprimir obliga a modificar el servicio; no se pueden sustituir fakes en pruebas y el ensamblaje queda repartido entre `Main` y el servicio. |

Las violaciones se concentran en `ParqueaderoService`: reúne responsabilidades, decide por tipo con
condicionales y crea sus dependencias. Las jerarquías de vehículos y clientes tampoco cumplen los
contratos que heredan. La refactorización corrige estos puntos, aunque el servicio conserva
dependencias concretas (ver «Limitaciones conocidas»). La salida del escenario base no cambia.
Varios comportamientos cambian en casos que el escenario no usa (ver «Comportamiento frente al
código base»).

## Proceso de refactorización por principio

La refactorización avanzó por principio, en este orden: responsabilidad única, segregación de
interfaces, sustitución de Liskov, abierto/cerrado e inversión de dependencias. El orden de los
principios tiene una razón: LSP va antes de OCP porque los contratos de vehículos y clientes son la
base del polimorfismo, y DIP va al final porque el ensamblaje en `Main` necesita que las piezas
existan. Después de cada cambio se compiló, se ejecutó y se comparó la salida del escenario base con
`salida-esperada.txt`. Si la salida cambiaba, no se seguía con el cambio siguiente. Desde la
extensión, la salida de referencia es `salida-esperada-extension.txt`, porque el escenario incluye
la camioneta.

#### Responsabilidad única (SRP)

**Problema.** En el código base, `ParqueaderoService` calculaba tarifas y permanencia, aplicaba
descuentos, cobraba, imprimía los tiquetes, acumulaba la caja, generaba el reporte y enviaba
promociones. Además creaba su repositorio y su notificador.

**Cambios.**

- `ImpresoraTiquetes` (interfaz) e `ImpresoraConsola`: imprimen los tiquetes de entrada y de salida.
- `Caja`: acumula los cobros por medio de pago e imprime el cierre.
- `ReporteMensual`: cuenta los registros por tipo e imprime el reporte.
- `Promociones`: envía la promoción a los clientes con correo.
- `CalculadoraPermanencia`: calcula las horas cobrables, redondeadas hacia arriba.
- `FormatoMoneda`: da formato en pesos a los valores de tiquetes, caja y reporte.

**Resultado.** El servicio coordina las entradas y las salidas, y delega en su clase la impresión,
la caja, el reporte, las promociones y el cálculo de horas. Todavía valida el medio de pago, calcula
el valor a cobrar y expone los métodos de cierre, reporte y promociones, que delegan.

#### Segregación de interfaces (ISP)

**Problema.** Antes de aplicar este principio, `OperacionesParqueadero` reunía entrada, salida,
caja, reporte y notificación. `Taquillero` lanzaba una excepción en `cerrarCaja()` y dejaba vacíos
`generarReporteMensual()` y `enviarCorreoPromocional()`. `Administrador` lanzaba excepciones en
`registrarEntrada()` y `registrarSalida()`.

**Cambios.**

- `OperacionesEntrada`, `OperacionesSalida`, `OperacionesCaja`, `OperacionesReporte` y
  `OperacionesNotificacion`: una interfaz por capacidad.
- `Taquillero` implementa entrada y salida.
- `Administrador` implementa caja, reporte y notificación.
- Se eliminó `OperacionesParqueadero`.

**Resultado.** Ningún rol lanza `UnsupportedOperationException` ni tiene métodos con cuerpo vacío.
Se comprobó con el bloque 8 de «Verificación final» y con la salida del escenario base. Las clases
de `roles/` solo delegan en el servicio.

#### Sustitución de Liskov (LSP)

**Problema.** Antes de aplicar este principio, `Bicicleta` heredaba `getPlaca()`, que lanzaba una
excepción porque una bicicleta no tiene placa. `ClienteMensualidad.pagar()` también lanzaba una
excepción. El servicio y la impresora usaban `instanceof` para tratar esos casos aparte.

**Cambios.**

- `Vehiculo` es abstracta y declara `getIdentificador()`. Carros y motos devuelven la placa. La
  camioneta, que se agregó después, también devuelve la placa. Las bicicletas devuelven su código de
  ficha.
- `Cliente` es abstracta. Declara `calcularValor()` y `esMensualidad()`, y define `pagar()` común y
  `final`.
- `ClienteEstandar`, `ClienteEstudiante` (descuento del 10 %) y `ClienteMensualidad` (valor de $0
  por evento) implementan sus reglas.

**Resultado.** Ninguna subclase lanza excepciones para decir que no aplica. No quedan `instanceof`
en el servicio ni en la impresora. Se comprobó con `grep` sobre `src`.

#### Abierto/cerrado (OCP)

**Problema.** Antes de aplicar este principio, las tarifas, los cupos y las etiquetas del reporte se
decidían con condicionales por tipo de vehículo. El medio de pago se elegía con un `switch` sobre
texto, y la caja tenía un campo fijo para cada medio.

**Cambios.**

- `Vehiculo` expone la tarifa por hora, el cupo máximo y la etiqueta del reporte. Cada tipo define
  sus valores.
- `Registro` guarda la tarifa pactada al ingreso.
- `ParqueaderoService` recibe el catálogo de tipos por constructor.
- `ReporteMensual` recorre ese catálogo.
- `MedioPago` (interfaz) con `Efectivo`, `Tarjeta` y `Nequi`. Cada uno devuelve un `ResultadoPago`.
  `Daviplata` se agregó después, en la extensión, con la misma interfaz.
- `CatalogoMedios` valida que los códigos no se repitan y define el orden del cierre.
- `Caja` acumula los cobros por código de medio.

**Resultado.** La camioneta y Daviplata se agregaron con una clase nueva para cada uno y su registro
en `Main`. En la extensión, el servicio, la caja, el reporte y la impresora no cambiaron. Se
comprobó con `git diff` entre las versiones `4555519` y `c9bceba`: en `src` solo cambiaron
`Main.java` y las dos clases nuevas.

#### Inversión de dependencias (DIP)

**Problema.** Antes de aplicar este principio, `ParqueaderoService` creaba con `new` su repositorio,
su notificador, sus promociones, su impresora, su reporte y su caja. Salvo la impresora, cuyo tipo
ya era una interfaz, sus campos tenían tipos concretos.

**Cambios.**

- Se introducen las interfaces `RepositorioRegistros` y `Notificador`.
- `ParqueaderoService` y `Promociones` declaran sus dependencias con esas interfaces y las reciben
  por constructor.
- `Main` crea todas las implementaciones y las pasa al servicio ya construidas.
- El constructor del servicio rechaza con `NullPointerException` las dependencias `null`.

**Resultado.** Al sustituir el repositorio o el notificador por dobles de prueba, el servicio no
cambia. Esa comprobación usó dobles escritos fuera del proyecto. En `src/`, el ensamblaje queda en
un solo lugar, `Main`.

## Extensión: camioneta y Daviplata

La extensión agrega dos piezas: la camioneta y el pago con Daviplata. No cambia
`ParqueaderoService`, `Caja`, `ReporteMensual` ni `ImpresoraConsola`. Cada pieza necesita una clase
nueva y su registro en `Main`.

### Camioneta

- La clase `Camioneta` está en el paquete `modelo`. Se identifica por placa, cobra $5.000 por hora o
  fracción y tiene un cupo máximo de 1.
- Su etiqueta en el reporte es `Camionetas`. El reporte la muestra después de las bicicletas, porque
  `Main` la agrega al final del catálogo de tipos.
- En el escenario, la camioneta JKL321 de Jorge Perez entra a las 13:00 y sale a las 15:30. Son 3 h,
  así que el cobro es $15.000.

### Daviplata

- La clase `Daviplata` está en el paquete `pago`. No tiene recargo. Su referencia es `DAVIPLATA-`
  seguida de un consecutivo, y la primera es `DAVIPLATA-2001`.
- Su línea en el cierre es `Daviplata:`. `Main` lo registra después de Nequi, así que el cierre
  muestra Efectivo, Tarjeta, Nequi y Daviplata, en ese orden.
- Tiene su propio contador, con la misma lógica que el de Nequi. Esa lógica no se extrajo a una
  clase compartida, porque con dos medios no compensa. Se extraerá cuando haya un tercer medio con
  referencia.

### Cambios en el código existente

- Durante la extensión, `ParqueaderoService`, `Caja`, `ReporteMensual` e `ImpresoraConsola` no
  cambiaron. Entre la versión donde `Main` ensambla las dependencias y `c9bceba`, la diferencia del
  código fuente se limita a `Main.java` y a las dos clases nuevas. La sección «Verificación final»
  muestra cómo comprobarlo.
- En `Main` se agregan la camioneta al catálogo de tipos, Daviplata al catálogo de medios y las dos
  llamadas del escenario (entrada y salida de JKL321). Esas llamadas van después de la última salida
  base y antes del cierre de caja.

### Salida de la extensión

- `salida-esperada-extension.txt` es la salida de referencia de la extensión. Respecto de
  `salida-esperada.txt`, agrega los tiquetes de JKL321 y la línea `Daviplata: $15.000`. Cambia el
  total del cierre y los ingresos del reporte de $15.654 a $30.654. También agrega la línea
  del reporte `Camionetas: 1`.
- Se construyó editando una copia de `salida-esperada.txt`, no copiando la salida del programa.
  Después, la salida del programa se comparó con ese archivo, sin diferencias.

## Estructura final y decisiones de diseño

- **`Main` ensambla el sistema.** Es el único lugar donde se crean las implementaciones de
  repositorio, notificador, impresora, medios de pago, caja, promociones y reporte. El servicio solo
  recibe objetos ya construidos, así que cambiar una implementación no obliga a tocarlo.
- **Las interfaces de dependencias externas están donde hay, o se prevé, más de una
  implementación.** `RepositorioRegistros` (memoria hoy, persistencia después), `Notificador`
  (correo hoy, otro canal después) y `MedioPago` (cuatro medios). `ImpresoraTiquetes` tiene hoy una
  implementación; se mantiene como interfaz para sustituir la impresión sin tocar el servicio. Las
  interfaces `Operaciones*` separan capacidades según ISP, aunque cada una tenga un solo
  implementador. `Caja`, `ReporteMensual`, `Promociones` y `CatalogoMedios` son clases concretas
  porque tienen una sola implementación.
- **Los tipos de vehículo se registran con un representante por tipo.** `Main` pasa a
  `ParqueaderoService` un carro, una moto, una bicicleta y una camioneta. Esa lista define qué tipos
  se aceptan, el cupo y la tarifa de cada tipo, el orden del reporte y la etiqueta de cada línea. Un
  tipo nuevo exige su clase y una entrada en esta lista. En `Main`, los representantes son los
  vehículos del escenario y conservan su identificador, pero el servicio no lo usa: solo toma el
  tipo, el cupo, la tarifa y la etiqueta de cada representante.
- **Los medios de pago se registran en `CatalogoMedios`.** Su orden define el orden de las líneas
  del cierre, así que el cierre no depende del orden interno de un mapa.
- **Cada medio genera su propia referencia.** `Nequi` empieza en `NEQUI-1001` y `Daviplata` en
  `DAVIPLATA-2001`. El contador vive en la instancia del medio. Cada código aparece una sola vez en
  el catálogo. Si el servicio y la caja usan ese mismo catálogo, cada referencia sale de un único
  contador y no se repite.
- **Los registros se guardan por identidad de objeto.** `RepositorioMemoria` compara los registros
  por identidad, no por contenido. Así `guardar` agrega un registro nuevo o conserva los cambios de
  uno ya guardado, sin duplicarlo. `listar()` devuelve una copia de la lista. Un `equals` futuro en
  `Registro` no alteraría el almacén.
- **`Registro` tiene los campos privados.** Se crea con los datos de la entrada y queda activo; se
  cierra con `registrarSalida`, que guarda la hora de salida, el valor y el medio de pago. El
  registro rechaza datos nulos o inválidos y no se puede cerrar dos veces. Las demás clases leen
  por métodos; en `src/`, solo `ParqueaderoService` llama a `registrarSalida`.
- **`Notificador.enviar` es un aviso de mejor esfuerzo: un fallo de envío no deshace el cobro ni
  corta la promoción.** El servicio llama al notificador después de cobrar y guardar la salida.
  `ParqueaderoService` y `Promociones` capturan una excepción de tiempo de ejecución de la
  implementación, imprimen un aviso y siguen; en la promoción, un envío fallido no impide los envíos
  siguientes.
- **Las clases concretas de vehículo y de cliente no son `final`.** La familia es el punto de
  extensión: una clase nueva por tipo o por categoría de cliente. `CalculadoraPermanencia`,
  `FormatoMoneda` y `CatalogoMedios` sí son `final`, porque son utilidades o catálogos cerrados.
  `Caja`, `ReporteMensual` y `Promociones` no están declaradas `final`; hacerlo sería un cambio de
  `src` aparte.
- **Sin frameworks.** El proyecto se compila con `javac --release 21` y usa solo la biblioteca
  estándar de Java. El script de verificación usa Bash.
- **El servicio recibe ocho dependencias por constructor.** Es el costo de armar todo en `Main` sin
  contenedor de inyección. El servicio sigue coordinando todas las operaciones, y `Taquillero` y
  `Administrador` dependen de su clase concreta. Dividirlo por rol queda como trabajo posterior.
- **Excepción o aviso.** `registrarEntrada` lanza una excepción solo cuando los datos son nulos o
  están en blanco, porque esos datos no deberían llegar al servicio. Los rechazos de negocio (tipo
  no soportado, placa activa, cupo lleno, medio de pago no válido, salida de un vehículo ausente y
  salida anterior a la entrada) imprimen un aviso y no cambian nada. Quien llame al servicio debe
  tratar la excepción; hoy `Taquillero` y `Main` no la capturan.
- **Valores de cobro.** `ResultadoPago` lanza excepción si el valor es negativo o no es finito. Es
  un error del medio de pago, no un rechazo de negocio. La salida no se guarda ni se cobra, pero
  Nequi y Daviplata ya avanzaron su consecutivo.

## Comportamiento frente al código base

Estos casos no aparecen en el escenario base. Cada punto dice qué hace el código y por qué.

- **El reporte mensual omite cada tipo de vehículo sin registros, también carros, motos y
  bicicletas.** Es un cambio de comportamiento respecto del código base, que imprimía siempre
  `Carros`, `Motos` y `Bicicletas`. Si el reporte imprimiera todos los tipos del catálogo, la línea
  `Camionetas: 0` cambiaría la salida base. En el escenario base los tres tipos tienen registros,
  así que su salida no cambia. El reporte cuenta todos los registros guardados, activos e inactivos,
  y no filtra por mes; el código base tampoco filtraba.
- **El cierre de caja solo muestra los medios con cobros.** El código base mostraba siempre
  `Efectivo`, `Tarjeta` y `Nequi`. En la salida base los tres tienen cobros, así que su salida no
  cambia. `Daviplata` aparece solo cuando tiene cobros.
- **Un cobro de $0 también hace aparecer el medio en el cierre.** Una mensualidad cobra $0 por
  evento. La caja registra el medio desde su primer cobro, aunque el valor sea cero. Por eso el
  cierre muestra, por ejemplo, `Efectivo: $0` si ese medio no tuvo otros cobros.
- **Un medio que no está en el catálogo se rechaza.** El servicio imprime
  `Medio de pago no valido: <código>`, no cobra y el vehículo sigue activo. El código base hacía
  lo mismo, así que este caso no cambió.
- **La línea `Daviplata:` desplaza el valor en una columna.** El rótulo `Daviplata:` ya llena las 10
  columnas que el cierre reserva para el rótulo. El formato de la extensión (`Daviplata: $15.000`)
  deja un espacio después, así que el valor queda una columna a la derecha de los demás.
- **Una placa activa no se registra otra vez, ni con otro tipo ni con otra escritura.** El código
  base aceptaba una segunda entrada de la misma placa: ocupaba otro cupo, y la salida cobraba desde
  el primer registro. Ahora la entrada se rechaza con el mensaje
  `El vehiculo <identificador> ya esta en el parqueadero` (el identificador es la placa, o el
  código de ficha en las bicicletas), y no ocupa cupo ni se guarda. Una placa que ya salió sí
  puede volver a entrar.
- **Una entrada con datos inválidos se rechaza con una excepción, antes de guardar nada.** Son
  inválidos un vehículo nulo, un cliente nulo, una hora nula, y una placa nula o en blanco. El
  código base aceptaba una placa en blanco y la usaba sin error: esa regla es nueva, no una
  corrección. Con un cliente o una hora nulos, guardaba el registro y fallaba al imprimir el
  tiquete. Con una placa nula, fallaba después, al buscar otro vehículo. Con un vehículo nulo
  fallaba antes de guardar. Ahora la excepción sale antes que cualquier aviso de tipo, de placa
  activa o de cupo.
- **Una salida anterior a la entrada se rechaza antes de cobrar.** El código base cobraba una hora
  cuando la salida era 30 minutos antes, y un valor negativo cuando era una hora antes. El código
  base cerraba el registro con ese cobro negativo. Con Nequi, además consumía una referencia.
  Daviplata no existe en el código base. Antes de este cambio, una salida anterior con Daviplata
  también consumía `DAVIPLATA-2001`. Ahora el servicio imprime
  `La salida de <identificador> es anterior a su entrada`, y el vehículo sigue activo.
- **La fracción de hora cuenta completa, también en segundos.** El código base truncaba los
  segundos con `Duration.toMinutes()`: una permanencia de 1 h 00 min 30 s cobraba 1 h. Ahora
  cobra 2 h, como dice la regla de hora o fracción. El escenario no cambia porque todas sus
  permanencias tienen los segundos en cero.
- **Un correo vacío o en blanco se trata como cliente sin correo.** El código base enviaba el aviso
  de salida y las promociones a esa dirección, aunque estuviera vacía o solo tuviera espacios. Ahora
  el cliente no recibe avisos.
- **Cada cobro se redondea a pesos enteros antes de acumularlo.** El código base sumaba los valores
  con decimales y solo redondeaba al imprimir. Dos bicicletas de estudiante con tarjeta, de 1 hora,
  valían $463,5 cada una: cada tiquete imprimía $464, pero el cierre mostraba $927, el reporte $927
  y el total del cliente 927. Ahora cada cobro queda en $464, y el medio peso sube. El cierre, el
  reporte y el total suman esos mismos cobros: $928.
- **Las placas y los códigos de ficha no distinguen mayúsculas ni espacios.** El código base trataba
  `abc123`, `ABC123` y `ABC 123` como identificadores distintos. Ahora la entrada y la salida
  normalizan el identificador: se quitan los espacios en blanco Unicode, los caracteres de control y
  los invisibles, y se pasa a mayúsculas. El tiquete, los avisos y el correo de salida muestran la
  forma normalizada.
- **Un espacio no separable (U+00A0) cuenta como espacio.** La placa lo quita donde esté. El correo
  lo recorta solo al inicio y al final, y un correo con solo ese carácter no tiene correo.
- **El correo se recorta y su formato se valida.** El código base guardaba cualquier texto como
  correo, y los avisos se intentaban enviar a esa dirección. Ahora el correo se recorta de espacios,
  caracteres de control e invisibles al inicio y al final. Un formato inválido, como `ana@`, se
  rechaza con `IllegalArgumentException` al crear el cliente, y nada se registra con ese cliente.
- **Un fallo al enviar un aviso no deshace la salida ni corta la promoción.** El código base no
  capturaba la excepción del notificador: si el envío fallaba, la excepción salía de la salida
  después de cobrar, y la promoción se cortaba en ese cliente. Ahora el servicio y `Promociones`
  imprimen un aviso y siguen; la salida queda cobrada y los demás clientes reciben la promoción.

## Limitaciones conocidas

- **Un cobro de $0 con Nequi o Daviplata genera referencia.** El código base hacía lo mismo con
  Nequi: el consecutivo avanza con cualquier cobro, aunque el valor sea cero. Se mantiene igual.
- **Las referencias, los registros y la caja viven en memoria.** Al reiniciar, `Nequi` vuelve a
  `NEQUI-1001`, `Daviplata` vuelve a `DAVIPLATA-2001` y los vehículos activos desaparecen. El código
  base tampoco persistía datos.
- **Caja y servicio deben usar el mismo `CatalogoMedios`.** La caja compara solo el código del
  medio. Si ese código no está en su catálogo, lanza `IllegalArgumentException` después de que el
  medio generó su referencia; la referencia se consume y el vehículo sigue activo. Si el catálogo de
  la caja tiene el mismo código con otra instancia, la caja no lo detecta: el cobro sale del
  catálogo del servicio y el cierre imprime las etiquetas de la caja. Ningún constructor comprueba
  esa coincidencia.
- **El servicio depende de clases concretas.** `ParqueaderoService` usa directamente `Caja`,
  `Promociones`, `ReporteMensual` y `CatalogoMedios`, que no tienen interfaz. `Caja`,
  `Promociones`, `ReporteMensual` y `ParqueaderoService` escriben directamente en `System.out`
  (además de las clases de consola `ImpresoraConsola` y `NotificadorCorreo`), así que cambiar
  un formato de salida exige tocar esas clases. Los roles `Taquillero` y `Administrador` también
  dependen directamente de `ParqueaderoService`.
- **Solo se revisa el formato del correo.** `ana@dominio.invalido` se acepta: no se consulta si el
  dominio existe. La parte local admite letras ASCII, dígitos y los signos punto, `_`, `%`, `+` y
  `-`, con puntos solo entre partes no vacías. El dominio admite letras ASCII, dígitos y guiones
  interiores en cada etiqueta, separadas por puntos, y una extensión de dos letras o más. Un correo
  de más de 254 caracteres se rechaza.
- **La detección de casos sin llamar de `pruebas.sh` es textual.** Revisa los métodos
  `static void nombre()` sin parámetros de cada clase y busca una llamada `nombre()` seguida de
  `;`, `)`, o `,` fuera de los comentarios. Quita los comentarios respetando cadenas, caracteres
  y bloques de texto, así que una llamada dentro de una cadena cuenta como llamada. No analiza el
  código: una referencia con `::` o una llamada partida en dos líneas se informan como no llamadas.
- **Las pruebas cubren una parte del sistema.** Comprueban las líneas que enumera «Pruebas», pero no
  el formato completo de los tiquetes, del cierre de caja ni del reporte mensual; esas partes solo
  las compara `./scripts/verificar.sh`. Ninguno de los problemas de esta sección tiene prueba.
- **El arnés repite el ensamblaje de `Main`.** `MontajePrueba` copia a mano las piezas que arma
  `Main`. Si `Main` cambia y las pruebas no, las pruebas siguen en verde; `verificar.sh` lo detecta
  si el cambio altera la salida del escenario. La solución de fondo es un método de ensamblaje que
  usen `Main` y las pruebas, y eso toca `src/`.
- **Las pruebas leen la consola.** Los casos comparan el texto impreso. Cambiar un espacio de un
  tiquete rompe un caso aunque la regla de negocio no cambie.
- **Un cliente con varios registros recibe varios correos.** La promoción se envía por registro, no
  por cliente. Ya existía en el código base.
- **La identidad por objeto no sirve para una base de datos.** Una implementación persistente
  necesitará un identificador en `Registro`.
- **El reporte suma ingresos de registros cerrados de tipos fuera del catálogo.** El servicio no
  permite registrar tipos ajenos, pero un repositorio sustituto con esos registros haría aparecer
  su valor en `Ingresos` sin una línea de tipo que lo explique.
- **La salida no es una transacción.** El cobro, la caja, el total del cliente, el cierre del
  registro, el guardado y la impresión ocurren en secuencia. Si el guardado o la impresora lanzan
  una excepción, el cobro ya pudo aplicarse o el registro quedar cerrado sin persistir. Con las
  implementaciones actuales no ocurre; una persistencia real necesitará una unidad de trabajo.
- **No es seguro con varios hilos.** Ninguna clase tiene sincronización; dos entradas simultáneas
  podrían superar el cupo.

## Verificación final

Esta sección reúne las comprobaciones que muestran que el sistema cumple el escenario y los
criterios de la refactorización. Cada bloque de comandos se copia tal cual desde la raíz del
repositorio, salvo el bloque 5, que trabaja en un directorio temporal. Los resultados son los
observados al escribir este documento.

Escriben en `out/` los bloques 1, 3, 4 y 10. Escriben en `salida-actual.txt` los bloques 2, 3 y 4.
Ambos están en `.gitignore`.

Los bloques 5 a 7 necesitan el historial de Git, porque usan las versiones `4555519` (ensamblaje de
las dependencias en `Main`) y `c9bceba` (última versión de la extensión). `git log --oneline`
muestra cada identificador al inicio de la línea, junto a su mensaje.

### Comandos y resultados

**Bloque 1. Compilación sin errores ni advertencias.**

```bash
javac --release 21 -Xlint:all -Werror -d out $(find src -name "*.java")
```

Resultado observado: sin salida y código de salida 0.

**Bloque 2. La salida del escenario completo coincide con la extensión.** Requiere el bloque 1.

```bash
java -cp out parqueadero.app.Main > salida-actual.txt
diff salida-esperada-extension.txt salida-actual.txt
```

Resultado observado: `diff` sin salida y código 0.

**Bloque 3. El script con la salida de referencia de la extensión como argumento explícito.**

```bash
./scripts/verificar.sh salida-esperada-extension.txt
```

Resultado observado: `OK: la salida coincide con salida-esperada-extension.txt` y código 0.

**Bloque 4. El script sin argumentos usa la misma salida de referencia.**

```bash
./scripts/verificar.sh
```

Resultado observado: `OK: la salida coincide con salida-esperada-extension.txt` y código 0.

**Bloque 5. La versión 4555519 produce la salida del escenario base.**

```bash
D="$(mktemp -d)"
git archive 4555519 | tar -x -C "$D"
(cd "$D" && javac --release 21 -d out $(find src -name "*.java") && java -cp out parqueadero.app.Main > salida-actual.txt && cmp salida-esperada.txt salida-actual.txt)
```

Resultado observado: `cmp` sin salida y código 0.

**Bloque 6. Archivos que cambiaron entre las versiones 4555519 y c9bceba.**

```bash
git diff --stat 4555519 c9bceba -- src salida-esperada-extension.txt
```

Resultado observado: cuatro archivos. `salida-esperada-extension.txt` es nuevo;
`src/parqueadero/app/Main.java` fue modificado; `src/parqueadero/modelo/Camioneta.java` y
`src/parqueadero/pago/Daviplata.java` son nuevos. Suman 219 líneas añadidas y 3 eliminadas.

**Bloque 7. El servicio, la caja, el reporte y la impresora no cambiaron entre las versiones 4555519
y c9bceba.**

```bash
git diff --stat 4555519 c9bceba -- src/parqueadero/servicio src/parqueadero/caja src/parqueadero/reporte src/parqueadero/impresion
```

Resultado observado: sin salida.

**Bloque 8. Ninguna clase lanza `UnsupportedOperationException` ni decide con `instanceof`.**

```bash
grep -rnE "UnsupportedOperationException|instanceof" src
```

Resultado observado: sin coincidencias y código 1. `grep` sale con código 1 cuando no encuentra
nada.

**Bloque 9. En `src/`, solo `Main` crea las dependencias, los roles y los vehículos del escenario.**

```bash
grep -rlE "new (ParqueaderoService|Taquillero|Administrador|RepositorioMemoria|NotificadorCorreo|Promociones|ImpresoraConsola|ReporteMensual|Caja|CatalogoMedios|Efectivo|Tarjeta|Nequi|Daviplata|Carro|Moto|Bicicleta|Camioneta)\b" src
```

Resultado observado: solo `src/parqueadero/app/Main.java`. La lista no incluye entidades ni valores,
como `Registro` o `ResultadoPago`, porque no son dependencias. Las pruebas también crean sus
dependencias en `MontajePrueba`, y eso se declara en «Limitaciones conocidas».

**Bloque 10. Las pruebas pasan.**

```bash
./scripts/pruebas.sh
```

Resultado observado: una línea `OK:` por cada caso que pasa, agrupadas por clase en el orden de los
nombres de archivo, y al final `OK: todas las pruebas pasan`, con código de salida 0. Si un caso
falla, el script muestra el `AssertionError`, ejecuta las clases siguientes y termina con código 1
sin imprimir la línea final.

**Bloque 11. Una opción no se toma como salida de referencia.**

```bash
./scripts/verificar.sh --help
```

Resultado observado: código de salida 2 y el mensaje:
`error: no existe o no es un archivo: '--help' (la ruta se toma desde la raíz)`. El script no
compila ni escribe nada, y no imprime `OK`.

### Checklist de verificación

- [x] El escenario base coincide con `salida-esperada.txt` en la versión 4555519 (bloque 5).
- [x] Ninguna clase lanza `UnsupportedOperationException` (bloque 8).
- [x] Ninguna clase decide cómo tratar un vehículo o un cliente con `instanceof` (bloque 8).
- [x] Ninguna clase crea con `new` las dependencias que necesita; solo `Main` las crea (bloque 9).
- [x] Con la extensión, el tiquete de salida de la camioneta muestra `Valor:    $15.000` y
  `Ref.:     DAVIPLATA-2001`. El cierre muestra `Daviplata: $15.000` y `Total:    $30.654`. El
  reporte muestra `Camionetas: 1` e `Ingresos:   $30.654`. Estas líneas están en
  `salida-esperada-extension.txt`, que el bloque 2 compara con la salida de `Main`.

### Qué no cubre la verificación

- **Casos de «Limitaciones conocidas».** Ninguno ocurre en el escenario.
- **Cobertura de las pruebas.** `scripts/pruebas.sh` cubre los casos de la sección «Pruebas».
- **Lo que queda sin prueba.** Las pruebas no comprueban el formato completo del cierre de caja, del
  reporte mensual ni del tiquete de entrada. Solo `./scripts/verificar.sh` compara esos formatos
  completos.
