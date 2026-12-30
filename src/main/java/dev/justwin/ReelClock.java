package dev.justwin;

/** The 30-second short has one frame counter from the hard-hat slam to the portal dive. */
public final class ReelClock {
    private ReelClock() {}
    public static double flight(double frame) {
        return 192 * Math.clamp((frame - 430) / 46.0, 0, 1);
    }
    public static double portalExit(double frame) {
        return Math.clamp((frame - 565) / 34.0, 0, 1);
    }
}
