package com.elthisboy.highcraft.compat.rei;

import com.elthisboy.highcraft.compat.CannabisProcess;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.util.EntryIngredients;

/**
 * Un proceso de HighCraft en REI. Solo existe en el cliente (no hay receta de
 * verdad en el servidor), asi que no tiene serializador.
 */
public class CannabisProcessDisplay extends BasicDisplay {

    private final CannabisProcess process;

    public CannabisProcessDisplay(CannabisProcess process) {
        super(process.inputs().stream().map(EntryIngredients::of).toList(),
                List.of(EntryIngredients.of(process.output())),
                Optional.of(process.id()));
        this.process = process;
    }

    public CannabisProcess process() {
        return this.process;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return CannabisProcessCategory.ID;
    }

    @Override
    public DisplaySerializer<? extends CannabisProcessDisplay> getSerializer() {
        return null;
    }
}
