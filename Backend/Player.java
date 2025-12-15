package Backend;

import java.util.*;

public class Player extends Character {
    private int level;
    private AttackStrategy strategy;
    private final List<Skill> skills = new ArrayList<>();
    private Random random = new Random();
    private int totalDamageDealt = 0;

    public Player(String name, int hp, int ap, int level, AttackStrategy strategy) {
        super(name, hp, ap);
        if (level < 1) {
            System.out.println("Level minimal 1!");
            level = 1;
        }
        if (strategy == null) {
            System.out.println("Strategy tidak boleh null!");
        }
        this.level = level;
        this.strategy = strategy;
    }

    public int getLevel() {
        return level;
    }

    public void addSkill(Skill s) {
        if (s != null) {
            skills.add(s);
        }
    }

    public List<Skill> getSkills() {
        return skills;
    }

    public AttackStrategy getStrategy() {
        return strategy;
    }

    public int getTotalDamageDealt() {
        return totalDamageDealt;
    }

    public void addDamageDealt(int damage) {
        this.totalDamageDealt += damage;
    }

    @Override
    public void attack(Character target) {
        int baseDamage = strategy.computeDamage(this, target);

        List<Skill> piercingSkills = new ArrayList<>();
        for (Skill s : skills) {
            if (s instanceof PiercingStrike) {
                piercingSkills.add(s);
            }
        }

        if (!piercingSkills.isEmpty() && random.nextDouble() < 0.5) {
            Skill usedSkill = piercingSkills.get(random.nextInt(piercingSkills.size()));
            usedSkill.apply(this, target);
        } else {
            int damageToTarget = baseDamage;
            target.takeDamage(damageToTarget);
            totalDamageDealt += baseDamage;
            System.out.println( "[Team A] " + getName() + " ->> " + target.getName() + " (Normal Strategy): " + baseDamage + " dmg");
            System.out.println(target.getName() + " HP: " + (target.getHealth() + target.onIncomingDamage(baseDamage)) + " ->> " + target.getHealth());
        }
    }
}