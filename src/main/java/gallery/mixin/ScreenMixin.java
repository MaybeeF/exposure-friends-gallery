package gallery.mixin;
import gallery.Client;
import gallery.Avatar;
import gallery.Lang;
import gallery.DetailScreen;
import io.github.mortuusars.exposure_catalog.client.gui.screen.*;
import io.github.mortuusars.exposure_catalog.client.gui.Mode;
import io.github.mortuusars.exposure_catalog.data.client.CatalogClient;
import io.github.mortuusars.exposure.client.task.ExportExposuresTask;
import io.github.mortuusars.exposure.data.export.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.*;
import org.lwjgl.glfw.GLFW;
@Mixin(value=CatalogScreen.class,remap=false)
public abstract class ScreenMixin extends Screen {
 protected ScreenMixin(){super(Component.empty());}
 @Shadow protected Button deleteButton;
 @Shadow protected List<Thumbnail> thumbnails;
 @Shadow protected ArrayList<String> filteredItems;
 @Shadow protected EditBox searchBox;
 @Shadow protected Mode mode;
 @Shadow protected int topPos;
 @Shadow protected abstract void refreshSearchResults();
 @Unique private String friendsgallery$hovered;
 @Unique private String fg$creator="";
 @Unique private boolean fg$favorites=false;
 @Unique private int fg$sort=0,fg$revision=-1;
 @Unique private Button fg$sortButton,fg$creatorButton,fg$favButton,fg$notifyButton;
 @Inject(method="init",at=@At("TAIL")) private void fg$init(CallbackInfo ci){int w=Math.min(100,(width-12)/4),x=(width-w*4)/2,y=Math.max(0,topPos-22);
  fg$sortButton=addRenderableWidget(Button.builder(Component.literal(fg$sortLabel()),b->{fg$sort=(fg$sort+1)%3;b.setMessage(Component.literal(fg$sortLabel()));refreshSearchResults();}).bounds(x,y,w-2,20).build());
  fg$creatorButton=addRenderableWidget(Button.builder(Component.literal(fg$creator.isEmpty()?fg$creatorLabel():""),b->{var names=new TreeSet<String>();for(var info:CatalogClient.getExposures().values())if(!info.tag().creator().isEmpty())names.add(info.tag().creator());var list=new ArrayList<String>();list.add("");list.addAll(names);fg$creator=list.get((list.indexOf(fg$creator)+1)%list.size());b.setMessage(Component.literal(fg$creator.isEmpty()?fg$creatorLabel():""));refreshSearchResults();}).bounds(x+w,y,w-2,20).build());
  fg$favButton=addRenderableWidget(Button.builder(Component.literal(fg$favorites?"★ "+Lang.t("favorites"):Lang.t("all_photos")),b->{fg$favorites=!fg$favorites;b.setMessage(Component.literal(fg$favorites?"★ "+Lang.t("favorites"):Lang.t("all_photos")));refreshSearchResults();}).bounds(x+2*w,y,w-2,20).build());
  fg$notifyButton=addRenderableWidget(Button.builder(Component.literal(Client.notifications?Lang.t("notify_on"):Lang.t("notify_off")),b->{Client.notifications=!Client.notifications;Client.savePrefs();b.setMessage(Component.literal(Client.notifications?Lang.t("notify_on"):Lang.t("notify_off")));}).bounds(x+3*w,y,w-2,20).build());
  if(topPos<22){fg$sortButton.visible=false;fg$creatorButton.visible=false;fg$favButton.visible=false;fg$notifyButton.visible=false;}
 }
 @Unique private String fg$sortLabel(){return switch(fg$sort){case 1->Lang.t("oldest");case 2->Lang.t("popular");default->Lang.t("newest");};}
 @Unique private String fg$creatorLabel(){return fg$creator.isEmpty()?Lang.t("all_creators"):fg$creator;}
 @Inject(method="filterSearchResults",at=@At("RETURN")) private void fg$filter(Collection<String> items,String[] terms,Mode mode,CallbackInfo ci){if(mode!=Mode.EXPOSURES)return;
  var map=CatalogClient.getExposures();filteredItems.removeIf(id->!map.containsKey(id)||(!fg$creator.isEmpty()&&!fg$creator.equals(map.get(id).tag().creator()))||(fg$favorites&&!Client.stat(id).favorite()));
  Comparator<String> date=Comparator.comparingLong(id->map.get(id).tag().unixTimestamp());Comparator<String> order=fg$sort==1?date:date.reversed();if(fg$sort==2)order=Comparator.<String>comparingInt(id->Client.stat(id).count()).reversed().thenComparing(date.reversed());filteredItems.sort(order.thenComparing(Comparator.naturalOrder()));}
 @Inject(method="updateButtons",at=@At("TAIL")) private void friendsgallery$hide(CallbackInfo ci){if(deleteButton!=null){deleteButton.active=false;deleteButton.visible=false;}}
 @Inject(method={"deleteExposures","deleteExposuresNoConfirm"},at=@At("HEAD"),cancellable=true) private void friendsgallery$noDelete(CallbackInfo ci){ci.cancel();}
 @Inject(method="render",at=@At("HEAD")) private void friendsgallery$reset(net.minecraft.client.gui.GuiGraphics g,int x,int y,float delta,CallbackInfo ci){friendsgallery$hovered=null;if(fg$revision!=Client.revision){fg$revision=Client.revision;if(fg$sort==2||fg$favorites)refreshSearchResults();}}
 @Inject(method="getThumbnailTooltipLines",at=@At("RETURN"),cancellable=true) private void friendsgallery$tooltip(Thumbnail t,CallbackInfoReturnable<List<Component>> ci){
  String id=t.identifier().toValueString();var info=CatalogClient.getExposures().get(id);if(info==null)return;
  friendsgallery$hovered=id;Client.hover(id);List<Component> lines=new ArrayList<>(ci.getReturnValue());
  if(!Client.dates){lines.removeIf(c->c.getString().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));if(!lines.isEmpty()&&lines.getFirst().getString().equals(id))lines.removeFirst();}
  var s=Client.stat(id);var d=Client.details.get(Client.token(id));if(d!=null&&!d.title().isEmpty())lines.add(Component.literal(d.title()));lines.add(Component.literal(Lang.t("photographer")+": "+info.tag().creator()));if(d!=null)lines.add(Component.literal("XYZ: "+(d.position().isEmpty()?Lang.t("unknown"):d.position())));lines.add(Component.literal((s.liked()?"♥ ":"♡ ")+s.count()+" "+Client.hint(Client.LIKE)+" "+Lang.t("like")+" / "+(s.favorite()?"★":"☆")+" "+Client.hint(Client.FAVORITE)+" "+Lang.t("favorites")));lines.add(Component.literal(Client.hint(Client.DETAIL)+" "+Lang.t("details")+" / "+Client.hint(Client.EXPORT)+" PNG"));lines.add(Component.literal(Client.hint(Client.DATES)+" "+Lang.t("dates")+": "+(Client.dates?Lang.t("on"):Lang.t("off"))));lines.add(Component.literal(Client.hint(Client.SORT)+" "+fg$sortLabel()+" / "+Client.hint(Client.CREATOR)+" "+fg$creatorLabel()+" / "+Client.hint(Client.FILTER)+" "+(fg$favorites?Lang.t("favorites"):Lang.t("all_photos"))));lines.add(Component.literal(Client.hint(Client.NOTIFY)+" "+(Client.notifications?Lang.t("notify_on"):Lang.t("notify_off"))));ci.setReturnValue(lines);
 }
 @Inject(method="renderThumbnailsGrid",at=@At("TAIL")) private void fg$likes(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float delta,CallbackInfo ci){
  if(mode!=Mode.EXPOSURES)return;
  for(Thumbnail t:thumbnails){String id=t.identifier().toValueString();var a=t.area();var stat=Client.stat(id);String label="♥ "+(Client.statsReady||Client.stats.containsKey(Client.token(id))?Integer.toString(stat.count()):"…");int w=font.width(label)+4;int x=a.getX()+a.getWidth()-w-1,y=a.getY()+a.getHeight()-11;
   var info=CatalogClient.getExposures().get(id);if(info!=null){int ax=a.getX()+2,ay=a.getY()+2;g.fill(ax-1,ay-1,ax+9,ay+9,0xB0000000);Avatar.draw(g,info.tag().creator(),ax,ay,8);}
   g.fill(x,y,x+w,y+10,0xC0000000);g.drawString(font,label,x+2,y+1,stat.liked()?0xFFFF697C:0xFFFFFFFF,false);
  }
 }
 @Inject(method="render",at=@At("TAIL")) private void fg$avatarButton(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float delta,CallbackInfo ci){if(fg$creatorButton!=null&&fg$creatorButton.visible&&!fg$creator.isEmpty()){String label=font.plainSubstrByWidth(fg$creator,Math.max(1,fg$creatorButton.getWidth()-22));int group=16+font.width(label),x=fg$creatorButton.getX()+Math.max(3,(fg$creatorButton.getWidth()-group)/2),y=fg$creatorButton.getY()+4;Avatar.draw(g,fg$creator,x,y,12);g.drawString(font,label,x+16,y+2,0xffffffff,true);}}
 @Unique private boolean fg$handleShortcut(java.util.function.Predicate<net.minecraft.client.KeyMapping> matches,String hovered){
  if(matches.test(Client.DATES)){Client.dates=!Client.dates;Client.savePrefs();return true;}
  if(matches.test(Client.SORT)&&fg$sortButton!=null){fg$sortButton.onPress();return true;}
  if(matches.test(Client.CREATOR)&&fg$creatorButton!=null){fg$creatorButton.onPress();return true;}
  if(matches.test(Client.FILTER)&&fg$favButton!=null){fg$favButton.onPress();return true;}
  if(matches.test(Client.NOTIFY)&&fg$notifyButton!=null){fg$notifyButton.onPress();return true;}
  if(hovered==null||mode!=Mode.EXPOSURES)return false;
  if(matches.test(Client.LIKE))Client.command("friendsgallery like "+Client.token(hovered));
  else if(matches.test(Client.FAVORITE))Client.command("friendsgallery favorite "+Client.token(hovered));
  else if(matches.test(Client.DETAIL))Minecraft.getInstance().setScreen(new DetailScreen((Screen)(Object)this,hovered,filteredItems));
  else if(matches.test(Client.EXPORT))gallery.GalleryExport.start(hovered);
  else return false;return true;
 }
 @Inject(method="openPhotographView",at=@At("HEAD"),cancellable=true) private void fg$view(int index,CallbackInfo ci){if(mode==Mode.EXPOSURES&&index>=0&&index<filteredItems.size()){Minecraft.getInstance().setScreen(new DetailScreen((Screen)(Object)this,filteredItems.get(index),filteredItems));ci.cancel();}}
 @Inject(method="keyPressed",at=@At("HEAD"),cancellable=true) private void friendsgallery$keys(int key,int scan,int modifiers,CallbackInfoReturnable<Boolean> ci){
  if(searchBox!=null&&searchBox.isFocused())return;
  if(fg$handleShortcut(m->m.matches(key,scan),friendsgallery$hovered))ci.setReturnValue(true);
 }
 @Inject(method="mouseClicked",at=@At("HEAD"),cancellable=true) private void fg$mouse(double x,double y,int button,CallbackInfoReturnable<Boolean> ci){
  // Preserve ordinary text-field and widget clicks unless a shortcut targets a photo.
  String id=null;for(Thumbnail t:thumbnails)if(t.isMouseOver(x,y)){id=t.identifier().toValueString();break;}
  if(id==null)return;
  if(fg$handleShortcut(m->m.matchesMouse(button),id))ci.setReturnValue(true);
 }
}
