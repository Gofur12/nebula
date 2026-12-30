package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.render.StreamCustomOverlay;
import dev.nebulamusicmusic.render.StreamHudRenderer;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

/** Stream-only layout workspace. Does not edit music, lyrics or client HUD positions. */
public final class StreamHudEditorScreen extends class_437 {
   private static final String[] X = {"streamChatX","streamAlertX","streamRequesterX","streamFollowerX","streamQueueX","streamDeviceX","streamDonationX","streamTimerX"};
   private static final String[] Y = {"streamChatY","streamAlertY","streamRequesterY","streamFollowerY","streamQueueY","streamDeviceY","streamDonationY","streamTimerY"};
   private static final String[] S = {"streamChatScale","streamAlertScale","streamRequesterScale","streamFollowerScale","streamQueueScale","streamDeviceScale","streamDonationScale","streamTimerScale"};
   private static final String[] LABELS = {"Chat","Alert","Requester","Follower","Queue","Device","Donasi","Timer","Overlay"};
   private final class_437 parent;
   private int selected = -1;
   private boolean dragging;
   private double offsetX, offsetY;
   private float dockX, dockY, dockW;
   public StreamHudEditorScreen(class_437 parent) {
      super(class_2561.method_43470("Nebula Stream HUD Editor"));
      this.parent = parent;
   }
   public boolean method_25421() { return false; }
   public void method_25420(class_332 g, int mx, int my, float delta) {}
   private int hit(double x, double y) {
      float[] overlay=StreamCustomOverlay.BOX;
      if (overlay[2]>0 && overlay[3]>0 && Ui.inside(x,y,overlay[0],overlay[1],overlay[2],overlay[3])) return 8;
      float[][] boxes = StreamHudRenderer.BOX;
      for (int i = boxes.length - 1; i >= 0; i--) {
         float[] b = boxes[i];
         if (b[2] > 0 && b[3] > 0 && Ui.inside(x,y,b[0],b[1],b[2],b[3])) return i;
      }
      return -1;
   }
   private float get(String field) {
      try { return NebulaConfig.class.getField(field).getFloat(ConfigManager.get()); }
      catch (ReflectiveOperationException e) { return 0; }
   }
   private void set(String field, float value) {
      try { NebulaConfig.class.getField(field).setFloat(ConfigManager.get(), value); }
      catch (ReflectiveOperationException ignored) {}
   }
   private void scale(float delta) {
      if (selected < 0) return;
      if (selected==8) {
         NebulaConfig cfg=ConfigManager.get();
         cfg.streamCustomOverlayWidth=Math.max(.05F,Math.min(1,cfg.streamCustomOverlayWidth+delta));
      } else set(S[selected], Math.max(0.5F, Math.min(2.0F, get(S[selected]) + delta)));
      ConfigManager.save();
   }
   private void resetSelected() {
      if (selected < 0) return;
      if (selected == 8) {
         NebulaConfig cfg=ConfigManager.get();
         cfg.streamCustomOverlayX=0.1F; cfg.streamCustomOverlayY=0.1F;
         cfg.streamCustomOverlayWidth=0.3F; cfg.streamCustomOverlayMaxHeight=1.0F;
      } else {
         set(X[selected],-1.0F); set(Y[selected],-1.0F); set(S[selected],1.0F);
      }
      ConfigManager.save();
   }
   private float layerX, layerY, layerW, layerH;
   private boolean layersOpen = true;
   private static final int LAYER_ROW = 16;
   private boolean inLayers(double x,double y) {
      return layersOpen && Ui.inside(x,y,layerX,layerY,layerW,layerH);
   }
   public void method_25394(class_332 g, int mx, int my, float delta) {
      NebulaConfig cfg = ConfigManager.get();
      ThemeRenderer.syncClientPalette();
      Gfx.rect(g,0,0,field_22789,field_22790,0x44000000);
      StreamHudRenderer.render2D(g,cfg,true,false);
      int accent = ThemeRenderer.getAccent();
      if (selected >= 0) {
         float[] b = selected==8 ? StreamCustomOverlay.BOX : StreamHudRenderer.BOX[selected];
         if (b[2] > 0 && b[3] > 0)
            Gfx.roundOutline(g,b[0]-2,b[1]-2,b[2]+4,b[3]+4,4,1.2F,accent);
      }
      // A compact layer inspector, independent from the music/lyrics editor.
      layerW = Math.min(112, Math.max(72, field_22789 * 0.23F));
      layerX = 7; layerY = 8; layerH = layersOpen ? 25 + LABELS.length * LAYER_ROW : 22;
      NebulaSkin.drawPanel(g,layerX,layerY,layerW,layerH,6,1);
      Gfx.text(g,"Stream layers",Ui.FB,layerX+7,layerY+6,7.5F,NebulaSkin.getTextPrimary());
      Gfx.text(g,layersOpen ? "-" : "+",Ui.FB,layerX+layerW-12,layerY+6,8,accent);
      if (layersOpen) {
         for (int i=0;i<LABELS.length;i++) {
            float y=layerY+23+i*LAYER_ROW;
            boolean active=selected==i;
            boolean hover=Ui.inside(mx,my,layerX+4,y,layerW-8,LAYER_ROW);
            if (active || hover) NebulaSkin.drawPill(g,layerX+4,y,layerW-8,LAYER_ROW-1,3,active,hover,1);
            float[] box=i==8 ? StreamCustomOverlay.BOX : StreamHudRenderer.BOX[i];
            int color=active ? accent : NebulaSkin.getTextMuted();
            Gfx.circle(g,layerX+10,y+7,2,box[2]>0 ? accent : color);
            Gfx.text(g,LABELS[i],Ui.F,layerX+16,y+3,7,color);
         }
      }
      dockW = Math.min(310,field_22789-16);
      dockX = (field_22789-dockW)*0.5F;
      dockY = field_22790-48;
      NebulaSkin.drawPanel(g,dockX,dockY,dockW,40,8,1);
      String name = selected < 0 ? "Pilih elemen HUD" : LABELS[selected]+"  ·  "+Math.round((selected==8 ? cfg.streamCustomOverlayWidth : get(S[selected]))*100)+"%";
      Gfx.text(g,name,Ui.FB,dockX+9,dockY+6,8,NebulaSkin.getTextPrimary());
      Gfx.text(g,"Seret  |  +/- ukuran",Ui.F,dockX+9,dockY+20,6.5F,NebulaSkin.getTextMuted());
      button(g,dockX+dockW-111,dockY+7,31,"Reset",mx,my);
      button(g,dockX+dockW-77,dockY+7,18,"-",mx,my);
      button(g,dockX+dockW-56,dockY+7,18,"+",mx,my);
      button(g,dockX+dockW-35,dockY+7,28,"OK",mx,my);
   }
   private void button(class_332 g,float x,float y,float w,String text,int mx,int my) {
      NebulaSkin.drawPill(g,x,y,w,22,5,false,Ui.inside(mx,my,x,y,w,22),1);
      Gfx.textCentered(g,text,Ui.FB,x+w/2,y+7,7,NebulaSkin.getTextPrimary());
   }
   public boolean method_25402(class_11909 event, boolean doubleClick) {
      double x=event.comp_4798(), y=event.comp_4799();
      if (Ui.inside(x,y,layerX,layerY,layerW,layerH)) {
         if (y<layerY+22) layersOpen=!layersOpen;
         else if (layersOpen) {
            int i=(int)((y-layerY-23)/LAYER_ROW);
            if (i>=0 && i<LABELS.length) selected=i;
         }
         return true;
      }
      if (Ui.inside(x,y,dockX,dockY,dockW,40)) {
         if (y >= dockY+7 && y <= dockY+29) {
            if (x >= dockX+dockW-35) { method_25419(); return true; }
            if (x >= dockX+dockW-111 && x < dockX+dockW-77) resetSelected();
            else if (x >= dockX+dockW-56) scale(0.05F);
            else if (x >= dockX+dockW-77) scale(-0.05F);
         }
         return true;
      }
      selected=hit(x,y);
      if (selected >= 0) {
         dragging=true;
         // Renderer positions are top-left coordinates; -1 means automatic.
         // Anchor to the visible box, not the sentinel value in config.
         float[] box=selected==8 ? StreamCustomOverlay.BOX : StreamHudRenderer.BOX[selected];
         offsetX=x-box[0];
         offsetY=y-box[1];
      }
      return true;
   }
   public boolean method_25403(class_11909 event,double dx,double dy) {
      if (dragging && selected>=0) {
         float[] bounds=selected==8 ? StreamCustomOverlay.BOX : StreamHudRenderer.BOX[selected];
         float maxX=Math.max(0,1-bounds[2]/Math.max(1,field_22789));
         float maxY=Math.max(0,1-bounds[3]/Math.max(1,field_22790));
         float px=(float)Math.max(0,Math.min(maxX,(event.comp_4798()-offsetX)/Math.max(1,field_22789)));
         float py=(float)Math.max(0,Math.min(maxY,(event.comp_4799()-offsetY)/Math.max(1,field_22790)));
         if (selected==8) {
            NebulaConfig cfg=ConfigManager.get();
            cfg.streamCustomOverlayX=px; cfg.streamCustomOverlayY=py;
         } else { set(X[selected],px); set(Y[selected],py); }
      }
      return true;
   }
   public boolean method_25406(class_11909 event) {
      if (dragging) { dragging=false; ConfigManager.save(); }
      return true;
   }
   public boolean method_25401(double x,double y,double dx,double dy) {
      int h=hit(x,y);
      if (h>=0) {
         selected=h;
         scale(dy>0 ? 0.05F : -0.05F);
      }
      return true;
   }
   public boolean method_25404(class_11908 event) {
      if (event.comp_4795()==256 || event.comp_4795()==257) { method_25419(); return true; }
      return super.method_25404(event);
   }
   public void method_25419() {
      ConfigManager.save();
      if (field_22787!=null) field_22787.method_1507(parent);
   }
}
