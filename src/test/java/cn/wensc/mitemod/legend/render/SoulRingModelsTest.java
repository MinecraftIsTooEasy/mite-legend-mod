package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.block.SoulRingStoneModel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import moddedmite.rustedironcore.api.model.animatedjava.AnimatedJavaBlueprint;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchExpressionEvaluator;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchGeometry;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModel;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchPose;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchTexture;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchVector;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.imageio.ImageIO;

/** Tests original project data and the tier adapter using the actual RIC codec and geometry. */
public final class SoulRingModelsTest {

    public static void main(String[] args) throws Exception {
        int animated = 0;
        for (SoulRingStoneModel kind : SoulRingStoneModel.values()) {
            BlockbenchModel model;
            try (var stream =
                    SoulRingModelsTest.class.getResourceAsStream(
                            "/assets/mite_legend/" + kind.resourcePath())) {
                if (stream == null) throw new AssertionError("Missing original project " + kind);
                model =
                        AnimatedJavaBlueprint.read(
                                        new InputStreamReader(stream, StandardCharsets.UTF_8))
                                .model();
            }
            check(model.textures().size() == 7, "Missing tier textures for " + kind);
            var pose = model.bindPose();
            var geometry = BlockbenchGeometry.bake(model, pose);
            check(!geometry.isEmpty(), "Empty model " + kind);
            for (int tier = 0; tier < 7; tier++) {
                SoulRingTierAppearance appearance = new SoulRingTierAppearance(model, tier);
                for (var primitive : geometry) {
                    BlockbenchTexture original = model.textures().get(primitive.textureIndex());
                    BlockbenchTexture selected =
                            appearance.texture(model.nodes().get(primitive.nodeId()), original);
                    check(
                            selected == model.textures().get(tier),
                            "Wrong tier selected for " + kind);
                    check(
                            selected.uvWidth() == original.uvWidth()
                                    && selected.uvHeight() == original.uvHeight(),
                            "Tier substitution changes UV dimensions");
                    for (var vertex : primitive.vertices())
                        check(
                                Double.isFinite(vertex.x())
                                        && Double.isFinite(vertex.y())
                                        && Double.isFinite(vertex.z()),
                                "Invalid vertex " + kind);
                }
                BlockbenchTexture selected = model.textures().get(tier);
                byte[] png =
                        Base64.getDecoder()
                                .decode(
                                        selected.source()
                                                .substring(selected.source().indexOf(',') + 1));
                var image = ImageIO.read(new ByteArrayInputStream(png));
                check(
                        image != null && image.getWidth() == 64 && image.getHeight() == 64,
                        "Invalid original tier texture " + kind + "/" + tier);
            }
            check(
                    new SoulRingTierAppearance(model, -1).texture(null, null)
                            == model.textures().get(0),
                    "Negative metadata must retain legacy icon clamping");
            check(
                    new SoulRingTierAppearance(model, 7).texture(null, null)
                            == model.textures().get(6),
                    "High metadata must retain legacy icon clamping");
            if (kind.isAnimated()) {
                animated++;
                var spinner =
                        model.nodes().values().stream()
                                .filter(node -> node.name().equals("spinner"))
                                .findFirst()
                                .orElseThrow();
                BlockbenchVector point = spinner.origin().add(new BlockbenchVector(1, 0, 0));
                var quarter =
                        BlockbenchPose.evaluate(
                                model, "animation", 0.5, BlockbenchExpressionEvaluator.NUMBERS);
                var repeated =
                        BlockbenchPose.evaluate(
                                model, "animation", 2.5, BlockbenchExpressionEvaluator.NUMBERS);
                var expected = spinner.origin().add(new BlockbenchVector(0, 0, -1));
                near(quarter.matrix(spinner.id()).transform(point), expected);
                near(repeated.matrix(spinner.id()).transform(point), expected);
                check(
                        !BlockbenchGeometry.bake(model, quarter).isEmpty(),
                        "Animated geometry disappeared");
            } else check(model.animations().isEmpty(), "Static binding omitted an animation");
        }
        check(animated == 2, "Both core animations must be bound");
        JsonObject item = json("/assets/mite_legend/models/item/soul_ring_stone.json");
        check(
                item.get("parent").getAsString().equals("builtin/entity"),
                "Item bypassed the builtin renderer");
        JsonObject display = item.getAsJsonObject("display");
        for (String context :
                new String[] {
                    "gui",
                    "ground",
                    "fixed",
                    "thirdperson_righthand",
                    "firstperson_righthand",
                    "firstperson_lefthand"
                }) check(display.has(context), "Missing native block display context " + context);
        System.out.println(
                "Soul ring models: 4 original AJ projects, 28 tier textures, UV dimensions, 2"
                    + " looping animations and item display contexts passed");
    }

    private static JsonObject json(String path) throws IOException {
        try (var stream = SoulRingModelsTest.class.getResourceAsStream(path)) {
            if (stream == null) throw new AssertionError("Missing resource " + path);
            return new JsonParser()
                    .parse(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .getAsJsonObject();
        }
    }

    private static void near(BlockbenchVector actual, BlockbenchVector expected) {
        check(
                actual.subtract(expected).length() < 1.0E-5,
                "Animation transform differs: " + actual);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
