package gallery;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
import io.github.mortuusars.exposure_catalog.client.gui.screen.CatalogScreen;
import java.util.*;import java.nio.charset.StandardCharsets;import java.nio.file.*;import org.lwjgl.glfw.GLFW;
@EventBusSubscriber(modid="friendsgallery",value=Dist.CLIENT)
public final class Client {
 // Gallery shortcuts are active only inside the catalog, not during gameplay.
 private static final IKeyConflictContext GALLERY_CONTEXT=new IKeyConflictContext(){
  public boolean isActive(){return Minecraft.getInstance().screen instanceof CatalogScreen||Minecraft.getInstance().screen instanceof DetailScreen;}
  public boolean conflicts(IKeyConflictContext other){return other==this||other==KeyConflictContext.UNIVERSAL||other==KeyConflictContext.GUI;}
 };
 private static KeyMapping mapping(String name,int key){return new KeyMapping("key.friendsgallery."+name,GALLERY_CONTEXT,InputConstants.Type.KEYSYM,key,"key.categories.friendsgallery");}
 public static final KeyMapping OPEN=new KeyMapping("key.friendsgallery.open",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_P,"key.categories.friendsgallery");
 public static final KeyMapping LIKE=mapping("like",GLFW.GLFW_KEY_SPACE);
 public static final KeyMapping FAVORITE=mapping("favorite",GLFW.GLFW_KEY_F);
 public static final KeyMapping DETAIL=mapping("detail",GLFW.GLFW_KEY_ENTER);
 public static final KeyMapping EXPORT=new KeyMapping("key.friendsgallery.export",GALLERY_CONTEXT,InputConstants.Type.MOUSE,GLFW.GLFW_MOUSE_BUTTON_MIDDLE,"key.categories.friendsgallery");
 public static final KeyMapping DATES=mapping("dates",GLFW.GLFW_KEY_T);
 public static final KeyMapping SORT=mapping("sort",GLFW.GLFW_KEY_1);
 public static final KeyMapping CREATOR=mapping("creator",GLFW.GLFW_KEY_2);
 public static final KeyMapping FILTER=mapping("filter",GLFW.GLFW_KEY_3);
 public static final KeyMapping NOTIFY=mapping("notify",GLFW.GLFW_KEY_4);
 public static String key(KeyMapping mapping){return mapping.getTranslatedKeyMessage().getString();}
 public static String hint(KeyMapping mapping){return "["+key(mapping)+"]";}
 public static boolean dates=true,notifications=true,light=false; public static int revision=0;
 public record Stat(int count,boolean liked,boolean favorite){}
 public static final Map<String,Stat> stats=new HashMap<>();private static final Map<String,Stat> pending=new HashMap<>();private static boolean receiving=false;
 public record Detail(String title,String description,String position,int total,Map<Integer,String> comments){}
 public static final Map<String,Detail> details=new HashMap<>(); public static final Map<String,List<String>> voters=new HashMap<>();
 private static String hovered="";private static long last=0,lastStats=0;private static Object connection;
 public static String token(String id){return Base64.getUrlEncoder().withoutPadding().encodeToString(id.getBytes(StandardCharsets.UTF_8));}
 public static String text(String value){return value.isEmpty()?"-":token(value);}
 private static String decode(String value){return value.equals("-")?"":new String(Base64.getUrlDecoder().decode(value),StandardCharsets.UTF_8);}
 public static boolean statsReady=false;
 public static Stat stat(String id){return stats.getOrDefault(token(id),new Stat(0,false,false));}
 public static void command(String cmd){var c=Minecraft.getInstance().getConnection();if(c!=null&&cmd.length()<=256)c.sendCommand(cmd);else if(cmd.length()>256&&Minecraft.getInstance().player!=null)Minecraft.getInstance().player.displayClientMessage(Lang.c("too_long"),false);}
 public static void hover(String id){long now=System.currentTimeMillis();if(!id.equals(hovered)||now-last>4000){hovered=id;last=now;command("friendsgallery summary "+token(id));}}
 public static void refresh(){lastStats=System.currentTimeMillis();command("friendsgallery stats");}
 private static Path prefs(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/friendsgallery-client.properties");}
 public static void savePrefs(){try{var p=new Properties();p.setProperty("light",Boolean.toString(light));p.setProperty("dates",Boolean.toString(dates));p.setProperty("notifications",Boolean.toString(notifications));Files.createDirectories(prefs().getParent());try(var out=Files.newOutputStream(prefs())){p.store(out,"Friends Gallery");}}catch(Exception ignored){}}
 private static void loadPrefs(){try(var in=Files.newInputStream(prefs())){var p=new Properties();p.load(in);light=Boolean.parseBoolean(p.getProperty("light","false"));dates=Boolean.parseBoolean(p.getProperty("dates","true"));notifications=Boolean.parseBoolean(p.getProperty("notifications","true"));}catch(Exception ignored){}}
 @SubscribeEvent public static void tick(ClientTickEvent.Post event){var mc=Minecraft.getInstance();if(connection!=mc.getConnection()){connection=mc.getConnection();Avatar.reset();stats.clear();pending.clear();details.clear();voters.clear();receiving=false;statsReady=false;hovered="";lastStats=0;loadPrefs();}
 GalleryExport.tick();Avatar.tick();
 while(OPEN.consumeClick())if(mc.screen==null){hovered="";command("friendsgallery");}
 if((mc.screen instanceof CatalogScreen||mc.screen instanceof DetailScreen)&&System.currentTimeMillis()-lastStats>8000)refresh();}
 @SubscribeEvent public static void chat(ClientChatReceivedEvent.System event){String[] a=event.getMessage().getString().split(" ");try{
  switch(a[0]){
   case "[FGA]"->{if(a.length!=3)return;Avatar.identity(decode(a[1]),UUID.fromString(a[2]));}
   case "[FGRESET]"->{pending.clear();receiving=true;}
   case "[FGEND]"->{if(receiving){statsReady=true;if(!stats.equals(pending)){stats.clear();stats.putAll(pending);revision++;}receiving=false;}}
   case "[FGS]"->{if(a.length!=5)return;var s=new Stat(Integer.parseInt(a[2]),Boolean.parseBoolean(a[3]),Boolean.parseBoolean(a[4]));if(receiving)pending.put(a[1],s);else if(s.count()==0&&!s.favorite()){if(stats.remove(a[1])!=null)revision++;}else if(!s.equals(stats.put(a[1],s)))revision++;}
   case "[FGD]"->{if(a.length!=6)return;details.put(a[1],new Detail(decode(a[2]),decode(a[3]),decode(a[4]),Integer.parseInt(a[5]),new TreeMap<>()));}
   case "[FGC]"->{if(a.length!=4)return;var d=details.get(a[1]);if(d!=null)d.comments().put(Integer.parseInt(a[2]),decode(a[3]));}
   case "[FGVRESET]"->{if(a.length!=2)return;voters.put(a[1],new ArrayList<>());}
   case "[FGV]"->{if(a.length!=3)return;voters.computeIfAbsent(a[1],k->new ArrayList<>()).add(decode(a[2]));}
   case "[FGNEW]"->{if(a.length!=2)return;if(notifications&&Minecraft.getInstance().player!=null)Minecraft.getInstance().player.displayClientMessage(Lang.c("new_photo",decode(a[1]),hint(OPEN)),false);}
   default->{return;}
  }event.setCanceled(true);
 }catch(Exception ignored){}}
 @EventBusSubscriber(modid="friendsgallery",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
 public static class ModEvents {@SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(OPEN);e.register(LIKE);e.register(FAVORITE);e.register(DETAIL);e.register(EXPORT);e.register(DATES);e.register(SORT);e.register(CREATOR);e.register(FILTER);e.register(NOTIFY);}}
}
