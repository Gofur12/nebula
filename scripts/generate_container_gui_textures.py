#!/usr/bin/env python3
"""Build deterministic transparent PNG overlays for Nebula's internal GUI pack."""
import os, struct, zlib

OUT = "src/main/resources/resourcepacks/complete_gui/assets/nebula/textures/gui/containers"
W, H = 256, 166
KINDS = {
 "chest": "lid latch",
 "shulker": "segmented shell",
 "furnace": "reactor core",
 "blast_furnace": "tall smelter",
 "smoker": "grill vents",
 "anvil": "forged anvil",
 "grindstone": "grinding wheel",
 "smithing": "rune forge",
 "enchanting": "arcane orbit",
 "brewing": "alchemy flasks",
 "hopper": "funnel",
 "dispenser": "target mechanism",
 "dropper": "release mechanism",
 "stonecutter": "cutting blade",
 "loom": "woven grid",
 "cartography": "map grid"
}
PALETTES = {
 "crystal": ((174,128,255,180),(238,226,255,220),(100,65,170,150),(220,190,255,105)),
 "aurora": ((46,225,219,205),(224,89,255,220),(8,24,43,185),(91,255,229,95))
}

def canvas():
 return bytearray(W*H*4)
def pixel(buf,x,y,c):
 if 0<=x<W and 0<=y<H:
  i=(y*W+x)*4
  a=c[3]
  if a==255: buf[i:i+4]=bytes(c); return
  if a==0:return
  da=buf[i+3]; oa=a+da*(255-a)//255
  if oa==0:return
  for k in range(3):
   buf[i+k]=min(255,max(0,(c[k]*a+buf[i+k]*da*(255-a)//255)//oa))
  buf[i+3]=oa
def line(b,x0,y0,x1,y1,c,width=1):
 dx=abs(x1-x0); sx=1 if x0<x1 else -1
 dy=-abs(y1-y0); sy=1 if y0<y1 else -1
 err=dx+dy
 while True:
  r=max(0,width//2)
  for yy in range(y0-r,y0+r+1):
   for xx in range(x0-r,x0+r+1): pixel(b,xx,yy,c)
  if x0==x1 and y0==y1: break
  e=2*err
  if e>=dy: err+=dy; x0+=sx
  if e<=dx: err+=dx; y0+=sy
def rect(b,x,y,w,h,c,fill=False,width=1):
 if fill:
  for yy in range(y,y+h): line(b,x,yy,x+w-1,yy,c)
 else:
  line(b,x,y,x+w,y,c,width);line(b,x,y+h,x+w,y+h,c,width)
  line(b,x,y,x,y+h,c,width);line(b,x+w,y,x+w,y+h,c,width)
def circle(b,cx,cy,r,col,width=1):
 x=r;y=0;err=1-r
 while x>=y:
  pts=((x,y),(y,x),(-y,x),(-x,y),(-x,-y),(-y,-x),(y,-x),(x,-y))
  for px,py in pts:
   for d in range(width):
    pixel(b,cx+px,cy+py,col)
  y+=1
  if err<0:err+=2*y+1
  else:x-=1;err+=2*(y-x)+1
def polygon(b,pts,col):
 for (x1,y1),(x2,y2) in zip(pts,pts[1:]+pts[:1]):line(b,x1,y1,x2,y2,col,2)
def draw(kind,style):
 b=canvas(); a,hi,shade,glow=PALETTES[style]
 # Consistent outer identity frame; transparent center keeps vanilla item geometry intact.
 rect(b,3,3,250,160, a,False,2)
 rect(b,8,8,240,150, glow,False,1)
 for x in (14,242):
  circle(b,x,14,3,hi,1);circle(b,x,152,3,hi,1)
 # Signature motif, deliberately unique for every menu.
 if kind=="chest":
  line(b,18,26,238,26,hi,3);line(b,18,33,238,33,a,1)
  rect(b,112,20,32,16,shade,True);rect(b,112,20,32,16,hi)
  line(b,128,24,128,32,hi,2)
 elif kind=="shulker":
  polygon(b,[(22,22),(128,12),(234,22),(226,38),(30,38)],a)
  line(b,30,40,226,40,hi,2);line(b,128,14,128,38,hi,2)
  for x in (48,80,176,208):line(b,x,25,x+8,31,glow,2)
 elif kind in ("furnace","blast_furnace","smoker"):
  if kind=="furnace":
   rect(b,108,15,40,34,shade,True);rect(b,108,15,40,34,a,False,2)
   circle(b,128,32,10,hi,2);circle(b,128,32,5,glow,2)
   line(b,128,6,128,14,hi,2)
  elif kind=="blast_furnace":
   polygon(b,[(105,44),(111,12),(145,12),(151,44)],a)
   rect(b,115,18,26,20,shade,True);circle(b,128,28,7,hi,2)
   for x in (112,144):line(b,x,8,x,16,hi,2)
  else:
   rect(b,104,16,48,30,shade,True);rect(b,104,16,48,30,a)
   for y in (22,29,36):line(b,110,y,146,y,hi,2)
   for x in (116,128,140):line(b,x,18,x,44,glow,1)
 elif kind=="anvil":
  polygon(b,[(96,18),(160,18),(151,27),(145,34),(139,43),(117,43),(111,34),(105,27)])
  line(b,90,17,166,17,hi,3);line(b,116,45,140,45,a,3)
 elif kind=="grindstone":
  circle(b,128,29,18,hi,2);circle(b,128,29,12,a,2);circle(b,128,29,4,glow,3)
  line(b,107,9,149,49,hi,2);line(b,149,9,107,49,a,2)
 elif kind=="smithing":
  polygon(b,[(128,9),(150,21),(150,39),(128,51),(106,39),(106,21)])
  polygon(b,[(128,17),(142,25),(142,35),(128,43),(114,35),(114,25)])
  circle(b,128,30,4,hi,2)
 elif kind=="enchanting":
  polygon(b,[(128,8),(150,28),(128,48),(106,28)])
  circle(b,128,28,15,hi,1);circle(b,128,28,7,a,2)
  for x,y in ((88,17),(168,17),(94,44),(162,44)):line(b,x,y,x+5,y-5,hi,2)
 elif kind=="brewing":
  for x in (105,128,151):
   rect(b,x-4,12,8,8,hi,False,2);line(b,x,20,x,25,a,2)
   polygon(b,[(x-4,25),(x+4,25),(x+7,43),(x-7,43)])
   line(b,x-4,34,x+4,34,glow,2)
 elif kind=="hopper":
  polygon(b,[(98,12),(158,12),(149,27),(137,39),(137,48),(119,48),(119,39),(107,27)])
  line(b,112,24,144,24,hi,2);line(b,119,36,137,36,a,2)
 elif kind=="dispenser":
  rect(b,105,10,46,38,a,False,2);circle(b,128,29,15,hi,2)
  circle(b,128,29,7,glow,2);line(b,128,10,128,48,a,1)
 elif kind=="dropper":
  rect(b,106,10,44,38,a,False,2);polygon(b,[(128,16),(139,30),(133,30),(133,42),(123,42),(123,30),(117,30)])
 elif kind=="stonecutter":
  line(b,92,43,164,43,hi,3);polygon(b,[(112,42),(128,12),(144,42)])
  line(b,128,12,128,43,glow,2)
 elif kind=="loom":
  rect(b,104,12,48,36,a,False,2)
  for x in range(110,151,8):line(b,x,16,x,44,hi,1)
  for y in range(20,45,8):line(b,108,y,148,y,glow,2)
 elif kind=="cartography":
  rect(b,102,10,52,40,a,False,2)
  for x in (114,128,142):line(b,x,13,x,47,glow,1)
  for y in (21,32,43):line(b,105,y,151,y,hi,1)
  polygon(b,[(116,37),(124,25),(134,34),(143,18)])
 # Side rails and corner cut-ins make the two style families visually distinct.
 if style=="crystal":
  for y in range(58,145,12):
   line(b,5,y,11,y-5,glow,1);line(b,245,y,251,y-5,glow,1)
  line(b,18,156,78,156,hi,2);line(b,178,156,238,156,hi,2)
 else:
  for y in range(58,145,10):
   line(b,5,y,12,y, a,2);line(b,244,y,251,y, hi,2)
  line(b,18,156,92,156,a,2);line(b,164,156,238,156,hi,2)
 return b

def png(buf):
 def chunk(tag,data):return struct.pack(">I",len(data))+tag+data+struct.pack(">I",zlib.crc32(tag+data)&0xffffffff)
 raw=b"".join(b"\0"+bytes(buf[y*W*4:(y+1)*W*4]) for y in range(H))
 return b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",struct.pack(">2I5B",W,H,8,6,0,0,0))+chunk(b"IDAT",zlib.compress(raw,9))+chunk(b"IEND",b"")

os.makedirs(OUT,exist_ok=True)
for kind in KINDS:
 for style in PALETTES:
  name=f"{kind}_{style}.png"
  with open(os.path.join(OUT,name),"wb") as f:f.write(png(draw(kind,style)))
print(f"Generated {len(KINDS)*len(PALETTES)} container textures in {OUT}")
