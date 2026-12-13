package com.elthisboy.highcraft.content.blockentity;

import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.block.DryingRackBlock;
import com.elthisboy.highcraft.content.menu.DryingRackMenu;
import com.elthisboy.highcraft.registry.ModBlockEntities;
import com.elthisboy.highcraft.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * Contenido del secadero: cuatro tendederos de hojas y cuatro huecos de producto.
 *
 * <p>Cada tendedero seca su tanda por separado, con las mismas reglas de siempre
 * (random ticks, sol rapido pero arriesgado, sombra lenta y segura). Al terminar,
 * la tanda pasa a la fila de abajo como marihuana seca; si se queda ahi sin
 * recoger, se va pasando.
 *
 * <p>Las tolvas meten hojas por arriba y los lados, y sacan el producto por abajo.
 * Anhadir hojas a una tanda a medias la vuelve a empezar: si no, bastaria con ir
 * rellenando un tendedero casi seco.
 */
public class DryingRackBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {

    public static final int RACKS = 4;
    public static final int SLOTS = RACKS * 2;
    public static final int MAX_STACK = 16;
    /** Valores sincronizados con el menu: la fase de cada tendedero y si le da el sol. */
    public static final int DATA_COUNT = RACKS + 1;
    public static final int DATA_SUN = RACKS;

