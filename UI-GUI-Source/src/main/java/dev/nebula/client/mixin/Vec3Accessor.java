package dev.nebula.client.mixin;

import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Vec3.class)
public interface Vec3Accessor {
    @Mutable
    @Accessor("y")
    void nebulaclient$setY(double y);
}
