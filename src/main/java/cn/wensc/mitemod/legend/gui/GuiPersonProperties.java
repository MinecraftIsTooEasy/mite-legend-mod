package cn.wensc.mitemod.legend.gui;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.inventory.container.ContainerPersonProperties;
import cn.wensc.mitemod.legend.inventory.container.SlotSoulRing;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.soul.SoulRingSkillManager;
import net.minecraft.EntityPlayer;
import net.minecraft.I18n;
import net.minecraft.ResourceLocation;
import net.minecraft.Slot;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class GuiPersonProperties extends net.minecraft.GuiContainer {
    private static final ResourceLocation dispenserGuiTextures = new ResourceLocation(LegendInit.MOD_ID, "textures/gui/container/person-properties.png");
    public EntityPlayer entityPlayer;

    public GuiPersonProperties(EntityPlayer player) {
        this(player, new ContainerPersonProperties(player));
    }

    public GuiPersonProperties(EntityPlayer player, ContainerPersonProperties container) {
        super(container);
        this.entityPlayer = player;
        this.xSize = 176;
        this.ySize = 203;
    }

    public int getGuiLeft() { return (this.width - this.xSize) / 2; }
    public int getGuiTop() { return (this.height - this.ySize) / 2; }
    public int getXSize() { return this.xSize; }
    public int getYSize() { return this.ySize; }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(I18n.getString("container.bagua"), 7, 6, 2631720);
        this.fontRenderer.drawString("魂环", 7, 85 - 9, 2631720);
        this.fontRenderer.drawString("物品栏", 7, 119 - 9, 2631720);

        List<String> properties = this.getStrings(entityPlayer);
        Optional<String> max = properties.stream().max(Comparator.comparing(this.fontRenderer::getStringWidth));
        int maxWidth = this.fontRenderer.getStringWidth(max.get());
        int startX = 170 - maxWidth;
        AtomicInteger i = new AtomicInteger();
        properties.forEach(e -> {
            i.getAndIncrement();
            this.fontRenderer.drawString(e, startX, i.get() * 8, 19113);
        });
        this.drawSoulRingSlotCooldowns();
        this.drawLockedSoulRingSlots();
        this.drawAlchemyPillCooldown();
    }

    private void drawAlchemyPillCooldown() {
        int cooldown = ((ILegendPlayer) this.entityPlayer).getPillCooldownTime();
        if (cooldown <= 0) return;
        String text = LegendItems.alchemyPill.formatCooldownTime(cooldown);
        // 照搬 OLD GuiPersonProperties L43-46
        this.fontRenderer.drawString(text, 9 + 4 * 18, 17 + 3, 2631720);
    }

    private void drawSoulRingSlotCooldowns() {
        Map<Integer, SoulRingSkillManager.Entry> map = new HashMap<>();
        for (SoulRingSkillManager.Entry e : ((ILegendPlayer) this.entityPlayer).getSoulRingSkillManager().getHudEntries()) {
            map.put(e.slot, e);
        }
        for (Object obj : this.inventorySlots.inventorySlots) {
            if (obj instanceof SlotSoulRing) {
                SlotSoulRing slot = (SlotSoulRing) obj;
                int localSlot = slot.slotNumber - SoulRingSkillManager.SOUL_RING_SLOT_START;
                SoulRingSkillManager.Entry e = map.get(localSlot);
                if (e != null && e.cdRemaining > 0 && e.cdMax > 0) {
                    float frac = (float) e.cdRemaining / (float) e.cdMax;
                    int h = (int) (16 * frac);
                    int x = slot.xDisplayPosition;
                    int y = slot.yDisplayPosition;
                    drawRect(x, y + 16 - h, x + 16, y + 16, 0xAA000000);
                    String s = String.valueOf(e.cdRemaining);
                    this.fontRenderer.drawString(s, x + 8 - this.fontRenderer.getStringWidth(s) / 2, y + 4, 16777215);
                }
            }
        }
    }

    private void drawLockedSoulRingSlots() {
        for (Object obj : this.inventorySlots.inventorySlots) {
            if (obj instanceof SlotSoulRing) {
                SlotSoulRing slot = (SlotSoulRing) obj;
                if (!slot.isUnlocked()) {
                    int x = slot.xDisplayPosition;
                    int y = slot.yDisplayPosition;
                    drawRect(x - 1, y - 1, x + 17, y + 17, 0xAA303030);
                }
            }
        }
    }

    public List<String> getStrings(EntityPlayer player) {
        List<String> properties = new ArrayList<>();
        ILegendAttributes a = (ILegendAttributes) player;
        properties.add(I18n.getStringParams("player.attribute", I18n.getString("attribute.name.generic.attackDamage"), String.format("%.1f", a.getCurrentRawDamage())));
        properties.add(I18n.getStringParams("player.attribute", I18n.getString("attribute.name.generic.health"), String.format("%.1f", player.getHealth()) + "/" + String.format("%.1f", player.getMaxHealth())));
        properties.add(I18n.getStringParams("player.attribute", I18n.getString("attribute.name.generic.damagePower"), a.getDamagePower()));
        properties.add(I18n.getStringParams("player.attribute", I18n.getString("attribute.name.generic.crit"), a.getCrit()));
        properties.add(I18n.getStringParams("player.attribute", I18n.getString("attribute.name.generic.critDamage"), a.getCritDamage()));
        properties.add(I18n.getStringParams("player.attribute", I18n.getString("attribute.name.generic.parry"), a.getParry()));
        properties.add(I18n.getStringParams("player.attribute", I18n.getString("attribute.name.generic.puncture"), a.getPuncture()));
        properties.add(I18n.getStringParams("player.attribute", I18n.getString("attribute.name.generic.dodge"), a.getDodge()));
        properties.add(I18n.getStringParams("player.attribute", I18n.getString("attribute.name.generic.accuracy"), a.getAccuracy()));
        return properties;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(dispenserGuiTextures);
        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);
    }
}
