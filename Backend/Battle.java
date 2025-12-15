package Backend;

import java.util.*;

public class Battle {
    private final List<Character> teamA;
    private final List<Character> teamB;
    private int turnCount = 0;

    public Battle(List<Character> teamA, List<Character> teamB) {
        this.teamA = teamA;
        this.teamB = teamB;
    }

    public void run() {
        Player hero = (Player) teamA.get(0);

        // Menampilkan setup awal
        System.out.println("=== SETUP ===");
        System.out.println("Team A:");
        System.out.println( "- Player(name=" + hero.getName() + ", HP=" + hero.getHealth() + "/" + hero.getMaxHealth() + ", AP=" + hero.getAttackPower() + ", Lv=" + hero.getLevel() + ", Strategy=" + hero.getStrategy() + ")");
        System.out.println("Skills: " + hero.getSkills());
        System.out.println("Effects: " + hero.getEffects());

        // Menampilkan Team B
        System.out.println("Team B:");
        for (Character c : teamB) {
            if (c instanceof BossMonster) {
                BossMonster b = (BossMonster) c;
                System.out.println("- BossMonster(name=" + b.getName() + ", HP=" + b.getHealth() + "/" + b.getMaxHealth() + ", AP=" + b.getAttackPower() + ", Threat=" + b.getThreatLevel() + ")");
            } else if (c instanceof Monster) {
                Monster m = (Monster) c;
                System.out.println("- Monster(name=" + m.getName() + ", HP=" + m.getHealth() + "/" + m.getMaxHealth() + ", AP=" + m.getAttackPower() + ", Threat=" + m.getThreatLevel() + ")");
            }
        }

        // Menampilkan aturan damage
        System.out.println("Damage rules:");
        int playerBaseDamage = hero.getAttackPower() + hero.getLevel() * 2;
        System.out.println("- Player base damage = AP + Lv*2 = " + hero.getAttackPower() + " + " + (hero.getLevel() * 2)
                + " = " + playerBaseDamage);
        System.out.println("- PiercingStrike: " + playerBaseDamage + " * 1.2 ≈ " + (int) (playerBaseDamage * 1.2) + " (bypass sebagian reduksi)");
        System.out.println("- Shield(flat -10) aktif 3 giliran, Regen(+8) aktif 4 giliran");
        System.out.println("- Boss Rage Strike: 2x damage jika HP < 50% ATAU setiap turn ke-3");
        System.out.println();

        // run battle loop
        while (isTeamAlive(teamA) && isTeamAlive(teamB)) {
            turnCount++;
            System.out.println("============= TURN " + turnCount + " ==============");

            Character player = teamA.get(0);
            if (player instanceof Player) {
                Player p = (Player) player;
                System.out.print("[Start Effects] " + p.getName() + ": ");
                int count = 0;
                for (StatusEffect e : p.getEffects()) {
                    if (e instanceof Shield) {
                        Shield s = (Shield) e;
                        if (count > 0)
                            System.out.print(", ");
                        System.out.print("Shield(active, " + s.getDuration() + ")");
                        count++;
                    } else if (e instanceof Regen) {
                        Regen r = (Regen) e;
                        if (count > 0)
                            System.out.print(", ");
                        System.out.print("Regen(active, +" + r.getPerTurn() + " at end)");
                        count++;
                    }
                }
                System.out.println();
            }

            // Team A attacks
            for (Character attacker : new ArrayList<>(teamA)) {
                if (!attacker.isAlive())
                    continue;

                if (attacker instanceof Player) {
                    Player p = (Player) attacker;
                    if (turnCount == 3 && p.getHealth() < p.getMaxHealth() * 0.7) {
                        for (Skill skill : p.getSkills()) {
                            if (skill instanceof HealSkill) {
                                skill.apply(p, p);
                                break;
                            }
                        }
                    }
                }

                Character target = selectTarget(attacker, teamB);
                if (target != null && target.isAlive()) {
                    attacker.performTurn(target);
                    if (!target.isAlive()) {
                        System.out.println(target.getName() + " defeated");
                    }
                }
            }

            System.out.println("-------------");

            // Team B attacks
            for (Character attacker : new ArrayList<>(teamB)) {
                if (!attacker.isAlive())
                    continue;

                Character target = selectTarget(attacker, teamA);
                if (target != null && target.isAlive()) {
                    attacker.performTurn(target);
                    if (!target.isAlive()) {
                        System.out.println(target.getName() + " defeated");
                    }
                }
            }

            if (player instanceof Player) {
                Player p = (Player) player;
                for (StatusEffect e : p.getEffects()) {
                    if (e instanceof Regen) {
                        Regen r = (Regen) e;
                        System.out.print("[End Effects] " + p.getName() + " Regen: +" + r.getPerTurn() + " HP -> " + p.getHealth());
                        if (r.isExpired()) {
                            System.out.println(" ; Regen EXPIRES");
                        } else {
                            System.out.println(" ; Regen remaining: " + r.getDuration() + " turns");
                        }
                    }
                }
                for (StatusEffect e : p.getEffects()) {
                    if (e instanceof Shield) {
                        Shield s = (Shield) e;
                        System.out.print("  ; Shield remaining: ");
                        if (s.isExpired()) {
                            System.out.println("EXPIRES");
                        } else {
                            System.out.println(s.getDuration() + " turns");
                        }
                    }
                }
                p.getEffects().removeIf(StatusEffect::isExpired);
            }
            System.out.println();
        }

        // print results
        BossMonster boss = null;
        Monster goblin = null;

        for (Character c : teamB) {
            if (c instanceof BossMonster) {
                boss = (BossMonster) c;
            } else if (c instanceof Monster) {
                goblin = (Monster) c;
            }
        }

        System.out.println("=== RESULT ===");

        // Kondisi menang
        boolean WteamA = isTeamAlive(teamA) && !isTeamAlive(teamB);
        boolean WteamB = isTeamAlive(teamB) && !isTeamAlive(teamA);

        if (WteamA) {
            System.out.println("Team A wins!");
        } else if (WteamB) {
            System.out.println("Team B wins!");
        } else {
            System.out.println("It's a draw!");
        }
        System.out.println("Sisa HP:");
        System.out.println("- Player(" + hero.getName() + "): " + hero.getHealth() + "/" + hero.getMaxHealth());
        System.out.println("- BossMonster(" + boss.getName() + "): " + boss.getHealth() + "/" + boss.getMaxHealth());
        System.out.println("- Monster(" + goblin.getName() + "): " + goblin.getHealth() + "/" + goblin.getMaxHealth());
        System.out.println("Stat ringkas:");

        Shield shield = null;
        Regen regen = null;
        for (StatusEffect e : hero.getEffects()) {
            if (e instanceof Shield) {
                shield = (Shield) e;
            }
            if (e instanceof Regen) {
                regen = (Regen) e;
            }
        }

        // Menampilkan total statistik
        System.out.println("- Player total serangan: " + hero.getTotalDamageDealt() + " dmg");
        if (shield != null) {
            System.out.println("- Shield menyerap total: " + shield.getTotalAbsorbed() + " dmg");
        }
        if (regen != null) {
            System.out.println("- Regen memulihkan total: " + regen.getTotalHealed() + " HP");
        }
        System.out.println("- Boss Rage terpicu: " + boss.getRageCount() + " kali (HP<50% atau setiap 3 turn)");
    }

