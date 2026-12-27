#!/usr/bin/env python3
"""
Ludo Club - "Royal table" art, drawn entirely in code (Python PIL + numpy).
No AI-generated raster, no emoji, no stock images.

Produces:
  previews/    home / game / victory phone previews (1080x1920)
  store-assets/  Play Store icon 512x512 + feature graphic 1024x500
  app/src/main/res/  adaptive launcher icon + legacy mipmaps

Board geometry matches model/BoardCoordinates.kt exactly:
  15x15, Red TL / Green TR / Yellow BR / Blue BL,
  starts (col,row) R(1,6) G(8,1) Y(13,8) B(6,13),
  home stretches R row7 c1-5, G col7 r1-5, Y row7 c9-13, B col7 r9-13,
  safe stars (1,6)(6,2)(8,1)(12,6)(13,8)(8,12)(6,13)(2,8),
  centre cells 6..8 (square 6..9), triangles R left G top Y right B bottom.
"""
import math, os, random
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
STORE = os.path.join(ROOT, "store-assets")
RES = os.path.join(ROOT, "app", "src", "main", "res")
FONTS = "/usr/share/fonts/truetype/noto"

def hx(s, a=255):
    s = s.lstrip('#')
    return (int(s[0:2],16), int(s[2:4],16), int(s[4:6],16), a)

# ---- identity -------------------------------------------------------------
FELT_C, FELT, FELT_E = hx('#16665A'), hx('#0B3D36'), hx('#05231F')
WALNUT = [hx('#2E170C'), hx('#5A2E18'), hx('#7B4423'), hx('#9A6238')]
BRASS_D, BRASS, BRASS_L = hx('#8A5A16'), hx('#D9A441'), hx('#F3CF7A')
IVORY, CREAM, INK = hx('#FFF3D6'), hx('#F4DFB2'), hx('#2A1A10')
PARCH_D = hx('#D9BC8A')
COL = {   # main, dark, light
    'red':    (hx('#C62836'), hx('#7E1420'), hx('#FF8A7A')),
    'green':  (hx('#178A50'), hx('#0B5631'), hx('#63D69A')),
    'yellow': (hx('#E8A90C'), hx('#96650A'), hx('#FFD968')),
    'blue':   (hx('#1D65B7'), hx('#123D74'), hx('#74B5F2')),
}

def lerp(a, b, t):
    return tuple(int(a[i] + (b[i]-a[i])*t) for i in range(3)) + (a[3] if len(a) > 3 else 255,)
def alpha(c, a): return (c[0], c[1], c[2], int(a))
def shade(c, t):  # t>0 lighten toward white, t<0 darken
    return lerp(c, (255,255,255,255) if t > 0 else (0,0,0,255), abs(t))

_font_cache = {}
def font(name, size):
    k = (name, round(size))
    if k not in _font_cache:
        _font_cache[k] = ImageFont.truetype(os.path.join(FONTS, name), max(4, round(size)))
    return _font_cache[k]
SERIF = "NotoSerif-Black.ttf"
SANSB = "NotoSans-Black.ttf"
SANSE = "NotoSans-ExtraBold.ttf"
SANS  = "NotoSans-Bold.ttf"

# ---- canvas (design units, supersampled) ----------------------------------
class C:
    def __init__(self, w, h, ss=2, transparent=False, bg=(0,0,0)):
        self.w, self.h, self.ss, self.transparent = w, h, ss, transparent
        if transparent:
            self.img = Image.new('RGBA', (w*ss, h*ss), (0,0,0,0))
        else:
            self.img = Image.new('RGB', (w*ss, h*ss), bg[:3])
        self._refresh()
    def _refresh(self): self.d = ImageDraw.Draw(self.img, 'RGBA')
    def s(self, v): return v * self.ss
    def box(self, b): return [v*self.ss for v in b]
    def pts(self, p): return [(x*self.ss, y*self.ss) for x, y in p]
    def _shape(self, fn, *colors):
        """Semi-transparent paint on a transparent canvas must be composited."""
        trans = any(c is not None and len(c) > 3 and c[3] < 255 for c in colors)
        if self.transparent and trans:
            ov = Image.new('RGBA', self.img.size, (0,0,0,0))
            fn(ImageDraw.Draw(ov))
            self.img.alpha_composite(ov); self._refresh()
        else:
            fn(self.d)
    def rr(self, b, r, fill=None, outline=None, w=1):
        self._shape(lambda d: d.rounded_rectangle(self.box(b), self.s(r), fill=fill,
                    outline=outline, width=max(1, round(self.s(w)))), fill, outline)
    def rect(self, b, fill=None, outline=None, w=1):
        self._shape(lambda d: d.rectangle(self.box(b), fill=fill, outline=outline,
                    width=max(1, round(self.s(w)))), fill, outline)
    def ell(self, b, fill=None, outline=None, w=1):
        self._shape(lambda d: d.ellipse(self.box(b), fill=fill, outline=outline,
                    width=max(1, round(self.s(w)))), fill, outline)
    def circ(self, cx, cy, r, fill=None, outline=None, w=1):
        self.ell([cx-r, cy-r, cx+r, cy+r], fill, outline, w)
    def poly(self, p, fill=None, outline=None, w=1):
        self._shape(lambda d: d.polygon(self.pts(p), fill=fill, outline=outline,
                    width=max(1, round(self.s(w)))), fill, outline)
    def line(self, p, fill, w=1, joint='curve'):
        self._shape(lambda d: d.line(self.pts(p), fill=fill,
                    width=max(1, round(self.s(w))), joint=joint), fill)
    def pieslice(self, b, a0, a1, fill=None):
        self._shape(lambda d: d.pieslice(self.box(b), a0, a1, fill=fill), fill)
    def paste(self, img, x, y, mask=None):
        """img is at design resolution unless it already matches ss size intent."""
        self.img.paste(img, (round(self.s(x)), round(self.s(y))), mask); self._refresh()
    def paste_design(self, img, x, y):
        im = img.resize((img.width*self.ss, img.height*self.ss), Image.BILINEAR)
        if self.transparent or im.mode == 'RGBA':
            base = self.img.convert('RGBA'); base.alpha_composite(im, (round(self.s(x)), round(self.s(y))))
            self.img = base if self.transparent else base.convert('RGB')
        else:
            self.img.paste(im, (round(self.s(x)), round(self.s(y))))
        self._refresh()
    def composite(self, img_ss, x, y):
        base = self.img.convert('RGBA')
        base.alpha_composite(img_ss, (round(self.s(x)), round(self.s(y))))
        self.img = base if self.transparent else base.convert('RGB'); self._refresh()
    def out(self):
        return self.img.resize((self.w, self.h), Image.LANCZOS)
    def save(self, path):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        self.out().save(path); print("wrote", path, self.w, "x", self.h)

# ---- text -----------------------------------------------------------------
def text_size(c, s, fname, size, tracking=0):
    f = font(fname, size*c.ss)
    w = 0
    for ch in s:
        w += c.d.textlength(ch, font=f) + tracking*c.ss
    return (w - tracking*c.ss)/c.ss

def txt(c, cx, cy, s, fname=SANSB, size=40, fill=IVORY, tracking=0,
        stroke=0, stroke_fill=INK, align='c', shadow=None):
    f = font(fname, size*c.ss)
    total = text_size(c, s, fname, size, tracking)
    x = cx - total/2 if align == 'c' else (cx if align == 'l' else cx - total)
    bb = c.d.textbbox((0,0), s, font=f)
    y = cy - (bb[1] + bb[3])/(2*c.ss)
    def render(d, dx, dy, col, st, stc):
        xx = x + dx
        for ch in s:
            d.text(((xx)*c.ss, (y+dy)*c.ss), ch, font=f, fill=col,
                   stroke_width=round(st*c.ss), stroke_fill=stc)
            xx += d.textlength(ch, font=f)/c.ss + tracking
    if shadow:
        dx, dy, col = shadow
        c._shape(lambda d: render(d, dx, dy, col, stroke, col), col)
    c._shape(lambda d: render(d, 0, 0, fill, stroke, stroke_fill), fill)
    return total

def fit_size(c, s, fname, size, max_w, tracking=0):
    while size > 8 and text_size(c, s, fname, size, tracking) > max_w:
        size -= 2
    return size

# ---- gradients / textures -------------------------------------------------
def _mix_arr(a, b, t):
    a = np.array(a[:3], dtype=np.float32); b = np.array(b[:3], dtype=np.float32)
    return a[None,None,:]*(1-t[...,None]) + b[None,None,:]*t[...,None]

def felt_img(w, h, cx=0.5, cy=0.40, seed=7):
    y, x = np.mgrid[0:h, 0:w].astype(np.float32)
    d = np.sqrt(((x-cx*w)/(w*0.78))**2 + ((y-cy*h)/(h*0.62))**2)
    d = np.clip(d, 0, 1.25)
    img = np.where((d < 0.58)[...,None],
                   _mix_arr(FELT_C, FELT, np.clip(d/0.58, 0, 1)**1.15),
                   _mix_arr(FELT, FELT_E, np.clip((d-0.58)/0.6, 0, 1)))
    rng = np.random.default_rng(seed)
    img += rng.normal(0, 3.2, (h, w, 1)).astype(np.float32)
    img += (((x + y) % 3 == 0).astype(np.float32) * 2.0)[...,None]   # weave
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8))

