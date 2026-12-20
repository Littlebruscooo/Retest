package com.demake.soulbound.battle;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

/**
 * Demake turn battle. Player picks FIGHT / ACT / ITEM / MERCY / DEFEND with arrow keys (or mouse),
 * confirms with Z / Enter, and advances text with Z / Enter. Enemy then strikes back.
 */
public class BattleGui extends GuiScreen {

    private static final String[] ACTIONS = {"FIGHT", "ACT", "ITEM", "MERCY", "DEFEND"};
    private static final int BTN_W = 66, BTN_H = 26, BTN_GAP = 10;

    private enum Phase { TEXT, MENU, OVER }

    private final String enemyName;
    private final int enemyLevel;
    private final int enemyMax;
    private int enemyHp;

    private final int playerMax = 1145;
    private int playerHp = 381;
    private int tp = 0;
    private boolean defending = false;

    private int sel = 0;
    private Phase phase = Phase.TEXT;
    private String text;
    private Runnable next;
    private String outcome = null;

    private final Random rng = new Random();

    public BattleGui(String enemyName, int enemyLevel, int enemyHp) {
        this.enemyName = enemyName;
        this.enemyLevel = enemyLevel;
        this.enemyMax = enemyHp;
        this.enemyHp = enemyHp;
        say("* You encountered Lv." + enemyLevel + " " + enemyName + "!", () -> phase = Phase.MENU);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return true;
    }

    // ----- flow -------------------------------------------------------------------------

    private void say(String msg, Runnable after) {
        phase = Phase.TEXT;
        text = msg;
        next = after;
    }

    private void confirm() {
        if (phase == Phase.OVER) {
            Minecraft.getMinecraft().displayGuiScreen(null);
            return;
        }
        if (phase == Phase.TEXT) {
            if (next != null) {
                Runnable r = next;
                next = null;
                r.run();
            }
            return;
        }
        if (phase == Phase.MENU) {
            doAction(ACTIONS[sel]);
        }
    }

    private void doAction(String action) {
        switch (action) {
            case "FIGHT": {
                int dmg = 80 + rng.nextInt(41);
                enemyHp = Math.max(0, enemyHp - dmg);
                tp = Math.min(100, tp + 10);
                say("* You hit the " + enemyName + " for " + dmg + "!", this::afterPlayerAction);
                break;
            }
            case "ACT":
                tp = Math.min(100, tp + 15);
                say("* You check the " + enemyName + ".\n* It looks hungry.", this::afterPlayerAction);
                break;
            case "ITEM":
                if (playerHp < playerMax) {
                    playerHp = Math.min(playerMax, playerHp + 150);
                    say("* You ate a snack. Healed 150 HP.", this::afterPlayerAction);
                } else {
                    say("* You have nothing to use.", this::afterPlayerAction);
                }
                break;
            case "MERCY":
                if (enemyHp <= enemyMax / 5) {
                    say("* The " + enemyName + " was spared.", () -> end("SPARED"));
                } else {
                    say("* The " + enemyName + " refuses to be spared.", this::afterPlayerAction);
                }
                break;
            case "DEFEND":
                defending = true;
                tp = Math.min(100, tp + 20);
                say("* You brace yourself.", this::afterPlayerAction);
                break;
            default:
                break;
        }
    }

    private void afterPlayerAction() {
        if (enemyHp <= 0) {
            say("* You defeated the " + enemyName + "!", () -> end("VICTORY"));
            return;
        }
        enemyTurn();
    }

    private void enemyTurn() {
        int dmg = 40 + rng.nextInt(41);
        if (defending) {
            dmg /= 2;
            defending = false;
        }
        playerHp = Math.max(0, playerHp - dmg);
        say("* The " + enemyName + " bites! -" + dmg + " HP", () -> {
            if (playerHp <= 0) {
                say("* You fell...", () -> end("DEFEAT"));
            } else {
                phase = Phase.MENU;
            }
        });
    }

    private void end(String result) {
        outcome = result;
        phase = Phase.OVER;
        text = "* " + result + ". Press Z to leave.";
        next = null;
    }

