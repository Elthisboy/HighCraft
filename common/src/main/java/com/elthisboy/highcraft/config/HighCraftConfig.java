package com.elthisboy.highcraft.config;

import com.elthisboy.highcraft.HighCraft;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Configuracion del mod, en {@code config/highcraft.json}.
 *
 * <p>A proposito no se usa la API de configuracion de ningun loader: Fabric y
 * NeoForge tienen sistemas distintos e incompatibles. Un JSON leido a mano
 * funciona igual en los dos y ademas es editable por el jugador sin arrancar el
 * juego.
 *
 * <p>Los campos son publicos porque los rellena Gson.
 */
public final class HighCraftConfig {

    private static final String FILE_NAME = "highcraft.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static HighCraftConfig instance = new HighCraftConfig();

    /** Carpeta de config de la ultima carga, para guardar desde la pantalla de ajustes. */
    private static Path configDir;

    // ── Tolerancia ───────────────────────────────────────────────────────────

    /** Tope de tolerancia. Cuanta mas tolerancia, mas corto el colocon. */
    public int maxTolerance = 10;

    /** Ticks sin consumir para bajar un punto de tolerancia (12000 = medio dia). */
    public int toleranceDecayTicks = 12000;

    /**
     * Porcentaje del colocon que se pierde por cada punto de tolerancia. En
     * porcentaje y no en ticks fijos: asi pesa lo mismo en un porro normal que en
     * uno legendario (antes 100 ticks fijos se comian casi entero el normal).
     */
    public int tolerancePercentPerPoint = 6;

    /** Puntos de tolerancia que suma una calada de bong (el resto, uno). */
    public int bongToleranceGain = 2;

    /** A partir de esta tolerancia empiezan los efectos de abuso. */
    public int heavyToleranceThreshold = 7;

    /** Avisar por la barra de accion de la tolerancia actual al consumir. */
    public boolean showToleranceMessage = true;

    // ── Efectos ──────────────────────────────────────────────────────────────

    /** Duracion minima del colocon en ticks, por mucha tolerancia que haya. */
    public int minHighDuration = 200;

    /** Bajon al terminarse el colocon. */
    public boolean comedownEnabled = true;

    /** Duracion del bajon en ticks. */
    public int comedownDuration = 400;

    /** Ticks que tarda en subir un comestible. */
    public int edibleOnsetTicks = 100;

    /** Radio en bloques del efecto del bong. */
    public double bongRadius = 3.0D;

    /** Tinte verde en pantalla mientras estas colocado (solo cliente). */
    public boolean screenOverlay = true;

    /**
     * Intensidad del tinte. 1.0 es lo normal; sube a 2.0 para que sea agobiante o
     * baja a 0.5 para que apenas se note. Tope en 3.0.
     */
    public double screenOverlayStrength = 1.0D;

    // ── Secado ───────────────────────────────────────────────────────────────

    /** Al sol seca rapido pero puede estropear la calidad; a la sombra, al reves. */
    public boolean sunlightAffectsDrying = true;

    /** Probabilidad de perder una calidad en cada avance de secado al sol. */
    public double sunDegradeChance = 0.30D;

    /** Probabilidad de que el secado avance en un random tick a la sombra. */
    public double shadeDryingChance = 0.45D;

    /** Probabilidad por random tick de que lo ya seco se pase y pierda calidad. */
    public double overdryChance = 0.12D;

    // ── Curado ───────────────────────────────────────────────────────────────

    /** Dias de juego que tarda el barril de curado en subir una calidad. */
    public int curingDays = 1;

    /** Cuanta marihuana seca cabe en el barril de curado. */
    public int curingCapacity = 16;

    // ── Preparacion ──────────────────────────────────────────────────────────

    /** Porros por unidad de marihuana seca en la mesa de liar (la mesa normal da 2). */
    public int jointsPerDried = 3;

    /** Cuanto acorta el colocon usar un filtro. */
    public double filterDurationFactor = 0.75D;

    /** Cuanto reduce el filtro los efectos negativos. */
    public double filterDownsideFactor = 0.5D;

    // ── Cultivo ──────────────────────────────────────────────────────────────

    /**
     * Cuanto tarda de media una planta madura en intentar subir de calidad, en ticks.
     *
     * <p>Antes esto era una probabilidad por random tick, y era un mal invento: un
     * bloque concreto recibe un random tick cada ~70 segundos con la velocidad
     * normal, asi que el cruce dependia de una loteria lentisima e invisible y
     * parecia que no funcionaba nada. Ahora la planta se programa sola un intento
     * a un tiempo concreto al azar, que no depende de {@code randomTickSpeed} y se
     * guarda en el mundo.
     *
     * <p>El tiempo real es la mitad de este valor mas otro tanto al azar, todo
     * multiplicado por la calidad que ya tiene, para que subir a legendary cueste
     * mas que subir a premium y para que un campo entero no suba de golpe a la vez.
     */
    public int crossbreedDelayTicks = 1200;

