package com.elthisboy.highcraft.content.blockentity;

import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.block.RollingTableBlock;
import com.elthisboy.highcraft.registry.ModBlockEntities;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Papel y marihuana seca cargados en la mesa de liar. */
public class RollingTableBlockEntity extends BlockEntity {

    private static final String KEY_PAPER = "paper";
    private static final String KEY_DRIED = "dried";

    /** Tope de papel y de unidades de seca que caben a la vez. */
    private static final int MAX_PAPER = 16;
    private static final int MAX_DRIED = 8;

    private int paper;

    /** Cuanta seca hay cargada de cada calidad, por ordinal. */
    private final int[] dried = new int[CannabisTier.values().length];

    public RollingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.rollingTable(), pos, state);
    }

    // ── Carga ────────────────────────────────────────────────────────────────

    public boolean canAccept(ItemStack stack) {
        if (stack.is(Items.PAPER)) {
            return this.paper < MAX_PAPER;
        }
        return ModItems.tierOfDried(stack) != null && this.totalDried() < MAX_DRIED;
    }

    public void insert(ItemStack stack, Player player) {
        if (stack.is(Items.PAPER)) {
            int moved = Math.min(MAX_PAPER - this.paper, stack.getCount());
            this.paper += moved;
            consume(stack, player, moved);
        } else {
            CannabisTier tier = ModItems.tierOfDried(stack);
            if (tier == null) {
                return;
            }
            int moved = Math.min(MAX_DRIED - this.totalDried(), stack.getCount());
            this.dried[tier.ordinal()] += moved;
            consume(stack, player, moved);
        }

        this.markLoaded();
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
    }

    // ── Liar ─────────────────────────────────────────────────────────────────

    /**
     * Lia todo lo cargado de una vez. Gasta un papel por cada unidad de seca y da
     * porros de la calidad <em>media</em> de lo que hayas echado, redondeando
     * hacia abajo.
     */
    public void roll(Player player) {
        int total = this.totalDried();
        if (total == 0) {
            player.displayClientMessage(Component.translatable("block.highcraft.rolling_table.no_material")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (this.paper < total) {
            player.displayClientMessage(Component.translatable("block.highcraft.rolling_table.no_paper",
                    total - this.paper).withStyle(ChatFormatting.GRAY), true);
            return;
        }

        CannabisTier result = this.averageTier();
        int amount = total * HighCraftConfig.get().jointsPerDried;

        this.paper -= total;
        java.util.Arrays.fill(this.dried, 0);
        this.markLoaded();

        ItemStack joints = new ItemStack(ModItems.joint(result), amount);
        if (!player.addItem(joints)) {
            player.drop(joints, false);
        }

        if (level != null) {
            level.playSound(null, worldPosition, ModSounds.ROLLING.get(), SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        player.displayClientMessage(Component.translatable("block.highcraft.rolling_table.rolled",
                amount, result.displayName()), true);
    }

    /** Media de las calidades cargadas, redondeada hacia abajo. */
    private CannabisTier averageTier() {
        int total = 0;
        int weighted = 0;
        for (int ordinal = 0; ordinal < this.dried.length; ordinal++) {
            total += this.dried[ordinal];
            weighted += this.dried[ordinal] * ordinal;
        }
        return total == 0 ? CannabisTier.NORMAL : CannabisTier.byIndex(weighted / total);
    }

    /** Agachado + clic con la mano vacia: recupera todo lo cargado. */
    public void retrieve(Player player) {
        int total = this.totalDried();
        if (this.paper == 0 && total == 0) {
            player.displayClientMessage(Component.translatable("block.highcraft.rolling_table.no_material")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }

        give(player, new ItemStack(Items.PAPER, this.paper));
        for (CannabisTier tier : CannabisTier.values()) {
            give(player, new ItemStack(ModItems.dried(tier), this.dried[tier.ordinal()]));
        }

        this.paper = 0;
        java.util.Arrays.fill(this.dried, 0);
        this.markLoaded();

        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM,
                    SoundSource.BLOCKS, 0.6F, 1.0F);
        }
    }

    private static void give(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.addItem(stack)) {
            player.drop(stack, false);
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        if (this.paper > 0) {
            Block.popResource(level, pos, new ItemStack(Items.PAPER, this.paper));
        }
        for (CannabisTier tier : CannabisTier.values()) {
            int amount = this.dried[tier.ordinal()];
            if (amount > 0) {
                Block.popResource(level, pos, new ItemStack(ModItems.dried(tier), amount));
            }
        }
    }

    // ── Estado ───────────────────────────────────────────────────────────────

    public int paper() {
        return this.paper;
    }

    public int totalDried() {
        int total = 0;
        for (int amount : this.dried) {
            total += amount;
        }
        return total;
    }

    private void consume(ItemStack stack, Player player, int moved) {
        if (moved > 0 && !player.getAbilities().instabuild) {
            stack.shrink(moved);
        }
        this.setChanged();
    }

    /** Refleja en el blockstate lo que hay encima, para que se vea el modelo. */
    private void markLoaded() {
        this.setChanged();
        if (this.level == null) {
            return;
        }
        boolean hasPaper = this.paper > 0;
        boolean hasHerb = this.totalDried() > 0;
        int herbTier = hasHerb ? this.averageTier().ordinal() : 0;

        BlockState state = this.level.getBlockState(this.worldPosition);
        if (!state.hasProperty(RollingTableBlock.HAS_PAPER)) {
            return;
        }
        if (state.getValue(RollingTableBlock.HAS_PAPER) != hasPaper
                || state.getValue(RollingTableBlock.HAS_HERB) != hasHerb
                || state.getValue(RollingTableBlock.HERB_TIER) != herbTier) {
            this.level.setBlockAndUpdate(this.worldPosition, state
                    .setValue(RollingTableBlock.HAS_PAPER, hasPaper)
                    .setValue(RollingTableBlock.HAS_HERB, hasHerb)
                    .setValue(RollingTableBlock.HERB_TIER, herbTier));
        }
    }

    /** Calidad que saldria ahora mismo al liar. Para el tooltip de Jade. */
    public CannabisTier previewTier() {
        return this.averageTier();
    }

    /** Cuanta seca hay de una calidad concreta. */
    public int driedOf(CannabisTier tier) {
        return this.dried[tier.ordinal()];
    }

    /** Al romper el bloque se devuelve lo que hubiera dentro. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null) {
            this.dropContents(this.level, pos);
        }
    }

    // ── Guardado ─────────────────────────────────────────────────────────────

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        tag.putInt(KEY_PAPER, this.paper);
        tag.putIntArray(KEY_DRIED, this.dried.clone());
    }

    @Override
    protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        this.paper = tag.getIntOr(KEY_PAPER, 0);
        java.util.Arrays.fill(this.dried, 0);

        int[] stored = tag.getIntArray(KEY_DRIED).orElse(new int[0]);
        System.arraycopy(stored, 0, this.dried, 0, Math.min(stored.length, this.dried.length));
    }
}
