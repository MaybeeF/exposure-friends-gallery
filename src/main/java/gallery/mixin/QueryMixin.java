package gallery.mixin;
import io.github.mortuusars.exposure_catalog.network.packet.serverbound.QueryExposuresC2SP;
import io.github.mortuusars.exposure_catalog.data.server.Catalog;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.*;
@Mixin(value=QueryExposuresC2SP.class,remap=false)
public abstract class QueryMixin {
 @Unique private static final Map<ServerPlayer,Long> friendsgallery$last=new WeakHashMap<>();
 @Inject(method="handle",at=@At("HEAD"),cancellable=true)
 private void friendsgallery$query(PacketFlow flow,Player player,CallbackInfoReturnable<Boolean> ci){
  if(!(player instanceof ServerPlayer p))return;
  if(p.hasPermissions(3))return;
  long now=System.nanoTime(); synchronized(friendsgallery$last){Long last=friendsgallery$last.get(p);if(last==null||now-last>=500_000_000L){friendsgallery$last.put(p,now);Catalog.queryExposures(p,false);}}
  ci.setReturnValue(true);
 }
}
