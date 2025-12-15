package Backend;

public class HealSkill implements Skill {
    private int amount;

    public HealSkill(int amount) {
        this.amount = amount;
    }

    @Override
    public String name() {
        return "HealSkill";
    }

    @Override
    public void apply(Character self, Character target) {
        int oldHealth = self.getHealth();
        self.setHealth(self.getHealth() + amount);
        System.out.println("[Team A] " + self.getName() + " uses HealSkill(+" + amount + "): " + oldHealth + " ->> " + self.getHealth());
    }

    @Override
    public String toString() {
        return "HealSkill(+" + amount + ")";
    }
}
