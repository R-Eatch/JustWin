package dev.justwin.client;

/**
 * Persistent inertial rig for the travelling workbench foreman.
 * Smooths position, silhouette, expressions, arm lifts, and hard-hat lag across frames
 * and across same-dimension act transitions so the protagonist feels continuously alive.
 */
final class ForemanRig {
    private static boolean initialized = false;
    private static boolean snapPending = true;
    private static long lastNanos = 0L;

    double x, y, d, size, lean, pump, power;
    double eyeL, eyeR, eyeWidth, browAngle, mouthHeight, mouthWidth, armLift, headYaw, bodyPitch;
    double hatX, hatY, hatRoll;
    private double prevTargetX, prevTargetY, prevTargetD;
    private double transitionTimer = 0.0;
    private static final ForemanRig INSTANCE = new ForemanRig();

    private ForemanRig() {}

    static void reset() {
        initialized = false;
        snapPending = true;
        lastNanos = 0L;
        INSTANCE.transitionTimer = 0.0;
        INSTANCE.hatX = INSTANCE.hatY = INSTANCE.hatRoll = 0.0;
    }

    static void snapNext() {
        snapPending = true;
    }

    static void beginActGlide() {
        if (initialized && !snapPending) {
            INSTANCE.transitionTimer = 0.42;
        }
    }

    private static double damp(double cur, double target, double rate, double dt) {
        double alpha = 1.0 - Math.exp(-rate * dt);
        return cur + (target - cur) * alpha;
    }

    static ForemanRig sample(double targetX, double targetY, double targetD,
                             double targetSize, double targetLean, double targetPump, double targetPower,
                             Props.Mood mood, double t, boolean winkRight) {
        long now = System.nanoTime();
        double dt = lastNanos == 0L ? (1.0 / 60.0) : Math.clamp((now - lastNanos) * 1e-9, 0.0, 0.05);
        lastNanos = now;

        double targetEyeWidth = mood == Props.Mood.PANIC ? 0.114 : 0.166;
        double targetEyeBase = switch (mood) {
            case SHOCK -> 0.268;
            case BLANK -> 0.046;
            case PROUD -> 0.109;
            case PANIC -> 0.26;
            case TIRED -> 0.074;
            default -> 0.218 - 0.061 * targetPump;
        };
        double targetEyeL = mood == Props.Mood.TIRED ? 0.096 : (mood == Props.Mood.PANIC ? 0.235 : targetEyeBase);
        double targetEyeR = winkRight ? 0.026 : (mood == Props.Mood.TIRED ? 0.051 : (mood == Props.Mood.PANIC ? 0.285 : targetEyeBase));
        double targetBrow = switch (mood) {
            case GLARE -> 31;
            case PANIC, SHOCK -> -24;
            case BLANK -> 0;
            case TIRED -> -10;
            case SOFT, PROUD -> -13;
            default -> 15;
        } + 9 * targetPump;
        double targetMouthH = switch (mood) {
            case BLANK, GLARE -> 0.036;
            case PANIC, SHOCK -> 0.241;
            case TIRED -> 0.066;
            default -> 0.126 + 0.041 * Math.sin(t * 0.53);
        };
        double targetMouthW = mood == Props.Mood.SHOCK ? 0.165 : 0.274;
        double targetArmLift = switch (mood) {
            case TIRED -> -53 + 3 * Math.sin(t * 0.3);
            case SHOCK -> 68;
            case PROUD -> 51;
            case PANIC -> 32;
            case BLANK -> -14;
            default -> 18 + targetPower * 15;
        };
        double targetHeadYaw = switch (mood) {
            case BLANK -> 0;
            case SOFT, PROUD -> 5 * Math.sin(t * 0.078);
            case SHOCK -> 15;
            default -> 8 * Math.sin(t * 0.092);
        } - targetX * 3.6;
        double targetBodyPitch = 4 + 6 * targetPump + (mood == Props.Mood.TIRED ? 9 : 0);

        ForemanRig r = INSTANCE;
        double distSq = (targetX - r.x) * (targetX - r.x) + (targetY - r.y) * (targetY - r.y) + (targetD - r.d) * (targetD - r.d);
        if (!initialized || snapPending || distSq > 144.0) {
            r.x = r.prevTargetX = targetX;
            r.y = r.prevTargetY = targetY;
            r.d = r.prevTargetD = targetD;
            r.size = targetSize;
            r.lean = targetLean;
            r.pump = targetPump;
            r.power = targetPower;
            r.eyeL = targetEyeL;
            r.eyeR = targetEyeR;
            r.eyeWidth = targetEyeWidth;
            r.browAngle = targetBrow;
            r.mouthHeight = targetMouthH;
            r.mouthWidth = targetMouthW;
            r.armLift = targetArmLift;
            r.headYaw = targetHeadYaw;
            r.bodyPitch = targetBodyPitch;
            r.hatX = r.hatY = r.hatRoll = 0.0;
            r.transitionTimer = 0.0;
            initialized = true;
            snapPending = false;
            return r;
        }

        if (r.transitionTimer > 0.0) {
            r.transitionTimer = Math.max(0.0, r.transitionTimer - dt);
        }

        // Smooth glide across act seams; snappy follow-through during fast action.
        double posRate = r.transitionTimer > 0.0 ? 8.5 : 22.0;
        double poseRate = r.transitionTimer > 0.0 ? 10.0 : 20.0;
        double exprRate = 16.0;

        double prevX = r.x, prevY = r.y;
        r.x = damp(r.x, targetX, posRate, dt);
        r.y = damp(r.y, targetY, posRate, dt);
        r.d = damp(r.d, targetD, posRate, dt);
        r.size = damp(r.size, targetSize, poseRate, dt);
        r.lean = damp(r.lean, targetLean, poseRate, dt);
        r.pump = damp(r.pump, targetPump, poseRate, dt);
        r.power = damp(r.power, targetPower, 14.0, dt);

        r.eyeL = damp(r.eyeL, targetEyeL, exprRate, dt);
        r.eyeR = damp(r.eyeR, targetEyeR, exprRate, dt);
        r.eyeWidth = damp(r.eyeWidth, targetEyeWidth, exprRate, dt);
        r.browAngle = damp(r.browAngle, targetBrow, exprRate, dt);
        r.mouthHeight = damp(r.mouthHeight, targetMouthH, exprRate, dt);
        r.mouthWidth = damp(r.mouthWidth, targetMouthW, exprRate, dt);
        r.armLift = damp(r.armLift, targetArmLift, 14.0, dt);
        r.headYaw = damp(r.headYaw, targetHeadYaw, 15.0, dt);
        r.bodyPitch = damp(r.bodyPitch, targetBodyPitch, 16.0, dt);

        // Secondary motion: hard hat lags behind sudden accelerations and settles smoothly.
        double vx = dt > 1e-4 ? (r.x - prevX) / dt : 0.0;
        double vy = dt > 1e-4 ? (r.y - prevY) / dt : 0.0;
        double targetHatX = Math.clamp(-vx * 0.022, -0.18, 0.18);
        double targetHatY = Math.clamp(-vy * 0.028, -0.14, 0.22);
        double targetHatRoll = Math.clamp(vx * 2.4, -22.0, 22.0);
        r.hatX = damp(r.hatX, targetHatX, 11.0, dt);
        r.hatY = damp(r.hatY, targetHatY, 11.0, dt);
        r.hatRoll = damp(r.hatRoll, targetHatRoll, 11.0, dt);

        r.prevTargetX = targetX;
        r.prevTargetY = targetY;
        r.prevTargetD = targetD;
        return r;
    }
}
