# Renders the animated logo sprite sheets from assets-src/logo_source.jpg.
# Run from the repo root: python3 scripts/gen_logo_anim.py  (needs pillow + numpy)
from PIL import Image, ImageDraw, ImageFilter
import numpy as np, math, os, sys
N=40; S=160; SS=2          # frames, final size, supersample
WK=640                      # working resolution
src=Image.open("assets-src/logo_source.jpg").convert("RGB")
W,H=src.size; side=min(W,H)
sq=src.crop(((W-side)//2,0,(W-side)//2+side,side))
sc=WK/side
base=np.asarray(sq.resize((WK,WK),Image.LANCZOS)).astype(np.float32)/255
hsv=np.asarray(sq.resize((WK,WK),Image.LANCZOS).convert("HSV")).astype(np.float32)
hue=hsv[...,0]*360/255; sat=hsv[...,1]/255; val=hsv[...,2]/255
yy,xx=np.mgrid[0:WK,0:WK].astype(np.float32)
# --- geometry (from the 1197 px source) ---
pcx,pcy,pR=596*sc,398*sc,183*sc
ecx,ecy,eA,eB,ang=600*sc,408*sc,515*sc,142*sc,math.radians(-28.6)
ca,sa=math.cos(ang),math.sin(ang)
dx,dy=xx-ecx,yy-ecy
u=dx*ca+dy*sa; v=-dx*sa+dy*ca
r=np.sqrt((u/eA)**2+(v/eB)**2); phi=np.arctan2(v/eB,u/eA)
band=np.abs(r-1)<0.22
cyan=(hue>165)&(hue<205)&(sat>0.35)&(val>0.5)
mag=((hue>285)|(hue<20))&(sat>0.35)&(val>0.45)
white=(sat<0.38)&(val>0.7)
ring=(band&(cyan|mag|white)).astype(np.float32)
ringI=Image.fromarray((ring*255).astype(np.uint8)).filter(ImageFilter.MaxFilter(5)).filter(ImageFilter.GaussianBlur(2.2))
ringw=np.asarray(ringI).astype(np.float32)/255
# --- planet disc ---
disc=((xx-pcx)**2+(yy-pcy)**2)<(pR*0.97)**2
nx=(xx-pcx)/pR; ny=(yy-pcy)/pR
z=np.sqrt(np.clip(1-nx**2-ny**2,0,1))
lon=np.arctan2(nx,np.maximum(z,1e-4)); lat=np.arcsin(np.clip(ny,-1,1))
def bilinear(img,x,y):
    x=np.clip(x,0,WK-1.001);y=np.clip(y,0,WK-1.001)
    x0=x.astype(int);y0=y.astype(int);fx=(x-x0)[...,None];fy=(y-y0)[...,None]
    return (img[y0,x0]*(1-fx)*(1-fy)+img[y0,x0+1]*fx*(1-fy)+img[y0+1,x0]*(1-fx)*fy+img[y0+1,x0+1]*fx*fy)
# --- body sheen mask: bright pixels outside ring band and planet ---
bodyw=np.clip((val-0.55)/0.35,0,1)*(~band)*(~((xx-pcx)**2+(yy-pcy)**2<(pR*1.02)**2))
bodyw=np.asarray(Image.fromarray((bodyw*255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.5))).astype(np.float32)/255
# --- circular feather mask (final) ---
m=Image.new("L",(S,S),0);d=ImageDraw.Draw(m);pad=int(S*0.02);d.ellipse((pad,pad,S-pad,S-pad),fill=255)
mask=m.filter(ImageFilter.GaussianBlur(S*0.035))
# --- particles ---
rng=np.random.default_rng(11)
P=[(rng.uniform(0.08,0.92),rng.uniform(0,1),rng.integers(1,3),rng.uniform(0.6,1.6),rng.uniform(0,6.28),rng.choice([0,1,2])) for _ in range(18)]
cols=[(0.55,0.9,1.0),(1.0,0.55,0.95),(1.0,1.0,1.0)]
def gdot(img,cx,cy,rad,col,a):
    x0=int(max(0,cx-rad*3));x1=int(min(WK,cx+rad*3+1));y0=int(max(0,cy-rad*3));y1=int(min(WK,cy+rad*3+1))
    if x1<=x0 or y1<=y0: return
    gx=np.exp(-((xx[y0:y1,x0:x1]-cx)**2+(yy[y0:y1,x0:x1]-cy)**2)/(2*rad*rad))[...,None]
    img[y0:y1,x0:x1]+=gx*np.array(col,dtype=np.float32)*a
def wrap(a): return (a+math.pi)%(2*math.pi)-math.pi
frames=[]
for t in range(N):
    p=t/N; img=base.copy()
    # planet rotation (period pi tile => seamless loop after half turn)
    th=0.85*math.sin(2*math.pi*p)          # rocks +-49 deg: seamless loop, no tile seam
    lw=lon+th
    lw=np.where(lw>math.pi/2,math.pi-lw,lw)   # mirror at the limb instead of wrapping
    lw=np.where(lw<-math.pi/2,-math.pi-lw,lw)
    sxp=pcx+pR*np.cos(lat)*np.sin(lw); syp=pcy+pR*np.sin(lat)
    rot=bilinear(base,sxp,syp)
    # soft edge so the disc blends back into the original
    e=np.clip((1-np.sqrt(nx**2+ny**2))/0.06,0,1)*disc
    img=img*(1-e[...,None])+rot*e[...,None]
    # ring comets
    w1=np.exp(-wrap(phi-2*math.pi*p)**2/(2*0.30**2)); w2=0.6*np.exp(-wrap(phi-2*math.pi*p-math.pi)**2/(2*0.30**2))
    cw=(w1+w2)*ringw
    glowcol=np.array([0.75,0.95,1.0],dtype=np.float32)
    img+=cw[...,None]*glowcol*1.1
    halo=np.asarray(Image.fromarray(np.clip(cw*255,0,255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(7))).astype(np.float32)/255
    img+=halo[...,None]*np.array([0.55,0.5,1.0],dtype=np.float32)*0.9
    img+=ringw[...,None]*0.10*(0.5+0.5*math.sin(2*math.pi*p))*np.array([0.5,0.7,1],dtype=np.float32)
    # liquid sheen sweep across the body (diagonal band)
    s=(xx*0.8+yy*0.6)/WK            # 0..1.4
    s0=-0.25+1.9*p
    sheen=np.exp(-((s-s0)**2)/(2*0.06**2))*bodyw
    img+=sheen[...,None]*np.array([0.85,0.7,1.0],dtype=np.float32)*0.55
    # breathing glow on bright areas
    img*=1+0.05*math.sin(2*math.pi*p)*np.clip(val*1.2,0,1)[...,None]
    # particles
    for (px,py,k,rd,ph0,ci) in P:
        yy0=((py-k*p)%1.0)*WK; x0=px*WK+6*math.sin(2*math.pi*p*k+ph0)
        tw=0.45+0.55*(0.5+0.5*math.sin(2*math.pi*p*2+ph0))
        gdot(img,x0,yy0,rd*sc*3.2,cols[ci],0.85*tw)
    img=np.clip(img,0,1)
    out=Image.fromarray((img*255).astype(np.uint8)).resize((S,S),Image.LANCZOS).convert("RGBA")
    out.putalpha(mask)
    frames.append(out)
    print("frame",t,end="\r")
OUT="src/main/resources/assets/nebulaclient/textures/gui/"
cols_n=8; rows_n=(N+cols_n-1)//cols_n
atlas=Image.new("RGBA",(cols_n*S,rows_n*S),(0,0,0,0))
for i,f in enumerate(frames): atlas.paste(f,((i%cols_n)*S,(i//cols_n)*S))
atlas.save(OUT+"logo_anim.png",optimize=True)
# small atlas: every 2nd frame at 48 px
SM=48; sm=[frames[i].resize((SM,SM),Image.LANCZOS) for i in range(0,N,2)]
sc_n=5; sr_n=(len(sm)+sc_n-1)//sc_n
sa_=Image.new("RGBA",(sc_n*SM,sr_n*SM),(0,0,0,0))
for i,f in enumerate(sm): sa_.paste(f,((i%sc_n)*SM,(i//sc_n)*SM))
sa_.save(OUT+"logo_small_anim.png",optimize=True)
# preview sheet
print("\natlas",atlas.size,os.path.getsize(OUT+"logo_anim.png"),"small",sa_.size,os.path.getsize(OUT+"logo_small_anim.png"))
