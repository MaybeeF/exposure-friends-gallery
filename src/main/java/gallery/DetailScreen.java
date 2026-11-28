package gallery;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import io.github.mortuusars.exposure.ExposureClient;
import io.github.mortuusars.exposure.client.render.image.RenderCoordinates;
import io.github.mortuusars.exposure.util.color.Color;
import io.github.mortuusars.exposure_catalog.data.client.CatalogClient;
import java.util.*;
import org.lwjgl.glfw.GLFW;
public final class DetailScreen extends Screen {
 private final Screen parent; private final List<String> ids; private int index; private String id,token;
 private EditBox titleBox,descBox,commentBox; private Button like,favorite,postButton; private int scroll,px,pw,photoX,photoY,photoSize,bodyTop,bodyBottom,panelY;
 private boolean owner,editing,hidden,light,loaded; private long last,lastClick; private int contentHeight;private float imageX,imageY,imageW,imageH;
 public DetailScreen(Screen parent,String id,List<String> ids){super(Lang.c("details"));this.parent=parent;this.ids=new ArrayList<>(ids);if(!this.ids.contains(id))this.ids.add(id);index=this.ids.indexOf(id);this.id=id;token=Client.token(id);light=Client.light;}
 private Button button(String label,String tip,int x,int y,int w,Runnable r){var b=addRenderableWidget(Button.builder(Component.literal(label),a->r.run()).bounds(x,y,Math.max(1,w),20).build());if(!tip.isEmpty())b.setTooltip(Tooltip.create(Lang.c(tip)));return b;}
 private void rebuild(){clearWidgets();setFocused(null);init();}
 private void navigate(int delta){index=Math.floorMod(index+delta,ids.size());id=ids.get(index);token=Client.token(id);scroll=0;editing=false;lastClick=0;rebuild();}
 @Override protected void init(){
  contentHeight=0;titleBox=null;descBox=null;commentBox=null;like=null;favorite=null;loaded=false;
  var info=CatalogClient.getExposures().get(id);owner=info!=null&&minecraft.player!=null&&info.tag().creator().equals(minecraft.player.getGameProfile().getName());
  int panel=Math.min(260,Math.max(115,width*34/100));int photoArea=hidden?width:width-panel-8;
  photoSize=Math.max(1,Math.min(photoArea-16,height-54));photoX=Math.max(0,hidden?(width-photoSize)/2:(width-photoSize-panel-8)/2);photoY=24+Math.max(0,(height-54-photoSize)/2);
  px=photoX+photoSize+8;pw=panel;
  int iw=info==null?1:Math.max(1,info.width()),ih=info==null?1:Math.max(1,info.height());panelY=photoY+Math.max(0,(photoSize-Math.round(photoSize*Math.min(1f,(float)ih/iw)))/2);
  bodyTop=panelY+(editing?140:60);bodyBottom=Math.max(bodyTop,height-30);
  button("‹","back",4,height-24,22,()->navigate(-1));button("›","",30,height-24,22,()->navigate(1));
  button(hidden?"+":"−","panel",Math.max(56,photoX+photoSize-48),4,24,()->{hidden=!hidden;rebuild();});
  button("×","back",Math.max(82,photoX+photoSize-24),4,22,this::onClose);
  if(!hidden){
   button(light?"☾":"☀","theme",px+pw-24,panelY+4,22,()->{light=!light;Client.light=light;Client.savePrefs();rebuild();});
   if(owner)button("✎","edit",px+pw-50,panelY+4,22,()->{editing=!editing;scroll=0;rebuild();});
   if(editing&&owner){int ew=pw-54;titleBox=new EditBox(font,px+5,panelY+43,ew,18,Lang.c("title"));titleBox.setMaxLength(48);addRenderableWidget(titleBox);button("✓","save",px+pw-43,panelY+42,38,()->send("title",titleBox));descBox=new EditBox(font,px+5,panelY+81,ew,18,Lang.c("description"));descBox.setMaxLength(120);addRenderableWidget(descBox);button("✓","save",px+pw-43,panelY+80,38,()->send("description",descBox));}
   int y=panelY+(editing?114:34);int bw=Math.max(20,(pw-12)/3);like=button("♡","like",px+4,y,bw-2,()->action("like"));favorite=button("☆","favorites",px+4+bw,y,bw-2,()->action("favorite"));button("↓","png",px+4+2*bw,y,bw-2,()->GalleryExport.start(id));
   commentBox=new EditBox(font,px+5,bodyTop,pw-48,20,Lang.c("comments"));commentBox.setHint(Lang.c("comment_hint").withStyle(net.minecraft.ChatFormatting.GRAY));commentBox.setMaxLength(80);addRenderableWidget(commentBox);postButton=button("➤","post",px+pw-40,bodyTop,36,this::post);postButton.active=false;commentBox.setResponder(value->postButton.active=!value.isBlank());

  }
  action("detail");action("voters");last=System.currentTimeMillis();
 }
 private void action(String a){Client.command("friendsgallery "+a+" "+token);if(a.equals("like"))Client.command("friendsgallery voters "+token);}
 private void post(){if(commentBox!=null&&!commentBox.getValue().isBlank()&&send("comment",commentBox))commentBox.setValue("");}
 private boolean send(String action,EditBox box){if(box==null)return false;String cmd="friendsgallery "+action+" "+token+" "+Client.text(box.getValue());Client.command(cmd);return cmd.length()<=256;}
 @Override public void tick(){super.tick();if(System.currentTimeMillis()-last>5000){last=System.currentTimeMillis();action("detail");action("voters");}}
 private int wrap(GuiGraphics g,String text,int x,int y,int w,int color){for(var line:font.split(Component.literal(text),Math.max(1,w))){g.drawString(font,line,x,y,color,false);y+=11;}return y;}
 @Override public void render(GuiGraphics g,int mx,int my,float delta){
  g.fill(0,0,width,height,0xff0b0b0d);int fg=light?0xff202020:0xffeeeeee,muted=light?0xff555555:0xffaaaaaa;
  var image=ExposureClient.renderedExposures().getOrCreateRaw(id);
  if(!image.isEmpty()){int iw=Math.max(1,image.width()),ih=Math.max(1,image.height());float scale=Math.min((float)photoSize/iw,(float)photoSize/ih);float w=iw*scale,h=ih*scale,x=photoX+(photoSize-w)/2,y=photoY+(photoSize-h)/2;imageX=x;imageY=y;imageW=w;imageH=h;var buffers=minecraft.renderBuffers().bufferSource();g.flush();g.pose().pushPose();g.pose().translate(0,0,50);ExposureClient.imageRenderer().render(image,g.pose(),buffers,new RenderCoordinates(x,y,w,h),Color.WHITE);buffers.endBatch();g.pose().popPose();}else{imageW=0;imageH=0;g.drawCenteredString(font,Lang.t("export_loading"),photoX+photoSize/2,photoY+photoSize/2,0xffffffff);}
  g.drawCenteredString(font,(index+1)+" / "+ids.size(),photoX+photoSize/2,height-18,0xffffffff);
  var d=Client.details.get(token);var s=Client.stat(id);var info=CatalogClient.getExposures().get(id);
  if(!hidden){g.fill(px,panelY,px+pw,height,light?0xfff5f5f5:0xff202124);String creator=info==null?Lang.t("unknown"):info.tag().creator();
   Avatar.draw(g,creator,px+5,panelY+6,20);int nameX=px+28;
   g.drawString(font,font.plainSubstrByWidth(creator,Math.max(1,px+pw-52-nameX)),nameX,panelY+11,fg,false);g.fill(px+4,panelY+29,px+pw-4,panelY+30,muted);
   if(editing&&owner){g.drawString(font,Lang.t("title"),px+5,panelY+33,fg,false);g.drawString(font,Lang.t("description"),px+5,panelY+70,fg,false);if(d!=null&&!loaded){titleBox.setValue(d.title());descBox.setValue(d.description());loaded=true;}}
   if(bodyBottom>bodyTop){g.enableScissor(px+4,bodyTop,px+pw-4,bodyBottom);int y=bodyTop-scroll;int start=y,w=pw-12;
    if(d!=null){if(!editing){if(!d.title().isBlank())y=wrap(g,d.title(),px+6,y,w,fg)+3;if(!d.description().isBlank())y=wrap(g,d.description(),px+6,y,w,fg)+4;}if(Client.dates&&info!=null){String date=java.time.Instant.ofEpochSecond(info.tag().unixTimestamp()).atZone(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));y=wrap(g,date,px+6,y,w,muted)+3;}y=wrap(g,"XYZ: "+(d.position().isEmpty()?Lang.t("unknown"):d.position()),px+6,y,w,muted)+8;
     y=wrap(g,Lang.t("voters")+" ("+s.count()+")",px+6,y,w,fg)+3;
     var names=Client.voters.get(token);if(names==null)y=wrap(g,"…",px+6,y,w,muted)+4;else if(names.isEmpty())y=wrap(g,"—",px+6,y,w,muted)+4;else {int vx=px+6;for(String n:names){int nw=Math.min(w,font.width(n)+15);if(vx+nw>px+pw-6){vx=px+6;y+=13;}if(y+12>=bodyTop&&y<bodyBottom)Avatar.draw(g,n,vx,y,10);g.drawString(font,font.plainSubstrByWidth(n,Math.max(1,nw-13)),vx+12,y+1,muted,false);vx+=nw+4;}y+=17;}
     y=wrap(g,Lang.t("comments")+" ("+d.total()+")",px+6,y,w,fg)+3;
     for(String c:d.comments().values()){int split=c.indexOf(": ");String name=split<0?"":c.substring(0,split);if(y+12>=bodyTop&&y<bodyBottom)Avatar.draw(g,name,px+6,y,10);y=wrap(g,c,px+19,y,w-13,fg)+3;}
    }else y=wrap(g,Lang.t("export_loading"),px+6,y,w,muted);
    contentHeight=y-start;g.disableScissor();scroll=Math.min(scroll,Math.max(0,contentHeight-(bodyBottom-bodyTop)));}int inputY=Math.min(height-24,bodyTop+Math.min(contentHeight,Math.max(0,bodyBottom-bodyTop))+3);commentBox.setY(inputY);postButton.setY(inputY);g.fill(px,Math.min(height,inputY+25),px+pw,height,0xff0b0b0d);
   like.setMessage(Component.literal((s.liked()?"♥ ":"♡ ")+s.count()));favorite.setMessage(Component.literal(s.favorite()?"★":"☆"));
  }
  // Background override keeps the rendered photo visible behind widgets.
  super.render(g,mx,my,delta);
 }
 private boolean typing(){return getFocused() instanceof EditBox;}
 private boolean shortcut(java.util.function.Predicate<net.minecraft.client.KeyMapping> match){if(match.test(Client.LIKE))action("like");else if(match.test(Client.FAVORITE))action("favorite");else if(match.test(Client.EXPORT))GalleryExport.start(id);else if(match.test(Client.DATES)){Client.dates=!Client.dates;Client.savePrefs();}else return false;return true;}
 @Override public boolean keyPressed(int key,int scan,int mods){if(typing()){if(key==GLFW.GLFW_KEY_ENTER&&getFocused()==commentBox){post();return true;}return super.keyPressed(key,scan,mods);}if(shortcut(m->m.matches(key,scan)))return true;if(key==GLFW.GLFW_KEY_LEFT){navigate(-1);return true;}if(key==GLFW.GLFW_KEY_RIGHT){navigate(1);return true;}return super.keyPressed(key,scan,mods);}
 @Override public boolean mouseClicked(double x,double y,int b){if(super.mouseClicked(x,y,b))return true;if(!typing()&&b!=0&&shortcut(m->m.matchesMouse(b)))return true;if(x>=imageX&&x<imageX+imageW&&y>=imageY&&y<imageY+imageH){setFocused(null);if(shortcut(m->m.matchesMouse(b)))return true;if(b==0){long now=System.currentTimeMillis();if(now-lastClick<300){if(!Client.stat(id).liked())action("like");lastClick=0;}else lastClick=now;return true;}}return false;}
 @Override public boolean mouseScrolled(double x,double y,double dx,double dy){if(!hidden&&x>=px&&x<px+pw){scroll=Math.max(0,Math.min(Math.max(0,contentHeight-(bodyBottom-bodyTop)),scroll-(int)(dy*24)));return true;}return super.mouseScrolled(x,y,dx,dy);}
 @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){}
 @Override public void onClose(){Minecraft.getInstance().setScreen(parent);}
 @Override public boolean isPauseScreen(){return false;}
}
