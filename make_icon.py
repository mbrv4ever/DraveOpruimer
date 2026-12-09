from PIL import Image, ImageDraw
import os, sys
S = 768
im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
d = ImageDraw.Draw(im)
d.rounded_rectangle((16, 16, S-16, S-16), radius=170, fill=(22, 19, 31), outline=(127, 119, 221), width=28)
# bezemsteel (schuin)
d.line((520, 130, 330, 470), fill=(214, 170, 110), width=46)
# bezemkop
d.polygon([(250, 430), (420, 520), (360, 660), (150, 560)], fill=(181, 156, 255))
for i in range(6):
    x0 = 165 + i * 36; y0 = 575 + i * 17
    d.line((x0 + 40, y0 - 70, x0, y0), fill=(110, 90, 200), width=10)
d.rounded_rectangle((270, 420, 410, 480), radius=20, fill=(127, 119, 221))
# sterretjes
def ster(cx, cy, r, kl):
    d.polygon([(cx, cy-r), (cx+r*0.28, cy-r*0.28), (cx+r, cy), (cx+r*0.28, cy+r*0.28),
               (cx, cy+r), (cx-r*0.28, cy+r*0.28), (cx-r, cy), (cx-r*0.28, cy-r*0.28)], fill=kl)
ster(560, 470, 80, (255, 236, 150)); ster(620, 300, 48, (255, 255, 255)); ster(200, 230, 56, (255, 236, 150))
out = sys.argv[1]
for naam, px in [("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)]:
    p = os.path.join(out, "mipmap-" + naam); os.makedirs(p, exist_ok=True)
    im.resize((px, px), Image.LANCZOS).save(os.path.join(p, "ic_launcher.png"))
im.resize((512, 512), Image.LANCZOS).save(os.path.join(out, "..", "..", "..", "..", "icon_512.png"))
im.save(os.path.join(out, "..", "..", "..", "..", "icon.ico"), format="ICO", sizes=[(16,16),(32,32),(48,48),(64,64),(128,128),(256,256)])
