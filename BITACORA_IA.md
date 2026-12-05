# Bitácora de uso de IA

### 1. Reglas del contrato del servicio (con mis palabras)
El servicio de temperaturas corre en el puerto 8080, recibe y devuelve JSON y trabaja decimales con  BigDecimal nunca double ni float.

- Convertir POST /api/temperatura/convertir:
   - Recibe valor, de y a. Escalas C, F o K. 
   - Convierte usando las formulas: F = C * 9 / 5 + 32 y K = C + 273.15.
   - Valida que la temperatura no baje del cero absoluto(-273.15°C) 
   - Redondea el resultado final a 2 decimales con HALF_UP, devolviendo solo resultado(EJ: resultado: 212.0).
  
   - Reglas de negocio:
       - Escalas: C, F y K. Fórmulas: F = C × 9 / 5 + 32 y K = C + 273.15.
       - resultado se redondea a 2 decimales con HALF_UP.
       - Ninguna temperatura puede estar por debajo del cero absoluto (-273.15 C).

- Promedio POST /api/temperatura/promedio:  
   - Recibe entre 1 y 100 lecturas
   - Lectura recibe los valores : valor y escala 
   - Se pasa la lectura a Celsius.
   - Valida el cero absoluto, calcula el promedio, lo pasa a escalaResultado.
   - Redondea solo al final a 2 decimales con HALF_UP, devolviendo el promedio.
   -   Reglas de negocio:
       - Entre 1 y 100 lecturas. Cada lectura se convierte a Celsius con precisión completa, se promedia y el promedio se convierte a escalaResultado. Solo el resultado final se redondea a 2 decimales con HALF_UP.


- Errores (HTTP 400):
  - Convertir:   
    - ESCALA_DESCONOCIDA: La escala no es C, F ni K.
    - BAJO_CERO_ABSOLUTO: La temperatura está por debajo del cero absoluto.  
    - SOLICITUD_INVALIDA: Falta un campo obligatorio o algún campo tiene un tipo incorrecto.

  - Promedio:
    - CANTIDAD_INVALIDA: La lista está vacía o tiene más de 100 lecturas.
    - ESCALA_DESCONOCIDA: Alguna escala no es C, F ni K.
    - BAJO_CERO_ABSOLUTO: Alguna lectura está por debajo del cero absoluto.
    - SOLICITUD_INVALIDA: Falta un campo obligatorio o algún campo tiene un tipo incorrecto.
   
### 2. Reglas del contrato del simulador (con mis palabras)
El Calculadora de pintura para una obra corre en el puerto 8081, lee la URL del proveedor desde proveedor.url en application.properties con límite de 2 segundos y no cumple con validaciones propias.

- /api/simulador/pintura:
    - Valida que paredes tenga de 1 a 20 figuras y que rendimientoM2PorGalon sea mayor que 0
    - Si falla, responde 400 sin llamar al proveedor. 
    - Si pasa, consulta POST /api/geometria/area por cada pared, suma las áreas devuelve el provveedor.
    - calcula galones con la formula: galones = áreaTotal / rendimientoM2PorGalon 
    - Redondea hacia arriba al entero siguiente.

- Errores: 
  - 400:
    - La solicitud no cumple las validaciones del simulador. No se llama al proveedor.
  - 422
    - El proveedor rechazó los datos (respondió 400).
  - 503
    - El proveedor no está disponible, tardó más de 2 segundos o respondió un error 5xx.


### 3. Prompts usados (herramienta, prompt, qué acepté y qué rechacé)
- Herramienta: GEMINI 
  - Prompt:  
      Rol: desarrollador Java senior que construye APIs REST con Spring Boot 3.  
      Tarea: implementa la operación convertir del contrato que pego abajo. 
      Contexto: Utilizo Java 17, Spring Boot 3, proyecto Maven ya creado, paquete co.sena.adso (puerto 8080, formato JSON, BigDecimal y nunca double ni float).
  
      Reglas de negocio:
      El servicio de temperaturas corre en el puerto 8080, recibe y devuelve JSON y trabaja decimales con BigDecimal nunca double ni float.
      Convertir metodo POST /api/temperatura/convertir:
          - Recibe valor, de y a. Escalas C, F o K.
          - Convierte usando las formulas: F = C * 9 / 5 + 32 y K = C + 273.15.
          - Valida que la temperatura no baje del cero absoluto (-273.15°C).
          - Redondea el resultado final a 2 decimales con HALF_UP, devolviendo solo resultado (EJ: resultado: 212.0).

      Errores (HTTP 400):
      - Convertir:
          - ESCALA_DESCONOCIDA: La escala no es C, F ni K.
          - BAJO_CERO_ABSOLUTO: La temperatura está por debajo del cero absoluto.
          - SOLICITUD_INVALIDA: Falta un campo obligatorio o algún campo tiene un tipo incorrecto.

      Contrato OpenAPI:
          Ruta: POST /api/temperatura/convertir
          Solicitud (application/json): { "valor": number, "de": string, "a": string }
          Respuesta 200 (application/json): { "resultado": number }
          Errores 400: ESCALA_DESCONOCIDA, BAJO_CERO_ABSOLUTO, SOLICITUD_INVALIDA.
      Ejemplos: 
           la solicitud {"valor": 100, "de": "C", "a": "F"} debe responder 200 con {"resultado": 212.0}.
      Restricciones: 
      Usa BigDecimal; los errores responden 400 con {"codigo","mensaje"}; no agregues campos ni comportamientos que no estén en las reglas de negocio; si algo del contrato es ambiguo o contradictorio, pregúntame antes de decidir.
      Formato: 
      Un bloque de código por clase (DTO, servicio, controlador y manejador de errores) y una explicación corta de cada regla y dónde se cumple.

