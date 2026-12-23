package com.demake.soulbound.stats;

/**
 * Your Soulbound-style character sheet. Kept on the client for this demake; the battle reads and
 * writes HP and EXP here. Levels are gained from battle victories.
 */
public final class PlayerStats {

    public static int level = 1;
    public static int exp = 0;
    public static int maxHp = 20;
    public static int hp = 20;
    public static int offense = 0, defense = 0, magic = 0, vitality = 0, iq = 0, luck = 0;

    private PlayerStats() {
    }

    /** EXP needed to go from the current level to the next. */
    public static int expToNext() {
        return 30 * level;
    }

    public static void gainExp(int amount) {
        exp += amount;
        while (exp >= expToNext()) {
            exp -= expToNext();
            level++;
            maxHp += 4;
            hp = maxHp;
        }
    }
}