    private static final int[] INPUTS = {0, 1, 2, 3};
    private static final int[] OUTPUTS = {4, 5, 6, 7};

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    /** Fase de cada tendedero: 0 vacio, 1..3 secando. */
    private final int[] stages = new int[RACKS];
    /** Lo que habia en cada tendedero la ultima vez, para saber si le han anhadido hojas. */
    private final Item[] trackedItem = new Item[RACKS];
    private final int[] trackedCount = new int[RACKS];

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index == DATA_SUN) {
                return level != null && DryingRackBlock.isInSun(level, worldPosition) ? 1 : 0;
            }
            return stages[index];
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public DryingRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.dryingRack(), pos, state);
    }

    /**
     * El block entity del secadero. Los secaderos de mundos anteriores a esta version
     * no tenian, y lo que llevaban estaba solo en el estado del bloque. Vanilla les
     * crea uno vacio en cuanto alguien lo pide, asi que aqui se mira: si esta vacio
     * pero el estado dice que hay hojas, se pasan al primer tendedero (o al primer
     * hueco de producto si ya estaban secas).
     */
    @Nullable
    public static DryingRackBlockEntity get(Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof DryingRackBlockEntity rack)) {
            return null;
        }
        if (!level.isClientSide()) {
            rack.adoptLegacyState(level.getBlockState(pos));
        }
        return rack;
    }

    private void adoptLegacyState(BlockState state) {
        if (!(state.getBlock() instanceof DryingRackBlock) || !isEmpty()) {
            return;
        }
        int stage = state.getValue(DryingRackBlock.DRYING_STAGE);
        if (stage <= 0) {
            return;
        }
        CannabisTier tier = DryingRackBlock.tierOf(state);
        if (stage >= DryingRackBlock.READY_STAGE) {
            items.set(OUTPUTS[0], new ItemStack(ModItems.dried(tier)));
        } else {
            items.set(INPUTS[0], new ItemStack(ModItems.leaves(tier)));
            stages[0] = stage;
            track(0);
        }
        setChanged();
    }

    // ── Secado ───────────────────────────────────────────────────────────────

    /** Un random tick del bloque: avanza cada tendedero y pasa lo seco. */
    public void dryTick(ServerLevel level, RandomSource random) {
        syncRacks();
        HighCraftConfig config = HighCraftConfig.get();
        boolean sunny = config.sunlightAffectsDrying && DryingRackBlock.isInSun(level, worldPosition);
        boolean finished = false;

        for (int rack = 0; rack < RACKS; rack++) {
            ItemStack input = items.get(INPUTS[rack]);
            if (input.isEmpty()) {
                continue;
            }
            if (!sunny && random.nextDouble() >= config.shadeDryingChance) {
                continue;
            }
            if (sunny && random.nextDouble() < config.sunDegradeChance) {
                replace(INPUTS[rack], lower(ModItems.tierOfLeaves(input)), true);
            }
            stages[rack] = Math.min(stages[rack] + 1, DryingRackBlock.READY_STAGE);
            if (stages[rack] >= DryingRackBlock.READY_STAGE) {
                if (moveToOutput(rack)) {
                    finished = true;
                } else {
                    // Abajo no cabe: espera lista, sin pasarse.
                    stages[rack] = DryingRackBlock.READY_STAGE - 1;
                }
            }
        }

        for (int slot : OUTPUTS) {
            ItemStack output = items.get(slot);
            if (!output.isEmpty() && random.nextDouble() < config.overdryChance) {
                CannabisTier tier = ModItems.tierOfDried(output);
                if (tier != null && tier != CannabisTier.NORMAL) {
                    replace(slot, lower(tier), false);
                    level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,
                            net.minecraft.sounds.SoundSource.BLOCKS, 0.3F, 0.8F);
                }
            }
        }

        if (finished) {
            level.playSound(null, worldPosition, com.elthisboy.highcraft.registry.ModSounds.RACK_DONE.get(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.6F, 1.0F);
        }
        setChanged();
    }

    private static CannabisTier lower(@Nullable CannabisTier tier) {
        if (tier == null || tier.ordinal() == 0) {
            return CannabisTier.NORMAL;
        }
        return CannabisTier.values()[tier.ordinal() - 1];
    }

    /** Cambia la calidad de lo que hay en un hueco, conservando la cantidad. */
    private void replace(int slot, CannabisTier tier, boolean leaves) {
        ItemStack old = items.get(slot);
        ItemStack fresh = new ItemStack(leaves ? ModItems.leaves(tier) : ModItems.dried(tier), old.getCount());
        items.set(slot, fresh);
        if (slot < RACKS) {
            track(slot);
        }
    }

    /** La tanda seca baja a la fila de producto. */
    private boolean moveToOutput(int rack) {
        ItemStack input = items.get(INPUTS[rack]);
        CannabisTier tier = ModItems.tierOfLeaves(input);
        ItemStack dried = new ItemStack(ModItems.dried(tier == null ? CannabisTier.NORMAL : tier), input.getCount());
        int target = -1;
        for (int slot : OUTPUTS) {
            ItemStack out = items.get(slot);
            if (!out.isEmpty() && ItemStack.isSameItemSameComponents(out, dried)
                    && out.getCount() + dried.getCount() <= MAX_STACK) {
                target = slot;
                break;
            }
        }
        if (target < 0) {
            for (int slot : OUTPUTS) {
                if (items.get(slot).isEmpty()) {
                    target = slot;
                    break;
                }
            }
        }
        if (target < 0) {
            return false;
        }
        ItemStack out = items.get(target);
        if (out.isEmpty()) {
            items.set(target, dried);
        } else {
            out.grow(dried.getCount());
        }
        items.set(INPUTS[rack], ItemStack.EMPTY);
        stages[rack] = 0;
        track(rack);
        return true;
    }

    /** Detecta tendederos nuevos o rellenados y los pone a empezar. */
    private void syncRacks() {
        for (int rack = 0; rack < RACKS; rack++) {
            ItemStack input = items.get(INPUTS[rack]);
            if (input.isEmpty()) {
                stages[rack] = 0;
            } else if (input.getItem() != trackedItem[rack] || input.getCount() > trackedCount[rack]
                    || stages[rack] == 0) {
                stages[rack] = 1;
            }
            track(rack);
        }
    }

    private void track(int rack) {
        ItemStack input = items.get(INPUTS[rack]);
        trackedItem[rack] = input.isEmpty() ? null : input.getItem();
        trackedCount[rack] = input.getCount();
    }

    /** Fase y calidad que ensenha el modelo: lo que se esta secando, o el producto. */
    private void updateBlockState() {
        if (level == null || level.isClientSide()) {
            return;
        }
        BlockState state = level.getBlockState(worldPosition);
        if (!(state.getBlock() instanceof DryingRackBlock)) {
            return;
        }
        int stage = 0;
        int leafType = 0;
        int lowest = Integer.MAX_VALUE;
        for (int rack = 0; rack < RACKS; rack++) {
            ItemStack input = items.get(INPUTS[rack]);
            if (!input.isEmpty()) {
                lowest = Math.min(lowest, Math.max(1, stages[rack]));
                if (leafType == 0) {
                    CannabisTier tier = ModItems.tierOfLeaves(input);
                    leafType = (tier == null ? 0 : tier.ordinal()) + 1;
                }
            }
        }
        if (lowest != Integer.MAX_VALUE) {
            stage = Math.min(lowest, DryingRackBlock.READY_STAGE - 1);
        } else {
            for (int slot : OUTPUTS) {
                ItemStack out = items.get(slot);
                if (!out.isEmpty()) {
                    stage = DryingRackBlock.READY_STAGE;
                    CannabisTier tier = ModItems.tierOfDried(out);
                    leafType = (tier == null ? 0 : tier.ordinal()) + 1;
                    break;
                }
            }
        }
        BlockState next = state.setValue(DryingRackBlock.DRYING_STAGE, stage).setValue(DryingRackBlock.LEAF_TYPE, leafType);
        if (next != state) {
            level.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void setChanged() {
        syncRacks();
        updateBlockState();
        super.setChanged();
    }

    /**
     * Mete hojas de la mano: primero en un tendedero vacio, y si no hay, encima de
     * una tanda de la misma hoja (que vuelve a empezar).
     *
     * @return cuantas hojas ha metido
     */
    public int insert(ItemStack stack) {
        if (ModItems.tierOfLeaves(stack) == null) {
            return 0;
        }
        for (int pass = 0; pass < 2; pass++) {
            for (int slot : INPUTS) {
                ItemStack current = items.get(slot);
                boolean fits = pass == 0 ? current.isEmpty()
                        : ItemStack.isSameItemSameComponents(current, stack) && current.getCount() < MAX_STACK;
                if (!fits) {
                    continue;
                }
                int moved = Math.min(stack.getCount(), MAX_STACK - current.getCount());
                if (current.isEmpty()) {
                    items.set(slot, stack.copyWithCount(moved));
                } else {
                    current.grow(moved);
                }
                setChanged();
                return moved;
            }
        }
        return 0;
    }

    public int stage(int rack) {
        return stages[rack];
    }

    // ── Container ────────────────────────────────────────────────────────────

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return MAX_STACK;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot < RACKS && ModItems.tierOfLeaves(stack) != null;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        Arrays.fill(stages, 0);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? OUTPUTS : INPUTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= RACKS;
    }

    // ── Menu ─────────────────────────────────────────────────────────────────

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.highcraft.drying_rack");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new DryingRackMenu(id, inventory, this, data);
    }

    // ── Guardado ─────────────────────────────────────────────────────────────

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putIntArray("stages", stages.clone());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
        int[] saved = tag.getIntArray("stages");
        for (int rack = 0; rack < RACKS; rack++) {
            stages[rack] = rack < saved.length ? saved[rack] : 0;
            track(rack);
        }
    }
}
