package Backend;

public class Shield implements StatusEffect {
    private int flatReduce;
    private int duration;
    private int totalAbsorbed = 0;

    public Shield(int flatReduce, int duration) {
        this.flatReduce = flatReduce;
        this.duration = duration;
    }

    @Override
    public void onTurnStart(Character self) {
    }

    @Override
    public void onTurnEnd(Character self) {
        duration--;
    }

    @Override
    public boolean isExpired() {
        return duration < 0;
    }

    public int getFlatReduce() {
        return flatReduce;
    }

    public int getDuration() {
        return duration;
    }

    public int getTotalAbsorbed() {
        return totalAbsorbed;
    }

    public int reduceDamage(int incoming) {
        if (duration >= 0) {
            int reduced = incoming - flatReduce;
            if (reduced < incoming) {
                totalAbsorbed += (incoming - Math.max(0, reduced));
            }
            return Math.max(0, reduced);
        }
        return incoming;
    }

    @Override
    public String toString() {
        return "Shield(-" + flatReduce + " dmg, " + duration + " turns)";
    }
}