package com.nopush.optimizer.feature;

import com.nopush.optimizer.config.ConfigManager;
import com.nopush.optimizer.config.NoPushConfig;
import com.nopush.optimizer.config.PushMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

/**
 * Small state machine that decides when pushing must be cancelled.
 *
 * <pre>
 *  IDLE ──(own pearl thrown / in flight)──► WAITING ──(server teleports us)──► PHASING
 *    ▲                                                                           │
 *    └─────────────(left the blocks for a few ticks / timeout / disabled)────────┘
 * </pre>
 *
 * <p>Pearl detection uses two signals so it works on any server:
 * the moment you use a pearl (client-side item use) and your own {@link EnderPearlEntity}
 * still existing in the client world. The server always sends the teleport packet
 * before the pearl removal packet, so a teleport while one of those is fresh = pearl landing.</p>
 */
public final class PhaseController {

    private static final PhaseController INSTANCE = new PhaseController();

    /** Teleport counts as a pearl landing if a throw happened within this many ticks (instant pearls). */
    private static final int THROW_WINDOW_TICKS = 20;
    /** Or if our pearl entity was seen within this many ticks. */
    private static final int PEARL_SEEN_WINDOW_TICKS = 10;
    /** Stop scanning for our pearl after this long (pearls don't fly forever). */
    private static final int MAX_PEARL_FLIGHT_TICKS = 20 * 60;
    /** Grace period right after landing where we don't check whether we're inside blocks. */
    private static final int SETTLE_TICKS = 6;
    /** Must be fully outside blocks this many ticks in a row before the phase ends. */
    private static final int EXIT_TICKS = 4;

    private long tick;
    private long lastThrowTick = Long.MIN_VALUE / 2;
    private long lastPearlSeenTick = Long.MIN_VALUE / 2;

    private boolean phasing;
    private long phaseStartTick;
    private int ticksOutside;

    private PhaseController() {
    }

    public static PhaseController get() {
        return INSTANCE;
    }

    // ------------------------------------------------------------------ events

    public void onPearlThrown() {
        lastThrowTick = tick;
    }

    /** Called (on the render thread) after the client applied a server position packet. */
    public void onServerTeleport() {
        NoPushConfig cfg = ConfigManager.get();
        if (!cfg.enabled) {
            return;
        }
        boolean pearlLanding = tick - lastThrowTick <= THROW_WINDOW_TICKS
                || tick - lastPearlSeenTick <= PEARL_SEEN_WINDOW_TICKS;
        if (!pearlLanding) {
            return;
        }

        // Consume the signals so a later anti-cheat setback doesn't count as another landing.
        lastThrowTick = Long.MIN_VALUE / 2;
        lastPearlSeenTick = Long.MIN_VALUE / 2;

        phasing = true;
        phaseStartTick = tick;
        ticksOutside = 0;

        if (cfg.notifications && cfg.blockMode == PushMode.PEARL_ONLY) {
            MinecraftClient client = MinecraftClient.getInstance();
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.6f, 0.35f));
            if (client.player != null) {
                client.player.sendMessage(Text.translatable("message.nopush.phase"), true);
            }
        }
    }

    public void tick(MinecraftClient client) {
        tick++;

        ClientPlayerEntity player = client.player;
        ClientWorld world = client.world;
        if (player == null || world == null) {
            reset();
            return;
        }

        NoPushConfig cfg = ConfigManager.get();
        if (!cfg.enabled) {
            phasing = false;
            return;
        }

        trackOwnPearl(player, world);

        if (phasing) {
            updatePhase(player, cfg);
        }
    }

    // ------------------------------------------------------------------ queries used by mixins

    public boolean shouldCancelBlockPush() {
        NoPushConfig cfg = ConfigManager.get();
        if (!cfg.enabled) {
            return false;
        }
        return cfg.blockMode == PushMode.ALWAYS || phasing;
    }

    public boolean shouldCancelEntityPush() {
        NoPushConfig cfg = ConfigManager.get();
        return cfg.enabled && cfg.noEntityPush;
    }

    public boolean shouldCancelFluidPush() {
        NoPushConfig cfg = ConfigManager.get();
        return cfg.enabled && cfg.noFluidPush;
    }

    // ------------------------------------------------------------------ HUD helpers

    public boolean isPhasing() {
        return phasing;
    }

    /** 1 → 0 while the timed phase runs, or -1 when the phase is unlimited. */
    public float phaseRemaining() {
        int seconds = ConfigManager.get().phaseSeconds;
        if (!phasing || seconds <= 0) {
            return -1f;
        }
        float total = seconds * 20f;
        return Math.clamp(1f - (tick - phaseStartTick) / total, 0f, 1f);
    }

    // ------------------------------------------------------------------ internals

    private void trackOwnPearl(ClientPlayerEntity player, ClientWorld world) {
        // Only scan while a throw is recent — no point iterating entities otherwise.
        if (tick - lastThrowTick > MAX_PEARL_FLIGHT_TICKS) {
            return;
        }
        for (Entity entity : world.getEntities()) {
            if (entity instanceof EnderPearlEntity pearl && pearl.getOwner() == player) {
                lastPearlSeenTick = tick;
                return;
            }
        }
    }

    private void updatePhase(ClientPlayerEntity player, NoPushConfig cfg) {
        long elapsed = tick - phaseStartTick;

        if (cfg.phaseSeconds > 0 && elapsed > cfg.phaseSeconds * 20L) {
            phasing = false;
            return;
        }
        if (elapsed < SETTLE_TICKS) {
            return;
        }
        if (isInsideBlocks(player)) {
            ticksOutside = 0;
        } else if (++ticksOutside >= EXIT_TICKS) {
            phasing = false;
        }
    }

    private static boolean isInsideBlocks(ClientPlayerEntity player) {
        Box box = player.getBoundingBox().contract(1.0E-3);
        return player.getWorld().getBlockCollisions(player, box).iterator().hasNext();
    }

    private void reset() {
        phasing = false;
        ticksOutside = 0;
        lastThrowTick = Long.MIN_VALUE / 2;
        lastPearlSeenTick = Long.MIN_VALUE / 2;
    }
}
