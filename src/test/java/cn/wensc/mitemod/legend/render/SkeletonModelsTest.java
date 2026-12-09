package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.entity.LegendSkeletonType;
import cn.wensc.mitemod.legend.register.LegendEntities;

import com.google.gson.JsonParser;

import moddedmite.rustedironcore.api.model.blockbench.BlockbenchAnimationSample;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchExpressionEvaluator;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchGeometry;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModel;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModelLoader;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchPose;

import net.minecraft.EntityList;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Packet24MobSpawn;
import net.minecraft.World;
import net.xiaoyu233.fml.reload.event.EntityRegisterEvent;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

import javax.imageio.ImageIO;

public final class SkeletonModelsTest {

    public static void main(String[] args) throws Exception {
        int animationCount = 0;
        for (LegendSkeletonType type : LegendSkeletonType.values()) {
            BlockbenchModel model;
            try (var stream =
                    SkeletonModelsTest.class.getResourceAsStream(
                            "/assets/mite_legend/" + type.resourcePath())) {
                check(stream != null, "Missing original skeleton project " + type);
                var source =
                        new JsonParser()
                                .parse(new InputStreamReader(stream, StandardCharsets.UTF_8))
                                .getAsJsonObject();
                model = BlockbenchModelLoader.read(source);
            }
            check(
                    !BlockbenchGeometry.bake(model, model.bindPose()).isEmpty(),
                    "Empty skeleton " + type);
            for (var texture : model.textures()) {
                byte[] pixels =
                        Base64.getDecoder()
                                .decode(
                                        texture.source()
                                                .substring(texture.source().indexOf(',') + 1));
                var image = ImageIO.read(new ByteArrayInputStream(pixels));
                check(
                        image != null && image.getWidth() == 128 && image.getHeight() == 128,
                        "Missing original embedded skeleton texture " + type);
            }
            for (var entry : model.animations().entrySet()) {
                animationCount++;
                double length = entry.getValue().lengthInSeconds();
                for (double time : new double[] {0, length * 0.25, length * 0.5, length * 0.999}) {
                    BlockbenchPose pose =
                            BlockbenchPose.evaluate(
                                    model,
                                    entry.getKey(),
                                    time,
                                    BlockbenchExpressionEvaluator.NUMBERS);
                    var geometry = BlockbenchGeometry.bake(model, pose);
                    check(
                            !geometry.isEmpty(),
                            "Clip lost geometry: " + type + "/" + entry.getKey());
                    for (var polygon : geometry) {
                        check(
                                polygon.textureIndex() >= 0
                                        && polygon.textureIndex() < model.textures().size(),
                                "Invalid texture index in animated skeleton");
                        for (var point : polygon.vertices())
                            check(
                                    Double.isFinite(point.x())
                                            && Double.isFinite(point.y())
                                            && Double.isFinite(point.z()),
                                    "Non-finite animated skeleton vertex");
                        check(
                                !model.nodes().get(polygon.nodeId()).name().equals("hitbox"),
                                "Hidden editor hitbox rendered as geometry");
                    }
                }
            }
            check(
                    selected(model, type, false, -1, -1, -1).animation().equals("idle"),
                    "Idle binding lost");
            check(
                    selected(model, type, true, -1, -1, -1).animation().equals("walk"),
                    "Walk binding lost");
            check(
                    selected(model, type, false, 0.1, 0.1, -1).animation().equals("hit"),
                    "Hurt priority lost");
            check(
                    selected(model, type, true, 0.1, 0.1, 0.1).animation().equals("death"),
                    "Death priority lost");
            check(
                    selected(model, type, false, -1, -1, 2).animation().equals("death_loop"),
                    "Resting corpse clip lost");
            for (int attack = 0; attack < type.attackAnimationCount(); attack++) {
                String clip = type.attackAnimation(attack);
                check(
                        Math.abs(
                                        model.animations().get(clip).lengthInSeconds()
                                                - type.attackAnimationLength(attack))
                                < 1E-5,
                        "Synced attack clock differs from source duration");
                check(
                        LegendSkeletonAnimations.select(model, type, 0, false, attack, 0.1, -1, -1)
                                .animation()
                                .equals(clip),
                        "Attack variant binding lost");
                double length = model.animations().get(clip).lengthInSeconds();
                check(
                        LegendSkeletonAnimations.select(
                                        model, type, 0, false, attack, length, -1, -1)
                                .animation()
                                .equals("idle"),
                        "Once animation did not return to idle");
            }
            check(
                    LegendEntities.entityClass(type).getConstructor(World.class) != null,
                    "Native spawn/NBT factory missing");
        }
        Set<Integer> ids = new HashSet<>();
        Set<String> names = new HashSet<>();
        var nativeRegistration =
                EntityList.class.getDeclaredMethod(
                        "addMapping", Class.class, String.class, int.class, int.class, int.class);
        nativeRegistration.setAccessible(true);
        LegendEntities.register(
                new EntityRegisterEvent(
                        (clazz, namespace, name, id) -> {
                            throw new AssertionError(
                                    "Skeleton registered without a native spawn egg");
                        },
                        (clazz, namespace, name, id, primary, secondary) -> {
                            check(
                                    namespace.equals("mite_legend")
                                            && name.startsWith("LegendSkeleton"),
                                    "Wrong entity namespace");
                            check(ids.add(id) && names.add(name), "Duplicate entity identity");
                            try {
                                nativeRegistration.invoke(
                                        null, clazz, name, id, primary, secondary);
                            } catch (ReflectiveOperationException exception) {
                                throw new AssertionError(
                                        "Native entity/egg registration failed", exception);
                            }
                        }));
        check(ids.size() == 5, "Missing native egg registrations");
        var eggs = new ArrayList<ItemStack>();
        LegendEntities.addSpawnEggs(eggs);
        check(eggs.size() == 5, "Legend creative tab omitted spawn eggs");
        for (LegendSkeletonType type : LegendSkeletonType.values()) {
            var entity =
                    LegendEntities.entityClass(type)
                            .getConstructor(World.class)
                            .newInstance((World) null);
            check(entity.modelType() == type, "Native entity constructor selected wrong model");
            check(
                    EntityList.getClassFromID(EntityList.getEntityID(entity)) == entity.getClass(),
                    "Native registry cannot restore model identity");
            check(
                    EntityList.entityEggs.containsKey(EntityList.getEntityID(entity)),
                    "Native egg missing");
            check(
                    eggs.stream()
                            .anyMatch(
                                    egg ->
                                            egg.getItem() == Item.monsterPlacer
                                                    && egg.getItemSubtype()
                                                            == EntityList.getEntityID(entity)),
                    "Creative egg uses wrong entity ID");
            var bytes = new ByteArrayOutputStream();
            new Packet24MobSpawn(entity).writePacketData(new DataOutputStream(bytes));
            var decoded = new Packet24MobSpawn();
            decoded.readPacketData(
                    new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));
            var clientEntity =
                    LegendEntities.entityClass(type)
                            .getConstructor(World.class)
                            .newInstance((World) null);
            clientEntity.getDataWatcher().updateWatchedObjectsFromList(decoded.getMetadata());
            check(
                    decoded.type == EntityList.getEntityID(entity),
                    "Mob spawn packet lost registered identity");
            check(
                    clientEntity.attackSequence() == entity.attackSequence(),
                    "Spawn metadata lost animation state");
        }
        System.out.println(
                "Skeleton models: 5 original projects/textures, "
                        + animationCount
                        + " clips, state priority, attack variants, hidden hitboxes and native egg"
                        + " registrations passed");
    }

    private static BlockbenchAnimationSample selected(
            BlockbenchModel model,
            LegendSkeletonType type,
            boolean walking,
            double attack,
            double hurt,
            double death) {
        return LegendSkeletonAnimations.select(model, type, 1, walking, 0, attack, hurt, death);
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
