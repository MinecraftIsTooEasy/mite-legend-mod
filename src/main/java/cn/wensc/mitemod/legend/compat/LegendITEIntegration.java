package cn.wensc.mitemod.legend.compat;

import cn.wensc.mitemod.legend.register.LegendItems;
import moddedmite.rustedironcore.api.event.events.CraftingRecipeRegisterEvent;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.xiaoyu233.fml.FishModLoader;

/** 只在 MITE-ITE 存在时才加载接触其类的实现，避免 NoClassDefFoundError。 */
public final class LegendITEIntegration {
    private LegendITEIntegration() {
    }

    public static void register() {
        try {
            Class.forName("net.xiaoyu233.mitemod.miteite.item.recipe.ForgingTableRecipes");
        } catch (ClassNotFoundException ignored) {
            return;
        }
        try {
            Class.forName("cn.wensc.mitemod.legend.compat.LegendITEForging")
                    .getMethod("register").invoke(null);
        } catch (ReflectiveOperationException e) {
            System.err.println("[MITE Legend] Failed to register MITE-ITE forging recipes: " + e);
        }
    }

    /** 仅当 MITE-ITE 加载时注册紫晶锭配方：振金锭/锻魂锭/振金锭 + 锻魂锭/熔炼魂核/锻魂锭 + 振金锭/锻魂锭/振金锭。 */
    public static void registerPurpleIngotRecipe(CraftingRecipeRegisterEvent event) {
        if (!FishModLoader.hasMod("mite_ite")) return;
        try {
            Class<?> itemRegistry =
                    Class.forName("net.xiaoyu233.mitemod.miteite.item.MITEITEItemRegistryInit");
            Item vibraniumIngot = (Item) itemRegistry.getField("VIBRANIUM_INGOT").get(null);

            event.registerShapedRecipe(new ItemStack(LegendItems.ingotPurpleSoul), true,
                    new Object[]{
                            "VIV",
                            "ICI",
                            "VIV",
                            'V', vibraniumIngot,
                            'I', LegendItems.soulIngot,
                            'C', LegendItems.burnSoulCore
                    });
        } catch (ReflectiveOperationException e) {
            System.err.println("[MITE Legend] Failed to register MITE-ITE purple ingot recipe: " + e);
        }
    }

    /**
     * 仅当 MITE-ITE 与 MITE-Extreme 同时存在时注册紫晶护甲升级配方：
     * 对应振金护甲 + 紫晶锭 -> 紫晶护甲，并沿用 Extreme 的装备继承机制复制 NBT/品质/耐久。
     */
    public static void registerExtremeArmorUpgradeRecipes(CraftingRecipeRegisterEvent event) {
        if (!FishModLoader.hasMod("mite_ite") || !FishModLoader.hasMod("extreme")) return;
        try {
            Class<?> itemRegistry =
                    Class.forName("net.xiaoyu233.mitemod.miteite.item.MITEITEItemRegistryInit");
            Item vibraniumHelmet = (Item) itemRegistry.getField("VIBRANIUM_HELMET").get(null);
            Item vibraniumChestplate = (Item) itemRegistry.getField("VIBRANIUM_CHESTPLATE").get(null);
            Item vibraniumLeggings = (Item) itemRegistry.getField("VIBRANIUM_LEGGINGS").get(null);
            Item vibraniumBoots = (Item) itemRegistry.getField("VIBRANIUM_BOOTS").get(null);

            event.registerShapedRecipe(new ItemStack(LegendItems.helmetPurpleSoul), true,
                    new Object[]{"XAX", "X X", 'X', new ItemStack(LegendItems.ingotPurpleSoul), 'A', vibraniumHelmet})
                    .extendsNBT().keepQuality();
            event.registerShapedRecipe(new ItemStack(LegendItems.platePurpleSoul), true,
                    new Object[]{"X X", "XAX", "XXX", 'X', new ItemStack(LegendItems.ingotPurpleSoul), 'A', vibraniumChestplate})
                    .extendsNBT().keepQuality();
            event.registerShapedRecipe(new ItemStack(LegendItems.legsPurpleSoul), true,
                    new Object[]{"XAX", "X X", "X X", 'X', new ItemStack(LegendItems.ingotPurpleSoul), 'A', vibraniumLeggings})
                    .extendsNBT().keepQuality();
            event.registerShapedRecipe(new ItemStack(LegendItems.bootsPurpleSoul), true,
                    new Object[]{"A X", "X X", 'X', new ItemStack(LegendItems.ingotPurpleSoul), 'A', vibraniumBoots})
                    .extendsNBT().keepQuality();
        } catch (ReflectiveOperationException e) {
            System.err.println("[MITE Legend] Failed to register MITE-Extreme purple armor upgrade recipes: " + e);
        }
    }
}
