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