def wood_img(w, h, vertical=False, seed=3, tone=0.0):
    w, h = max(2,int(w)), max(2,int(h))
    y, x = np.mgrid[0:h, 0:w].astype(np.float32)
    lng, crs = (y, x) if vertical else (x, y)
    span = (w if vertical else h)
    rng = np.random.default_rng(seed)
    wob = 5.0*np.sin(lng/150.0 + seed) + 2.2*np.sin(lng/41.0 + crs/120.0)
    grain = np.sin((crs + wob) * 0.85) * 0.5 + np.sin((crs + wob*0.6) * 0.21 + 1.7) * 0.5
    streak = np.clip(0.5 + grain*0.62, 0, 1)
    edge = np.clip(np.abs(crs/span - 0.5)*2, 0, 1) ** 2.2       # darker at rails' edges
    img = _mix_arr(WALNUT[1], WALNUT[2], streak)
    img = img*(1-edge[...,None]*0.55) + np.array(WALNUT[0][:3],np.float32)[None,None,:]*(edge[...,None]*0.55)
    hi = np.clip(streak - 0.82, 0, 1) * 2.2
    img = img*(1-hi[...,None]*0.5) + np.array(WALNUT[3][:3],np.float32)[None,None,:]*(hi[...,None]*0.5)
    img += rng.normal(0, 2.4, (h, w, 1)).astype(np.float32)
    if tone: img *= (1.0 + tone)
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8))

def vgrad(w, h, top, bottom):
    t = np.linspace(0, 1, max(2,int(h)), dtype=np.float32)[:,None]
    t = np.repeat(t, max(2,int(w)), axis=1)
    return Image.fromarray(np.clip(_mix_arr(top, bottom, t),0,255).astype(np.uint8))

def grad_rr(c, b, r, top, bottom, outline=None, w=1):
    x0,y0,x1,y1 = b; W,H = int(x1-x0), int(y1-y0)
    im = vgrad(W, H, top, bottom).resize((W*c.ss, H*c.ss), Image.BILINEAR)
    mask = Image.new('L', im.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0,0,im.width-1,im.height-1], r*c.ss, fill=255)
    c.img.paste(im, (round(c.s(x0)), round(c.s(y0))), mask); c._refresh()
    if outline: c.rr(b, r, outline=outline, w=w)

def grad_circ(c, cx, cy, r, top, bottom, outline=None, w=1):
    D = int(r*2)
    im = vgrad(D, D, top, bottom).resize((D*c.ss, D*c.ss), Image.BILINEAR)
    mask = Image.new('L', im.size, 0); ImageDraw.Draw(mask).ellipse([0,0,im.width-1,im.height-1], fill=255)
    c.img.paste(im, (round(c.s(cx-r)), round(c.s(cy-r))), mask); c._refresh()
    if outline: c.circ(cx, cy, r, outline=outline, w=w)

def shadow_rr(c, b, r, dy=10, blur=14, a=150, spread=0):
    x0,y0,x1,y1 = b; pad = blur*3 + abs(dy) + 4
    W,H = int(x1-x0+pad*2), int(y1-y0+pad*2)
    im = Image.new('RGBA', (W*c.ss, H*c.ss), (0,0,0,0))
    ImageDraw.Draw(im).rounded_rectangle(
        [(pad-spread)*c.ss,(pad-spread)*c.ss,(W-pad+spread)*c.ss,(H-pad+spread)*c.ss],
        r*c.ss, fill=(2,10,8,a))
    im = im.filter(ImageFilter.GaussianBlur(blur*c.ss/2))
    c.composite(im, x0-pad, y0-pad+dy)

def shadow_ell(c, b, dy=4, blur=8, a=160):
    x0,y0,x1,y1 = b; pad = blur*3 + 4
    W,H = int(x1-x0+pad*2), int(y1-y0+pad*2)
    im = Image.new('RGBA', (W*c.ss, H*c.ss), (0,0,0,0))
    ImageDraw.Draw(im).ellipse([pad*c.ss,pad*c.ss,(W-pad)*c.ss,(H-pad)*c.ss], fill=(2,8,6,a))
    im = im.filter(ImageFilter.GaussianBlur(blur*c.ss/2))
    c.composite(im, x0-pad, y0-pad+dy)