### 4. Errores o excesos de la IA y cómo los detecté
El controlador tenía @RequestMapping("/api/temperatura") en vez de "/api/temperatura/convertir" y tenia un value = "/convertir" dentro de @PostMapping(...)

Como los detecte: 
Primero ejecute y me mostro un error 404, luego revice el codigo y mire que la URL no tenia el /convertir, lo puse y volvi  a ejecutar, pero tampoco funciono volvi a revisar y note el value = "/convertir" lo quite y ejecute y dio el resultado esperado

### 5. Pruebas: qué error introduje a propósito y qué prueba lo detectó

Comprovaciones en POSTMAN:

| Error introducido                       | Prueba                                 | Resultado                                                                                                       |
|:----------------------------------------|:-------------------------------------- |:----------------------------------------------------------------------------------------------------------------|
| Puse una temperatura por debajo de cero | { "valor": -300, "de": "C", "a": "F"}  | "codigo": "BAJO_CERO_ABSOLUTO", "mensaje": "La temperatura esta por debajo del cero absoluto (-273.15C)."       |
| Puse un dato de tipo incorrecto         | {"valor": "texto", "de": "C","a": "F"} | "codigo": "SOLICITUD_INVALIDA", "mensaje": "Falta un campo obligatorio o algun campo tiene un tipo incorrecto." |
| Cantidad invalida                       | { "valor": 100, "de": "X", "a": "F"}   | "codigo": "ESCALA_DESCONOCIDA","mensaje": "La escala debe ser exactamente 'C', 'F' o 'K'."                      |

Comprovaciones Pruebas JUnit 5:

| Error introducido                                                            | Prueba                              | 
|:-----------------------------------------------------------------------------|:------------------------------------|
| modifiqué el modo de redondeo a RoundingMode.HALF_DOWN en TemperaturaService | redondeaMitadHaciaArribaConHalfUp() |

### 6. Integración con el compañero (fecha, dirección, resultado, problemas)

Fecha: 02-12-2026.
Dirección: Apagué el simulador falso del puerto 8090 (servicio-08-geometria-simulacion) y arranqué mi simulador en http://localhost:8081 (POST /api/simulador/pintura) apuntando al servicio real de mi compañero en http://172.20.10.3:8080 (POST /api/geometria/area) usando --proveedor.url=http://172.20.10.3:8080 sin tocar el código Java.
Resultado: Al probar en Postman con RECTANGULO y TRIANGULO, mi simulador llamó al servicio real de mi compañero, sumó las áreas y calculó los galones redondeando hacia arriba con BigDecimal, respondiendo 200.
Problemas: Al inicio olvidé apagar el proveedor simulado del puerto 8090 (servicio-08-geometria-simulacion), así que el simulador se seguía conectando a la prueba falsa en vez de al servicio de mi compañero; cuando lo detuve, ya se conectó bien.

### 7. Reflexión: ¿qué haría distinto la próxima vez?
Trataria de decicarle mas tiempo a entender todo el funcionamiento del codigo y a estructurar de manera adecuada los PROMPT.
Mirar bien las rutas de @RequestMapping y @PostMapping comparándolas con el contrato OpenAPI antes de correr el proyecto, para no perder tiempo con errores 404.
Crear desde el principio el proveedor simulado en su carpeta aparte y hacer los commits feat y test paso a paso conforme vaya avanzando, en vez de dejar todo para el final.

## Lo que no se debe hacer
- Pegar el contrato en la IA y aceptar el resultado sin leer ni el contrato ni el código.
- Agregar campos, valores o comportamientos que no estén en las reglas de negocio del contrato.
- Escribir la dirección del proveedor dentro del código.
- Usar double o float para cálculos con decimales.
- Borrar o debilitar una prueba para que pase.
- Cambiar el contrato para que coincida con el código.
- Hacer un solo commit al final con todo el trabajo.
