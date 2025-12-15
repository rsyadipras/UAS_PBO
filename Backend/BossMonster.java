package Backend;

public class BossMonster extends Enemy {
    private int turnCounter = 0;
    private int rageCount = 0;

    public BossMonster(String name, int hp, int ap, int threatLevel, AttackStrategy strategy) {
        super(name, hp, ap, threatLevel, strategy);
    }

    public int getRageCount() {
        return rageCount;
    }

    public int getTurnCounter() {
        return turnCounter;
    }

    @Override
    public void attack(Character target) {
        turnCounter++;
        int baseDamage = strategy.computeDamage(this, target);
        boolean triggerRage = false;

        if (getHealth() < getMaxHealth() / 2.0) {
            triggerRage = true;
            baseDamage = (int) (baseDamage * 2.0);
            rageCount++;
        } else if (turnCounter % 3 == 0) {
            triggerRage = true;
            baseDamage = (int) (baseDamage * 2.0);
            rageCount++;
        }

        int beforeHealth = target.getHealth();
        target.takeDamage(baseDamage);
        int damageActual = beforeHealth - target.getHealth();
        int shieldReduced = baseDamage - damageActual;

        if (triggerRage) {
            if (shieldReduced > 0) {
                System.out.println("[Team B] " + getName() + " ->> " + target.getName() + " (RAGE Strike - 2x damage" + ": " + baseDamage + ", Shield -" + shieldReduced + "): " + damageActual + " dmg");
            } else {
                System.out.println("[Team B] " + getName() + " ->> " + target.getName() + " (RAGE Strike - 2x damage" + ": " + baseDamage + "): " + damageActual + " dmg"); 
            }
        } else {
            if (shieldReduced > 0) {
                System.out.println("[Team B] " + getName() + " ->> " + target.getName() + " (Normal hit " + baseDamage + ", Shield -" + shieldReduced + "): " + damageActual + " dmg");
            } else {
                System.out.println("[Team B] " + getName() + " ->> " + target.getName() + " (Normal hit " + baseDamage + "): " + damageActual + " dmg");
            }
        }
    }
}