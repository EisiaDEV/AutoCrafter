package com.eisiadev.autocrafter;

import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;
import com.gregtechceu.gtceu.data.pack.event.RegisterDynamicResourcesEvent;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.google.gson.JsonObject;

@Mod.EventBusSubscriber(modid = AutoCrafterMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class AutoCrafterRenderer {

    private static final String MODID = AutoCrafterMod.MODID;

    // workableCasingModel 텍스처
    private static final String CASING_TEX  = "gtceu:block/casings/solid/machine_casing_stable_titanium";
    private static final String OVERLAY_DIR = "gtceu:block/multiblock/gcym/large_maceration_tower";

    @SubscribeEvent
    public static void onRegisterDynamicResources(RegisterDynamicResourcesEvent event) {
        registerPatternHolder();
        registerAutoCrafter();
    }

    private static void registerPatternHolder() {
        ResourceLocation id = new ResourceLocation(MODID, "crafting_pattern_holder");
        String blockModelPath = MODID + ":block/crafting_pattern_holder";
        String machineId      = MODID + ":crafting_pattern_holder";

        JsonObject variants = new JsonObject();
        addVariant(variants, "facing=north", blockModelPath, 0, 0);
        addVariant(variants, "facing=south", blockModelPath, 0, 180);
        addVariant(variants, "facing=east",  blockModelPath, 0, 90);
        addVariant(variants, "facing=west",  blockModelPath, 0, 270);
        addVariant(variants, "facing=up",    blockModelPath, 270, 0);
        addVariant(variants, "facing=down",  blockModelPath, 90, 0);

        JsonObject blockstate = new JsonObject();
        blockstate.add("variants", variants);
        GTDynamicResourcePack.addBlockState(id, blockstate);

        JsonObject blockModel = new JsonObject();
        blockModel.addProperty("parent", "minecraft:block/block");
        blockModel.addProperty("loader", "gtceu:machine");
        blockModel.addProperty("machine", machineId);

        JsonObject partModel = new JsonObject();
        partModel.addProperty("parent", "gtceu:block/machine/part/data_access_hatch");

        JsonObject partTextures = new JsonObject();
        partTextures.addProperty("bottom", "gtceu:block/casings/solid/machine_casing_stable_titanium");
        partTextures.addProperty("side",   "gtceu:block/casings/solid/machine_casing_stable_titanium");
        partTextures.addProperty("top",    "gtceu:block/casings/solid/machine_casing_stable_titanium");
        partModel.add("textures", partTextures);

        JsonObject variantDefault = new JsonObject();
        variantDefault.add("model", partModel);

        JsonObject modelVariants = new JsonObject();
        modelVariants.add("", variantDefault);
        blockModel.add("variants", modelVariants);

        GTDynamicResourcePack.addBlockModel(id, blockModel);

        JsonObject item = new JsonObject();
        item.addProperty("parent", blockModelPath);
        GTDynamicResourcePack.addItemModel(id, item);
    }

    // -------------------------------------------------------------------------
    // auto_crafter  (RotationState.NON_Y_AXIS, workableCasingModel 포맷)
    //
    // blockstate: facing 4방향
    // block model: loader=gtceu:machine, is_formed × recipe_logic_status 8 variants
    // item model: parent → block model
    // -------------------------------------------------------------------------
    private static void registerAutoCrafter() {
        ResourceLocation id = new ResourceLocation(MODID, "auto_crafter");
        String blockModelPath = MODID + ":block/auto_crafter";
        String machineId      = MODID + ":auto_crafter";

        // --- blockstate ---
        JsonObject variants = new JsonObject();
        addVariant(variants, "facing=north", blockModelPath, 0, 0);
        addVariant(variants, "facing=south", blockModelPath, 0, 180);
        addVariant(variants, "facing=east",  blockModelPath, 0, 90);
        addVariant(variants, "facing=west",  blockModelPath, 0, 270);

        JsonObject blockstate = new JsonObject();
        blockstate.add("variants", variants);
        GTDynamicResourcePack.addBlockState(id, blockstate);

        // --- block model ---
        JsonObject blockModel = new JsonObject();
        blockModel.addProperty("parent", "minecraft:block/block");
        blockModel.addProperty("loader", "gtceu:machine");
        blockModel.addProperty("machine", machineId);

        JsonObject textureOverrides = new JsonObject();
        textureOverrides.addProperty("all", CASING_TEX);
        blockModel.add("texture_overrides", textureOverrides);

        JsonObject modelVariants = new JsonObject();
        for (boolean formed : new boolean[]{false, true}) {
            addWorkableVariant(modelVariants, formed, "idle",    OVERLAY_DIR + "/overlay_front",        OVERLAY_DIR + "/overlay_front_emissive");
            addWorkableVariant(modelVariants, formed, "suspend", OVERLAY_DIR + "/overlay_front_paused", OVERLAY_DIR + "/overlay_front_paused_emissive");
            addWorkableVariant(modelVariants, formed, "waiting", OVERLAY_DIR + "/overlay_front_active", OVERLAY_DIR + "/overlay_front_active_emissive");
            addWorkableVariant(modelVariants, formed, "working", OVERLAY_DIR + "/overlay_front_active", OVERLAY_DIR + "/overlay_front_active_emissive");
        }
        blockModel.add("variants", modelVariants);

        GTDynamicResourcePack.addBlockModel(id, blockModel);

        // --- item model ---
        JsonObject item = new JsonObject();
        item.addProperty("parent", blockModelPath);
        GTDynamicResourcePack.addItemModel(id, item);
    }

    // -------------------------------------------------------------------------
    // 헬퍼
    // -------------------------------------------------------------------------
    private static void addVariant(JsonObject variants, String key, String model, int x, int y) {
        JsonObject v = new JsonObject();
        v.addProperty("model", model);
        if (x != 0) v.addProperty("x", x);
        if (y != 0) v.addProperty("y", y);
        variants.add(key, v);
    }

    private static void addWorkableVariant(JsonObject variants, boolean formed,
                                           String status, String overlay, String overlayEmissive) {
        String key = "is_formed=" + formed + ",recipe_logic_status=" + status;

        JsonObject inner = new JsonObject();
        inner.addProperty("parent", "gtceu:block/machine/template/cube_all/sided");
        JsonObject textures = new JsonObject();
        textures.addProperty("all", CASING_TEX);
        textures.addProperty("overlay_front", overlay);
        textures.addProperty("overlay_front_emissive", overlayEmissive);
        inner.add("textures", textures);

        JsonObject wrapper = new JsonObject();
        wrapper.add("model", inner);
        variants.add(key, wrapper);
    }
}