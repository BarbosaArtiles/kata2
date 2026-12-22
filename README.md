# Kata 2 — Entrada, salida y carga de datos

## Objetivo
Implementar una aplicación en Java que lea un dataset con información sobre personas (`id;name;age;city;education`) desde distintos `InputStream` (fichero y URL), transforme cada fila en una entidad de dominio (`Person`), calcule la **media de edad** con la API de Streams y escriba el resultado en distintos `OutputStream` (consola y fichero), manteniendo separadas las responsabilidades de entrada, cálculo y salida.

## Dependencias y versión de JDK
- **JDK:** 26
- **Gestor de proyecto:** Maven
- **Dependencias:**
  - `org.junit.jupiter:junit-jupiter:6.1.3` (`test`)
  - `org.apache.maven.plugins:maven-surefire-plugin:3.5.3`

## Estructura del proyecto
```text
src/
├── main/
│   ├── java/software/ulpgc/kata2/
│   │   ├── Main.java                            # Conecta InputStream -> cálculo -> OutputStream
│   │   ├── model/
│   │   │   └── Person.java                      # Entidad de dominio (record inmutable)
│   │   ├── control/
│   │   │   └── AverageAgeCalculator.java        # Calcula la media de edad (OptionalDouble + IntStream)
│   │   └── io/
│   │       ├── PersonLoader.java                # Interfaz de carga basada en InputStream
│   │       ├── CsvPersonLoader.java             # Parseo CSV (;) y validación por línea
│   │       └── SummaryWriter.java               # Escritura UTF-8 del resumen en cualquier OutputStream
│   └── resources/
│       └── data-kata2.csv                       # Dataset de prueba (15 personas)
└── test/
    └── java/software/ulpgc/kata2/
        └── Kata2Test.java                       # Pruebas automatizadas de verificación
```

## Cómo compilar y ejecutar

### Desde IntelliJ IDEA
1. Abre el proyecto Maven y recarga las dependencias (`Reload All Maven Projects`).
2. Ejecuta `software.ulpgc.kata2.Main` (por defecto lee `../kata2/src/main/resources/data-kata2.csv` y escribe en consola).
3. Ejecuta `Kata2Test` para lanzar las pruebas.

### Desde línea de comandos (Maven)
Solo ti posee <i>Maven</i> instalado en su máquina.
```bash
mvn test
```

Ejecutar con argumentos personalizados (tras `mvn compile`):
```bash
# Entrada desde fichero -> salida en consola (por defecto)
java -cp target/classes software.ulpgc.kata2.Main --input-file src/main/resources/data-kata2.csv

# Entrada desde fichero -> salida en fichero
java -cp target/classes software.ulpgc.kata2.Main --input-file src/main/resources/data-kata2.csv --output-file summary.txt

# Entrada desde URL -> salida en consola
java -cp target/classes software.ulpgc.kata2.Main --input-url https://ejemplo.com/data-kata2.csv
```

### Ejemplo de salida
```text
Average age: 34.27
```

## Verificación y pruebas realizadas
`Kata2Test` comprueba automáticamente los 7 casos del guión:
- Lectura y cálculo de media de edad desde fichero CSV válido (`FileInputStream`).
- Lectura desde URL (`URI.create(...).toURL().openStream()`) con un servidor HTTP local de prueba.
- Escritura en consola (`System.out`) y en fichero (`FileOutputStream`).
- Mensajes claros ante fichero inexistente o URL inválida.
- Fichero vacío manejado con `OptionalDouble.empty()` (`No records found.`).
- Filas mal formadas con mensaje claro indicando el número de línea.
- Invariancia del resultado al reordenar las filas o cambiar el origen del `InputStream`.

## Vídeo explicativo
- **Enlace al vídeo:**  **_https://enlace.com_**