    /** Radio horizontal de la lampara de cultivo. */
    public int growLampRadius = 4;

    /** Cada cuantos ticks actua la lampara de cultivo. */
    public int growLampInterval = 40;

    /** Cuantas plantas intenta hacer crecer la lampara cada vez que actua. */
    public int growLampAttempts = 2;

    private HighCraftConfig() {
    }

    public static HighCraftConfig get() {
        return instance;
    }

    /**
     * Carga la configuracion y, si no existe el archivo, lo crea con los valores
     * por defecto. Cada loader llama a esto con su propia carpeta de config.
     */
    public static void load(Path configDir) {
        HighCraftConfig.configDir = configDir;
        Path file = configDir.resolve(FILE_NAME);
        // Se parte siempre de los valores por defecto: si no hay archivo, o le
        // faltan campos, lo que valga ahora mismo la instancia anterior no debe
        // colarse en la nueva.
        HighCraftConfig loaded = new HighCraftConfig();
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    HighCraftConfig parsed = GSON.fromJson(reader, HighCraftConfig.class);
                    if (parsed != null) {
                        loaded = parsed;
                    }
                }
            }
            loaded.clamp();
            instance = loaded;
            save(file);
        } catch (IOException | RuntimeException e) {
            HighCraft.LOGGER.error("No se pudo leer {}, se usan los valores por defecto.", file, e);
            instance = new HighCraftConfig();
        }
    }

    /** Copia editable de los valores actuales (la pantalla de ajustes trabaja sobre ella). */
    public static HighCraftConfig copy() {
        return GSON.fromJson(GSON.toJson(instance), HighCraftConfig.class);
    }

    /** Aplica una copia editada: la corrige, la pone en uso y la guarda en disco. */
    public static void apply(HighCraftConfig edited) {
        edited.clamp();
        instance = edited;
        if (configDir == null) {
            return;
        }
        try {
            save(configDir.resolve(FILE_NAME));
        } catch (IOException e) {
            HighCraft.LOGGER.error("No se pudo guardar la configuracion.", e);
        }
    }

    private static void save(Path file) throws IOException {
        Files.createDirectories(file.getParent());
        try (Writer writer = Files.newBufferedWriter(file)) {
            GSON.toJson(instance, writer);
        }
    }

    /** Evita que un archivo editado a mano rompa el juego. */
    private void clamp() {
        this.maxTolerance = Math.clamp(this.maxTolerance, 1, 100);
        this.toleranceDecayTicks = Math.max(1, this.toleranceDecayTicks);
        this.tolerancePercentPerPoint = Math.clamp(this.tolerancePercentPerPoint, 0, 10);
        this.bongToleranceGain = Math.clamp(this.bongToleranceGain, 1, 10);
        this.heavyToleranceThreshold = Math.clamp(this.heavyToleranceThreshold, 1, this.maxTolerance);
        this.minHighDuration = Math.max(20, this.minHighDuration);
        this.comedownDuration = Math.max(0, this.comedownDuration);
        this.edibleOnsetTicks = Math.max(0, this.edibleOnsetTicks);
        this.bongRadius = Math.clamp(this.bongRadius, 0.0D, 32.0D);
        this.screenOverlayStrength = Math.clamp(this.screenOverlayStrength, 0.0D, 3.0D);
        this.crossbreedDelayTicks = Math.clamp(this.crossbreedDelayTicks, 20, 24000 * 7);
        this.sunDegradeChance = Math.clamp(this.sunDegradeChance, 0.0D, 1.0D);
        this.shadeDryingChance = Math.clamp(this.shadeDryingChance, 0.01D, 1.0D);
        this.overdryChance = Math.clamp(this.overdryChance, 0.0D, 1.0D);
        this.curingDays = Math.clamp(this.curingDays, 1, 100);
        this.curingCapacity = Math.clamp(this.curingCapacity, 1, 64);
        this.jointsPerDried = Math.clamp(this.jointsPerDried, 1, 64);
        this.filterDurationFactor = Math.clamp(this.filterDurationFactor, 0.1D, 1.0D);
        this.filterDownsideFactor = Math.clamp(this.filterDownsideFactor, 0.0D, 1.0D);
        this.growLampRadius = Math.clamp(this.growLampRadius, 1, 16);
        this.growLampInterval = Math.max(1, this.growLampInterval);
        this.growLampAttempts = Math.clamp(this.growLampAttempts, 1, 64);
    }
}
