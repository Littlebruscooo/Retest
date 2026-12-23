package com.demake.soulbound.battle;

import com.demake.soulbound.SoulboundDemake;
import com.demake.soulbound.net.BattleResultMessage;
import com.demake.soulbound.stats.PlayerStats;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

/**
 * Soulbound-style battle: FIGHT / ACT / ITEM / MERCY / DEFEND menu, then a dodge phase where your
 * red soul moves inside a box (WASD) while bullets come at it. Enemy and player are drawn with
 * their real entity models.
 */
public class BattleGui extends GuiScreen {

    private static final String MODID = SoulboundDemake.MODID;
    private static final ResourceLocation SOUL = tex("souls/soul_red.png");
    private static final ResourceLocation BULLET = tex("gui/bullet.png");
    private static final ResourceLocation GRAZE = tex("gui/graze_ring.png");
    private static final ResourceLocation BG = tex("battle/bg_grid.png");

    private static final String[] ACTIONS = {"FIGHT", "ACT", "ITEM", "MERCY", "DEFEND"};
    private static final ResourceLocation[] ICONS = {
            tex("gui/btn_fight.png"), tex("gui/btn_act.png"), tex("gui/btn_item.png"),
            tex("gui/btn_mercy.png"), tex("gui/btn_defend.png")};

    private static final int BOX_W = 240, BOX_H = 110;
    private static final int DODGE_TICKS = 240;
    private static final double SOUL_SPEED = 2.0;
    private static final int INVULN_TICKS = 40;
    private static final int BTN = 34, BTN_GAP = 8;

    private enum Phase { TEXT, MENU, DODGE, OVER }

    private static final class Bullet {
        double x, y, vx, vy;
        boolean grazed;
    }

    private final int entityId;
    private final String enemyName;
    private final int enemyLevel;
    private final int enemyMax;
    private int enemyHp;
    private final EntityLivingBase enemyModel;

    private final int playerMax;
    private int playerHp;
    private int tp = 0;
    private boolean defending = false;

    private int sel = 0;
    private Phase phase = Phase.TEXT;
    private String text;
    private Runnable next;
    private String outcome = null;

    private int dodgeTicks = 0;
    private double soulX = BOX_W / 2.0, soulY = BOX_H / 2.0;
    private int invuln = 0;
    private int grazeFlash = 0;
    private int lastDamage = 0, damageTicks = 0;
    private final List<Bullet> bullets = new ArrayList<Bullet>();

    private final Random rng = new Random();

    public BattleGui(int entityId, String enemyName, int enemyLevel, int enemyHp, EntityLivingBase enemyModel) {
        this.entityId = entityId;
        this.enemyName = enemyName;
        this.enemyLevel = enemyLevel;
        this.enemyMax = enemyHp;
        this.enemyHp = enemyHp;
        this.enemyModel = enemyModel;
        this.playerMax = PlayerStats.maxHp;
        this.playerHp = PlayerStats.hp;
        say("* You encountered Lv." + enemyLevel + " " + enemyName + "!", () -> phase = Phase.MENU);
    }

