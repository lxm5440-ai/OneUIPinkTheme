from PIL import Image, ImageDraw, ImageFilter
import random, math, os
os.makedirs('app/src/main/assets',exist_ok=True)
os.makedirs('app/src/main/res/drawable-nodpi',exist_ok=True)
random.seed(7)
W,H=1440,2560
img=Image.new('RGB',(W,H))
px=img.load()
top=(255,246,236); mid=(253,214,228); bot=(233,205,240)
for y in range(H):
    t=y/H
    if t<0.55:
        k=t/0.55; c=tuple(int(top[i]+(mid[i]-top[i])*k) for i in range(3))
    else:
        k=(t-0.55)/0.45; c=tuple(int(mid[i]+(bot[i]-mid[i])*k) for i in range(3))
    for x in range(0,W,4):
        for dx in range(4): px[x+dx,y]=c
# soft blobs
ov=Image.new('RGBA',(W,H),(0,0,0,0)); d=ImageDraw.Draw(ov)
for (cx,cy,r,col) in [(200,350,520,(255,183,205,90)),(1300,700,620,(200,170,240,80)),(300,1900,700,(255,205,220,90)),(1250,2250,560,(255,190,170,70))]:
    d.ellipse([cx-r,cy-r,cx+r,cy+r],fill=col)
ov=ov.filter(ImageFilter.GaussianBlur(160)); img=Image.alpha_composite(img.convert('RGBA'),ov)
d=ImageDraw.Draw(img)
def heart(cx,cy,s,col):
    pts=[]
    for i in range(60):
        t=i/60*2*math.pi
        x=16*math.sin(t)**3; y=13*math.cos(t)-5*math.cos(2*t)-2*math.cos(3*t)-math.cos(4*t)
        pts.append((cx+x*s/16,cy-y*s/16))
    d.polygon(pts,fill=col)
for _ in range(46):
    heart(random.uniform(40,W-40),random.uniform(40,H-40),random.uniform(10,30),
          random.choice([(242,124,167,110),(255,255,255,130),(214,160,220,110)]))
img.convert('RGB').save('wallpaper.png',optimize=True)
img.convert('RGB').save('app/src/main/assets/wallpaper.png',optimize=True)
# widget preview
PW,PH=800,340
p=Image.new('RGBA',(PW,PH),(0,0,0,0)); pd=ImageDraw.Draw(p)
pd.rounded_rectangle([4,4,PW-4,PH-4],radius=64,fill=(255,255,255,246),outline=(242,167,195,160),width=3)
try:
    from PIL import ImageFont
    fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',110)
    fs=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',38)
except Exception:
    fb=fs=None
pd.text((56,86),'18:49',font=fb,fill=(74,46,58))
pd.text((60,220),'12-11  Fri',font=fs,fill=(138,90,110))
pd.text((560,86),'17C',font=fb,fill=(74,46,58))
pd.text((566,220),'Luodian',font=fs,fill=(138,90,110))
# heart
pts=[]
for i in range(60):
    t=i/60*2*math.pi; x=16*math.sin(t)**3; y=13*math.cos(t)-5*math.cos(2*t)-2*math.cos(3*t)-math.cos(4*t)
    pts.append((84+x*2.2,58-y*2.2))
pd.polygon(pts,fill=(242,124,167))
p.save('app/src/main/res/drawable-nodpi/widget_preview.png')
print('ok')

# ---- app stickers: pink outline, each app's signature motif ----
S=512
PINK=(242,124,167,255); WHITE=(255,255,255,255)
def canvas():
    im=Image.new('RGBA',(S,S),(0,0,0,0)); return im,ImageDraw.Draw(im)
def blob(d,box,r=110):
    # sticker base: white fill, thick pink outline
    d.rounded_rectangle(box,radius=r,fill=(255,251,253,255),outline=PINK,width=16)
def save(im,name): im.save(f'app/src/main/res/drawable-nodpi/sticker_{name}.png')
def heart2(d,cx,cy,s,col=PINK):
    pts=[]
    for i in range(60):
        t=i/60*2*math.pi; x=16*math.sin(t)**3; y=13*math.cos(t)-5*math.cos(2*t)-2*math.cos(3*t)-math.cos(4*t)
        pts.append((cx+x*s/16,cy-y*s/16))
    d.polygon(pts,fill=col)
