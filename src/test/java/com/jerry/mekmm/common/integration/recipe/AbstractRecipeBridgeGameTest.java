package com.jerry.mekmm.common.integration.recipe;

import com.jerry.mekmm.Mekmm;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** 验证各配方桥独立选择派生 ID 的命名空间，并保留完整的源配方路径。 */
@GameTestHolder(Mekmm.MOD_ID)
@PrefixGameTestTemplate(false)
public class AbstractRecipeBridgeGameTest {

    @GameTest(template = "empty_factory_test")
    public static void derivedIdsUseEachBridgeNamespace(GameTestHelper helper) {
        var source = ResourceLocation.fromNamespaceAndPath("ae2", "inscriber/logic_processor");
        var defaultBridge = new AbstractRecipeBridge() {};
        var customBridge = new AbstractRecipeBridge("addon") {};
        String path = "compat/ae2/inscriber/logic_processor";
        helper.assertTrue(customBridge.derivedId(source).equals(ResourceLocation.fromNamespaceAndPath("addon", path)), "Incorrect custom recipe ID");
        helper.assertTrue(defaultBridge.derivedId(source).equals(Mekmm.rl(path)), "Custom bridge changed the default recipe ID");
        helper.succeed();
    }
}