    private static ResourceLocation tex(String path) {
        return new ResourceLocation(MODID, "textures/" + path);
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
            finish();
        } else if (phase == Phase.TEXT) {
            if (next != null) {
                Runnable r = next;
                next = null;
                r.run();
            }
        } else if (phase == Phase.MENU) {
            doAction(ACTIONS[sel]);
        }
    }

    private void doAction(String action) {
        if ("FIGHT".equals(action)) {
            int dmg = 6 + rng.nextInt(5) + PlayerStats.offense;
            enemyHp = Math.max(0, enemyHp - dmg);
            tp = Math.min(100, tp + 10);
            say("* You hit the " + enemyName + " for " + dmg + "!", this::afterPlayerAction);
        } else if ("ACT".equals(action)) {
            tp = Math.min(100, tp + 15);
            say("* You check the " + enemyName + ".\n* It looks hungry.", this::afterPlayerAction);
        } else if ("ITEM".equals(action)) {
            if (playerHp < playerMax) {
                playerHp = Math.min(playerMax, playerHp + 6);
                say("* You ate a snack. Healed 6 HP.", this::afterPlayerAction);
            } else {
                say("* You have nothing to use.", this::afterPlayerAction);
            }
        } else if ("MERCY".equals(action)) {
            if (enemyHp <= enemyMax / 5) {
                say("* The " + enemyName + " was spared.", () -> end("SPARED"));
            } else {
                say("* The " + enemyName + " refuses to be spared.", this::afterPlayerAction);
            }
        } else if ("DEFEND".equals(action)) {
            defending = true;
            tp = Math.min(100, tp + 20);
            say("* You brace yourself.", this::afterPlayerAction);
        }
    }

    private void afterPlayerAction() {
        if (enemyHp <= 0) {
            say("* You defeated the " + enemyName + "!", () -> end("VICTORY"));
        } else {
            say("* The " + enemyName + " attacks!", this::startDodge);
        }
    }

    private void startDodge() {
        phase = Phase.DODGE;
        dodgeTicks = DODGE_TICKS;
        soulX = BOX_W / 2.0;
        soulY = BOX_H / 2.0;
        invuln = 0;
        bullets.clear();
    }

    private void endDodge() {
        bullets.clear();
        defending = false;
        if (playerHp <= 0) {
            say("* You fell...", () -> end("DEFEAT"));
        } else {
            phase = Phase.MENU;
        }
    }

    private void end(String result) {
        outcome = result;
        phase = Phase.OVER;
        text = "* " + result + ". Press Space to leave.";
        next = null;
    }

    /** Writes HP and EXP back, tells the server how it ended, and closes the battle. */
    private void finish() {
        PlayerStats.hp = "DEFEAT".equals(outcome) ? Math.max(1, PlayerStats.maxHp / 2) : playerHp;
        if ("VICTORY".equals(outcome) || "SPARED".equals(outcome)) {
            PlayerStats.gainExp(Math.max(1, enemyLevel / 5));
        }
        SoulboundDemake.NET.sendToServer(new BattleResultMessage(entityId, outcome));
        Minecraft.getMinecraft().displayGuiScreen(null);
    }

    // ----- dodge phase ------------------------------------------------------------------

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (phase != Phase.DODGE) {
            return;
        }
        double dx = 0, dy = 0;
        if (Keyboard.isKeyDown(Keyboard.KEY_A)) dx -= SOUL_SPEED;
        if (Keyboard.isKeyDown(Keyboard.KEY_D)) dx += SOUL_SPEED;
        if (Keyboard.isKeyDown(Keyboard.KEY_W)) dy -= SOUL_SPEED;
        if (Keyboard.isKeyDown(Keyboard.KEY_S)) dy += SOUL_SPEED;
        soulX = clamp(soulX + dx, 6, BOX_W - 6);
        soulY = clamp(soulY + dy, 6, BOX_H - 6);

        int t = DODGE_TICKS - dodgeTicks;
        if (t % 18 == 0) {
            Bullet b = new Bullet();
            b.x = rng.nextInt(BOX_W - 16);
            b.y = -8;
            b.vy = 1.4;
            bullets.add(b);
        }
        if (t % 60 == 30) {
            Bullet b = new Bullet();
            boolean fromLeft = rng.nextBoolean();
            b.x = fromLeft ? -8 : BOX_W;
            b.y = rng.nextInt(BOX_H - 16);
            b.vx = fromLeft ? 2.0 : -2.0;
            bullets.add(b);
        }

        if (invuln > 0) invuln--;
        if (grazeFlash > 0) grazeFlash--;
        if (damageTicks > 0) damageTicks--;
        Iterator<Bullet> it = bullets.iterator();
        while (it.hasNext()) {
            Bullet b = it.next();
            b.x += b.vx;
            b.y += b.vy;
            if (b.x < -16 || b.x > BOX_W + 16 || b.y < -16 || b.y > BOX_H + 16) {
                it.remove();
                continue;
            }
            double cx = b.x + 8, cy = b.y + 8;
            double ddx = Math.abs(cx - soulX), ddy = Math.abs(cy - soulY);
            if (invuln == 0 && ddx < 6 && ddy < 6) {
                int dmg = 3 + enemyLevel / 4;
                if (defending) dmg /= 2;
                playerHp = Math.max(0, playerHp - dmg);
                lastDamage = dmg;
                damageTicks = 30;
                invuln = INVULN_TICKS;
                it.remove();
            } else if (!b.grazed && ddx < 12 && ddy < 12) {
                b.grazed = true;
                tp = Math.min(100, tp + 3);
                grazeFlash = 6;
            }
        }

        dodgeTicks--;
        if (dodgeTicks <= 0) {
            endDodge();
        }
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    // ----- input ------------------------------------------------------------------------

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            return; // no escape from battle; Shift is reserved for back
        }
        if (phase == Phase.MENU) {
            if (keyCode == Keyboard.KEY_A) {
                sel = (sel + ACTIONS.length - 1) % ACTIONS.length;
            } else if (keyCode == Keyboard.KEY_D) {
                sel = (sel + 1) % ACTIONS.length;
            } else if (keyCode == Keyboard.KEY_SPACE || keyCode == Keyboard.KEY_RETURN) {
                confirm();
            }
        } else if (phase == Phase.TEXT || phase == Phase.OVER) {
            if (keyCode == Keyboard.KEY_SPACE || keyCode == Keyboard.KEY_RETURN) {
                confirm();
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) {
            return;
        }
        if (phase == Phase.MENU) {
            int[] bx = buttonX();
            int by = buttonY();
            for (int i = 0; i < ACTIONS.length; i++) {
                if (mouseX >= bx[i] && mouseX < bx[i] + BTN && mouseY >= by && mouseY < by + BTN) {
                    sel = i;
                    confirm();
                    return;
                }
            }
        } else if (phase == Phase.TEXT || phase == Phase.OVER) {
            confirm();
        }
    }

    // ----- layout -----------------------------------------------------------------------

    private int[] buttonX() {
        int total = ACTIONS.length * BTN + (ACTIONS.length - 1) * BTN_GAP;
        int start = this.width / 2 - total / 2;
        int[] xs = new int[ACTIONS.length];
        for (int i = 0; i < ACTIONS.length; i++) {
            xs[i] = start + i * (BTN + BTN_GAP);
        }
        return xs;
    }

    private int buttonY() {
        return this.height - 102;
    }

    private int boxX() {
        return this.width / 2 - BOX_W / 2;
    }

    private int boxY() {
        return this.height - 176 - 16 - BOX_H;
    }

    // ----- drawing ----------------------------------------------------------------------

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        drawRect(0, 0, this.width, this.height, 0xFF000000);

        drawEnemy(mc);
        drawPlayer(mc);
        drawDodgeArena(mc);
        drawTpBar(mc);
        drawTextBox(mc);
        drawButtons(mc);
        drawHpPanel(mc);

        if (phase == Phase.OVER) {
            this.drawCenteredString(mc.fontRenderer, "[ " + outcome + " ]", this.width / 2,
                    boxY() - 14, 0xFFFFFF00);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    /** White-bordered black box, like the Soulbound panels. */
    private void drawFrame(int x, int y, int w, int h) {
        drawRect(x - 2, y - 2, x + w + 2, y + h + 2, 0xFFFFFFFF);
        drawRect(x, y, x + w, y + h, 0xFF000000);
    }

    private void drawEnemy(Minecraft mc) {
        int cx = this.width / 2;
        int nameW = mc.fontRenderer.getStringWidth(enemyName + " Lv." + enemyLevel);
        this.drawString(mc.fontRenderer, enemyName + " Lv." + enemyLevel, cx - nameW / 2, 8, 0xFFFFFFFF);
        int barW = 100;
        drawRect(cx - barW / 2, 20, cx + barW / 2, 24, 0xFF550000);
        drawRect(cx - barW / 2, 20, cx - barW / 2 + barW * enemyHp / Math.max(1, enemyMax), 24, 0xFF33DD55);
        if (enemyModel != null) {
            GuiInventory.drawEntityOnScreen(cx, boxY() - 14, 34, 0f, 0f, enemyModel);
        }
    }

    private void drawPlayer(Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        GuiInventory.drawEntityOnScreen(boxX() - 40, boxY() + BOX_H - 4, 26, 0f, 0f, mc.player);
    }

    private void drawDodgeArena(Minecraft mc) {
        int x0 = boxX(), y0 = boxY();
        drawFrame(x0, y0, BOX_W, BOX_H);

        // Battle background from the zip, inside the frame
        mc.getTextureManager().bindTexture(BG);
        Gui.drawScaledCustomSizeModalRect(x0, y0, 0, 0, 640, 480, BOX_W, BOX_H, 640, 480);

        // The soul is always visible in the arena; bullets only exist during the dodge phase
        if (phase == Phase.DODGE) {
            mc.getTextureManager().bindTexture(BULLET);
            for (Bullet b : bullets) {
                Gui.drawScaledCustomSizeModalRect((int) (x0 + b.x), (int) (y0 + b.y), 0, 0, 16, 16, 16, 16, 16, 16);
            }
            if (grazeFlash > 0) {
                mc.getTextureManager().bindTexture(GRAZE);
                Gui.drawScaledCustomSizeModalRect((int) (x0 + soulX - 25), (int) (y0 + soulY - 25),
                        0, 0, 50, 50, 50, 50, 50, 50);
            }
        }
        if (invuln == 0 || (invuln / 4) % 2 == 0) {
            mc.getTextureManager().bindTexture(SOUL);
            Gui.drawScaledCustomSizeModalRect((int) (x0 + soulX - 8), (int) (y0 + soulY - 8),
                    0, 0, 16, 16, 16, 16, 16, 16);
        }
        if (phase == Phase.DODGE && damageTicks > 0) {
            this.drawCenteredString(mc.fontRenderer, "-" + lastDamage,
                    (int) (x0 + soulX), (int) (y0 + soulY) - 20, 0xFFFF3333);
        }
    }

    private void drawTpBar(Minecraft mc) {
        int x = 10, y = boxY();
        drawRect(x, y, x + 8, y + BOX_H, 0xFF330000);
        int fill = BOX_H * tp / 100;
        drawRect(x, y + BOX_H - fill, x + 8, y + BOX_H, 0xFFD00000);
        this.drawString(mc.fontRenderer, "TP", x - 1, y - 12, 0xFFFFFFFF);
        this.drawString(mc.fontRenderer, tp + "%", x - 1, y + BOX_H + 2, 0xFFFFFFFF);
    }

    private void drawTextBox(Minecraft mc) {
        int x = 6, y = this.height - 176, w = this.width - 12, h = 62;
        drawFrame(x, y, w, h);
        if (text != null) {
            int ty = y + 8;
            for (String line : text.split("\n")) {
                this.drawString(mc.fontRenderer, line, x + 12, ty, 0xFFFFFFFF);
                ty += 12;
            }
        }
    }

    private void drawButtons(Minecraft mc) {
        int[] bx = buttonX();
        int by = buttonY();
        for (int i = 0; i < ACTIONS.length; i++) {
            boolean selected = phase == Phase.MENU && i == sel;
            int border = selected ? 0xFFFFFF00 : 0xFFFF8800;
            drawRect(bx[i] - 2, by - 2, bx[i] + BTN + 2, by + BTN + 2, border);
            drawRect(bx[i], by, bx[i] + BTN, by + BTN, 0xFF000000);
            mc.getTextureManager().bindTexture(ICONS[i]);
            Gui.drawScaledCustomSizeModalRect(bx[i] + (BTN - 17) / 2, by + (BTN - 17) / 2, 0, 0, 17, 17, 17, 17, 17, 17);
        }
        if (phase == Phase.MENU) {
            int nameW = mc.fontRenderer.getStringWidth(ACTIONS[sel]);
            this.drawString(mc.fontRenderer, ACTIONS[sel], this.width / 2 - nameW / 2, by - 12, 0xFFFFFF00);
        }
    }

    private void drawHpPanel(Minecraft mc) {
        int x = 6, y = this.height - 60, w = this.width - 12, h = 22;
        drawFrame(x, y, w, h);
        this.drawString(mc.fontRenderer, PlayerStats.level > 0 ? mc.player.getName().toUpperCase() : "PIXEL",
                x + 10, y + 7, 0xFFFFFFFF);
        this.drawString(mc.fontRenderer, "LV " + PlayerStats.level, x + w / 2 - 120, y + 7, 0xFFFFFF00);
        this.drawString(mc.fontRenderer, "HP", x + w / 2 - 60, y + 7, 0xFFFFFFFF);
        int barX = x + w / 2 - 40, barW = 90;
        drawRect(barX, y + 9, barX + barW, y + 13, 0xFF550000);
        drawRect(barX, y + 9, barX + barW * playerHp / Math.max(1, playerMax), y + 13, 0xFFFFFFFF);
        String hp = playerHp + "/" + playerMax;
        this.drawString(mc.fontRenderer, hp, x + w - 10 - mc.fontRenderer.getStringWidth(hp), y + 7, 0xFFFFFFFF);
    }
}
