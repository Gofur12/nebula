package dev.nebula.client.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;

/** Converts the custom Indonesian cosmetic box/plane format to Nebula quads.
 * Coordinates are Java model pixels; UV coordinates are normalized.
 */
final class CustomCosmeticQuads {
    private final JsonArray quads = new JsonArray();
    private final float t, amp, side, flight;
    CustomCosmeticQuads(float t, float amp, float side, float flight) {
        this.t=t; this.amp=amp; this.side=side; this.flight=flight;
    }
    float number(JsonElement e) {
        if (e == null || !e.isJsonPrimitive()) throw new IllegalArgumentException("Missing coordinate");
        return CosmeticExpression.eval(e.getAsString(), t, amp, side, flight);
    }
    float[] vector(JsonArray a, int n) {
        if (a == null || a.size() < n) throw new IllegalArgumentException("Invalid vector");
        float[] v=new float[n];
        for(int i=0;i<n;i++) v[i]=number(a.get(i));
        return v;
    }
    private void face(float[][] p, float[] normal, float u0,float v0,float u1,float v1) {
        JsonArray q=new JsonArray();
        float[][] uv={{u0,v0},{u1,v0},{u1,v1},{u0,v1}};
        for(int i=0;i<4;i++){
            JsonObject v=new JsonObject(); JsonArray pos=new JsonArray(), tex=new JsonArray(), n=new JsonArray();
            for(float x:p[i]) pos.add(x/16f);
            for(float x:uv[i]) tex.add(x);
            for(float x:normal) n.add(x);
            v.add("pos",pos); v.add("uv",tex); v.add("normal",n); q.add(v);
        }
        quads.add(q);
    }
    /** Adds an axis-aligned element. Optional v specifies the texture strip. */
    void element(JsonObject e) {
        String type=e.get("tipe").getAsString();
        float[] v=e.has("v")?vector(e.getAsJsonArray("v"),2):new float[]{0,1};
        if(type.equals("bidang")){
            float[] x=vector(e.getAsJsonArray("x"),2), y=vector(e.getAsJsonArray("y"),2);
            float[] u=e.has("u")?vector(e.getAsJsonArray("u"),2):new float[]{0,1};
            face(new float[][]{{x[0],y[0],0},{x[1],y[0],0},{x[1],y[1],0},{x[0],y[1],0}},
                new float[]{0,0,1},u[0],v[0],u[1],v[1]);
        } else if(type.equals("kotak")){
            float[] a=vector(e.getAsJsonArray("dari"),3), b=vector(e.getAsJsonArray("ke"),3);
            float x=Math.min(a[0],b[0]), X=Math.max(a[0],b[0]);
            float y=Math.min(a[1],b[1]), Y=Math.max(a[1],b[1]);
            float z=Math.min(a[2],b[2]), Z=Math.max(a[2],b[2]);
            face(new float[][]{{x,y,z},{x,Y,z},{X,Y,z},{X,y,z}},new float[]{0,0,-1},0,v[0],1,v[1]);
            face(new float[][]{{X,y,Z},{X,Y,Z},{x,Y,Z},{x,y,Z}},new float[]{0,0,1},0,v[0],1,v[1]);
            face(new float[][]{{x,y,Z},{x,Y,Z},{x,Y,z},{x,y,z}},new float[]{-1,0,0},0,v[0],1,v[1]);
            face(new float[][]{{X,y,z},{X,Y,z},{X,Y,Z},{X,y,Z}},new float[]{1,0,0},0,v[0],1,v[1]);
            face(new float[][]{{x,y,Z},{x,y,z},{X,y,z},{X,y,Z}},new float[]{0,-1,0},0,v[0],1,v[1]);
            face(new float[][]{{x,Y,z},{x,Y,Z},{X,Y,Z},{X,Y,z}},new float[]{0,1,0},0,v[0],1,v[1]);
        } else throw new IllegalArgumentException("Unknown element: "+type);
    }
    void clear() { while (quads.size() > 0) quads.remove(quads.size()-1); }
    JsonObject model() { JsonObject o=new JsonObject(); o.add("quads",quads); return o; }
}
