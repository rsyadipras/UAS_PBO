package Backend;

public class LevelScaledStrategy implements AttackStrategy {
    private int bonusPerLevel;

    public LevelScaledStrategy(int bonusPerLevel) {
        this.bonusPerLevel = bonusPerLevel;
    }

    @Override
    public int computeDamage(Character self, Character target) {
        int baseDamage = self.getAttackPower();

        if (self instanceof Player) {
            Player p = (Player) self;
            baseDamage += p.getLevel() * bonusPerLevel; 
        }

        return baseDamage;
    }

    @Override
    public String toString() {
        return "LevelScaled(+" + bonusPerLevel + "/level)";
    }
}