    // Metode untuk memilih target
    private Character selectTarget(Character attacker, List<Character> enemies) {
        if (attacker instanceof Player) {
            Character target = null;
            int maxThreat = -1;
            int minHealth = 0;
            boolean firstEnemy = true;

            for (Character enemy : enemies) {
                if (!enemy.isAlive())
                    continue;
                if (enemy instanceof Enemy) {
                    Enemy e = (Enemy) enemy;

                    if (firstEnemy) {
                        target = enemy;
                        maxThreat = e.getThreatLevel();
                        minHealth = enemy.getHealth();
                        firstEnemy = false;
                        continue;
                    }

                    if (e.getThreatLevel() > maxThreat ||
                            (e.getThreatLevel() == maxThreat && enemy.getHealth() < minHealth)) {
                        target = enemy;
                        maxThreat = e.getThreatLevel();
                        minHealth = enemy.getHealth();
                    }
                }
            }
            return target;
        } else {
            Character target = null;
            int maxHealth = -1;
            for (Character player : enemies) {
                if (!player.isAlive())
                    continue;
                if (player.getHealth() > maxHealth) {
                    target = player;
                    maxHealth = player.getHealth();
                }
            }
            return target;
        }
    }

    // Cek tim alive
    private boolean isTeamAlive(List<Character> team) {
        for (Character c : team) {
            if (c.isAlive())
                return true;
        }
        return false;
    }
}