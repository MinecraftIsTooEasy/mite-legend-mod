package cn.wensc.mitemod.legend.inventory.container;

import cn.wensc.mitemod.legend.item.ItemBagua;
import cn.wensc.mitemod.legend.item.ItemGem;
import cn.wensc.mitemod.legend.register.LegendItems;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

public class SlotLegend extends Slot {
    public static final int TYPE_BAGUA = 0;
    public static final int TYPE_GEM = 1;
    public static final int TYPE_SOUL_RING = 2;
    public static final int TYPE_DISABLED = -1;

    private final int type;
    private final int expectedMeta;
    private final int inventorySlot;

    public SlotLegend(IInventory inventory, int index, int x, int y, int type) {
        this(inventory, index, x, y, type, -1);
    }

    public SlotLegend(IInventory inventory, int index, int x, int y, int type, int expectedMeta) {
        super(inventory, index, x, y);
        this.type = type;
        this.expectedMeta = expectedMeta;
        this.inventorySlot = index;
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        if (stack == null) return false;
        return switch (type) {
            case TYPE_BAGUA -> stack.getItem() instanceof ItemBagua
                    && expectedMeta >= 0 && stack.getItemSubtype() == expectedMeta;
            case TYPE_GEM -> stack.getItem() == LegendItems.gem;
            case TYPE_SOUL_RING -> stack.getItem() == LegendItems.soulRing;
            default -> false;
        };
    }


}
