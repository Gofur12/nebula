package dev.nebula.client.cosmetic;

import com.google.gson.*;
import java.util.*;

/** Evaluates the custom cosmetic format in Java model pixels. */
final class CustomCosmeticAnimation {
    private final JsonObject root;
    CustomCosmeticAnimation(JsonObject root) { this.root = root.deepCopy(); }
    CosmeticGeometry bake(float t, float amp, float flight) {
        JsonArray all = new JsonArray();
        float[] sides = root.has("ulang_sisi") ? null : new float[]{1};
        if (sides == null) {
            JsonArray a=root.getAsJsonArray("ulang_sisi");
            sides=new float[a.size()];
            for(int i=0;i<a.size();i++) sides[i]=a.get(i).getAsFloat();
        }
        for(float side:sides) {
            CustomCosmeticQuads builder=new CustomCosmeticQuads(t,amp,side,flight);
            double[] m=identity();
            m=transform(m,root,t,amp,side,flight);
            elements(root,builder,all,m);
            if(root.has("segmen_berantai")) {
                for(JsonElement se:root.getAsJsonArray("segmen_berantai")) {
                    JsonObject seg=se.getAsJsonObject();
                    m=transform(m,seg,t,amp,side,flight);
                    elements(seg,builder,all,m);
                    m=shift(m,vec(seg,"geser_setelahnya",t,amp,side,flight));
                }
                if(root.has("ujung")) {
                    JsonObject tip=new JsonObject(); tip.add("elemen",root.get("ujung"));
                    elements(tip,builder,all,m);
                }
            }
            JsonObject node=root;
            for(int depth=0;node.has("anak") && depth<32;depth++) {
                node=node.getAsJsonObject("anak");
                m=transform(m,node,t,amp,side,flight);
                elements(node,builder,all,m);
            }
        }
        JsonObject model=new JsonObject(); model.add("quads",all);
        return CosmeticGeometry.fromQuads(model,64,64);
    }
    private static void elements(JsonObject node, CustomCosmeticQuads builder, JsonArray all,double[] m) {
        if(!node.has("elemen")) return;
        // Use a fresh builder per node so previously emitted geometry is not repeated.
        for(JsonElement e:node.getAsJsonArray("elemen")) builder.element(e.getAsJsonObject());
        JsonArray qs=builder.model().getAsJsonArray("quads");
        for(JsonElement qe:qs) {
            JsonArray q=qe.getAsJsonArray();
            for(JsonElement ve:q) {
                JsonObject v=ve.getAsJsonObject();
                JsonArray p=v.getAsJsonArray("pos"), n=v.getAsJsonArray("normal");
                double x=p.get(0).getAsDouble()*16,y=p.get(1).getAsDouble()*16,z=p.get(2).getAsDouble()*16;
                double nx=n.get(0).getAsDouble(),ny=n.get(1).getAsDouble(),nz=n.get(2).getAsDouble();
                for(int i=0;i<3;i++){
                    p.set(i,new JsonPrimitive((m[i*4]*x+m[i*4+1]*y+m[i*4+2]*z+m[i*4+3])/16));
                    n.set(i,new JsonPrimitive(m[i*4]*nx+m[i*4+1]*ny+m[i*4+2]*nz));
                }
            }
            all.add(q);
        }
        builder.clear();
    }
    private static float[] vec(JsonObject o,String key,float t,float a,float s,float f) {
        float[] v=new float[3]; if(!o.has(key)) return v;
        JsonArray ar=o.getAsJsonArray(key);
        for(int i=0;i<3;i++) v[i]=CosmeticExpression.eval(ar.get(i).getAsString(),t,a,s,f);
        return v;
    }
    private static double[] transform(double[] m,JsonObject o,float t,float a,float s,float f) {
        m=shift(m,vec(o,"pivot",t,a,s,f));
        for(String axis:new String[]{"z","y","x"}) {
            String key="rotasi_"+axis;
            if(o.has(key)) m=rotate(m,axis,CosmeticExpression.eval(o.get(key).getAsString(),t,a,s,f));
        }
        return m;
    }
    private static double[] identity(){return new double[]{1,0,0,0,0,1,0,0,0,0,1,0};}
    private static double[] mul(double[] a,double[] b){
        double[] r=new double[12];
        for(int i=0;i<3;i++) for(int j=0;j<4;j++){
            for(int k=0;k<3;k++) r[i*4+j]+=a[i*4+k]*b[k*4+j];
            if(j==3) r[i*4+j]+=a[i*4+3];
        } return r;
    }
    private static double[] shift(double[] m,float[] v){
        double[] n=identity();n[3]=v[0];n[7]=v[1];n[11]=v[2];return mul(m,n);
    }
    private static double[] rotate(double[] m,String axis,float deg){
        double c=Math.cos(Math.toRadians(deg)),s=Math.sin(Math.toRadians(deg));
        double[] n=identity();
        int i=axis.equals("x")?1:axis.equals("y")?2:0,j=(i+1)%3;
        n[i*4+i]=c;n[i*4+j]=-s;n[j*4+i]=s;n[j*4+j]=c;
        return mul(m,n);
    }
}
