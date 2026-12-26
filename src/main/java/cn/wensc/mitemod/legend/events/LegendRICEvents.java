package cn.wensc.mitemod.legend.events;

import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.entity.EntityRingBlade;
import cn.wensc.mitemod.legend.loot.LegendLootTable;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.network.S2CConfigSync;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.world.LegendOreGeneration;
import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.events.PlayerLoggedInEvent;
import moddedmite.rustedironcore.api.event.listener.IPlayerEventListener;
import moddedmite.rustedironcore.api.event.listener.ITickListener;
import moddedmite.rustedironcore.property.MaterialProperties;
import net.minecraft.Packet23VehicleSpawn;
import net.minecraft.server.MinecraftServer;

public class LegendRICEvents {
    public static void register() {
        // OLD Item.getRepairItem() 按材质硬编码返回对应粒（soul -> soulNugget、purple_soul -> purpleSoulNugget），
        // 本 mod 用自建材质不会命中。按 RIC 标准登记材质属性，ItemMixin 会在 getRepairItem() 里返回它们。
        Handlers.PropertiesRegistry.register(() -> {
            MaterialProperties.RepairItem.register(LegendMaterials.SOUL, LegendItems.soulNugget);
            MaterialProperties.RepairItem.register(LegendMaterials.PURPLE_SOUL, LegendItems.purpleSoulNugget);
        });
        Handlers.Crafting.register(LegendItems::registerRecipes);
        Handlers.LootTable.register(new LegendLootTable());
        Handlers.OreGeneration.register(LegendOreGeneration::register);
        Handlers.PlayerAttribute.register(new LegendPlayerAttribute());
        // onLivingUpdate 会被移动包触发，不能拿它的调用次数当作服务器时钟。
        Handlers.Tick.register(new ITickListener() {
            @Override
            public void onServerTick(MinecraftServer server) {
                for (Object player : server.getConfigurationManager().playerEntityList) {
                    if (player instanceof ILegendPlayer legend) legend.tickLegendServer();
                }
            }
        });
        Handlers.EntityTracker.register(event -> {
            event.registerEntityTracker(entity -> entity instanceof EntityRingBlade, 64, 2, false);
            event.registerEntityPacket(
                    entity -> entity instanceof EntityRingBlade,
                    EntityRingBlade.SPAWN_TYPE,
                    entity -> new Packet23VehicleSpawn(entity, EntityRingBlade.SPAWN_TYPE),
                    (world, x, y, z, packet) -> new EntityRingBlade(world, x, y, z)
            );
        });
        Handlers.PlayerEvent.register(new IPlayerEventListener() {
            @Override
            public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
                LegendNetwork.sendToPlayer(event.player(), new S2CConfigSync());
                ((ILegendPlayer) event.player()).requestLegendResync();
            }
        });
    }
}
