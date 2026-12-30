package dev.justwin;

/**
 * Independent 600-tick (30s) cut. The Nether and stronghold are incoming scenery.
 * Keep the player on the same mark through the match cuts, cross dimensions once, then glide into the exit portal.
 */
final class ShortDirector {
    private final Show show;
    private int frame;
    private boolean rollingCredits, landed, clearedCrystals, gliding;

    ShortDirector(Show show) { this.show = show; }

    boolean tick() {
        if (frame == 0) show.launch();
        if (!show.valid()) return true;
        if (frame == 430) show.depart();
        if (frame == 476 && !landed) { show.land(); landed = true; }
        if (frame >= 430 && frame < 476) {
            show.ride(ReelClock.flight(frame));
        } else if (frame >= 565) {
            if (!gliding) { show.startPortalGlide(); gliding = true; }
            show.ridePortal(ReelClock.portalExit(frame));
        } else {
            show.pin();
        }

        var dragon = show.fight();
        if (frame >= 476 && frame < 565) {
            if (!show.waitForBoss()) return false;
            if (!clearedCrystals) { dragon.clearCrystals(); clearedCrystals = true; }
            if (frame < 550 && !dragon.down()) {
                double sleep = frame >= 482 && frame < 492 ? (frame - 482) / 10.0 : 0;
                dragon.perch((frame - 476) / 8.0, -1, sleep);
                if (frame >= 492 && (frame - 492) % 4 == 0) show.fire();
            }
            if (frame >= 492 && dragon.down() && !rollingCredits) {
                dragon.speedDeath();
                rollingCredits = true;
            }
        }
        // Match cuts settle real inventory and equipment at their own impact frames.
        switch (frame) {
            case 65 -> settle(Act.TREE);
            case 98 -> settle(Act.MINE);
            case 122 -> settle(Act.VILLAGE);
            case 162 -> { show.reelIron(); settle(Act.PILLAR); }
            case 185 -> settle(Act.DEEP);
            case 205 -> settle(Act.SEAM);
            case 222 -> settle(Act.SUIT);
            case 238 -> settle(Act.ENCHANT);
            case 296 -> settle(Act.GATE);
            case 364 -> settle(Act.NETHER);
            case 400 -> settle(Act.WOOL);
            case 424 -> settle(Act.ROOM);
            case 585 -> show.sendEndSummary();
        }
        show.publish(frame);
        if (++frame < Act.REEL.duration) return false;
        if (!dragon.down()) throw new IllegalStateException("Short cut: the bed volley could not finish the dragon");
        show.finish();
        return true;
    }

    private void settle(Act act) {
        for (int beat = 0; beat < act.duration; beat++) show.craft(act, beat);
    }
}
