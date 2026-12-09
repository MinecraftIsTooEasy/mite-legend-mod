package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.SoulRingStoneModel;
import cn.wensc.mitemod.legend.entity.LegendSkeletonType;
import cn.wensc.mitemod.legend.gui.GuiPersonProperties;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.register.LegendBlocks;
import cn.wensc.mitemod.legend.register.LegendEntities;
import cn.wensc.mitemod.legend.tileentity.TileEntitySoulRingStone;

import com.google.common.eventbus.Subscribe;

import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.listener.IInitializationListener;
import moddedmite.rustedironcore.api.event.listener.IJsonModelListener;
import moddedmite.rustedironcore.api.model.JsonModelRegistry;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModels;
import moddedmite.rustedironcore.client.api.ClientWindowRegistry;

import net.minecraft.Block;
import net.minecraft.Minecraft;
import net.minecraft.ReloadableResourceManager;
import net.xiaoyu233.fml.reload.event.EntityRendererRegistryEvent;
import net.xiaoyu233.fml.reload.event.MITEEvents;
import net.xiaoyu233.fml.reload.event.TileEntityRendererRegisterEvent;

/** Loaded only from the client branch of LegendInit. */
public class LegendModelClient implements IInitializationListener, IJsonModelListener {

    private final SoulRingStoneItemRenderer items = new SoulRingStoneItemRenderer();

    public static void initialize() {
        ClientWindowRegistry.register(
                LegendNetwork.PROPERTIES_WINDOW, (player, packet) -> new GuiPersonProperties(player));
        LegendModelClient events = new LegendModelClient();
        MITEEvents.MITE_EVENT_BUS.register(events);
        Handlers.Initialization.register(events);
        Handlers.JsonModel.register(events);
    }

    @Override
    public void onJsonModelRegister(JsonModelRegistry registry) {
        for (Block block :
                new Block[] {
                    LegendBlocks.soulRingBase,
                    LegendBlocks.soulRingFrame,
                    LegendBlocks.levelSoulRingCore,
                    LegendBlocks.levelSoulRingGradeCore
                }) {
            registry.registerItemModel(block, LegendInit.RESOURCE_PREFIX + "item/soul_ring_stone");
            registry.registerBuiltInRenderer(block, this.items);
        }
        for (SoulRingStoneModel kind : SoulRingStoneModel.values())
            BlockbenchModels.INSTANCE.register(LegendSoulRingModels.resource(kind));
        for (LegendSkeletonType type : LegendSkeletonType.values())
            BlockbenchModels.INSTANCE.register(LegendSkeletonModels.resource(type));
    }

    @Subscribe
    public void registerRenderer(TileEntityRendererRegisterEvent event) {
        event.register(TileEntitySoulRingStone.class, new SoulRingStoneRenderer());
    }

    @Subscribe
    public void registerEntityRenderers(EntityRendererRegistryEvent event) {
        for (LegendSkeletonType type : LegendSkeletonType.values())
            event.register(LegendEntities.entityClass(type), new RenderLegendSkeleton());
    }

    @Override
    public void onClientStarted(Minecraft client) {
        ((ReloadableResourceManager) client.getResourceManager())
                .registerReloadListener(LegendSoulRingModels.INSTANCE);
        ((ReloadableResourceManager) client.getResourceManager())
                .registerReloadListener(LegendSkeletonModels.INSTANCE);
    }
}
