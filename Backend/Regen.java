package Backend;

public class Regen implements StatusEffect {
    private int perTurn;
    private int duration;
    private int totalHealed = 0;
    
    public Regen(int perTurn, int duration) {
        this.perTurn = perTurn;
        this.duration = duration;
    }
    
    public int getPerTurn() {
        return perTurn;
    }

    public int getDuration() {
        return duration;
    }

    public int getTotalHealed() {
        return totalHealed;
    }

    @Override
    public void onTurnStart(Character self) {
    }

    @Override
    public void onTurnEnd(Character self) {
        if (duration > 0) {
            int before = self.getHealth();
            self.setHealth(before + perTurn);
            int healed = self.getHealth() - before;
            totalHealed += healed;
        }
        duration--;
    }

    @Override
    public boolean isExpired() {
        return duration < 0;
    }


    @Override
    public String toString() {
        return "Regen(+" + perTurn + " HP, " + duration + " turns)";
    }
}