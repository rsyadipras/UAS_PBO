package Backend;

public class PiercingStrike implements Skill {
    private double multiplier;

    public PiercingStrike(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public String name() {
        return "PiercingStrike";
    }
    
    public double getMultiplier() {
        return multiplier;
    }

    @Override
    public void apply(Character self, Character target) {
        int baseDamage = self.getAttackPower();

        if (self instanceof Player) {
            Player p = (Player) self;
            baseDamage = baseDamage + (p.getLevel() * 2);
        }

        int piercing = (int) (baseDamage * multiplier);
        int damageDealt = piercing;

        for (StatusEffect e : target.getEffects()) {
            if (e instanceof Shield) {
                Shield s = (Shield) e;
                damageDealt = s.reduceDamage(damageDealt);
            }
        }

        target.setHealth(target.getHealth() - damageDealt);

        if (self instanceof Player) {
            Player p = (Player) self;
            p.addDamageDealt(piercing);
        }

        System.out.println( "[Team A] " + self.getName() + " ->> " + target.getName() + " (PiercingStrike): " + piercing + " dmg");
        System.out.println(target.getName() + " HP: " + (target.getHealth() + damageDealt) + " ->> " + target.getHealth());
    }

    @Override
    public String toString() {
        return "PiercingStrike(x" + multiplier + ")";
    }

}