package Backend;

import java.util.*;

public abstract class Character {
    private final String name;
    protected final int maxHealth;
    private int health;
    private final int attackPower;
    private final List<StatusEffect> effects = new ArrayList<>();

    protected Character(String name, int health, int attackPower) {
        if (health < 0) {
            System.out.println("Health harus >= 0!");
            health = 0;
        }
        if (attackPower < 0) {
            System.out.println("Attack Power harus >= 0!");
            attackPower = 0;
        }
        this.name = name;
        this.maxHealth = health;
        this.health = health;
        this.attackPower = attackPower;
    }

    public final String getName() {
        return name;
    }

    public final int getAttackPower() {
        return attackPower;
    }

    public final int getHealth() {
        return health;
    }

    public final int getMaxHealth() {
        return maxHealth;
    }

    protected final void setHealth(int value) {
        if (value < 0) {
            this.health = 0;
        } else if (value > maxHealth) {
            this.health = maxHealth;
        } else {
            this.health = value;
        }
    }

    protected int onIncomingDamage(int base) {
        int finalDamage = base;
        for (StatusEffect effect : effects) {
            if (effect instanceof Shield) {
                Shield shield = (Shield) effect;
                finalDamage = shield.reduceDamage(finalDamage);
            }
        }
        return Math.max(0, finalDamage);
    }

    public final boolean isAlive() {
        return health > 0;
    }

    public final void takeDamage(int dmg) {
        int actualDamage = onIncomingDamage(dmg);
        setHealth(getHealth() - actualDamage);
    }

    public final void addEffect(StatusEffect e) {
        if (e != null) {
            effects.add(e);
        }
    }

    public final List<StatusEffect> getEffects() {
        return effects;
    }

    public final void performTurn(Character target) {
        if (!isAlive()) {
            System.out.println(getName() + " is defeated and cannot act!");
            return;
        }

        for (StatusEffect effect : new ArrayList<>(effects)) {
            effect.onTurnStart(this);
        }

        attack(target);

        for (StatusEffect effect : new ArrayList<>(effects)) {
            effect.onTurnEnd(this);
        }

        effects.removeIf(StatusEffect::isExpired);
    }

    public abstract void attack(Character target);
}