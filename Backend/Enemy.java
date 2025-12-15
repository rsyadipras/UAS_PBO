package Backend;

public abstract class Enemy extends Character {
    private int threatLevel;
    protected AttackStrategy strategy;

    protected Enemy(String name, int hp, int ap, int threatLevel, AttackStrategy strategy) {
        super(name, hp, ap);
        if (threatLevel < 1 || threatLevel > 5) {
            System.out.println("Threat level harus 1-5!");
            threatLevel = 1;
        }
        if (strategy == null) {
            System.out.println("Strategy tidak boleh kosong!");
        }
        this.threatLevel = threatLevel;
        this.strategy = strategy;
    }

    public final int getThreatLevel() {
        return threatLevel;
    }

    public final void setStrategy(AttackStrategy s) {
        if (s != null) {
            this.strategy = s;
        }
    }

    public final AttackStrategy getStrategy() {
        return strategy;
    }
}
