package cn.wensc.mitemod.legend.mixin.item;

import cn.wensc.mitemod.legend.item.ItemBagua;
import cn.wensc.mitemod.legend.item.ItemSoulRing;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.Slot;
import net.minecraft.SlotCrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(SlotCrafting.class)
public abstract class SlotCraftingMixin extends Slot {
    @Shadow
    private IInventory craftMatrix;

    public SlotCraftingMixin(IInventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    // RIC 1.6.2 用 @Overwrite 替换了 onPickupFromSlot，不能再用 Redirect 拦那次入背包调用。
    // 它在入背包前仍会调用单参数 onCrafting(ItemStack)，因此在这里初始化魂环技能；
    // rollRandomRingSkill 每次都会重随机，批量合成不会共用同一技能，升级产物则自动沿用原技能。
    @Inject(method = "onCrafting(Lnet/minecraft/ItemStack;)V", at = @At("RETURN"))
    private void legend$onCrafted(ItemStack result, CallbackInfo ci) {
        if (result == null) return;
        if (result.getItem() instanceof ItemSoulRing) {
            ItemSoulRing.rollRandomRingSkill(result);
        }
        if (!(result.getItem() instanceof ItemBagua)) return;
        NBTTagCompound first = null;
        int max = ((ItemBagua) result.getItem()).getMaxProperties();
        for (int i = 0; i < craftMatrix.getSizeInventory(); i++) {
            ItemStack stack = craftMatrix.getStackInSlot(i);
            if (stack != null && stack.getTagCompound() != null) {
                if (first == null) {
                    first = (NBTTagCompound) stack.getTagCompound().copy();
                } else {
                    combineBaguaProp(first, (NBTTagCompound) stack.getTagCompound().copy(), max);
                }
            }
        }
        if (first != null) result.setTagCompound((NBTTagCompound) first.copy());
    }

    public void combineBaguaProp(NBTTagCompound source, NBTTagCompound target, int max){
        NBTTagCompound sourceNbtTagCompound = source.getCompoundTag("properties");
        NBTTagCompound targetNbtTagCompound = target.getCompoundTag("properties");
        if(sourceNbtTagCompound != null && targetNbtTagCompound != null){
            NBTTagList sourceNbtTagCompoundTagList = sourceNbtTagCompound.getTagList("properties");
            NBTTagList targetNbtTagCompoundTagList = targetNbtTagCompound.getTagList("properties");
            if(sourceNbtTagCompoundTagList != null && targetNbtTagCompoundTagList != null){
                for (int sourcePropIndex = 0; sourcePropIndex < sourceNbtTagCompoundTagList.tagCount(); ++sourcePropIndex)
                {
                    NBTTagCompound sourceProp = (NBTTagCompound)sourceNbtTagCompoundTagList.tagAt(sourcePropIndex);
                    String name1  = sourceProp.getString("prop");
                    Integer value1 = sourceProp.getInteger("value");
                    for (int targetPropIndex = 0; targetPropIndex < targetNbtTagCompoundTagList.tagCount(); ++targetPropIndex){
                        NBTTagCompound targetProp = (NBTTagCompound)targetNbtTagCompoundTagList.tagAt(targetPropIndex);
                        String name2  = targetProp.getString("prop");
                        Integer value2 = targetProp.getInteger("value");
                        if(name1.equals(name2)){
                            Random random  = new Random();
                            sourceProp.setInteger("value",Math.min(Math.max(value1, value2)+Math.max(1, Math.min(value1, value2) / (random.nextInt(3) + 3)), max));
                        }
                    }
                }
            }
        }
    }
}
