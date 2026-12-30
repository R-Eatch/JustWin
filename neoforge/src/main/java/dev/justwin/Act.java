package dev.justwin;

/** Long-form acts run in declaration order. REEL has its own clock and never enters that loop. */
public enum Act {
    CALL(72), TREE(260), MINE(160), VILLAGE(198), PILLAR(260),
    DEEP(280), SEAM(161), SUIT(260), ENCHANT(216),
    GATE(200), NETHER(430), WOOL(208), EYES(124),
    ROOM(176), FLIGHT(194), BARRAGE(148), END(152), SERVICE(184), BEDS(44),
    CURTAIN(540), OFF(0), REEL(600);

    public final int duration;
    public int stride(int tick,int usedBeds) {
        int priorBeds=usedBeds-(tick>30?1:0);
        return this==BEDS && priorBeds>=2 ? 2:1;
    }
    Act(int duration) { this.duration=duration; }
}
