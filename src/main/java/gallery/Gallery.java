package gallery;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.mortuusars.exposure_catalog.data.server.Catalog;
import io.github.mortuusars.exposure_catalog.network.Packets;
import io.github.mortuusars.exposure_catalog.network.packet.clientbound.OpenCatalogS2CP;
import io.github.mortuusars.exposure.ExposureServer;
import io.github.mortuusars.exposure.world.camera.frame.Frame;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import java.util.*;import java.nio.charset.StandardCharsets;import java.nio.file.*;import java.io.*;
@Mod("friendsgallery")
public final class Gallery {
 private static final Map<ServerPlayer,Long> lastAvatar=new WeakHashMap<>();
 private static final Map<ServerPlayer,Long> lastStats=new WeakHashMap<>();
 private static final Map<ServerPlayer,Long> lastWrite=new WeakHashMap<>();
 public Gallery(){NeoForge.EVENT_BUS.addListener(this::register);}
 private void register(RegisterCommandsEvent e){
  var root=Commands.literal("friendsgallery").requires(s->s.getEntity() instanceof ServerPlayer).executes(c->{Packets.sendToClient(OpenCatalogS2CP.INSTANCE,c.getSource().getPlayerOrException());return 1;});
  for(String action:List.of("like","count","favorite","detail","summary","voters"))root.then(Commands.literal(action).then(Commands.argument("id",StringArgumentType.word()).executes(c->respond(c.getSource().getPlayerOrException(),action,StringArgumentType.getString(c,"id"),""))));
  for(String action:List.of("title","description","comment"))root.then(Commands.literal(action).then(Commands.argument("id",StringArgumentType.word()).then(Commands.argument("text",StringArgumentType.greedyString()).executes(c->respond(c.getSource().getPlayerOrException(),action,StringArgumentType.getString(c,"id"),StringArgumentType.getString(c,"text"))))));
  root.then(Commands.literal("avatar").then(Commands.argument("name",StringArgumentType.word()).executes(c->avatar(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"name")))));
  root.then(Commands.literal("stats").executes(c->stats(c.getSource().getPlayerOrException())));e.getDispatcher().register(root);
 }
 private static int avatar(ServerPlayer p,String name){
  if(!name.matches("[A-Za-z0-9_]{1,16}"))return 0;
  long now=System.currentTimeMillis();if(now-lastAvatar.getOrDefault(p,0L)<350)return 0;lastAvatar.put(p,now);
  var server=p.getServer();UUID uuid=null;var online=server.getPlayerList().getPlayerByName(name);
  if(online!=null)uuid=online.getUUID();
  if(uuid==null)try{var props=new Properties();Path file=path(server,"friendsgallery-avatars.properties");if(Files.exists(file))try(var in=Files.newInputStream(file)){props.load(in);}String saved=props.getProperty(name);if(saved!=null)uuid=UUID.fromString(saved);}catch(Exception ignored){}
  if(uuid==null){outer:for(var frames:ExposureServer.frameHistory().getFrames().values())for(Frame f:frames)if(f.photographer().isPlayer()&&f.photographer().name().equals(name)){uuid=f.photographer().uuid();break outer;}}
  if(uuid!=null)send(p,"[FGA] "+encode(name)+" "+uuid);return 1;
 }
 private static void rememberAvatar(ServerPlayer p){try{Path file=path(p.getServer(),"friendsgallery-avatars.properties");var props=new Properties();if(Files.exists(file))try(var in=Files.newInputStream(file)){props.load(in);}String name=p.getGameProfile().getName(),uuid=p.getUUID().toString();if(uuid.equals(props.getProperty(name)))return;props.setProperty(name,uuid);try(var out=Files.newOutputStream(file)){props.store(out,"Friends Gallery player identities");}}catch(Exception ignored){}}
 public static String encode(String v){return v.isEmpty()?"-":Base64.getUrlEncoder().withoutPadding().encodeToString(v.getBytes(StandardCharsets.UTF_8));}
 public static String decode(String v){return v.equals("-")?"":new String(Base64.getUrlDecoder().decode(v),StandardCharsets.UTF_8);}
 private static Path path(MinecraftServer s,String name){return s.getWorldPath(LevelResource.ROOT).resolve(name);}
 private static PhotoStore meta(MinecraftServer s)throws IOException{return new PhotoStore(path(s,"friendsgallery-meta.properties"));}
 private static void send(ServerPlayer p,String text){p.sendSystemMessage(Component.literal(text));}
 private static Likes likes(ServerPlayer p)throws IOException{return new Likes(path(p.getServer(),"friendsgallery-likes.properties"));}
 private static void stat(ServerPlayer p,String id,Likes l,PhotoStore m){send(p,"[FGS] "+encode(id)+" "+l.count(id)+" "+l.has(id,p.getUUID())+" "+m.favorite(id,p.getUUID()));}
 private static synchronized int stats(ServerPlayer p){try{long now=System.currentTimeMillis();if(now-lastStats.getOrDefault(p,0L)<3000)return 0;lastStats.put(p,now);var l=likes(p);var m=meta(p.getServer());send(p,"[FGRESET]");for(String id:Catalog.getCache().getExposures().keySet())if(l.count(id)>0||m.favorite(id,p.getUUID()))stat(p,id,l,m);send(p,"[FGEND]");return 1;}catch(Exception e){return 0;}}
 private static synchronized int respond(ServerPlayer p,String action,String token,String raw){try{
  if(token.length()>512||raw.length()>2048)return 0;String id=decode(token);var info=Catalog.getCache().getExposures().get(id);if(info==null)return 0;
  var l=likes(p);var m=meta(p.getServer());if(action.equals("voters")){send(p,"[FGVRESET] "+token);for(String voter:new TreeSet<>(l.voterIds(id))){UUID uuid=UUID.fromString(voter);var online=p.getServer().getPlayerList().getPlayer(uuid);String label=online!=null?online.getGameProfile().getName():p.getServer().getProfileCache().get(uuid).map(profile->profile.getName()).orElse(voter);send(p,"[FGV] "+token+" "+encode(label));if(!label.equals(voter))send(p,"[FGA] "+encode(label)+" "+uuid);}return 1;}String text=decode(raw).replaceAll("[\\p{Cntrl}]"," ").strip();String name=p.getGameProfile().getName();
  if(List.of("like","favorite","title","description","comment").contains(action)){long now=System.currentTimeMillis();if(now-lastWrite.getOrDefault(p,0L)<350)return 0;lastWrite.put(p,now);}
  if(action.equals("like")||action.equals("comment"))rememberAvatar(p);
  if(action.equals("like"))l.toggle(id,p.getUUID());
  if(action.equals("favorite")){m.toggleFavorite(id,p.getUUID());m.save();}
  if(action.equals("title")||action.equals("description")){if(!info.tag().creator().equals(name)){p.sendSystemMessage(Lang.c("owner_only"));return 0;}if(text.length()>(action.equals("title")?48:120))return 0;m.put(id,action,text);m.save();}
  if(action.equals("comment")){if(text.isEmpty()||text.length()>80)return 0;if(!m.comment(id,name,text)){p.sendSystemMessage(Lang.c("comment_limit"));return 0;}m.save();}
  stat(p,id,l,m);
  if(!action.equals("count")&&!action.equals("like")&&!action.equals("favorite")){
   if(m.get(id,"position").isEmpty()){outer:for(var frames:ExposureServer.frameHistory().getFrames().values())for(Frame f:frames)if(f.identifier().isId()&&f.identifier().id().equals(id)){record(p.getServer(),f);m=meta(p.getServer());break outer;}}
   send(p,"[FGD] "+token+" "+encode(m.get(id,"title"))+" "+encode(m.get(id,"description"))+" "+encode(m.get(id,"position"))+" "+m.comments(id).size());
   int i=0;if(!action.equals("summary"))for(String comment:m.comments(id))send(p,"[FGC] "+token+" "+(i++)+" "+encode(comment));
  }return 1;
 }catch(Exception e){p.sendSystemMessage(Lang.c("storage_error"));return 0;}}
 public static synchronized void record(MinecraftServer server,Frame frame){try{if(!frame.identifier().isId())return;var pos=frame.extraData().get(Frame.POSITION);if(pos.isEmpty())return;var v=pos.get();String id=frame.identifier().id();var m=meta(server);m.put(id,"position",String.format(Locale.ROOT,"%.1f, %.1f, %.1f (%s)",v.x,v.y,v.z,frame.extraData().get(Frame.DIMENSION).map(Object::toString).orElse("?")));m.save();}catch(Exception ignored){}}
 public static void notifyPhoto(ServerPlayer p,String id){for(ServerPlayer other:p.getServer().getPlayerList().getPlayers())if(other!=p)send(other,"[FGNEW] "+encode(p.getGameProfile().getName()));}
}
