package gallery;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import io.github.mortuusars.exposure.ExposureClient;
import io.github.mortuusars.exposure.client.export.ImageExporter;
import io.github.mortuusars.exposure.data.export.ExportLook;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicBoolean;
public final class GalleryExport {
 private static String pendingId,title; private static long deadline; private static Object connection;
 private GalleryExport(){}
 public static void start(String id){
  var mc=Minecraft.getInstance(); if(mc.player==null||mc.getConnection()==null)return;
  if(pendingId!=null){message(Lang.c("export_busy"));return;}
  pendingId=id;var detail=Client.details.get(Client.token(id));title=detail==null?"":detail.title();connection=mc.getConnection();deadline=System.currentTimeMillis()+10000;
  message(Lang.c("export_loading"));
 }
 public static void tick(){
  if(pendingId==null)return;var mc=Minecraft.getInstance();
  if(mc.getConnection()!=connection||mc.player==null){pendingId=null;return;}
  Path target=null;
  try{
   var data=ExposureClient.exposureStore().getOrRequest(pendingId).getData();
   if(data.isEmpty()){if(System.currentTimeMillis()>deadline){pendingId=null;message(Lang.c("export_timeout"));}return;}
   var photo=data.get();var tag=photo.getTag();String chosen=title;var detail=Client.details.get(Client.token(pendingId));if(detail!=null)chosen=detail.title();pendingId=null;
   Path dir=mc.gameDirectory.toPath().toAbsolutePath().resolve("screenshots");
   target=ExportNames.reserve(dir,ExportNames.base(tag.unixTimestamp(),chosen,tag.creator()));
   String file=target.getFileName().toString();AtomicBoolean saved=new AtomicBoolean(false);
   new ImageExporter(photo,file.substring(0,file.length()-4)).modify(ExportLook.REGULAR.getModifier()::modify).withFolder(dir.toString()).organizeByWorld(false).setCreationDate(tag.unixTimestamp()).onExport(f->saved.set(true)).export();
   if(!saved.get()||Files.size(target)==0)throw new java.io.IOException("PNG write failed");
   mc.player.displayClientMessage(Lang.c("export_done",file).append(Lang.c("open_folder").withStyle(s->s.withUnderlined(true).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE,dir.toString())))),false);
  }catch(Exception e){pendingId=null;if(target!=null)try{Files.deleteIfExists(target);}catch(Exception ignored){}message(Lang.c("export_error",e.getClass().getSimpleName()));}
 }
 private static void message(Component text){var p=Minecraft.getInstance().player;if(p!=null)p.displayClientMessage(text,false);}
}
