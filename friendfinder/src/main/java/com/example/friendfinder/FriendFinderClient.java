package com.example.friendfinder;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class FriendFinderClient implements ClientModInitializer {
    private static FriendConfig config;
    private static boolean enabled = true;
    private static KeyMapping toggleKey, reloadKey;

    @Override
    public void onInitializeClient() {
        config = FriendConfig.load();
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("friendfinder", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.friendfinder.toggle", InputConstants.Type.KEYSYM, InputConstants.KEY_G, cat));
        reloadKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.friendfinder.reload", InputConstants.Type.KEYSYM, InputConstants.KEY_H, cat));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
                msg(mc, "Friend Finder: " + (enabled ? "ON" : "OFF"));
            }
            while (reloadKey.consumeClick()) {
                config = FriendConfig.load();
                msg(mc, "Friend list reloaded (" + config.lower.size() + " friends)");
            }
        });

        // NOTE: the world-render hook/context API changed in 1.21.9+. If this doesn't compile,
        // check the Fabric API changelog for the current WorldRenderEvents signature.
        WorldRenderEvents.END_MAIN.register(ctx -> {
            Minecraft mc = Minecraft.getInstance();
            if (!enabled || mc.player == null || mc.level == null || config.lower.isEmpty()) return;

            var camera = mc.gameRenderer.getMainCamera();
            Vec3 camPos = camera.getPosition();
            float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            Vector3f look = camera.getLookVector();
            Vec3 start = new Vec3(look.x, look.y, look.z).scale(0.3);

            PoseStack.Pose pose = ctx.matrices().last();
            VertexConsumer vc = ctx.consumers().getBuffer(RenderType.lines());

            for (Player other : mc.level.players()) {
                if (other == mc.player) continue;
                if (!config.isFriend(other.getGameProfile().name())) continue;
                if (config.maxDistance > 0 && other.distanceTo(mc.player) > config.maxDistance) continue;
                Vec3 end = other.getPosition(pt).add(0, other.getBbHeight() / 2.0, 0).subtract(camPos);
                Vec3 d = end.subtract(start).normalize();
                vc.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
                  .setColor(config.r, config.g, config.b, 1f)
                  .setNormal(pose, (float) d.x, (float) d.y, (float) d.z)
                  .setLineWidth(config.lineWidth);
                vc.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
                  .setColor(config.r, config.g, config.b, 1f)
                  .setNormal(pose, (float) d.x, (float) d.y, (float) d.z)
                  .setLineWidth(config.lineWidth);
            }
        });
    }

    private static void msg(Minecraft mc, String s) {
        if (mc.player != null) mc.player.displayClientMessage(Component.literal(s), true);
    }
}
