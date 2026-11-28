package hb;

import com.mojang.brigadier.arguments.FloatArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

public class HbClient implements ClientModInitializer {
    public static volatile float margin = 0.3F;

    private static final float STEP = 0.1F;
    private static final float MIN = -0.3F;
    private static final float MAX = 5.0F;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("hitbox")
                .executes(ctx -> show(ctx.getSource()))
                .then(ClientCommandManager.literal("up")
                    .executes(ctx -> set(ctx.getSource(), margin + STEP)))
                .then(ClientCommandManager.literal("down")
                    .executes(ctx -> set(ctx.getSource(), margin - STEP)))
                .then(ClientCommandManager.literal("set")
                    .then(ClientCommandManager.argument("size", FloatArgumentType.floatArg(MIN, MAX))
                        .executes(ctx -> set(ctx.getSource(), FloatArgumentType.getFloat(ctx, "size")))))
            )
        );
    }

    private static int set(FabricClientCommandSource src, float value) {
        float v = Math.max(MIN, Math.min(MAX, value));
        margin = Math.round(v * 10f) / 10f;
        return show(src);
    }

    private static int show(FabricClientCommandSource src) {
        src.sendFeedback(Text.literal("Hitbox extra size: " + margin + " blocks"));
        return 1;
    }
}
