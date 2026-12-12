package com.elthisboy.highcraft.content.blockentity;

import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.block.CuringBarrelBlock;
import com.elthisboy.highcraft.registry.ModBlockEntities;
import com.elthisboy.highcraft.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/** Contenido y temporizador del barril de curado. */
public class CuringBarrelBlockEntity extends BlockEntity {

    private static final String KEY_TIER = "tier";
    private static final String KEY_COUNT = "count";
    private static final String KEY_STARTED = "started";

    /** Cada cuantos ticks se comprueba si ya esta curado. */
    private static final int CHECK_INTERVAL = 100;

    /** Ticks de un dia de juego. */
    private static final long TICKS_PER_DAY = 24000L;

    /** El curado no llega a la calidad maxima: esa se gana cruzando plantas. */
    private static final CannabisTier CURING_CEILING = CannabisTier.PRIMO;

    @Nullable
    private CannabisTier tier;
    private int count;
    private long startedAt;
    private int checkCooldown;

    public CuringBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.curingBarrel(), pos, state);
    }

    // ── Interaccion ──────────────────────────────────────────────────────────

    public boolean canAccept(ItemStack stack) {
        CannabisTier incoming = ModItems.tierOfDried(stack);
        // El curado sube hasta primo como mucho: legendary solo se consigue
        // cruzando plantas, para que la genetica siga teniendo sentido.
        if (incoming == null || incoming.ordinal() >= CURING_CEILING.ordinal()) {
            return false;
        }
        if (this.isReady()) {
            return false;
        }
        return this.tier == null || (this.tier == incoming && this.count < HighCraftConfig.get().curingCapacity);
    }

    public void insert(ItemStack stack, Player player) {
        CannabisTier incoming = ModItems.tierOfDried(stack);
        if (incoming == null) {
            return;
        }

        int space = HighCraftConfig.get().curingCapacity - (this.tier == null ? 0 : this.count);
        int moved = Math.min(space, stack.getCount());
        if (moved <= 0) {
            return;
        }

        if (this.tier == null) {
            this.tier = incoming;
            this.count = 0;
        }
        this.count += moved;
        if (!player.getAbilities().instabuild) {
            stack.shrink(moved);
        }

        // Meter mas producto reinicia el reloj: se cura toda la tanda a la vez.
        this.startedAt = level == null ? 0L : level.getGameTime();
        this.setStage(1);
        this.setChanged();

        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.6F, 1.1F);
        }
    }

    public void takeOrReport(Player player) {
        if (this.tier == null || this.count <= 0) {
            player.displayClientMessage(Component.translatable("block.highcraft.curing_barrel.empty")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }

        if (!this.isReady()) {
            player.displayClientMessage(Component.translatable("block.highcraft.curing_barrel.curing",
                    this.remainingDays(), this.tier.displayName()), true);
            return;
        }

        CannabisTier result = this.tier.next();
        ItemStack cured = new ItemStack(ModItems.dried(result), this.count);
        if (!player.addItem(cured)) {
            player.drop(cured, false);
        }

        this.clearContents();
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.7F, 1.2F);
        }
    }

    /**
     * Agachado + clic con la mano vacia: saca lo que haya dentro sin curar,
     * perdiendo el tiempo invertido. Util si te has equivocado de calidad.
     */
    public void retrieve(Player player) {
        if (this.tier == null || this.count <= 0) {
            player.displayClientMessage(Component.translatable("block.highcraft.curing_barrel.empty")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }

        ItemStack raw = new ItemStack(ModItems.dried(this.tier), this.count);
        if (!player.addItem(raw)) {
            player.drop(raw, false);
        }

        this.clearContents();
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.7F, 0.9F);
        }
    }

    /** Ticks que faltan para que este curado. Para el tooltip de Jade. */
    public long remainingTicks() {
        if (this.tier == null || this.count <= 0 || this.level == null) {
            return 0L;
        }
        return Math.max(0L, this.curingTicks() - (this.level.getGameTime() - this.startedAt));
    }

    /** Progreso del curado entre 0 y 1. */
    public float progress() {
        if (this.tier == null || this.count <= 0) {
            return 0.0F;
        }
        long total = this.curingTicks();
        return total <= 0L ? 1.0F : Math.clamp(1.0F - (float) this.remainingTicks() / total, 0.0F, 1.0F);
    }

    public void dropContents(Level level, BlockPos pos) {
        if (this.tier != null && this.count > 0) {
            Block.popResource(level, pos, new ItemStack(ModItems.dried(this.tier), this.count));
        }
    }

    // ── Tick ─────────────────────────────────────────────────────────────────

    public static void serverTick(Level level, BlockPos pos, BlockState state, CuringBarrelBlockEntity barrel) {
        if (++barrel.checkCooldown < CHECK_INTERVAL) {
            return;
        }
        barrel.checkCooldown = 0;

        if (barrel.tier == null || barrel.count <= 0) {
            return;
        }
        int wanted = barrel.isReady() ? 2 : 1;
        if (state.getValue(CuringBarrelBlock.CURE_STAGE) != wanted) {
            barrel.setStage(wanted);
        }
    }

    // ── Estado ───────────────────────────────────────────────────────────────

    public boolean isReady() {
        if (this.tier == null || this.count <= 0 || this.level == null) {
            return false;
        }
        return this.level.getGameTime() - this.startedAt >= this.curingTicks();
    }

    /** Dias de juego que faltan, redondeados hacia arriba. */
    public int remainingDays() {
        if (this.level == null) {
            return HighCraftConfig.get().curingDays;
        }
        long left = this.curingTicks() - (this.level.getGameTime() - this.startedAt);
        return (int) Math.max(1L, (left + TICKS_PER_DAY - 1) / TICKS_PER_DAY);
    }

    @Nullable
    public CannabisTier tier() {
        return this.tier;
    }

    public int count() {
        return this.count;
    }

    private long curingTicks() {
        return (long) HighCraftConfig.get().curingDays * TICKS_PER_DAY;
    }

    private void clearContents() {
        this.tier = null;
        this.count = 0;
        this.startedAt = 0L;
        this.setStage(0);
        this.setChanged();
    }

    private void setStage(int stage) {
        if (this.level == null) {
            return;
        }
        BlockState state = this.level.getBlockState(this.worldPosition);
        if (state.hasProperty(CuringBarrelBlock.CURE_STAGE)
                && state.getValue(CuringBarrelBlock.CURE_STAGE) != stage) {
            this.level.setBlockAndUpdate(this.worldPosition, state.setValue(CuringBarrelBlock.CURE_STAGE, stage));
        }
    }

    /** Tope de calidad que puede alcanzar el curado. */
    public static CannabisTier ceiling() {
        return CURING_CEILING;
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
        if (this.tier != null) {
            tag.putString(KEY_TIER, this.tier.name());
            tag.putInt(KEY_COUNT, this.count);
            tag.putLong(KEY_STARTED, this.startedAt);
        }
    }

    @Override
    protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        this.tier = null;
        this.count = 0;
        this.startedAt = 0L;

        String name = tag.getStringOr(KEY_TIER, "");
        if (name.isEmpty()) {
            return;
        }
        for (CannabisTier candidate : CannabisTier.values()) {
            if (candidate.name().equals(name)) {
                this.tier = candidate;
                break;
            }
        }
        this.count = tag.getIntOr(KEY_COUNT, 0);
        this.startedAt = tag.getLongOr(KEY_STARTED, 0L);
    }
}
