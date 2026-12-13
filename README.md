# Simulación concurrente de un sistema multiagente

Simulación en Java, ambientada en *Stranger Things*, en la que más de 1.500 hilos compiten por recursos compartidos. Los niños viajan desde la ciudad de Hawkins al Upside Down a través de portales para recolectar sangre, mientras los demogorgons los cazan y los llevan a la Colmena. El sistema incluye eventos globales aleatorios, una interfaz gráfica en tiempo real y un cliente remoto por RMI que consulta el estado y puede pausar la simulación.

## Qué se simula

- **Niños (hilos).** Se crean 1.500, de forma escalonada. Cada uno repite un ciclo: se prepara en el Sótano Byers, cruza un portal al Upside Down, recolecta sangre, vuelve a Hawkins, la deposita y descansa en la Radio WSQK y en la Calle Principal.
- **Demogorgons (hilos).** Empieza uno y se crea otro por cada 8 capturas. Recorren las cuatro zonas del Upside Down y atacan a los niños que encuentran. Un niño resiste el ataque con probabilidad 2/3.
- **Portales.** Cada portal exige formar un grupo de tamaño fijo (2, 3, 4 o 2 niños) antes de cruzar. Lo cruza un único niño a la vez, y el que vuelve a Hawkins tiene prioridad sobre el que sale.
- **Eventos globales** cada 30–60 segundos, con una duración de 5–10 segundos:
  - **Apagón:** los portales se bloquean y los demogorgons no cambian de zona.
  - **Tormenta:** la recolección dura el doble y los demogorgons atacan más rápido.
  - **Intervención de Eleven:** paraliza a los demogorgons y libera niños de la Colmena, uno por cada unidad de sangre recolectada.
  - **Red Mental:** todos los demogorgons van a la zona con más niños.

## Sincronización

| Problema | Solución |
|---|---|
| Formación de grupos y prioridad de regreso en los portales | `ReentrantLock` con cuatro `Condition` para despertar solo a los hilos que corresponde |
| Combate entre demogorgon y niño, traslado a la Colmena y rescate | Monitores con `synchronized`, `wait()` y `notifyAll()` |
| Estado de los niños y de los eventos | `AtomicBoolean`, `AtomicInteger` y `AtomicReference`, con `compareAndSet` para que un niño solo pueda ser atacado una vez |
| Ocupación de zonas y portales | Conjuntos concurrentes (`ConcurrentHashMap.newKeySet()`) |
| Ataques, tormentas e intervención de Eleven | Interrupciones de hilos, distinguiendo su causa |
| Pausa y reanudación de toda la simulación | Pausa cooperativa: los hilos esperan en un monitor común en puntos de control |
| Registro de eventos en `hawkins.txt` | Log compartido con métodos `synchronized` y marca de tiempo |

## Estructura

```
src/main/java/poo/
├── pl_hawkins/     # Lógica concurrente: Niño, Demogorgon, Portal, zonas, Colmena, eventos, log y pausa
├── gui/            # Ventana de la simulación (Swing) y ventana del cliente remoto
└── rmi/            # Interfaz remota, objetos de estado (beans) y programas servidor y cliente
    ├── servidor/   # MainServidor: arranca la simulación y publica el servicio RMI
    └── cliente/    # MainCliente: muestra el estado cada segundo y permite pausar o reanudar
```

## Ejecución

Requiere JDK 21. Es un proyecto Maven que se puede abrir directamente en NetBeans o IntelliJ.

1. **Servidor**: arranca la simulación, la ventana principal y el registro RMI en el puerto 1099.

   ```bash
   mvn compile exec:java
   ```

2. **Cliente remoto** (opcional, en otra terminal con el servidor ya en marcha):

   ```bash
   mvn exec:java -Dexec.mainClass=poo.rmi.cliente.MainCliente
   ```

Sin Maven:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out poo.rmi.servidor.MainServidor
java -cp out poo.rmi.cliente.MainCliente
```

Mientras se ejecuta, la simulación escribe todos los eventos en `hawkins.txt`.