def stitching(c, b, spacing=104, col=None):
    col = col or alpha(hx('#F3CF7A'), 30)
    x0,y0,x1,y1 = b
    def dashed(p, q):
        L = math.hypot(q[0]-p[0], q[1]-p[1]); n = int(L//22)
        for i in range(n):
            t0, t1 = i*22/L, min(1,(i*22+11)/L)
            c.line([(p[0]+(q[0]-p[0])*t0, p[1]+(q[1]-p[1])*t0),
                    (p[0]+(q[0]-p[0])*t1, p[1]+(q[1]-p[1])*t1)], col, 2.4)
    k = -int((y1-y0)//spacing) - 2
    while k*spacing < (x1-x0) + (y1-y0):
        o = k*spacing
        # clip diagonals to box crudely by param sampling endpoints
        for sgn in (1,-1):
            pts = []
            for t in np.linspace(0,1,240):
                x = x0 + (x1-x0)*t
                y = y0 + o + sgn*(x-x0) if sgn > 0 else y1 - o - (x-x0)
                if y0+6 <= y <= y1-6: pts.append((x,y))
            if len(pts) > 4: dashed(pts[0], pts[-1])
        k += 1

def felt_table(c, border=20, stitch=True):
    c.paste_design(felt_img(c.w, c.h), 0, 0)
    if stitch: stitching(c, [border+16, border+16, c.w-border-16, c.h-border-16])
    if border:
        b = border
        c.paste_design(wood_img(c.w, b, seed=11), 0, 0)
        c.paste_design(wood_img(c.w, b, seed=13), 0, c.h-b)
        c.paste_design(wood_img(b, c.h-2*b, vertical=True, seed=17), 0, b)
        c.paste_design(wood_img(b, c.h-2*b, vertical=True, seed=19), c.w-b, b)
        c.rect([b-2,b-2,c.w-b+2,c.h-b+2], outline=alpha(BRASS,215), w=3)
        c.rect([b+5,b+5,c.w-b-5,c.h-b-5], outline=alpha(BRASS_L,70), w=1.6)

def stud(c, cx, cy, r=9):
    c.circ(cx, cy+1.5, r, fill=alpha(hx('#140A04'),200))
    sphere(c, cx, cy, r, BRASS_D, BRASS, BRASS_L)
    c.circ(cx, cy, r, outline=alpha(hx('#5E3D0C'),220), w=1.4)

def sphere(c, cx, cy, r, dark, main, light, spec=True):
    steps = 26
    for i in range(steps):
        t = i/(steps-1)
        rr = r*(1-t*0.92)
        col = lerp(dark, main, min(1, t*1.7)) if t < 0.6 else lerp(main, light, (t-0.6)/0.4)
        c.circ(cx - r*0.34*t, cy - r*0.38*t, max(0.6,rr), fill=col)
    if spec and r > 7:
        c.ell([cx-r*0.52, cy-r*0.68, cx-r*0.12, cy-r*0.34], fill=(255,255,255,205))
        c.ell([cx-r*0.44, cy-r*0.62, cx-r*0.22, cy-r*0.44], fill=(255,255,255,235))

def star(c, cx, cy, r, fill, outline=None, w=1.2, rot=-90):
    p = []
    for i in range(10):
        a = math.radians(rot + i*36); rad = r if i % 2 == 0 else r*0.46
        p.append((cx+rad*math.cos(a), cy+rad*math.sin(a)))
    c.poly(p, fill=fill, outline=outline, w=w)

def diamond(c, cx, cy, r, fill):
    c.poly([(cx,cy-r),(cx+r*0.72,cy),(cx,cy+r),(cx-r*0.72,cy)], fill=fill)

# ---- pawn / dice ----------------------------------------------------------
def pawn(c, cx, base_y, h, color='red', shadow=True, glow=False):
    main, dark, light = COL[color]
    if glow:
        for r, a in ((h*0.66,70),(h*0.56,105),(h*0.47,140)):
            c.ell([cx-r, base_y-r*0.42, cx+r, base_y+r*0.42], fill=alpha(BRASS_L,a))
        c.ell([cx-h*0.47, base_y-h*0.20, cx+h*0.47, base_y+h*0.20],
              outline=BRASS_L, w=max(2.5,h*0.045))
        c.ell([cx-h*0.47, base_y-h*0.20, cx+h*0.47, base_y+h*0.20],
              outline=alpha((255,255,255,255),170), w=max(1.2,h*0.016))
    if shadow:
        shadow_ell(c, [cx-h*0.34, base_y-h*0.055, cx+h*0.36, base_y+h*0.075],
                   dy=h*0.02, blur=max(3,h*0.05), a=165)
    bw = h*0.315                      # base half width
    # stem (tapered, gently waisted)
    top_y, bot_y = base_y - h*0.585, base_y - h*0.085
    prof = [(0.150,0.0),(0.128,0.16),(0.118,0.38),(0.135,0.62),(0.185,0.84),(0.255,1.0)]
    left  = [(cx-h*a, top_y+(bot_y-top_y)*t) for a,t in prof]
    right = [(cx+h*a, top_y+(bot_y-top_y)*t) for a,t in reversed(prof)]
    c.poly(left+right, fill=main)
    # cylindrical shading: dark right, light left band
    c.poly([(cx+h*0.02,top_y)] + [(cx+h*a, top_y+(bot_y-top_y)*t) for a,t in prof] +
           [(cx+h*0.05,bot_y)], fill=alpha(dark,150))
    c.poly([(cx-h*0.125,top_y+ (bot_y-top_y)*0.04),(cx-h*0.045,top_y+(bot_y-top_y)*0.02),
            (cx-h*0.055,bot_y-(bot_y-top_y)*0.10),(cx-h*0.175,bot_y-(bot_y-top_y)*0.06)],
           fill=alpha(light,120))
    c.poly(left+right, outline=alpha(shade(dark,-0.35),220), w=max(1.2,h*0.014))
    # base disc with brass foot ring
    c.ell([cx-bw, base_y-h*0.135, cx+bw, base_y+h*0.045], fill=shade(dark,-0.25))
    c.ell([cx-bw, base_y-h*0.165, cx+bw, base_y+h*0.012], fill=dark)
    c.ell([cx-bw, base_y-h*0.185, cx+bw, base_y-h*0.008], fill=main,
          outline=alpha(shade(dark,-0.4),230), w=max(1.2,h*0.014))
    c.ell([cx-bw*0.80, base_y-h*0.172, cx+bw*0.55, base_y-h*0.075], fill=alpha(light,95))
    c.ell([cx-bw*0.985, base_y-h*0.085, cx+bw*0.985, base_y+h*0.055],
          outline=alpha(BRASS,235), w=max(1.6,h*0.026))
    # brass collar
    cy = base_y - h*0.60
    c.ell([cx-h*0.205, cy-h*0.020, cx+h*0.205, cy+h*0.085], fill=BRASS_D)
    c.ell([cx-h*0.205, cy-h*0.052, cx+h*0.205, cy+h*0.045], fill=BRASS,
          outline=alpha(hx('#5E3D0C'),230), w=max(1.0,h*0.012))
    c.ell([cx-h*0.17, cy-h*0.048, cx+h*0.05, cy-h*0.005], fill=alpha(BRASS_L,190))
    # glossy head
    r = h*0.215; hy = base_y - h*0.80
    sphere(c, cx, hy, r, shade(dark,-0.1), main, light)
    c.circ(cx, hy, r, outline=alpha(shade(dark,-0.45),235), w=max(1.2,h*0.015))

PIPS = {1:[(0,0)], 2:[(-1,-1),(1,1)], 3:[(-1,-1),(0,0),(1,1)],
        4:[(-1,-1),(1,-1),(-1,1),(1,1)], 5:[(-1,-1),(1,-1),(0,0),(-1,1),(1,1)],
        6:[(-1,-1),(1,-1),(-1,0),(1,0),(-1,1),(1,1)]}

def _pip(c, cx, cy, r, col=hx('#33200F'), squash=1.0, skew=0.0):
    c.ell([cx-r, cy-r*squash+r*0.16, cx+r, cy+r*squash+r*0.16], fill=(255,252,240,190))
    c.ell([cx-r, cy-r*squash, cx+r, cy+r*squash], fill=col)
    c.ell([cx-r*0.55, cy-r*squash*0.72, cx+r*0.1, cy-r*squash*0.15], fill=alpha(hx('#6B4A26'),170))

def dice_face(c, cx, cy, size, value=5, shadow=True):
    s = size; x0,y0 = cx-s/2, cy-s/2
    if shadow: shadow_rr(c, [x0,y0,x0+s,y0+s], s*0.20, dy=s*0.07, blur=s*0.10, a=170)
    c.rr([x0, y0+s*0.035, x0+s, y0+s+s*0.035], s*0.20, fill=hx('#B79A6B'))
    grad_rr(c, [x0,y0,x0+s,y0+s], s*0.20, hx('#FFFBEE'), hx('#EAD3A4'),
            outline=hx('#9A7A4C'), w=max(1.6,s*0.016))
    c.rr([x0+s*0.045, y0+s*0.045, x0+s*0.955, y0+s*0.955], s*0.16,
         outline=alpha((255,255,255,255),200), w=max(1.4,s*0.02))
    c.ell([x0+s*0.08, y0+s*0.03, x0+s*0.72, y0+s*0.30], fill=(255,255,255,90))
    for gx, gy in PIPS[value]:
        col = COL['red'][0] if (value == 1 or (gx,gy)==(0,0) and value in (3,5)) else hx('#33200F')
        _pip(c, cx+gx*s*0.27, cy+gy*s*0.27, s*0.093 if value > 1 else s*0.15, col)

def dice_cube(c, cx, cy, size, front=5, top=3, right=4, shadow=True):
    """Three-quarter ivory cube. size = front face edge."""
    s = size; dx, dy = s*0.29, s*0.205
    x0, y0 = cx - s/2 - dx/2, cy - s/2 + dy/2
    if shadow:
        shadow_ell(c, [x0-s*0.06, y0+s-s*0.05, x0+s+dx+s*0.08, y0+s+s*0.14],
                   dy=s*0.03, blur=s*0.09, a=175)
    r = s*0.13
    # top face
    c.poly([(x0+r*0.5,y0),(x0+r*0.5+dx,y0-dy),(x0+s+dx-r*0.3,y0-dy),(x0+s-r*0.3,y0)],
           fill=hx('#FFF8E4'), outline=hx('#A4834F'), w=max(1.4,s*0.013))
    # right face
    c.poly([(x0+s,y0+r*0.4),(x0+s+dx,y0-dy+r*0.4),(x0+s+dx,y0+s-dy-r*0.2),(x0+s,y0+s-r*0.2)],
           fill=hx('#DCC08E'), outline=hx('#96743F'), w=max(1.4,s*0.013))
    for gx, gy in PIPS[top]:
        px = x0 + s/2 + gx*s*0.27 + dx/2 - gy*dx*0.30
        py = y0 - dy/2 + gy*dy*0.30
        _pip(c, px, py, s*0.062, hx('#3A2512'), squash=0.55)
    for gx, gy in PIPS[right]:
        px = x0 + s + dx/2 + gx*dx*0.24
        py = y0 + s/2 - dy/2 + gy*s*0.26 - gx*dy*0.28
        _pip(c, px, py, s*0.052, hx('#3A2512'), squash=1.2)
    dice_face(c, x0+s/2, y0+s/2, s, front, shadow=False)

def crest(c, cx, cy, w):
    """Brass shield crest carrying a die, pawn heads at its shoulders."""
    h = w*1.08
    def shield(k, dy=0):
        p = []
        p.append((cx-w*0.5*k, cy-h*0.42*k+dy)); p.append((cx-w*0.5*k, cy+h*0.02*k+dy))
        for t in np.linspace(0,1,16):     # left curve to point
            a = t*math.pi/2
            p.append((cx-w*0.5*k*math.cos(a)**0.8, cy+h*0.02*k + h*0.48*k*math.sin(a)**1.25 + dy))
        for t in np.linspace(1,0,16):
            a = t*math.pi/2
            p.append((cx+w*0.5*k*math.cos(a)**0.8, cy+h*0.02*k + h*0.48*k*math.sin(a)**1.25 + dy))
        p.append((cx+w*0.5*k, cy-h*0.42*k+dy))
        for t in np.linspace(0,1,14):     # shallow arched top
            p.append((cx+w*0.5*k - w*k*t, cy-h*0.42*k - h*0.075*k*math.sin(t*math.pi) + dy))
        return p
    c.poly(shield(1.0, w*0.035), fill=alpha(hx('#03120F'),190))
    c.poly(shield(1.0), fill=BRASS_D)
    c.poly(shield(0.94), fill=BRASS)
    c.poly(shield(0.86), fill=hx('#0D4A40'))
    c.poly(shield(0.86), outline=alpha(BRASS_L,200), w=max(1.4,w*0.014))
    # sunburst behind die
    for i in range(12):
        a = math.radians(i*30 + 8)
        c.line([(cx+math.cos(a)*w*0.13, cy-h*0.04+math.sin(a)*w*0.13),
                (cx+math.cos(a)*w*0.37, cy-h*0.04+math.sin(a)*w*0.37)],
               alpha(BRASS_L,66), max(2,w*0.028))
    for i, col in enumerate(('red','green','yellow','blue')):
        stud(c, cx + (i-1.5)*w*0.20, cy-h*0.375, w*0.030)
    dice_cube(c, cx, cy-h*0.02, w*0.50, front=6, top=3, right=5, shadow=True)
    star(c, cx, cy+h*0.40, w*0.065, BRASS_L, outline=BRASS_D, w=1.2)

def ribbon(c, cx, cy, w, h, s, size, tracking=14):
    main, dark, light = COL['red']
    fold = h*0.52
    shadow_rr(c, [cx-w/2, cy-h/2, cx+w/2, cy+h/2], h*0.16, dy=h*0.14, blur=h*0.18, a=165)
    for sgn in (-1,1):     # folded tails
        x = cx + sgn*w/2
        c.poly([(x, cy-h*0.34),(x+sgn*fold*1.15, cy-h*0.44),(x+sgn*fold*0.78, cy),
                (x+sgn*fold*1.15, cy+h*0.44),(x, cy+h*0.34)],
               fill=dark, outline=alpha(shade(dark,-0.4),230), w=1.6)
        c.poly([(x, cy-h*0.34),(x+sgn*fold*0.34, cy-h*0.10),(x+sgn*fold*0.34, cy+h*0.10),
                (x, cy+h*0.34)], fill=alpha(shade(dark,-0.45),200))
    grad_rr(c, [cx-w/2, cy-h/2, cx+w/2, cy+h/2], h*0.15, shade(main,0.14), dark,
            outline=alpha(shade(dark,-0.45),255), w=2)
    c.rr([cx-w/2+6, cy-h/2+6, cx+w/2-6, cy+h/2-6], h*0.12,
         outline=alpha(BRASS_L,215), w=2.2)
    c.ell([cx-w*0.44, cy-h*0.52, cx+w*0.30, cy-h*0.05], fill=(255,255,255,46))
    txt(c, cx, cy+1, s, SANSB, size, IVORY, tracking=tracking,
        shadow=(0, max(2,size*0.06), alpha(shade(dark,-0.55),230)))

def logo(c, cx, top, k=1.0, tagline=True, crest_w=196):
    """Returns bottom y. k=1 sized for a 1080-wide phone."""
    crest(c, cx, top + crest_w*0.56*k, crest_w*k)
    pawn(c, cx-452*k, top+348*k, 172*k, 'red')
    pawn(c, cx+452*k, top+348*k, 172*k, 'blue')
    size = 238*k; cy = top + 322*k
    # cast shadow, dark keyline, then ivory->gold gradient letters
    txt(c, cx, cy+12*k, "LUDO", SERIF, size, alpha(hx('#02100D'),205), tracking=6*k, stroke=10*k,
        stroke_fill=alpha(hx('#02100D'),205))
    txt(c, cx, cy, "LUDO", SERIF, size, hx('#3A2008'), tracking=6*k, stroke=11*k,
        stroke_fill=hx('#3A2008'))
    txt(c, cx, cy, "LUDO", SERIF, size, BRASS, tracking=6*k, stroke=5.5*k, stroke_fill=BRASS)
    # gradient face via mask
    W = int(text_size(c, "LUDO", SERIF, size, 6*k) + 60*k); H = int(size*1.35)
    sub = C(W, H, ss=c.ss, transparent=True)
    txt(sub, W/2, H/2, "LUDO", SERIF, size, (255,255,255,255), tracking=6*k)
    mask = sub.img.split()[3]
    grad = vgrad(W, H, hx('#FFFBEA'), hx('#FFFBEA'))
    t = np.linspace(0,1,H,dtype=np.float32)[:,None]; t = np.repeat(t,W,axis=1)
    arr = np.where((t<0.52)[...,None], _mix_arr(hx('#FFFBEA'), IVORY, np.clip(t/0.52,0,1)),
                   _mix_arr(IVORY, hx('#E4B65C'), np.clip((t-0.52)/0.48,0,1)))
    grad = Image.fromarray(np.clip(arr,0,255).astype(np.uint8)).resize(mask.size, Image.BILINEAR)
    face = Image.new('RGBA', mask.size, (0,0,0,0)); face.paste(grad, (0,0), mask)
    c.composite(face, cx-W/2, cy-H/2)
    ribbon(c, cx, top+452*k, 430*k, 92*k, "CLUB", 58*k, tracking=26*k)
    y = top + 512*k
    if tagline:
        s = "THE ROYAL TABLE GAME"; sz = 30*k
        w = text_size(c, s, SANSE, sz, 9*k)
        txt(c, cx, y+34*k, s, SANSE, sz, BRASS_L, tracking=9*k,
            shadow=(0,2,alpha(hx('#02100D'),190)))
        for sgn in (-1,1):
            x0 = cx + sgn*(w/2+34*k); x1 = cx + sgn*(w/2+132*k)
            c.line([(x0,y+34*k),(x1,y+34*k)], alpha(BRASS,200), 2.6*k)
            diamond(c, cx+sgn*(w/2+20*k), y+34*k, 7*k, BRASS)
        y += 74*k
    return y

# ---- board (exact 15x15 geometry) -----------------------------------------
BASES = {'red':(0,0), 'green':(9,0), 'yellow':(9,9), 'blue':(0,9)}   # (col,row)
STARTS = {(1,6):'red', (8,1):'green', (13,8):'yellow', (6,13):'blue'}
SAFE = {(1,6),(6,2),(8,1),(12,6),(13,8),(8,12),(6,13),(2,8)}
STRETCH = {}
for i in range(1,6):  STRETCH[(i,7)] = 'red';    STRETCH[(7,i)] = 'green'
for i in range(9,14): STRETCH[(i,7)] = 'yellow'; STRETCH[(7,i)] = 'blue'
ENTRY = {(0,7):('red',(1,0)), (7,0):('green',(0,1)), (14,7):('yellow',(-1,0)), (7,14):('blue',(0,-1))}

def _cell(c, x, y, s, fill, dark=None, light=None):
    c.rect([x, y, x+s, y+s], fill=fill)
    c.rect([x, y, x+s, y+s], outline=alpha(hx('#8A6B3E'),200), w=max(1.1,s*0.028))
    hi = light or alpha((255,255,255,255),150)
    lo = alpha(dark,150) if dark else alpha(hx('#C4A878'),170)
    w = max(1.4, s*0.055)
    c.line([(x+w,y+w),(x+s-w,y+w)], hi, w)
    c.line([(x+w,y+w),(x+w,y+s-w)], alpha((255,255,255,255),90), w)
    c.line([(x+w,y+s-w),(x+s-w,y+s-w)], lo, w)
    c.line([(x+s-w,y+w),(x+s-w,y+s-w)], lo, w*0.8)

def board(c, x, y, size, pawns=True, glow_cell=(6,4), frame=None):
    f = frame if frame is not None else size*0.037
    shadow_rr(c, [x,y,x+size,y+size], size*0.045, dy=size*0.016, blur=size*0.026, a=185)
    # walnut frame: grain runs along each rail
    c.paste_design(wood_img(int(size), int(f)+2, seed=23), x, y)
    c.paste_design(wood_img(int(size), int(f)+2, seed=29), x, y+size-f-2)
    c.paste_design(wood_img(int(f)+2, int(size-2*f), vertical=True, seed=31), x, y+f)
    c.paste_design(wood_img(int(f)+2, int(size-2*f), vertical=True, seed=37), x+size-f-2, y+f)
    c.rr([x,y,x+size,y+size], size*0.045, outline=alpha(hx('#170B04'),255), w=max(2,size*0.004))
    c.rr([x+3,y+3,x+size-3,y+size-3], size*0.042, outline=alpha(BRASS,190), w=max(1.6,size*0.003))
    ix, iy, isz = x+f, y+f, size-2*f
    c.rect([ix-4,iy-4,ix+isz+4,iy+isz+4], outline=BRASS, w=max(2.4,size*0.005))
    c.rect([ix,iy,ix+isz,iy+isz], fill=hx('#E9D2A2'))
    s = isz/15.0
    P = lambda col,row: (ix+col*s, iy+row*s)
    # corner bases
    for name,(bc,br) in BASES.items():
        main, dark, light = COL[name]; bx, by = P(bc,br)
        im = vgrad(int(6*s), int(6*s), shade(main,0.10), dark)
        c.paste_design(im, bx, by)
        c.rect([bx,by,bx+6*s,by+6*s], outline=alpha(shade(dark,-0.35),255), w=max(1.6,s*0.04))
        # stitched brass keyline + cream inset
        c.rr([bx+s*0.30,by+s*0.30,bx+s*5.70,by+s*5.70], s*0.42,
             outline=alpha(BRASS_L,150), w=max(1.4,s*0.035))
        shadow_rr(c, [bx+s*0.86,by+s*0.86,bx+s*5.14,by+s*5.14], s*0.55,
                  dy=s*0.07, blur=s*0.10, a=130)
        grad_rr(c, [bx+s*0.86,by+s*0.86,bx+s*5.14,by+s*5.14], s*0.55,
                hx('#FFFAE9'), CREAM, outline=alpha(BRASS_D,235), w=max(1.8,s*0.045))
        c.rr([bx+s*1.00,by+s*1.00,bx+s*5.00,by+s*5.00], s*0.46,
             outline=alpha(BRASS,150), w=max(1.2,s*0.028))
        for sx in (2.0,4.0):
            for sy in (2.0,4.0):
                cx, cy = bx+sx*s, by+sy*s
                c.circ(cx, cy+s*0.035, s*0.62, fill=alpha(hx('#B89468'),190))
                grad_circ(c, cx, cy, s*0.62, lerp(CREAM, light, 0.35), lerp(CREAM, main, 0.42),
                          outline=alpha(dark,215), w=max(1.6,s*0.04))
                c.circ(cx, cy, s*0.47, outline=alpha(dark,120), w=max(1.2,s*0.03))
                c.ell([cx-s*0.45,cy+s*0.28,cx+s*0.45,cy+s*0.58], fill=(255,255,255,80))
    # cross cells
    for row in range(15):
        for col in range(15):
            if not (6 <= col <= 8 or 6 <= row <= 8): continue
            if 6 <= col <= 8 and 6 <= row <= 8: continue          # centre
            cx, cy = P(col,row); key = (col,row)
            if key in STRETCH or key in STARTS:
                name = STRETCH.get(key) or STARTS[key]
                main, dark, light = COL[name]
                _cell(c, cx, cy, s, main, dark=shade(dark,-0.15), light=alpha(light,190))
                c.ell([cx+s*0.10,cy+s*0.05,cx+s*0.78,cy+s*0.42], fill=(255,255,255,52))
            else:
                _cell(c, cx, cy, s, hx('#FFF6DE') if (col+row) % 2 else hx('#FBEECD'))
            if key in SAFE:
                on_colour = key in STARTS
                star(c, cx+s/2, cy+s/2+s*0.03, s*0.335, alpha(hx('#7A5518'),150))
                star(c, cx+s/2, cy+s/2, s*0.335,
                     IVORY if on_colour else BRASS,
                     outline=alpha(BRASS_D,235), w=max(1.1,s*0.026))
                c.circ(cx+s/2, cy+s/2, s*0.055, fill=BRASS_D if not on_colour else BRASS)
            if key in ENTRY:
                name,(dx,dy) = ENTRY[key]; main, dark, _ = COL[name]
                mx, my = cx+s/2, cy+s/2
                tip = (mx+dx*s*0.34, my+dy*s*0.34)
                b1 = (mx-dx*s*0.20-dy*s*0.26, my-dy*s*0.20-dx*s*0.26)
                b2 = (mx-dx*s*0.20+dy*s*0.26, my-dy*s*0.20+dx*s*0.26)
                c.poly([tip,b1,b2], fill=main, outline=alpha(dark,230), w=max(1.1,s*0.026))
    # centre: square 6..9, four triangles + brass medallion
    cx0, cy0 = P(6,6); cx1, cy1 = P(9,9); mx, my = (cx0+cx1)/2, (cy0+cy1)/2
    tris = {'red':[(cx0,cy0),(mx,my),(cx0,cy1)], 'green':[(cx0,cy0),(cx1,cy0),(mx,my)],
            'yellow':[(cx1,cy0),(cx1,cy1),(mx,my)], 'blue':[(cx0,cy1),(mx,my),(cx1,cy1)]}
    for name, p in tris.items():
        main, dark, light = COL[name]
        c.poly(p, fill=main)
        c.poly([p[0], (mx,my), ((p[0][0]+p[-1][0])/2,(p[0][1]+p[-1][1])/2)],
               fill=alpha(light,72))
        c.poly(p, outline=alpha(hx('#6E4E18'),235), w=max(1.6,s*0.04))
    c.rect([cx0,cy0,cx1,cy1], outline=alpha(BRASS_D,255), w=max(2,s*0.05))
    shadow_ell(c, [mx-s*0.62,my-s*0.62,mx+s*0.62,my+s*0.62], dy=s*0.05, blur=s*0.08, a=150)
    grad_circ(c, mx, my, s*0.62, BRASS_L, BRASS_D, outline=hx('#5E3D0C'), w=max(1.8,s*0.045))
    grad_circ(c, mx, my, s*0.47, hx('#12564B'), FELT_E, outline=alpha(BRASS_L,230), w=max(1.4,s*0.032))
    for i in range(16):
        a = math.radians(i*22.5)
        c.circ(mx+math.cos(a)*s*0.545, my+math.sin(a)*s*0.545, s*0.032, fill=hx('#6E4A0E'))
    star(c, mx, my, s*0.30, BRASS_L, outline=BRASS_D, w=max(1.2,s*0.03))
    # brass studs on the frame
    for t in (0.5,):
        stud(c, x+size*t, y+f/2, f*0.24); stud(c, x+size*t, y+size-f/2, f*0.24)
        stud(c, x+f/2, y+size*t, f*0.24); stud(c, x+size-f/2, y+size*t, f*0.24)
    for sx in (x+f/2, x+size-f/2):
        for sy in (y+f/2, y+size-f/2): stud(c, sx, sy, f*0.27)
    if not pawns: return (ix, iy, s)
    # a plausible mid-game: most gotis home, a few racing, red to move
    in_base = {'red':[(2,2),(4,2)], 'green':[(2,2),(4,4)],
               'yellow':[(2,4),(4,4)], 'blue':[(2,2),(4,2),(2,4)]}
    draw_list = []
    for name,(bc,br) in BASES.items():
        for sx,sy in in_base[name]:
            draw_list.append((iy+(br+sy)*s+s*0.42, ix+(bc+sx)*s, s*1.28, name, False))
    track = [('red',(6,4)), ('red',(3,7)), ('green',(10,6)), ('green',(7,3)),
             ('yellow',(8,11)), ('yellow',(11,7)), ('blue',(5,8)), ('green',(8,1))]
    # green keeps 2 home + 3 out would be 5: drop the extra base pawn instead
    draw_list = [d for d in draw_list if not (d[3]=='green' and d[0] > iy+4*s)]
    for name,(col,row) in track:
        draw_list.append((iy+(row+1)*s-s*0.06, ix+(col+0.5)*s, s*1.34, name,
                          (col,row) == glow_cell))
    for base_y, cx, h, name, glow in sorted(draw_list):
        pawn(c, cx, base_y, h, name, glow=glow)
    return (ix, iy, s)

# ---- UI pieces ------------------------------------------------------------
def plaque(c, b, r=34, selected=False, muted=False, top=None, bottom=None):
    shadow_rr(c, b, r, dy=12, blur=16, a=165)
    c.rr([b[0]-3,b[1]+4,b[2]+3,b[3]+7], r+3, fill=hx('#4A2E0C') if selected else hx('#2E1B08'))
    grad_rr(c, b, r, top or (hx('#E7D8B8') if muted else hx('#FFFAE9')),
            bottom or (hx('#CBB48C') if muted else hx('#EFD9AC')),
            outline=BRASS if selected else hx('#8A6B3E'), w=5 if selected else 3)
    c.rr([b[0]+9,b[1]+9,b[2]-9,b[3]-9], r-8,
         outline=alpha(BRASS if selected else hx('#B89468'), 220 if selected else 150),
         w=2.6 if selected else 2)
    if selected:
        c.rr([b[0]-6,b[1]-6,b[2]+6,b[3]+6], r+6, outline=alpha(BRASS_L,150), w=3)
    for sx in (b[0]+24, b[2]-24):
        for sy in (b[1]+24, b[3]-24): stud(c, sx, sy, 6.5)

def medallion(c, cx, cy, r, muted=False):
    shadow_ell(c, [cx-r,cy-r,cx+r,cy+r], dy=r*0.08, blur=r*0.12, a=140)
    grad_circ(c, cx, cy, r, BRASS_L, BRASS_D, outline=hx('#5E3D0C'), w=2.4)
    grad_circ(c, cx, cy, r*0.86, hx('#1A6B5E') if not muted else hx('#39544E'),
              FELT_E if not muted else hx('#1B2E2A'), outline=alpha(BRASS_L,210), w=2)
    for i in range(24):
        a = math.radians(i*15)
        c.circ(cx+math.cos(a)*r*0.93, cy+math.sin(a)*r*0.93, r*0.022, fill=hx('#6E4A0E'))

def robot(c, cx, cy, w, accent='green'):
    main, dark, light = COL[accent]; h = w*0.82
    c.line([(cx,cy-h*0.50),(cx,cy-h*0.76)], BRASS, max(2.4,w*0.05))
    sphere(c, cx, cy-h*0.82, w*0.095, COL['red'][1], COL['red'][0], COL['red'][2])
    for sgn in (-1,1):   # ear caps
        c.rr([cx+sgn*w*0.50-w*0.07, cy-h*0.16, cx+sgn*w*0.50+w*0.07, cy+h*0.20],
             w*0.06, fill=BRASS, outline=BRASS_D, w=1.8)
    shadow_rr(c, [cx-w/2,cy-h/2,cx+w/2,cy+h/2], w*0.20, dy=w*0.05, blur=w*0.07, a=140)
    grad_rr(c, [cx-w/2,cy-h/2,cx+w/2,cy+h/2], w*0.20, hx('#FFFAE9'), hx('#D9BE8E'),
            outline=hx('#7A5A28'), w=2.4)
    grad_rr(c, [cx-w*0.39,cy-h*0.36,cx+w*0.39,cy+h*0.14], w*0.14, hx('#14473E'), hx('#06231F'),
            outline=alpha(BRASS,220), w=2)
    for sgn in (-1,1):
        c.circ(cx+sgn*w*0.185, cy-h*0.11, w*0.105, fill=alpha(light,90))
        c.circ(cx+sgn*w*0.185, cy-h*0.11, w*0.072, fill=light)
        c.circ(cx+sgn*w*0.185-w*0.022, cy-h*0.15, w*0.026, fill=(255,255,255,240))
    for i in range(5):   # speaker grille smile
        x = cx + (i-2)*w*0.115
        c.line([(x,cy+h*0.27),(x,cy+h*0.38)], alpha(hx('#7A5A28'),225), max(2.2,w*0.038))
    c.ell([cx-w*0.42,cy-h*0.52,cx+w*0.1,cy-h*0.30], fill=(255,255,255,70))

def globe_lock(c, cx, cy, r):
    grad_circ(c, cx-r*0.12, cy-r*0.08, r*0.82, hx('#7FA8B8'), hx('#2E5566'),
              outline=alpha(BRASS_L,200), w=2.2)
    gx, gy, gr = cx-r*0.12, cy-r*0.08, r*0.82
    for k in (0.38, 0.74, 1.0):
        c.ell([gx-gr*k, gy-gr, gx+gr*k, gy+gr], outline=alpha(IVORY,150), w=2)
    for t in (-0.58, 0.0, 0.58):
        w2 = gr*math.sqrt(max(0.05,1-t*t))
        c.line([(gx-w2,gy+gr*t),(gx+w2,gy+gr*t)], alpha(IVORY,150), 2)
    c.ell([gx-gr*0.7,gy-gr*0.85,gx+gr*0.05,gy-gr*0.35], fill=(255,255,255,66))
    lx, ly, lw, lh = cx+r*0.42, cy+r*0.46, r*0.72, r*0.62     # padlock
    c.ell([lx-lw*0.30, ly-lh*0.95, lx+lw*0.30, ly-lh*0.10], outline=BRASS_L, w=r*0.11)
    shadow_rr(c, [lx-lw/2,ly-lh/2,lx+lw/2,ly+lh/2], r*0.12, dy=4, blur=7, a=150)
    grad_rr(c, [lx-lw/2,ly-lh/2,lx+lw/2,ly+lh/2], r*0.12, BRASS_L, BRASS_D,
            outline=hx('#5E3D0C'), w=2)
    c.circ(lx, ly-lh*0.08, r*0.10, fill=hx('#3A2606'))
    c.poly([(lx-r*0.055,ly+lh*0.30),(lx+r*0.055,ly+lh*0.30),(lx+r*0.03,ly),(lx-r*0.03,ly)],
           fill=hx('#3A2606'))

def wax_seal(c, cx, cy, r):
    main, dark, light = COL['red']
    p = []
    for i in range(48):
        a = math.radians(i*7.5); rad = r*(1 + 0.055*math.sin(i*2.6))
        p.append((cx+rad*math.cos(a), cy+rad*math.sin(a)))
    shadow_ell(c, [cx-r,cy-r,cx+r,cy+r], dy=r*0.12, blur=r*0.14, a=150)
    c.poly(p, fill=dark)
    grad_circ(c, cx, cy, r*0.88, shade(main,0.12), dark, outline=alpha(light,160), w=2)
    c.circ(cx, cy, r*0.70, outline=alpha(BRASS_L,215), w=2.4)
    c.line([(cx-r*0.34,cy+r*0.02),(cx-r*0.08,cy+r*0.30),(cx+r*0.38,cy-r*0.28)],
           IVORY, max(4,r*0.15))

def big_button(c, b, s, color='green', size=54, tracking=5):
    main, dark, light = COL[color]; r = (b[3]-b[1])*0.30
    shadow_rr(c, b, r, dy=18, blur=20, a=185)
    c.rr([b[0],b[1]+14,b[2],b[3]+14], r, fill=shade(dark,-0.38))       # 3D lip
    c.rr([b[0]-4,b[1]-4,b[2]+4,b[3]+4], r+4, fill=BRASS_D)
    grad_rr(c, b, r, shade(main,0.22), dark, outline=alpha(BRASS_L,255), w=3.4)
    c.rr([b[0]+10,b[1]+8,b[2]-10,b[1]+(b[3]-b[1])*0.46], r*0.8, fill=(255,255,255,58))
    c.rr([b[0]+9,b[1]+9,b[2]-9,b[3]-9], r-8, outline=alpha(BRASS_L,170), w=2.2)
    cx, cy = (b[0]+b[2])/2, (b[1]+b[3])/2
    for sgn in (-1,1): diamond(c, cx+sgn*((b[2]-b[0])/2-52), cy, 11, BRASS_L)
    txt(c, cx, cy+2, s, SANSB, size, IVORY, tracking=tracking,
        shadow=(0,5,alpha(shade(dark,-0.6),240)))

def section_label(c, cx, cy, s, k=1.0):
    w = text_size(c, s, SANSE, 29*k, 8*k)
    txt(c, cx, cy, s, SANSE, 29*k, BRASS_L, tracking=8*k,
        shadow=(0,2,alpha(hx('#02100D'),190)))
    for sgn in (-1,1):
        c.line([(cx+sgn*(w/2+30*k),cy),(cx+sgn*(w/2+118*k),cy)], alpha(BRASS,170), 2.4*k)
        diamond(c, cx+sgn*(w/2+18*k), cy, 6.5*k, BRASS)

def avatar(c, cx, cy, r, color, kind='bot'):
    main, dark, light = COL[color]
    grad_circ(c, cx, cy, r, BRASS_L, BRASS_D, outline=hx('#5E3D0C'), w=2.2)
    grad_circ(c, cx, cy, r*0.86, shade(main,0.16), dark, outline=alpha(IVORY,190), w=1.8)
    if kind == 'bot':
        robot(c, cx, cy+r*0.10, r*1.06, accent=color)
    elif kind == 'you':
        # crowned player bust, drawn shapes only
        c.ell([cx-r*0.52, cy+r*0.30, cx+r*0.52, cy+r*1.02], fill=hx('#0D4A40'))
        c.ell([cx-r*0.52, cy+r*0.30, cx+r*0.52, cy+r*1.02], outline=alpha(BRASS_L,200), w=2)
        c.poly([(cx-r*0.16,cy+r*0.34),(cx+r*0.16,cy+r*0.34),(cx,cy+r*0.66)], fill=IVORY)
        sphere(c, cx, cy-r*0.02, r*0.34, hx('#B97F56'), hx('#E3AC7E'), hx('#F6CFA6'), spec=False)
        c.pieslice([cx-r*0.36,cy-r*0.42,cx+r*0.36,cy+r*0.30], 180, 360, fill=hx('#2E1B10'))
        c.ell([cx-r*0.36,cy-r*0.44,cx+r*0.36,cy-r*0.10], fill=hx('#2E1B10'))
        for sgn in (-1,1):
            c.circ(cx+sgn*r*0.13, cy+r*0.02, r*0.038, fill=INK)
            c.circ(cx+sgn*r*0.24, cy+r*0.14, r*0.07, fill=alpha(COL['red'][2],110))
        c.line([(cx-r*0.11,cy+r*0.15),(cx,cy+r*0.20),(cx+r*0.11,cy+r*0.15)],
               hx('#8A5636'), max(2,r*0.045))
        crown(c, cx, cy-r*0.52, r*0.72)
    else:
        pawn(c, cx, cy+r*0.68, r*1.35, color, shadow=False)

def crown(c, cx, cy, w):
    h = w*0.62
    p = [(cx-w/2,cy+h*0.5),(cx-w/2,cy-h*0.28),(cx-w*0.22,cy+h*0.02),(cx,cy-h*0.52),
         (cx+w*0.22,cy+h*0.02),(cx+w/2,cy-h*0.28),(cx+w/2,cy+h*0.5)]
    c.poly([(a,b+h*0.09) for a,b in p], fill=alpha(hx('#3A2606'),180))
    c.poly(p, fill=BRASS, outline=hx('#6E4A0E'), w=2)
    c.poly([p[0],p[1],p[2],(cx,cy+h*0.5)], fill=alpha(BRASS_L,150))
    c.rr([cx-w/2,cy+h*0.30,cx+w/2,cy+h*0.56], h*0.10, fill=BRASS_D, outline=hx('#6E4A0E'), w=1.6)
    for i, col in enumerate(('red','green','blue')):
        sphere(c, cx+(i-1)*w*0.28, cy+h*0.43, w*0.065, COL[col][1], COL[col][0], COL[col][2], spec=False)
    for x, yy in ((cx-w/2,cy-h*0.34),(cx,cy-h*0.60),(cx+w/2,cy-h*0.34)):
        sphere(c, x, yy, w*0.075, BRASS_D, BRASS, BRASS_L, spec=False)

# ---- screens --------------------------------------------------------------
def mode_plaque(c, y, kind, title, sub, selected=False, muted=False, tag=None):
    b = [66, y, 1014, y+188]
    plaque(c, b, 36, selected=selected, muted=muted)
    cx, cy, r = 176, y+94, 76
    medallion(c, cx, cy, r, muted=muted)
    if kind == 'computer':
        pawn(c, cx-38, cy+52, 108, 'red')
        robot(c, cx+34, cy+12, 82, accent='green')
    elif kind == 'pass':
        for (dx, col, h, by) in ((-42,'red',84,42),(-14,'green',96,50),(14,'yellow',96,50),(42,'blue',84,42)):
            pawn(c, cx+dx, cy+by, h, col)
    else:
        globe_lock(c, cx, cy, 62)
    ink = hx('#6B5A42') if muted else INK
    txt(c, 292, y+72, title, SERIF, 52, ink, align='l')
    txt(c, 294, y+128, sub, SANS, 30, hx('#7A6A52') if muted else hx('#6E4E2A'), align='l')
    if selected:
        wax_seal(c, 936, cy, 44)
    elif tag:
        w = text_size(c, tag, SANSB, 24, 3) + 44
        grad_rr(c, [992-w, cy-27, 992, cy+27], 27, BRASS_L, BRASS_D, outline=hx('#6E4A0E'), w=2)
        txt(c, 992-w/2, cy+1, tag, SANSB, 24, hx('#3A2606'), tracking=3)
    else:
        c.line([(918,cy-26),(946,cy),(918,cy+26)], alpha(hx('#9A7A4C'),230), 9)

def home():
    c = C(1080, 1920, ss=2)
    felt_table(c, border=20)
    logo(c, 540, 26, k=0.92)
    y = 604
    mode_plaque(c, y, 'computer', "Vs Computer", "You against the house bots", selected=True)
    mode_plaque(c, y+210, 'pass', "Pass & Play", "Everyone plays on this phone")
    mode_plaque(c, y+420, 'online', "Online Room", "Private rooms with friends",
                muted=True, tag="COMING SOON")
    section_label(c, 540, 1272, "PLAYERS")
    for i, n in enumerate((2,3,4)):
        cx = 540 + (i-1)*196; cy = 1362; sel = (n == 4)
        shadow_ell(c, [cx-72,cy-58,cx+72,cy+58], dy=8, blur=10, a=150)
        if sel:
            c.rr([cx-78,cy-60,cx+78,cy+66], 34, fill=shade(COL['green'][1],-0.3))
            grad_rr(c, [cx-78,cy-64,cx+78,cy+58], 34, shade(COL['green'][0],0.18),
                    COL['green'][1], outline=BRASS_L, w=4)
            col = IVORY
        else:
            grad_rr(c, [cx-78,cy-64,cx+78,cy+58], 34, hx('#FFFAE9'), hx('#E4CCA0'),
                    outline=hx('#8A6B3E'), w=3)
            col = INK
        txt(c, cx, cy-14, str(n), SERIF, 62, col)
        for j in range(n):
            cols = ('red','yellow') if n == 2 else ('red','green','yellow','blue')
            sphere(c, cx+(j-(n-1)/2)*30, cy+34, 11, COL[cols[j]][1], COL[cols[j]][0],
                   COL[cols[j]][2], spec=False)
    # name field: inset cream cartouche
    b = [150, 1478, 930, 1588]
    shadow_rr(c, b, 32, dy=8, blur=12, a=145)
    c.rr([b[0]-4,b[1]-4,b[2]+4,b[3]+4], 36, fill=BRASS_D)
    grad_rr(c, b, 32, hx('#E9D2A2'), hx('#FFFAE9'), outline=alpha(BRASS_L,230), w=2.6)
    pawn(c, 222, 1568, 86, 'red')
    txt(c, 286, 1508, "YOUR NAME", SANSE, 22, hx('#9A7A4C'), tracking=5, align='l')
    txt(c, 284, 1554, "Player 1", SANSE, 42, INK, align='l')
    big_button(c, [150, 1646, 930, 1796], "START MATCH", size=58, tracking=6)
    txt(c, 540, 1862, "2–4 players  ·  no account needed", SANS, 27,
        alpha(CREAM,205), shadow=(0,2,alpha(hx('#02100D'),180)))
    return c

def player_chip(c, b, color, name, sub, kind, active=False, flip=False, home_n=0):
    if active:
        c.rr([b[0]-9,b[1]-9,b[2]+9,b[3]+9], 40, outline=alpha(BRASS_L,110), w=10)
    plaque(c, b, 34, selected=active)
    cy = (b[1]+b[3])/2
    ax = b[2]-64 if flip else b[0]+64
    avatar(c, ax, cy, 50, color, kind)
    tx = b[2]-138 if flip else b[0]+138
    al = 'r' if flip else 'l'
    txt(c, tx, cy-24, name, SANSE, 40, INK, align=al)
    txt(c, tx, cy+26, sub, SANS, 26, hx('#6E4E2A'), align=al)
def top_rail(c):
    c.paste_design(wood_img(1080, 138, seed=41), 0, 0)
    c.rect([0,132,1080,138], fill=BRASS_D); c.rect([0,130,1080,133], fill=BRASS_L)
    for sx in (36, 1044): stud(c, sx, 68, 9)
    # round brass home / restart buttons
    for cx, kind in ((112,'home'), (968,'restart')):
        shadow_ell(c, [cx-46,24,cx+46,116], dy=6, blur=8, a=160)
        grad_circ(c, cx, 68, 46, hx('#FFFAE9'), hx('#DCC08E'), outline=BRASS_D, w=3)
        c.circ(cx, 68, 38, outline=alpha(BRASS,190), w=2)
        if kind == 'home':
            c.poly([(cx-24,68),(cx,42),(cx+24,68)], fill=COL['red'][0], outline=COL['red'][1], w=2)
            c.rr([cx-17,66,cx+17,94], 4, fill=hx('#0D4A40'))
            c.rr([cx-7,76,cx+7,94], 3, fill=BRASS_L)
        else:
            for a0 in range(-40, 280, 6):
                a = math.radians(a0)
                c.circ(cx+math.cos(a)*21, 68+math.sin(a)*21, 4.6, fill=hx('#0D4A40'))
            c.poly([(cx+8,38),(cx+30,44),(cx+16,60)], fill=COL['red'][0], outline=COL['red'][1], w=1.6)
    dice_cube(c, 368, 70, 62, front=6, top=3, right=5)
    txt(c, 596, 62, "LUDO", SERIF, 72, IVORY, tracking=4, stroke=2, stroke_fill=hx('#3A2008'),
        shadow=(0,4,alpha(hx('#140A04'),220)))
    txt(c, 596, 112, "CLUB", SANSB, 24, BRASS_L, tracking=16)

def game():
    c = C(1080, 1920, ss=2)
    felt_table(c, border=0)
    top_rail(c)
    # status ribbon
    b = [92, 168, 988, 262]
    shadow_rr(c, b, 30, dy=10, blur=13, a=160)
    for sgn in (-1,1):
        x = 540 + sgn*448
        c.poly([(x,182),(x+sgn*46,176),(x+sgn*28,215),(x+sgn*46,254),(x,248)],
               fill=COL['red'][1], outline=alpha(shade(COL['red'][1],-0.4),255), w=2)
    grad_rr(c, b, 30, hx('#FFFAE9'), hx('#EFD9AC'), outline=BRASS_D, w=3.4)
    c.rr([b[0]+8,b[1]+8,b[2]-8,b[3]-8], 24, outline=alpha(BRASS,200), w=2.2)
    pawn(c, 168, 248, 78, 'red', glow=True)
    txt(c, 572, 206, "Red to move", SERIF, 46, COL['red'][1])
    txt(c, 572, 244, "Tap a glowing pawn", SANS, 27, hx('#6E4E2A'))
    player_chip(c, [40,292,524,412], 'red', "You", "Red · your turn", 'you', active=True, home_n=1)
    player_chip(c, [556,292,1040,412], 'green', "Green Bot", "House bot", 'bot', flip=True, home_n=0)
    board(c, 34, 438, 1012, pawns=True)
    player_chip(c, [40,1476,524,1596], 'blue', "Blue Bot", "House bot", 'bot', home_n=0)
    player_chip(c, [556,1476,1040,1596], 'yellow', "Yellow Bot", "House bot", 'bot', flip=True, home_n=2)
    # walnut dice tray
    b = [268, 1636, 812, 1856]
    shadow_rr(c, b, 44, dy=16, blur=18, a=185)
    wood = wood_img(int(b[2]-b[0]), int(b[3]-b[1]), seed=43)
    im = wood.resize((wood.width*c.ss, wood.height*c.ss), Image.BILINEAR)
    mask = Image.new('L', im.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0,0,im.width-1,im.height-1], 44*c.ss, fill=255)
    c.img.paste(im, (round(c.s(b[0])), round(c.s(b[1]))), mask); c._refresh()
    c.rr(b, 44, outline=alpha(BRASS,235), w=3.4)
    inner = [b[0]+26, b[1]+24, b[2]-26, b[3]-24]
    grad_rr(c, inner, 32, hx('#072B26'), hx('#12564B'), outline=alpha(hx('#170B04'),255), w=3)
    c.rr([inner[0]+5,inner[1]+5,inner[2]-5,inner[3]-5], 28, outline=alpha(BRASS,150), w=2)
    for sx in (b[0]+26, b[2]-26):
        for sy in (b[1]+24, b[3]-24): stud(c, sx, sy, 8)
    dice_cube(c, 458, 1750, 108, front=4, top=2, right=6)
    txt(c, 672, 1716, "YOU ROLLED", SANSE, 25, BRASS_L, tracking=5)
    txt(c, 672, 1784, "4", SERIF, 96, IVORY, shadow=(0,5,alpha(hx('#02100D'),220)))
    return c

def trophy(c, cx, cy, w):
    h = w*1.12
    for sgn in (-1,1):    # handles
        c.ell([cx+sgn*w*0.30-w*0.24, cy-h*0.44, cx+sgn*w*0.30+w*0.24, cy-h*0.02],
              outline=BRASS_D, w=w*0.075)
        c.ell([cx+sgn*w*0.30-w*0.24, cy-h*0.44, cx+sgn*w*0.30+w*0.24, cy-h*0.02],
              outline=BRASS, w=w*0.045)
    p = []
    for t in np.linspace(0,1,20):
        p.append((cx-w*0.42+ w*0.84*t, cy-h*0.50))
    for t in np.linspace(0,1,24):   # right wall curving in
        p.append((cx+w*0.42*(1-0.62*math.sin(t*math.pi/2)**1.6), cy-h*0.50+h*0.56*t))
    for t in np.linspace(1,0,24):
        p.append((cx-w*0.42*(1-0.62*math.sin(t*math.pi/2)**1.6), cy-h*0.50+h*0.56*t))
    c.poly([(a,b+h*0.03) for a,b in p], fill=alpha(hx('#3A2606'),170))
    c.poly(p, fill=BRASS, outline=hx('#6E4A0E'), w=3)
    c.poly([(cx-w*0.42,cy-h*0.50),(cx-w*0.10,cy-h*0.50),(cx-w*0.06,cy+h*0.06),
            (cx-w*0.16,cy+h*0.06),(cx-w*0.36,cy-h*0.16)], fill=alpha(BRASS_L,165))
    c.poly([(cx+w*0.20,cy-h*0.50),(cx+w*0.42,cy-h*0.50),(cx+w*0.34,cy-h*0.10),
            (cx+w*0.16,cy+h*0.06),(cx+w*0.08,cy+h*0.06)], fill=alpha(BRASS_D,150))
    c.ell([cx-w*0.44,cy-h*0.575,cx+w*0.44,cy-h*0.425], fill=BRASS_L, outline=hx('#6E4A0E'), w=3)
    c.ell([cx-w*0.37,cy-h*0.555,cx+w*0.37,cy-h*0.455], fill=hx('#7A5518'))
    star(c, cx, cy-h*0.20, w*0.15, hx('#0D4A40'), outline=BRASS_L, w=2.6)
    c.rr([cx-w*0.09,cy+h*0.05,cx+w*0.09,cy+h*0.24], w*0.03, fill=BRASS_D)
    c.ell([cx-w*0.20,cy+h*0.17,cx+w*0.20,cy+h*0.28], fill=BRASS, outline=hx('#6E4A0E'), w=2.4)
    c.paste_design(wood_img(int(w*0.78), int(h*0.20), seed=47), cx-w*0.39, cy+h*0.26)
    c.rr([cx-w*0.39,cy+h*0.26,cx+w*0.39,cy+h*0.46], w*0.04, outline=BRASS, w=3)
    grad_rr(c, [cx-w*0.24,cy+h*0.30,cx+w*0.24,cy+h*0.42], w*0.03, BRASS_L, BRASS_D,
            outline=hx('#6E4A0E'), w=2)
    star(c, cx, cy+h*0.36, w*0.045, hx('#3A2606'))

def victory():
    c = C(1080, 1920, ss=2)
    felt_table(c, border=20)
    rng = random.Random(2026)
    cols = [BRASS_L, BRASS, COL['red'][2], COL['green'][2], COL['yellow'][2], COL['blue'][2], IVORY]
    for i in range(150):     # drawn confetti
        x, y = rng.uniform(50,1030), rng.uniform(50,980)
        col = alpha(rng.choice(cols), rng.randint(150,255)); a = rng.uniform(0,math.pi)
        L, W = rng.uniform(10,24), rng.uniform(4,8)
        if i % 5 == 0: c.circ(x, y, rng.uniform(4,8), fill=col)
        else:
            dx,dy = math.cos(a)*L/2, math.sin(a)*L/2; px,py = -math.sin(a)*W/2, math.cos(a)*W/2
            c.poly([(x-dx-px,y-dy-py),(x+dx-px,y+dy-py),(x+dx+px,y+dy+py),(x-dx+px,y-dy+py)], fill=col)
    # sunburst
    for i in range(24):
        a = math.radians(i*15+4)
        c.poly([(540,560),(540+math.cos(a-0.045)*470,560+math.sin(a-0.045)*470),
                (540+math.cos(a+0.045)*470,560+math.sin(a+0.045)*470)], fill=alpha(BRASS_L,26))
    trophy(c, 540, 560, 420)
    pawn(c, 300, 800, 240, 'red', glow=True)
    dice_cube(c, 790, 742, 150, front=6, top=3, right=5)
    crown(c, 300, 534, 128)
    ribbon(c, 540, 940, 640, 128, "RED WINS!", 74, tracking=6)
    txt(c, 540, 1056, "All four gotis home — well played", SANS, 32, alpha(CREAM,230),
        shadow=(0,3,alpha(hx('#02100D'),190)))
    rows = [('red',"You","Winner",'you',True), ('green',"Green Bot","2 gotis home",'bot',False),
            ('yellow',"Yellow Bot","1 goti home",'bot',False), ('blue',"Blue Bot","Still racing",'bot',False)]
    y = 1124
    for i,(col,name,sub,kind,win) in enumerate(rows):
        b = [130, y+i*128, 950, y+i*128+108]
        plaque(c, b, 30, selected=win)
        cy = (b[1]+b[3])/2
        txt(c, 204, cy, str(i+1), SERIF, 52, BRASS_D if not win else COL['red'][1])
        avatar(c, 292, cy, 42, col, kind)
        txt(c, 368, cy, name, SANSE, 40, INK, align='l')
        txt(c, 896, cy, sub, SANS, 28, hx('#6E4E2A'), align='r')
    big_button(c, [150, 1686, 930, 1826], "PLAY AGAIN", size=54, tracking=6)
    return c

# ---- icon / store ---------------------------------------------------------
def emblem(c, cx, cy, R):
    shadow_ell(c, [cx-R,cy-R,cx+R,cy+R], dy=R*0.045, blur=R*0.06, a=175)
    grad_circ(c, cx, cy, R, BRASS_L, BRASS_D, outline=hx('#4E3408'), w=max(2,R*0.014))
    grad_circ(c, cx, cy, R*0.905, hx('#1A6B5E'), FELT_E, outline=alpha(hx('#4E3408'),255),
              w=max(1.6,R*0.010))
    for i in range(36):
        a = math.radians(i*10)
        c.circ(cx+math.cos(a)*R*0.952, cy+math.sin(a)*R*0.952, R*0.016, fill=hx('#6E4A0E'))
    for i in range(18):     # sunburst
        a = math.radians(i*20+6)
        c.poly([(cx,cy-R*0.06),
                (cx+math.cos(a-0.05)*R*0.86, cy-R*0.06+math.sin(a-0.05)*R*0.86),
                (cx+math.cos(a+0.05)*R*0.86, cy-R*0.06+math.sin(a+0.05)*R*0.86)],
               fill=alpha(BRASS_L,30))
    c.circ(cx, cy, R*0.845, outline=alpha(BRASS_L,165), w=max(1.6,R*0.012))
    dice_cube(c, cx, cy-R*0.30, R*0.80, front=6, top=3, right=5)
    for dx, col, h, by in ((-0.585,'red',0.58,0.72), (-0.20,'green',0.65,0.78),
                           (0.20,'yellow',0.65,0.78), (0.585,'blue',0.58,0.72)):
        pawn(c, cx+dx*R, cy+by*R, h*R, col)

def icon_full(size=512, border=True):
    c = C(size, size, ss=3)
    c.paste_design(felt_img(size, size, cy=0.44, seed=53), 0, 0)
    stitching(c, [10,10,size-10,size-10], spacing=size//6, col=alpha(BRASS_L,36))
    emblem(c, size/2, size/2, size*0.415)
    return c

def feature():
    c = C(1024, 500, ss=2)
    felt_table(c, border=14)
    logo(c, 278, 46, k=0.50, crest_w=180)
    b = [92, 404, 464, 462]
    shadow_rr(c, b, 29, dy=7, blur=9, a=155)
    grad_rr(c, b, 29, hx('#FFFAE9'), hx('#EFD9AC'), outline=BRASS_D, w=2.6)
    txt(c, 278, 433, "Vs Computer  ·  Pass & Play", SANSE, 25, INK)
    board(c, 552, 27, 446, pawns=True)
    dice_cube(c, 566, 438, 86, front=6, top=3, right=5)
    return c

ADAPTIVE = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
'''

def write_icons():
    # adaptive: 108dp canvas at xxxhdpi = 432px, emblem inside the 66dp safe circle
    bg = C(432, 432, ss=2)
    bg.paste_design(felt_img(432, 432, cy=0.46, seed=59), 0, 0)
    stitching(bg, [6,6,426,426], spacing=72, col=alpha(BRASS_L,40))
    bg.save(os.path.join(RES, "drawable", "ic_launcher_background.png"))
    fg = C(432, 432, ss=3, transparent=True)
    emblem(fg, 216, 216, 128)
    fg.save(os.path.join(RES, "drawable", "ic_launcher_foreground.png"))
    old = os.path.join(RES, "drawable", "ic_launcher_foreground.xml")
    if os.path.exists(old): os.remove(old)   # same resource name as the new PNG
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        p = os.path.join(RES, "mipmap-anydpi-v26", name)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        open(p, "w").write(ADAPTIVE); print("wrote", p)
    full = icon_full(512).out()
    for folder, px in (("mipmap-mdpi",48),("mipmap-hdpi",72),("mipmap-xhdpi",96),
                       ("mipmap-xxhdpi",144),("mipmap-xxxhdpi",192)):
        d = os.path.join(RES, folder); os.makedirs(d, exist_ok=True)
        full.resize((px,px), Image.LANCZOS).save(os.path.join(d, "ic_launcher.png"))
        m = Image.new('L', (512,512), 0)
        ImageDraw.Draw(m).ellipse([4,4,508,508], fill=255)
        rnd = Image.new('RGBA', (512,512), (0,0,0,0)); rnd.paste(full, (0,0), m)
        rnd.resize((px,px), Image.LANCZOS).save(os.path.join(d, "ic_launcher_round.png"))
        print("wrote", d, px)
    return full

if __name__ == "__main__":
    import sys
    what = sys.argv[1:] or ["home","game","victory","store","icons"]
    if "home" in what:    home().save(os.path.join(HERE, "preview-1-home.png"))
    if "game" in what:    game().save(os.path.join(HERE, "preview-2-game.png"))
    if "victory" in what: victory().save(os.path.join(HERE, "preview-3-victory.png"))
    if "store" in what:
        icon_full(512).save(os.path.join(STORE, "play-icon-512.png"))
        feature().save(os.path.join(STORE, "feature-graphic-1024x500.png"))
    if "icons" in what:   write_icons()
