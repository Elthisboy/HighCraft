package com.elthisboy.highcraft.content.genetics;

import net.minecraft.util.StringRepresentable;

/**
 * Sexo de la planta, y si una hembra ya ha recibido polen.
 *
 * <p>Va en una sola propiedad de bloque (y no sexo + polinizada por separado)
 * porque un macho nunca esta polinizado: asi el bloque tiene un tercio menos de
 * estados.
 *
 * <ul>
 *   <li><b>female</b>: hembra sin polen. Da mas hojas y casi ninguna semilla.</li>
 *   <li><b>pollinated</b>: hembra con polen. Menos hojas, pero muchas semillas que
 *       mezclan sus rasgos con los del macho.</li>
 *   <li><b>male</b>: macho. Casi no da hojas; al florecer suelta polen.</li>
 * </ul>
 */
public enum PlantSex implements StringRepresentable {
    FEMALE("female"),
    POLLINATED("pollinated"),
    MALE("male");

    private final String name;

    PlantSex(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public boolean isFemale() {
        return this != MALE;
    }

    /** Clave de traduccion para Jade y los tooltips. */
    public String translationKey() {
        return "highcraft.sex." + name;
    }
}
