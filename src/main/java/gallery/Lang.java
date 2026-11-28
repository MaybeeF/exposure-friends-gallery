package gallery;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
public final class Lang {
 private Lang(){}
 public static MutableComponent c(String key,Object... args){return Component.translatable("friendsgallery."+key,args);}
 public static String t(String key,Object... args){return c(key,args).getString();}
}