    // ----- input ------------------------------------------------------------------------

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE && phase != Phase.OVER) {
            return; // no escape from battle, like the original
        }
        if (phase == Phase.MENU) {
            if (keyCode == Keyboard.KEY_LEFT) {
                sel = (sel + ACTIONS.length - 1) % ACTIONS.length;
            } else if (keyCode == Keyboard.KEY_RIGHT) {
                sel = (sel + 1) % ACTIONS.length;
            } else if (keyCode == Keyboard.KEY_Z || keyCode == Keyboard.KEY_RETURN) {
                confirm();
            }
        } else if (keyCode == Keyboard.KEY_Z || keyCode == Keyboard.KEY_RETURN) {
            confirm();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws java.io.IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) {
            return;
        }
        if (phase == Phase.MENU) {
            int[] bx = buttonX();
            int by = buttonY();
            for (int i = 0; i < ACTIONS.length; i++) {
                if (mouseX >= bx[i] && mouseX < bx[i] + BTN_W && mouseY >= by && mouseY < by + BTN_H) {
                    sel = i;
                    confirm();
                    return;
                }
            }
        } else {
            confirm();
        }
    }

    // ----- drawing ----------------------------------------------------------------------

    private int[] buttonX() {
        int total = ACTIONS.length * BTN_W + (ACTIONS.length - 1) * BTN_GAP;
        int start = this.width / 2 - total / 2;
        int[] xs = new int[ACTIONS.length];
        for (int i = 0; i < ACTIONS.length; i++) {
            xs[i] = start + i * (BTN_W + BTN_GAP);
        }
        return xs;
    }

    private int buttonY() {
        return this.height - 72;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Black field with a faint purple grid
        this.drawRect(0, 0, this.width, this.height, 0xFF000000);
        for (int x = 0; x < this.width; x += 50) {
            this.drawRect(x, 0, x + 1, this.height, 0xFF3A0F4A);
        }
        for (int y = 0; y < this.height; y += 50) {
            this.drawRect(0, y, this.width, y + 1, 0xFF3A0F4A);
        }

        drawEnemy();
        drawTpBar();
        drawHpBox();
        drawButtons();
        drawTextBox();

        if (phase == Phase.OVER) {
            this.drawCenteredString(fontRenderer(), "[ " + outcome + " ]", this.width / 2,
                    this.height / 2 - 40, 0xFFFFFF00);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private net.minecraft.client.gui.FontRenderer fontRenderer() {
        return Minecraft.getMinecraft().fontRenderer;
    }

    private void drawEnemy() {
        int ex = this.width * 3 / 4 - 30;
        int ey = this.height / 3 - 60;
        // Simple blocky zombie: green head/arms, dark body
        this.drawRect(ex, ey, ex + 50, ey + 50, 0xFF3B4A3B);
        this.drawRect(ex - 14, ey + 8, ex - 4, ey + 26, 0xFF6EAA3A);
        this.drawRect(ex + 54, ey + 8, ex + 64, ey + 26, 0xFF6EAA3A);
        this.drawRect(ex + 8, ey + 56, ex + 42, ey + 110, 0xFF2A2F3A);
        this.drawString(fontRenderer(), enemyName + " Lv." + enemyLevel, ex - 10, ey - 14, 0xFFFFFFFF);
        // enemy HP bar
        int barW = 80;
        this.drawRect(ex - 10, ey - 2, ex - 10 + barW, ey + 4, 0xFF550000);
        this.drawRect(ex - 10, ey - 2, ex - 10 + barW * enemyHp / Math.max(1, enemyMax), ey + 4, 0xFF33DD55);
    }

    private void drawTpBar() {
        int x = 6, y = this.height / 3;
        this.drawRect(x, y, x + 10, y + 60, 0xFF330000);
        int fill = 60 * tp / 100;
        this.drawRect(x, y + 60 - fill, x + 10, y + 60, 0xFFD00000);
        this.drawString(fontRenderer(), "TP", x - 1, y - 12, 0xFFFFFFFF);
        this.drawString(fontRenderer(), tp + "%", x - 1, y + 66, 0xFFFFFFFF);
    }

    private void drawHpBox() {
        int x = this.width / 2 - 110, y = this.height - 150;
        int w = 220, h = 40;
        this.drawRect(x - 2, y - 2, x + w + 2, y + h + 2, 0xFFFFFFFF);
        this.drawRect(x, y, x + w, y + h, 0xFF000000);
        this.drawString(fontRenderer(), "Pixel", x + 8, y + 6, 0xFFFFFFFF);
        this.drawString(fontRenderer(), "HP", x + 90, y + 22, 0xFFFFFFFF);
        int barX = x + 110, barW = 100;
        this.drawRect(barX, y + 20, barX + barW, y + 26, 0xFF550000);
        this.drawRect(barX, y + 20, barX + barW * playerHp / playerMax, y + 26, 0xFFFFFFFF);
        String hp = playerHp + "/" + playerMax;
        this.drawString(fontRenderer(), hp, x + w - 8 - fontRenderer().getStringWidth(hp), y + 6, 0xFFFFFFFF);
    }

    private void drawButtons() {
        int[] bx = buttonX();
        int by = buttonY();
        for (int i = 0; i < ACTIONS.length; i++) {
            boolean selected = phase == Phase.MENU && i == sel;
            int border = selected ? 0xFFFFFF00 : 0xFFFF8800;
            this.drawRect(bx[i] - 2, by - 2, bx[i] + BTN_W + 2, by + BTN_H + 2, border);
            this.drawRect(bx[i], by, bx[i] + BTN_W, by + BTN_H, 0xFF000000);
            int tw = fontRenderer().getStringWidth(ACTIONS[i]);
            this.drawString(fontRenderer(), ACTIONS[i], bx[i] + (BTN_W - tw) / 2, by + 9,
                    selected ? 0xFFFFFF00 : 0xFFFF8800);
        }
    }

    private void drawTextBox() {
        int x = 6, y = this.height - 66, w = this.width - 12, h = 58;
        this.drawRect(x - 2, y - 2, x + w + 2, y + h + 2, 0xFFFFFFFF);
        this.drawRect(x, y, x + w, y + h, 0xFF000000);
        if (text != null) {
            int ty = y + 8;
            for (String line : text.split("\n")) {
                this.drawString(fontRenderer(), line, x + 12, ty, 0xFFFFFFFF);
                ty += 12;
            }
        }
    }
}
