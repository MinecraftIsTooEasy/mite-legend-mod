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

import cn.wensc.mitemod.legend.register.LegendItems;
import huix.glacier.util.Identifier;
import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.listener.IArmorModelListener;
import moddedmite.rustedironcore.api.event.listener.IInitializationListener;
import moddedmite.rustedironcore.api.event.listener.IJsonModelListener;
import moddedmite.rustedironcore.api.model.JsonModelRegistry;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModels;
import moddedmite.rustedironcore.api.model.equipment.BlockbenchEquipmentModel;
import moddedmite.rustedironcore.api.model.equipment.EquipmentModels;
import moddedmite.rustedironcore.api.model.equipment.HumanoidPart;
import moddedmite.rustedironcore.client.api.ClientWindowRegistry;

import net.minecraft.Block;
import net.minecraft.ItemArmor;
import net.minecraft.Minecraft;
import net.minecraft.ReloadableResourceManager;
import net.minecraft.ResourceLocation;
import net.xiaoyu233.fml.reload.event.EntityRendererRegistryEvent;
import net.xiaoyu233.fml.reload.event.MITEEvents;
import net.xiaoyu233.fml.reload.event.TileEntityRendererRegisterEvent;

/** Loaded only from the client branch of LegendInit. */
public class LegendModelClient implements IInitializationListener, IJsonModelListener, IArmorModelListener {

    private final SoulRingStoneItemRenderer items = new SoulRingStoneItemRenderer();
    private static boolean purpleSoulRegistered = false;
    // OLD purple_soul_layer_1/2.png：胸甲/靴子用 layer_1，护腿用 layer_2
    private static final ResourceLocation PURPLE_SOUL_ARMOR_LAYER_1 =
            new ResourceLocation(LegendInit.MOD_ID, "textures/models/armor/purple_soul_layer_1.png");
    private static final ResourceLocation PURPLE_SOUL_ARMOR_LAYER_2 =
            new ResourceLocation(LegendInit.MOD_ID, "textures/models/armor/purple_soul_layer_2.png");

    public static void initialize() {
        ClientWindowRegistry.register(
                LegendNetwork.PROPERTIES_WINDOW, (player, packet) -> new GuiPersonProperties(player));
        LegendModelClient events = new LegendModelClient();
        MITEEvents.MITE_EVENT_BUS.register(events);
        Handlers.Initialization.register(events);
        Handlers.JsonModel.register(events);
        // 胸甲/护腿/靴子沿用原版护甲模型，只把护甲层贴图指向本 mod 的紫晶材质
        Handlers.ArmorModel.register(events);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemArmor itemArmor, int slotIndex) {
        if (itemArmor != LegendItems.platePurpleSoul
                && itemArmor != LegendItems.legsPurpleSoul
                && itemArmor != LegendItems.bootsPurpleSoul) return null;
        return slotIndex == 2 ? PURPLE_SOUL_ARMOR_LAYER_2 : PURPLE_SOUL_ARMOR_LAYER_1;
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

        // 照搬 OLD 紫晶系列：RIC EquipmentModels 接管 GUI/手持/掉落/穿戴渲染。
        // onJsonModelRegister 在纹理重载时会再次触发，而 EquipmentModels 是进程级注册（重复抛
        // IllegalStateException），所以紫晶装备注册只做一次。
        if (purpleSoulRegistered) return;
        purpleSoulRegistered = true;
        String bbDir = "textures/items/model/plny_luminite_set/models/";
        // 由 Blockbench 原生打开 OLD 旧格式项目后导出的 5.0 bbmodel（旋转/枢轴/UV 均由 Blockbench 正确转换）
        Identifier swordBb = new Identifier(LegendInit.MOD_ID, bbDir + "sword.bbmodel");
        Identifier pickaxeBb = new Identifier(LegendInit.MOD_ID, bbDir + "pickaxe.bbmodel");
        Identifier helmetBb = new Identifier(LegendInit.MOD_ID, bbDir + "helmet.bbmodel");
        BlockbenchModels.INSTANCE.register(swordBb);
        BlockbenchModels.INSTANCE.register(pickaxeBb);
        BlockbenchModels.INSTANCE.register(helmetBb);
        EquipmentModels.registerItem(registry, LegendItems.swordSevenStarDragon,
                new Identifier(LegendInit.MOD_ID, "item/purple_soul_sword"),
                new BlockbenchEquipmentModel(swordBb));
        EquipmentModels.registerItem(registry, LegendItems.pickaxePurpleSoul,
                new Identifier(LegendInit.MOD_ID, "item/purple_soul_pickaxe"),
                new BlockbenchEquipmentModel(pickaxeBb));
        // 头盔：物品视图按 Item 注册；穿戴视图用 registerArmor + HEAD 骨骼绑定
        EquipmentModels.registerItem(registry, LegendItems.helmetPurpleSoul,
                new Identifier(LegendInit.MOD_ID, "item/purple_soul_helmet"),
                new BlockbenchEquipmentModel(helmetBb));
        // 节点名 "helmet" 绑定到玩家头部骨骼（照搬模型 group 名）
        EquipmentModels.registerArmor(LegendItems.helmetPurpleSoul,
                new BlockbenchEquipmentModel(helmetBb, java.util.Map.of(
                        "helmet", HumanoidPart.HEAD)));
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
