package gallery.mixin;
import gallery.Gallery;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.exposure.world.entity.CameraHolder;
import io.github.mortuusars.exposure.world.camera.frame.Frame;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=CameraItem.class,remap=false)
public abstract class FrameMixin {
 @Inject(method="onFrameAdded",at=@At("TAIL")) private void fg$frame(CameraHolder holder,ServerLevel level,ItemStack stack,Frame frame,List<BlockPos> positions,List<LivingEntity> entities,CallbackInfo ci){Gallery.record(level.getServer(),frame);}
}
