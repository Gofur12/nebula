package dev.nebula.client.ai;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

/** Small offline, speaker-enrolled keyword matcher. No network or external model. */
final class LocalWakeWord {
    private static final int BANDS=12, N=256, HOP=160;
    private static final List<double[][]> templates=new ArrayList<>();
    private static final List<double[][]> training=new ArrayList<>();
    private static volatile boolean enrolling;
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("nebula-wake.bin"); }
    static synchronized void load() {
        templates.clear();
        if(!Files.exists(file())) return;
        try(DataInputStream in=new DataInputStream(Files.newInputStream(file()))) {
            if(in.readInt()!=1) return;
            int count=in.readInt(); if(count!=3) return;
            List<double[][]> tmp=new ArrayList<>();
            for(int k=0;k<count;k++) {
                int n=in.readInt(); if(n<10 || n>250) throw new IOException("Invalid template");
                double[][] f=new double[n][BANDS];
                for(double[] row:f) for(int j=0;j<BANDS;j++) row[j]=in.readFloat();
                tmp.add(f);
            }
            templates.addAll(tmp);
        } catch(IOException e) { dev.nebula.client.NebulaClient.LOGGER.warn("Wake word load failed",e); }
    }
    static synchronized boolean ready() { return templates.size()==3; }
    static synchronized void enroll() { training.clear(); enrolling=true; }
    static boolean enrolling() { return enrolling; }
    static synchronized void cancelEnrollment() { enrolling=false; training.clear(); }
    static synchronized int sample(byte[] pcm) throws IOException {
        double[][] f=features(pcm);
        if(f.length<10 || f.length>250) return -1;
        training.add(f);
        int n=training.size();
        if(n==3) {
            try(DataOutputStream out=new DataOutputStream(Files.newOutputStream(file()))) {
                out.writeInt(1); out.writeInt(3);
                for(double[][] t:training) { out.writeInt(t.length); for(double[] row:t) for(double v:row) out.writeFloat((float)v); }
            } finally { enrolling=false; training.clear(); }
            load();
        }
        return n;
    }
    static synchronized boolean matches(byte[] pcm) {
        if(!ready()) return false;
        double[][] f=features(pcm);
        if(f.length<10) return false;
        // Match the beginning of the utterance, allowing a short lead-in.
        int hits=0;
        for(double[][] t:templates) {
            double best=Double.POSITIVE_INFINITY;
            for(int start=0;start<Math.min(25,f.length-9);start+=3) {
                int max=Math.min(f.length-start,(int)(t.length*1.35));
                int min=Math.max(10,(int)(t.length*.70));
                if(max<min) continue;
                double[] prev=new double[max+1], cur=new double[max+1];
                Arrays.fill(prev,Double.POSITIVE_INFINITY); prev[0]=0;
                for(int i=1;i<=t.length;i++) {
                    Arrays.fill(cur,Double.POSITIVE_INFINITY);
                    for(int j=1;j<=max;j++) {
                        double d=0;
                        for(int b=0;b<BANDS;b++) { double x=t[i-1][b]-f[start+j-1][b]; d+=x*x; }
                        cur[j]=d/BANDS+Math.min(prev[j-1],Math.min(prev[j]+.12,cur[j-1]+.12));
                    }
                    double[] swap=prev; prev=cur; cur=swap;
                }
                for(int j=min;j<=max;j++) best=Math.min(best,prev[j]/(t.length+j));
            }
            if(best<0.48) hits++;
        }
        return hits>=2;
    }
    private static double[][] features(byte[] pcm) {
        int samples=pcm.length/2;
        int frames=Math.max(0,1+(samples-N)/HOP);
        if(frames==0) return new double[0][];
        double[][] out=new double[frames][BANDS];
        double[] re=new double[N], im=new double[N], power=new double[N/2+1];
        for(int t=0;t<frames;t++) {
            int off=t*HOP;
            Arrays.fill(im,0);
            for(int i=0;i<N;i++) {
                int p=(off+i)*2;
                short v=(short)((pcm[p]&255)|(pcm[p+1]<<8));
                re[i]=v*(.54-.46*Math.cos(2*Math.PI*i/(N-1)));
            }
            for(int i=1,j=0;i<N;i++) {
                int bit=N>>1; for(; (j&bit)!=0;bit>>=1) j^=bit; j^=bit;
                if(i<j) { double tmp=re[i]; re[i]=re[j]; re[j]=tmp; }
            }
            for(int len=2;len<=N;len<<=1) {
                double a=-2*Math.PI/len;
                for(int i=0;i<N;i+=len) for(int j=0;j<len/2;j++) {
                    double c=Math.cos(a*j), s=Math.sin(a*j);
                    int x=i+j,y=x+len/2;
                    double vr=re[y]*c-im[y]*s, vi=re[y]*s+im[y]*c;
                    re[y]=re[x]-vr; im[y]=im[x]-vi; re[x]+=vr; im[x]+=vi;
                }
            }
            for(int i=0;i<power.length;i++) power[i]=re[i]*re[i]+im[i]*im[i];
            double mean=0;
            for(int b=0;b<BANDS;b++) {
                int lo=1+(int)(Math.pow(2,b*7.0/BANDS)-1), hi=1+(int)(Math.pow(2,(b+1)*7.0/BANDS)-1);
                hi=Math.min(power.length,Math.max(lo+1,hi));
                double e=0; for(int k=lo;k<hi;k++) e+=power[k];
                out[t][b]=Math.log(1+e/(hi-lo)); mean+=out[t][b]/BANDS;
            }
            double norm=0;
            for(int b=0;b<BANDS;b++) { out[t][b]-=mean; norm+=out[t][b]*out[t][b]; }
            norm=Math.sqrt(norm/BANDS)+1e-6;
            for(int b=0;b<BANDS;b++) out[t][b]/=norm;
        }
        // Trim trailing silence from the VAD hangover.
        int end=frames;
        while(end>10) {
            int p=(end-1)*HOP*2; double e=0;
            for(int i=0;i<N;i++) { short v=(short)((pcm[p+2*i]&255)|(pcm[p+2*i+1]<<8)); e+=(double)v*v; }
            if(e/N>450*450) break;
            end--;
        }
        return Arrays.copyOf(out,end);
    }
}
