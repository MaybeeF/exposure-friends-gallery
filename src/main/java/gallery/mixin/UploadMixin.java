package gallery.mixin;
import gallery.Gallery;
import io.github.mortuusars.exposure.world.level.storage.ExposureRepository;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ExposureRepository.class,remap=false)
public abstract class UploadMixin {
 @Inject(method="onExposureReceived",at=@At("TAIL")) private void fg$notify(ServerPlayer player,String id,CallbackInfo ci){Gallery.notifyPhoto(player,id);}
}
