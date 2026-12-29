package begula;

import begula.mixin.ClientAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public class Begula implements ClientModInitializer {
    public static final Module OUTLINE = new Module("Block Outline", true);
    public static final Module HIT = new Module("Hit Effect", true);
    public static final Module DEATH = new Module("Death Effect", true);
    public static final Module TOTEM = new Module("Totem Effect", true);
    public static final Module PLACE = new Module("Fast Place / Use", false);
    public static final Module[] ALL = {OUTLINE, HIT, DEATH, TOTEM, PLACE};
    private static final DustParticleEffect PINK = new DustParticleEffect(0xFF8FC7, 0.6f);
    private int ticks;

    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.begula.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
            if (mc.world == null || mc.player == null || mc.isPaused()) return;
            ticks++;
            if (PLACE.on) ((ClientAccessor) mc).begula$setCooldown(0);
            if (OUTLINE.on && ticks % 4 == 0) outline(mc);
            if (DEATH.on) {
                for (Entity e : mc.world.getEntities()) {
                    if (e instanceof LivingEntity l && l.deathTime == 1) burst(e, 60, 0.3);
                }
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && HIT.on) burst(entity, 15, 0.2);
            return ActionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.of("begula", "hud"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            ctx.drawTextWithShadow(mc.textRenderer, "Begula Visuals", 6, 6, 0xFFFF69B4);
            int y = 18;
            for (Module m : ALL) {
                if (!m.on) continue;
                ctx.drawTextWithShadow(mc.textRenderer, m.name, 6, y, 0xFFFFC1DC);
                y += 10;
            }
        });
    }

    public static void burst(Entity e, int count, double speed) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        var r = mc.world.random;
        for (int i = 0; i < count; i++) {
            mc.world.addParticleClient(i % 3 == 0 ? ParticleTypes.HEART : PINK,
                    e.getParticleX(0.8), e.getRandomBodyY(), e.getParticleZ(0.8),
                    r.nextGaussian() * speed, r.nextGaussian() * speed, r.nextGaussian() * speed);
        }
    }

    private static void outline(MinecraftClient mc) {
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos p = hit.getBlockPos();
        for (int i = 0; i <= 4; i++) {
            double t = i / 4.0;
            for (int a = 0; a <= 1; a++) {
                for (int b = 0; b <= 1; b++) {
                    mc.world.addParticleClient(PINK, p.getX() + t, p.getY() + a, p.getZ() + b, 0, 0, 0);
                    mc.world.addParticleClient(PINK, p.getX() + a, p.getY() + t, p.getZ() + b, 0, 0, 0);
                    mc.world.addParticleClient(PINK, p.getX() + a, p.getY() + b, p.getZ() + t, 0, 0, 0);
                }
            }
        }
    }
}