# WeChat: two green speech bubbles
im,d=canvas(); blob(d,[56,56,456,456])
d.ellipse([110,150,330,330],fill=(7,193,96,255)); d.polygon([(170,310),(150,380),(240,325)],fill=(7,193,96,255))
d.ellipse([230,210,420,360],fill=(120,220,160,255)); d.polygon([(360,340),(390,400),(300,355)],fill=(120,220,160,255))
for cx,cy in [(180,235),(255,235)]: d.ellipse([cx-16,cy-16,cx+16,cy+16],fill=WHITE)
for cx,cy in [(300,280),(360,280)]: d.ellipse([cx-13,cy-13,cx+13,cy+13],fill=WHITE)
heart2(d,400,120,34); save(im,'wechat')
# QQ: penguin with red scarf
im,d=canvas(); blob(d,[56,56,456,456])
d.ellipse([150,110,362,420],fill=(35,35,45,255))
d.ellipse([195,200,317,410],fill=WHITE)
d.ellipse([205,160,245,205],fill=WHITE); d.ellipse([267,160,307,205],fill=WHITE)
d.ellipse([218,175,235,195],fill=(35,35,45,255)); d.ellipse([280,175,297,195],fill=(35,35,45,255))
d.polygon([(232,215),(280,215),(256,245)],fill=(255,170,40,255))
d.rounded_rectangle([165,255,347,300],radius=22,fill=(230,50,60,255))
d.rounded_rectangle([300,285,345,385],radius=18,fill=(230,50,60,255))
d.ellipse([185,405,245,435],fill=(255,170,40,255)); d.ellipse([270,405,330,435],fill=(255,170,40,255))
heart2(d,405,115,32); save(im,'qq')
# Alipay: blue rounded square + white zhi strokes
im,d=canvas(); blob(d,[56,56,456,456])
d.rounded_rectangle([110,110,402,402],radius=80,fill=(22,119,255,255))
w=26
d.line([(190,175),(322,175)],fill=WHITE,width=w)          # top horizontal
d.line([(256,150),(256,215)],fill=WHITE,width=w)          # vertical
d.line([(205,235),(307,235)],fill=WHITE,width=w)          # middle horizontal
d.line([(256,235),(200,330)],fill=WHITE,width=w)          # left fall
d.line([(256,235),(320,345)],fill=WHITE,width=w)          # right fall
d.line([(185,360),(330,360)],fill=WHITE,width=w)          # bottom horizontal
heart2(d,405,115,32); save(im,'alipay')
# Amap: paper plane on map folds
im,d=canvas(); blob(d,[56,56,456,456])
d.polygon([(110,150),(220,120),(220,400),(110,370)],fill=(190,230,190,255))
d.polygon([(220,120),(330,150),(330,400),(220,400)],fill=(255,240,200,255))
d.polygon([(330,150),(410,120),(410,370),(330,400)],fill=(190,220,245,255))
d.polygon([(150,300),(390,170),(300,390),(255,320)],fill=(40,140,255,255))
d.polygon([(255,320),(300,390),(390,170)],fill=(20,100,220,255))
heart2(d,405,115,30); save(im,'amap')
# Douyin: musical note cyan/red offset on dark
im,d=canvas(); blob(d,[56,56,456,456])
d.rounded_rectangle([110,110,402,402],radius=80,fill=(20,20,28,255))
for dx,col in [(-14,(37,244,238,255)),(14,(254,44,85,255)),(0,WHITE)]:
    d.ellipse([185+dx,300,275+dx,380],fill=col)
    d.rectangle([255+dx,150,282+dx,345],fill=col)
    d.pieslice([282+dx,140,380+dx,270],start=-90,end=90,fill=col)
heart2(d,405,115,30); save(im,'douyin')
# Camera: body + lens
im,d=canvas(); blob(d,[56,56,456,456])
d.rounded_rectangle([105,175,407,390],radius=45,fill=(60,60,75,255))
d.rounded_rectangle([200,135,312,185],radius=20,fill=(60,60,75,255))
d.ellipse([185,205,327,360],fill=(30,30,40,255),outline=WHITE,width=10)
d.ellipse([225,240,290,325],fill=(90,160,255,255))
d.ellipse([240,252,268,282],fill=WHITE)
d.ellipse([345,200,380,235],fill=(255,90,90,255))
heart2(d,405,115,30); save(im,'camera')
# Gallery: flower petals
im,d=canvas(); blob(d,[56,56,456,456])
cols=[(255,90,140,255),(255,150,60,255),(255,210,60,255),(90,200,110,255),(70,150,255,255),(170,110,240,255)]
for i,col in enumerate(cols):
    a=i*math.pi/3-math.pi/2; cx=256+95*math.cos(a); cy=256+95*math.sin(a)
    d.ellipse([cx-72,cy-72,cx+72,cy+72],fill=col)
d.ellipse([216,216,296,296],fill=WHITE); heart2(d,256,262,36)
save(im,'gallery')
# Calendar: red header, rings, dots
im,d=canvas(); blob(d,[56,56,456,456])
d.rounded_rectangle([115,140,397,405],radius=35,fill=WHITE,outline=(220,200,210,255),width=6)
d.rounded_rectangle([115,140,397,225],radius=35,fill=(240,70,80,255)); d.rectangle([115,195,397,225],fill=(240,70,80,255))
for x in (175,256,337): d.rounded_rectangle([x-12,110,x+12,175],radius=12,fill=(120,120,135,255))
for r in range(3):
    for c in range(4):
        cx=165+c*62; cy=265+r*48
        col=PINK if (r==1 and c==2) else (200,205,220,255)
        d.ellipse([cx-15,cy-15,cx+15,cy+15],fill=col)
heart2(d,405,115,30); save(im,'calendar')
# Calculator: four symbol pills
im,d=canvas(); blob(d,[56,56,456,456])
pills=[(150,150,(90,200,130,255),'plus'),(300,150,(80,150,255,255),'minus'),(150,300,(80,150,255,255),'mul'),(300,300,(245,130,175,255),'div')]
for cx,cy,col,kind in pills:
    d.rounded_rectangle([cx-62,cy-62,cx+62,cy+62],radius=34,fill=col)
    w=16
    if kind=='plus':
        d.line([(cx-30,cy),(cx+30,cy)],fill=WHITE,width=w); d.line([(cx,cy-30),(cx,cy+30)],fill=WHITE,width=w)
    elif kind=='minus': d.line([(cx-30,cy),(cx+30,cy)],fill=WHITE,width=w)
    elif kind=='mul':
        d.line([(cx-24,cy-24),(cx+24,cy+24)],fill=WHITE,width=w); d.line([(cx+24,cy-24),(cx-24,cy+24)],fill=WHITE,width=w)
    else:
        d.line([(cx-30,cy),(cx+30,cy)],fill=WHITE,width=w)
        d.ellipse([cx-10,cy-38,cx+10,cy-18],fill=WHITE); d.ellipse([cx-10,cy+18,cx+10,cy+38],fill=WHITE)
heart2(d,405,115,30); save(im,'calculator')
print('stickers ok')
