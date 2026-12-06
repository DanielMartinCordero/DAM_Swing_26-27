# Invasores 🚀👾

Videojuego de escritorio hecho en **Java Swing**. El jugador maneja una nave
por un escenario negro y tiene que esquivar a dos invasores que se mueven
solos y rebotan en los bordes. Cada choque cuesta una vida; con tres choques
se acaba la partida.

El proyecto está documentado con **Javadoc**: todas las clases, atributos
(incluidos los privados) y métodos llevan su comentario.

## Cómo se juega

| Botón | Acción                     |
|:-----:|----------------------------|
| ←     | Mover la nave a la izquierda |
| →     | Mover la nave a la derecha   |
| ↑     | Mover la nave hacia arriba   |
| ↓     | Mover la nave hacia abajo    |

- Empiezas con **3 vidas**. En la parte superior se ven las vidas y los puntos.
- Los dos enemigos avanzan en diagonal y rebotan al tocar los bordes.
- Si un enemigo te toca, pierdes una vida y el enemigo reaparece en un sitio
  aleatorio.
- Al llegar a 0 vidas aparece el mensaje de **fin del juego** y la aplicación
  se cierra.

## Requisitos

- **JDK 17** o superior.
- **Maven** (o un IDE que lo incluya: NetBeans, IntelliJ IDEA…).

## Ejecutar el juego

Desde el IDE: abrir el proyecto y ejecutar la clase `JuegoInvasores`
(en NetBeans basta con pulsar *Run*).

Desde la terminal:

```bash
mvn package
java -cp target/classes JuegoInvasores
```

### Imágenes (opcional)

Los personajes buscan sus imágenes en una carpeta `imagenes/` en la raíz del
proyecto:

- `imagenes/jugador.png` → nave del jugador
- `imagenes/enemigo.png` → enemigos

Si no existen, el juego funciona igual y muestra los emojis 🚀 y 👾 en su lugar.

## Estructura del proyecto

```
├── apidocs/                     Documentación Javadoc generada (abrir index.html)
├── src/main/java/
│   └── JuegoInvasores.java      Código fuente del juego
├── pom.xml                      Configuración de Maven y del plugin de Javadoc
└── README.md
```

## Clases

```
JLabel
 └── Personaje
      ├── Jugador
      └── Enemigo

JFrame
 └── JuegoInvasores
```

| Clase            | Descripción |
|------------------|-------------|
| `Personaje`      | Componente base (`JLabel`). Carga la imagen o el emoji alternativo, mueve al personaje y detecta colisiones. |
| `Jugador`        | Nave del jugador. Se mueve en las cuatro direcciones sin salir del escenario. |
| `Enemigo`        | Invasor que se mueve solo, rebota en los bordes y reaparece en un sitio aleatorio tras un choque. |
| `JuegoInvasores` | Ventana principal (`JFrame`). Monta el escenario, los controles y el temporizador que mueve a los enemigos y comprueba las colisiones cada 20 ms. |

## Documentación Javadoc

La documentación ya generada está en la carpeta [`apidocs/`](apidocs/).
Para verla, abre [`apidocs/index.html`](apidocs/index.html) en el navegador.

### Cómo se genera

El `pom.xml` incluye el plugin `maven-javadoc-plugin` (versión 3.6.2) con la
opción `<show>private</show>`, para que también se documenten los atributos y
métodos privados:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-javadoc-plugin</artifactId>
    <version>3.6.2</version>
    <configuration>
        <show>private</show>
    </configuration>
    <executions>
        <execution>
            <id>attach-javadocs</id>
            <goals>
                <goal>jar</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

Para volver a generarla:

```bash
mvn package
```

Maven la crea en `target/apidocs`. Después se copia esa carpeta a la raíz del
proyecto como `apidocs/`.

## Autor

Daniel Martín Cordero
