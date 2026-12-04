# Escudo de Armadura

**English summary:** Adds a regenerating shield based on equipped armor, absorbs damage before health, and displays the shield level in a custom HUD.

Mod de servidor para Hytale que añade un escudo regenerativo calculado a partir de las piezas de armadura equipadas. El escudo absorbe daño antes que la salud, se regenera después de un tiempo configurable y muestra su nivel en un HUD.

## Funciones

- Calcula el escudo según los identificadores y niveles de las piezas de armadura.
- Limita el escudo máximo a una fracción configurable de la salud máxima.
- Absorbe daño antes de que llegue a la salud y regenera el escudo tras una demora.
- Muestra el nivel del escudo en un HUD personalizado.
- Permite ajustar valores en `configuracion_escudo.json`.

## Compatibilidad

El manifiesto declara compatibilidad con Hytale `>=0.7.7 <0.8.0`. El proyecto se configura con la versión de servidor `0.7.7`; no se afirma compatibilidad con otras versiones.

## Instalación

1. Descarga el JAR desde la sección [Releases](https://github.com/jimmyyonatanjimenezsantillan-spec/EscudoArmadura/releases).
2. Instálalo en la carpeta de mods del servidor Hytale según las instrucciones del servidor.
3. Inicia el servidor y ajusta `configuracion_escudo.json` si quieres cambiar el balance.

## Configuración

El archivo `configuracion_escudo.json` permite editar:

- `EscudoPorArmadura`: escudo por ID de objeto de armadura.
- `DemoraRegeneracionSegundos`: segundos que espera la regeneración tras recibir daño.
- `RegeneracionPorSegundo`: cantidad de escudo que regenera cada segundo.
- `UsarNivelComoRespaldo`: usa el nivel del objeto si no hay un valor específico configurado.
- `FraccionMaximaDeVida`: fracción máxima de la salud del jugador que puede alcanzar el escudo.

## Compilar

Requiere Java 25. En Windows:

```powershell
.\gradlew.bat build
```

En macOS o Linux:

```bash
./gradlew build
```

El JAR se genera en `build/libs/`.

## Licencia y recursos gráficos

El código fuente y la documentación de este repositorio se distribuyen bajo la licencia MIT; consulta [LICENSE](LICENSE). El mantenedor confirma que los gráficos del HUD incluidos en `src/main/resources/Common/UI/Custom/` se generaron con IA mediante una herramienta de OpenAI, a partir de indicaciones visuales de este proyecto, y autoriza su redistribución únicamente como parte del código o de versiones compiladas de EscudoArmadura. Los gráficos no están cubiertos por MIT ni se concede permiso para reutilizarlos por separado en otros proyectos. No deben presentarse como ilustraciones dibujadas manualmente ni como contenido oficial de Hytale.

El archivo local `asset/EscudoArmadura_HUD_Assets.zip` es un paquete prototipo independiente: su propio README lo describe como gráficos de prueba, y el código/UI actuales no hacen referencia a sus archivos. Por eso se excluye del repositorio y del JAR de publicación.
