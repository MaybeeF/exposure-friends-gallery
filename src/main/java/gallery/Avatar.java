package gallery;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

/** Client-only skin resolution. All Minecraft texture operations run on the client thread. */
public final class Avatar {
 private static final Map<String,ResourceLocation> textures=new HashMap<>();
 private static final Map<String,Long> requested=new HashMap<>();
 private static final Map<String,UUID> identities=new HashMap<>();
 private static final Set<String> loading=new HashSet<>();
 private static final Set<String> queue=new LinkedHashSet<>();
 private static final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"Friends Gallery skins");t.setDaemon(true);return t;});
 private static long nextRequest;private static int generation;private static boolean busy;
 private static final Properties disk=new Properties();private static boolean initialized;
 private static Path path(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/friendsgallery-skins.properties");}
 private static void init(){if(initialized)return;initialized=true;try(var in=Files.newInputStream(path())){disk.load(in);}catch(Exception ignored){}}
 private static boolean valid(String name){return name!=null&&name.matches("[A-Za-z0-9_]{1,16}");}
 public static void reset(){generation++;textures.clear();requested.clear();identities.clear();loading.clear();queue.clear();busy=false;nextRequest=0;}
 private static void remember(GameProfile p){var props=p.getProperties().get("textures");if(props.isEmpty())return;Property prop=props.iterator().next();String key=p.getId().toString();if(prop.value().equals(disk.getProperty(key+".value")))return;disk.setProperty(key+".value",prop.value());if(prop.signature()!=null)disk.setProperty(key+".signature",prop.signature());else disk.remove(key+".signature");try{Files.createDirectories(path().getParent());try(var out=Files.newOutputStream(path())){disk.store(out,"Minecraft skin profiles");}}catch(Exception ignored){}}
 public static void identity(String name,UUID uuid){if(!valid(name))return;UUID old=identities.put(name,uuid);if(old!=null&&!old.equals(uuid))textures.remove(name);queue.remove(name);}
 public static void tick(){var mc=Minecraft.getInstance();if(mc.getConnection()==null||queue.isEmpty()||System.currentTimeMillis()<nextRequest)return;String name=queue.iterator().next();queue.remove(name);nextRequest=System.currentTimeMillis()+500;Client.command("friendsgallery avatar "+name);}
 public static void draw(GuiGraphics g,String name,int x,int y,int size){if(!valid(name)){try{PlayerFaceRenderer.draw(g,DefaultPlayerSkin.get(UUID.fromString(name)).texture(),x,y,size);}catch(Exception ignored){}return;}init();var mc=Minecraft.getInstance();var connection=mc.getConnection();var pi=connection==null?null:connection.getPlayerInfo(name);if(pi!=null){var p=pi.getProfile();identity(name,p.getId());remember(p);textures.put(name,pi.getSkin().texture());PlayerFaceRenderer.draw(g,pi.getSkin().texture(),x,y,size);return;}
  UUID uuid=identities.get(name);long now=System.currentTimeMillis();if(uuid==null&&connection!=null&&now-requested.getOrDefault(name,0L)>30000){requested.put(name,now);if(queue.size()<256)queue.add(name);}
  if(uuid!=null&&!textures.containsKey(name)&&!loading.contains(name)&&!busy&&now-requested.getOrDefault(name+"/skin",0L)>60000){requested.put(name+"/skin",now);loading.add(name);busy=true;int gen=generation;GameProfile profile=new GameProfile(uuid,name);String value=disk.getProperty(uuid+".value");if(value!=null){String sig=disk.getProperty(uuid+".signature");profile.getProperties().put("textures",sig==null?new Property("textures",value):new Property("textures",value,sig));load(name,profile,gen);}else worker.execute(()->{GameProfile resolved=profile;try{var result=mc.getMinecraftSessionService().fetchProfile(uuid,true);if(result!=null)resolved=result.profile();}catch(Exception ignored){}GameProfile finalProfile=resolved;mc.execute(()->{if(gen!=generation)return;remember(finalProfile);load(name,finalProfile,gen);});});}
  ResourceLocation texture=textures.get(name);if(texture==null)texture=DefaultPlayerSkin.get(uuid==null?UUID.nameUUIDFromBytes(("OfflinePlayer:"+name).getBytes(java.nio.charset.StandardCharsets.UTF_8)):uuid).texture();PlayerFaceRenderer.draw(g,texture,x,y,size);
 }
 private static void load(String name,GameProfile p,int gen){Minecraft mc=Minecraft.getInstance();try{mc.getSkinManager().getOrLoad(p).whenComplete((skin,error)->mc.execute(()->{if(gen!=generation)return;loading.remove(name);busy=false;if(error==null&&skin!=null)textures.put(name,skin.texture());}));}catch(Exception e){loading.remove(name);busy=false;}}
}
