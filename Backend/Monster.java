package Backend;

import java.util.*;

public class Monster extends Enemy {
    private Random random = new Random();

    public Monster(String name, int hp, int ap, int threatLevel, AttackStrategy strategy) {
        super(name, hp, ap, threatLevel, strategy);
    }

    @Override
    public void attack(Character target) {
        int baseDamage = strategy.computeDamage(this, target);
        double multiplier = 0.75 + (random.nextDouble() * 0.5);
        int randomDamage = (int) (baseDamage * multiplier);

        int beforeHealth = target.getHealth();
        target.takeDamage(randomDamage);
        int damageActual = beforeHealth - target.getHealth();
        int shieldReduced = randomDamage - damageActual;

        if (shieldReduced > 0) {
            System.out.println("[Team B] " + getName() + " ->> " + target.getName() + " (Normal " + randomDamage + ", Shield -" + shieldReduced + "): " + damageActual + " dmg");
        } else {
            System.out.println("[Team B] " + getName() + " ->> " + target.getName() + " (Normal " + randomDamage + "): " + damageActual + " dmg");
        }
        System.out.println(target.getName() + " HP: " + beforeHealth + " ->> " + target.getHealth());
    }
}