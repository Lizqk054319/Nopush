package com.nopush.optimizer.config;

/**
 * Plain data holder serialized to {@code config/nopush-optimizer.json}.
 * Fields are public on purpose (Gson + simple GUI bindings).
 */
public final class NoPushConfig {

    public static final int MAX_PHASE_SECONDS = 30;

    /** Master switch. */
    public boolean enabled = true;

    /** When to cancel being pushed out of blocks. */
    public PushMode blockMode = PushMode.PEARL_ONLY;

    /** Seconds the pearl phase stays active. 0 = until you leave the blocks yourself. */
    public int phaseSeconds = 0;

    /** Don't get pushed by players / mobs. */
    public boolean noEntityPush = true;

    /** Don't get pushed by water / lava currents. */
    public boolean noFluidPush = false;

    /** Small overlay in the top-left corner. */
    public boolean hudEnabled = true;

    /** Action-bar message + sound when toggling or when a phase starts. */
    public boolean notifications = true;

    /** Repairs values after loading a hand-edited / outdated file. */
    void sanitize() {
        if (blockMode == null) {
            blockMode = PushMode.PEARL_ONLY;
        }
        phaseSeconds = Math.clamp(phaseSeconds, 0, MAX_PHASE_SECONDS);
    }
}
