package com.elthisboy.highcraft.content.menu;

import com.elthisboy.highcraft.content.blockentity.DryingRackBlockEntity;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Menu del secadero: cuatro tendederos arriba, el producto debajo y el inventario.
 *
 * <p>Las coordenadas de los huecos tienen que cuadrar con
 * {@code textures/gui/drying_rack.png} (la genera {@code scripts/gen_gui.py}).
 */
public class DryingRackMenu extends AbstractContainerMenu {

    /** X del primer tendedero; los demas van cada {@link #COLUMN_STEP}. */
    public static final int FIRST_COLUMN = 44;
    public static final int COLUMN_STEP = 24;
    public static final int INPUT_Y = 18;
    public static final int OUTPUT_Y = 54;

    private final Container container;
    private final ContainerData data;

    /** Lado del cliente: el contenido llega por la red. */
    public DryingRackMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(DryingRackBlockEntity.SLOTS) {
            @Override
            public int getMaxStackSize() {
                return DryingRackBlockEntity.MAX_STACK;
            }

            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) {
                return slot < DryingRackBlockEntity.RACKS && ModItems.tierOfLeaves(stack) != null;
            }
        }, new SimpleContainerData(DryingRackBlockEntity.DATA_COUNT));
    }

    public DryingRackMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.dryingRack(), id);
        checkContainerSize(container, DryingRackBlockEntity.SLOTS);
        checkContainerDataCount(data, DryingRackBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        container.startOpen(inventory.player);

        for (int rack = 0; rack < DryingRackBlockEntity.RACKS; rack++) {
            int x = FIRST_COLUMN + rack * COLUMN_STEP;
            addSlot(new Slot(container, rack, x, INPUT_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return ModItems.tierOfLeaves(stack) != null;
                }
            });
        }
        for (int rack = 0; rack < DryingRackBlockEntity.RACKS; rack++) {
            int x = FIRST_COLUMN + rack * COLUMN_STEP;
            addSlot(new Slot(container, DryingRackBlockEntity.RACKS + rack, x, OUTPUT_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
        addDataSlots(data);
    }

    /** Fase del tendedero (0 vacio, 1..3 secando). */
    public int stage(int rack) {
        return data.get(rack);
    }

    public boolean sunny() {
        return data.get(DryingRackBlockEntity.DATA_SUN) == 1;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int rackSlots = DryingRackBlockEntity.SLOTS;
        if (index < rackSlots) {
            if (!moveItemStackTo(stack, rackSlots, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (ModItems.tierOfLeaves(stack) != null) {
            if (!moveItemStackTo(stack, 0, DryingRackBlockEntity.RACKS, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }
}
