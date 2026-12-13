package com.elthisboy.highcraft.client;

import com.elthisboy.highcraft.config.HighCraftConfig;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Pantalla de ajustes: la que abren Mod Menu (Fabric) y la lista de mods de
 * NeoForge. Ensena los campos de {@link HighCraftConfig} por paginas y guarda en
 * {@code config/highcraft.json} al pulsar Hecho. Los valores fuera de rango se
 * corrigen igual que al leer el archivo.
 *
 * <p>La lista de campos sale de la propia clase de config, asi que una opcion
 * nueva aparece aqui sin tocar esta pantalla.
 */
public class HighCraftConfigScreen extends Screen {

    private static final int PER_PAGE = 8;
    private static final int ROW = 24;
    private static final int FIELD_WIDTH = 90;

    private final @Nullable Screen parent;
    private final HighCraftConfig edited = HighCraftConfig.copy();
    private final List<Field> fields = new ArrayList<>();

    /** Lo que se ha escrito en cada campo de numero, aunque se cambie de pagina. */
    private final Map<Field, String> typed = new LinkedHashMap<>();
    private int page;

    public HighCraftConfigScreen(@Nullable Screen parent) {
        super(Component.translatable("highcraft.config.title"));
        this.parent = parent;
        for (Field field : HighCraftConfig.class.getFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                this.fields.add(field);
            }
        }
    }

    private int pages() {
        return (this.fields.size() + PER_PAGE - 1) / PER_PAGE;
    }

    @Override
    protected void init() {
        int top = 36;
        int labelX = this.width / 2 - 160;
        int fieldX = this.width / 2 + 160 - FIELD_WIDTH;
        this.addRenderableWidget(new StringWidget(this.width / 2 - this.font.width(this.title) / 2, 12, this.title, this.font));

        int from = this.page * PER_PAGE;
        for (int i = from; i < Math.min(from + PER_PAGE, this.fields.size()); i++) {
            Field field = this.fields.get(i);
            int y = top + (i - from) * ROW;
            this.addRenderableWidget(new StringWidget(labelX, y + 6, label(field), this.font)
                    .setMaxWidth(320 - FIELD_WIDTH - 8));
            if (field.getType() == boolean.class) {
                this.addRenderableWidget(CycleButton.onOffBuilder(get(field) instanceof Boolean b && b)
                        .displayOnlyValue()
                        .create(fieldX, y, FIELD_WIDTH, 20, label(field), (button, value) -> set(field, value)));
            } else {
                EditBox box = new EditBox(this.font, fieldX, y, FIELD_WIDTH, 20, label(field));
                box.setValue(this.typed.getOrDefault(field, String.valueOf(get(field))));
                box.setResponder(text -> {
                    this.typed.put(field, text);
                    box.setTextColor(parse(field, text) == null ? 0xFFFF5555 : 0xFFE0E0E0);
                });
                this.addRenderableWidget(box);
            }
        }

        int bottom = this.height - 28;
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1))
                .bounds(this.width / 2 - 160, bottom, 20, 20).build()).active = this.page > 0;
        this.addRenderableWidget(new StringWidget(this.width / 2 - 128, bottom + 6,
                Component.literal((this.page + 1) + " / " + pages()), this.font));
        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1))
                .bounds(this.width / 2 - 72, bottom, 20, 20).build()).active = this.page < pages() - 1;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> this.onClose())
                .bounds(this.width / 2 - 48, bottom, 100, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> save())
                .bounds(this.width / 2 + 60, bottom, 100, 20).build());
    }

    private void turn(int step) {
        this.page = Math.clamp(this.page + step, 0, pages() - 1);
        this.rebuildWidgets();
    }

    private void save() {
        this.typed.forEach((field, text) -> {
            Object value = parse(field, text);
            if (value != null) {
                set(field, value);
            }
        });
        HighCraftConfig.apply(this.edited);
        this.onClose();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(this.parent);
    }

    /** "maxTolerance" -> "highcraft.config.max_tolerance", con el nombre en ingles de reserva. */
    private static Component label(Field field) {
        String snake = field.getName().replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
        String words = snake.replace('_', ' ');
        return Component.translatableWithFallback("highcraft.config." + snake,
                Character.toUpperCase(words.charAt(0)) + words.substring(1));
    }

    private static @Nullable Object parse(Field field, String text) {
        try {
            if (field.getType() == int.class) {
                return Integer.parseInt(text.trim());
            }
            if (field.getType() == double.class) {
                return Double.parseDouble(text.trim().replace(',', '.'));
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }

    private @Nullable Object get(Field field) {
        try {
            return field.get(this.edited);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    private void set(Field field, Object value) {
        try {
            field.set(this.edited, value);
        } catch (IllegalAccessException | IllegalArgumentException ignored) {
            // Un campo que no se puede escribir se queda como estaba.
        }
    }
}
