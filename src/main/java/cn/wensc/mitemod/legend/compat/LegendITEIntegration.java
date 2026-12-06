package cn.wensc.mitemod.legend.compat;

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
}
