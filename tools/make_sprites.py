"""Draws every Queue Brew sprite as small pixel art.

Run from the project folder:   python tools/make_sprites.py
Needs Pillow (pip install pillow). The PNGs are written to
src/queuebrew/sprites/ and are scaled up by the game without smoothing.
"""
import os

from PIL import Image, ImageDraw

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "queuebrew", "sprites")
INK = (45, 28, 22, 255)
WHITE = (255, 252, 244, 255)
CREAM = (244, 226, 196, 255)


def canvas(w, h):
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    return img, ImageDraw.Draw(img)


def outline(img, color=INK):
    """Gives every shape a one-pixel dark edge."""
    src = img.load()
    out = img.copy()
    px = out.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            if src[x, y][3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and src[nx, ny][3]:
                    px[x, y] = color
                    break
    return out


def save(img, name, edge=True):
    (outline(img) if edge else img).save(os.path.join(OUT, name + ".png"))


# ---------------------------------------------------------------- customers (24 x 36)
LOOKS = [
    # skin, hair, hair style, shirt, pants
    ((255, 214, 170), (90, 52, 30), "short", (76, 134, 196), (60, 66, 90)),
    ((141, 92, 62), (35, 25, 22), "afro", (226, 111, 85), (64, 64, 72)),
    ((250, 200, 160), (222, 170, 70), "long", (111, 168, 108), (90, 70, 60)),
    ((198, 140, 100), (50, 32, 26), "bun", (156, 112, 186), (52, 74, 104)),
    ((255, 224, 188), (190, 80, 45), "long", (240, 190, 70), (70, 80, 110)),
    ((112, 74, 54), (28, 20, 18), "short", (82, 170, 170), (70, 58, 50)),
    ((240, 190, 150), (120, 120, 130), "cap", (200, 80, 120), (58, 62, 80)),
    ((224, 168, 122), (40, 40, 52), "spiky", (240, 240, 232), (78, 98, 130)),
]


def customer(skin, hair, style, shirt, pants, angry):
    img, d = canvas(24, 36)
    # legs and shoes
    d.rectangle([8, 28, 10, 33], fill=pants)
    d.rectangle([13, 28, 15, 33], fill=pants)
    d.rectangle([7, 33, 10, 34], fill=(58, 40, 34))
    d.rectangle([13, 33, 16, 34], fill=(58, 40, 34))
    # body and arms
    d.rounded_rectangle([6, 18, 17, 28], radius=3, fill=shirt)
    d.rectangle([4, 20, 5, 26], fill=shirt)
    d.rectangle([18, 20, 19, 26], fill=shirt)
    d.rectangle([4, 27, 5, 28], fill=skin)
    d.rectangle([18, 27, 19, 28], fill=skin)
    d.line([11, 19, 12, 19], fill=skin)
    # hair behind the head
    if style == "long":
        d.rounded_rectangle([4, 5, 19, 21], radius=5, fill=hair)
    if style == "afro":
        d.ellipse([3, 0, 20, 15], fill=hair)
    if style == "bun":
        d.ellipse([9, 0, 14, 5], fill=hair)
    # head
    head = skin if not angry else (min(skin[0] + 16, 255), max(skin[1] - 16, 0), max(skin[2] - 16, 0))
    d.rounded_rectangle([6, 5, 17, 17], radius=4, fill=head)
    # hair on top
    if style in ("short", "long", "bun"):
        d.rounded_rectangle([6, 3, 17, 8], radius=2, fill=hair)
        d.rectangle([6, 8, 7, 10], fill=hair)
        d.rectangle([16, 8, 17, 10], fill=hair)
    elif style == "afro":
        d.rectangle([6, 4, 17, 7], fill=hair)
    elif style == "cap":
        d.rounded_rectangle([6, 2, 17, 7], radius=2, fill=(190, 52, 52))
        d.rectangle([14, 7, 20, 7], fill=(150, 36, 36))
        d.rectangle([6, 8, 7, 10], fill=hair)
    elif style == "spiky":
        d.rectangle([6, 5, 17, 7], fill=hair)
        for x in (6, 9, 12, 15):
            d.polygon([(x, 5), (x + 1, 1), (x + 3, 5)], fill=hair)
    # face
    d.rectangle([9, 11, 9, 12], fill=INK)
    d.rectangle([14, 11, 14, 12], fill=INK)
    if angry:
        d.line([8, 9, 10, 10], fill=INK)
        d.line([15, 9, 13, 10], fill=INK)
        d.line([10, 15, 13, 15], fill=INK)
        d.point([(9, 16), (14, 16)], fill=INK)
    else:
        d.point([(8, 13), (15, 13)], fill=(232, 130, 120))
        d.line([11, 15, 12, 15], fill=INK)
        d.point([(10, 14), (13, 14)], fill=INK)
    return img


# ---------------------------------------------------------------- ingredients (24 x 24)
def ingredient_coffee():
    img, d = canvas(24, 24)
    d.polygon([(5, 6), (18, 6), (20, 21), (3, 21)], fill=(168, 112, 66))
    d.rectangle([6, 3, 17, 6], fill=(132, 86, 50))
    d.rectangle([7, 11, 16, 17], fill=CREAM)
    d.ellipse([9, 12, 14, 16], fill=(92, 56, 36))
    d.line([11, 12, 12, 16], fill=CREAM)
    return img


def ingredient_espresso():
    img, d = canvas(24, 24)
    d.arc([14, 11, 21, 17], -90, 90, fill=WHITE, width=2)
    d.polygon([(6, 10), (16, 10), (14, 19), (8, 19)], fill=WHITE)
    d.ellipse([6, 8, 16, 12], fill=(86, 48, 28))
    d.line([8, 10, 12, 10], fill=(196, 134, 74))
    d.rounded_rectangle([3, 19, 19, 21], radius=1, fill=(202, 214, 220))
    d.line([9, 6, 10, 3], fill=(214, 214, 220))
    d.line([13, 6, 14, 2], fill=(214, 214, 220))
    return img


def ingredient_milk():
    img, d = canvas(24, 24)
    d.polygon([(7, 7), (11, 3), (17, 3), (17, 7)], fill=(190, 218, 240))
    d.rectangle([6, 7, 17, 21], fill=WHITE)
    d.rectangle([6, 11, 17, 17], fill=(86, 148, 214))
    d.polygon([(11, 12), (13, 15), (12, 16), (10, 16), (9, 15)], fill=WHITE)
    return img


def ingredient_foam():
    img, d = canvas(24, 24)
    for box in ([3, 11, 12, 20], [8, 6, 18, 17], [13, 11, 21, 20]):
        d.ellipse(box, fill=WHITE)
    d.rectangle([6, 15, 18, 20], fill=WHITE)
    d.arc([9, 8, 16, 15], 180, 300, fill=(216, 196, 168))
    d.arc([4, 13, 10, 19], 180, 300, fill=(216, 196, 168))
    d.line([7, 18, 17, 18], fill=(230, 214, 190))
    return img


def ingredient_chocolate():
    img, d = canvas(24, 24)
    d.rectangle([5, 3, 18, 21], fill=(112, 66, 40))
    for y in (5, 10):
        for x in (7, 13):
            d.rectangle([x, y, x + 3, y + 3], fill=(146, 90, 54))
    d.rectangle([4, 14, 19, 21], fill=(204, 62, 72))
    d.rectangle([4, 14, 19, 15], fill=(232, 204, 120))
    d.rectangle([8, 17, 15, 18], fill=CREAM)
    return img


def ingredient_vanilla():
    img, d = canvas(24, 24)
    d.line([6, 21, 15, 6], fill=(98, 66, 38), width=2)
    d.line([10, 21, 18, 9], fill=(120, 82, 46), width=2)
    for box in ([5, 3, 10, 8], [11, 2, 16, 7], [3, 8, 8, 13], [12, 8, 17, 13], [8, 10, 13, 15]):
        d.ellipse(box, fill=(255, 244, 196))
    d.ellipse([8, 6, 12, 10], fill=(240, 182, 50))
    return img


def ingredient_caramel():
    img, d = canvas(24, 24)
    d.polygon([(3, 8), (7, 11), (7, 15), (3, 18)], fill=(240, 196, 92))
    d.polygon([(20, 8), (16, 11), (16, 15), (20, 18)], fill=(240, 196, 92))
    d.rounded_rectangle([6, 7, 17, 19], radius=3, fill=(212, 134, 40))
    d.line([8, 9, 14, 9], fill=(255, 206, 110), width=2)
    d.line([9, 16, 15, 13], fill=(166, 94, 28))
    return img


# ---------------------------------------------------------------- drinks (24 x 24)
def mug(liquid, mug_color, topping=None, drizzle=False, small=False):
    img, d = canvas(24, 24)
    top = 11 if small else 8
    d.arc([14, top + 1, 21, top + 8], -90, 90, fill=mug_color, width=2)
    d.rounded_rectangle([5, top, 16, 21], radius=2, fill=mug_color)
    d.ellipse([5, top - 2, 16, top + 2], fill=liquid)
    if topping:
        d.ellipse([6, top - 4, 15, top + 1], fill=topping)
        d.ellipse([8, top - 6, 13, top - 2], fill=topping)
    if drizzle:
        d.line([7, top - 2, 9, top - 4], fill=(196, 118, 30))
        d.line([9, top - 4, 11, top - 1], fill=(196, 118, 30))
        d.line([11, top - 1, 14, top - 3], fill=(196, 118, 30))
    d.line([7, top + 4, 7, 18], fill=(255, 255, 255, 170))
    if not topping:
        d.line([9, top - 4, 10, top - 6], fill=(214, 214, 220))
        d.line([12, top - 4, 13, top - 7], fill=(214, 214, 220))
    return img


DRINKS = {
    "black_coffee": mug((54, 30, 18), (72, 112, 168)),
    "espresso": mug((98, 52, 24), (236, 232, 224), small=True),
    "latte": mug((206, 160, 110), (120, 166, 120)),
    "cappuccino": mug((176, 122, 76), (214, 110, 86), topping=(250, 240, 220)),
    "mocha": mug((120, 72, 46), (148, 104, 170), topping=(214, 178, 148)),
    "vanilla_caramel_latte": mug((214, 170, 112), (236, 190, 74), topping=(255, 246, 214), drizzle=True),
}


# ---------------------------------------------------------------- interface pieces
def heart():
    img, d = canvas(16, 16)
    d.ellipse([2, 3, 8, 9], fill=(222, 62, 74))
    d.ellipse([7, 3, 13, 9], fill=(222, 62, 74))
    d.polygon([(2, 7), (13, 7), (8, 13), (7, 13)], fill=(222, 62, 74))
    d.point([(4, 5), (5, 4)], fill=WHITE)
    return img


def clock():
    img, d = canvas(16, 16)
    d.ellipse([2, 2, 13, 13], fill=WHITE)
    d.line([8, 8, 8, 4], fill=INK)
    d.line([8, 8, 11, 8], fill=INK)
    return img


def calendar():
    img, d = canvas(16, 16)
    d.rectangle([2, 3, 13, 13], fill=WHITE)
    d.rectangle([2, 3, 13, 6], fill=(214, 82, 70))
    for y in (8, 11):
        for x in (4, 7, 10):
            d.rectangle([x, y, x + 1, y + 1], fill=(120, 110, 110))
    return img


def people():
    img, d = canvas(16, 16)
    d.ellipse([2, 2, 7, 7], fill=(250, 200, 160))
    d.rounded_rectangle([1, 8, 8, 14], radius=2, fill=(76, 134, 196))
    d.ellipse([9, 4, 13, 8], fill=(180, 120, 84))
    d.rounded_rectangle([8, 9, 14, 14], radius=2, fill=(226, 111, 85))
    return img


def trophy():
    img, d = canvas(32, 32)
    gold, shade = (248, 196, 54), (214, 148, 30)
    d.arc([3, 5, 13, 17], 60, 300, fill=gold, width=2)
    d.arc([19, 5, 29, 17], 240, 120, fill=gold, width=2)
    d.pieslice([8, -6, 24, 21], 0, 180, fill=gold)
    d.rectangle([14, 20, 18, 25], fill=shade)
    d.rectangle([10, 25, 22, 29], fill=(120, 76, 46))
    d.line([12, 9, 12, 15], fill=(255, 236, 160), width=2)
    d.polygon([(16, 9), (18, 13), (16, 12), (14, 13)], fill=WHITE)
    return img


def spilled():
    img, d = canvas(32, 32)
    brown = (116, 70, 42)
    d.ellipse([2, 22, 24, 29], fill=brown)
    d.ellipse([18, 25, 29, 30], fill=brown)
    d.polygon([(12, 12), (25, 8), (29, 19), (16, 23)], fill=(236, 232, 224))
    d.ellipse([9, 11, 18, 23], fill=(210, 204, 196))
    d.ellipse([11, 13, 16, 21], fill=brown)
    d.arc([21, 4, 31, 14], 180, 360, fill=(236, 232, 224), width=2)
    d.point([(6, 19), (4, 16), (9, 18)], fill=brown)
    return img


def logo():
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    img.paste(DRINKS["cappuccino"], (4, 6), DRINKS["cappuccino"])
    return img


# ---------------------------------------------------------------- the shop (240 x 90)
def scene():
    img, d = canvas(240, 90)
    d.rectangle([0, 0, 239, 89], fill=(236, 205, 160))
    for x in range(0, 240, 16):  # wallpaper stripes
        d.rectangle([x, 0, x + 6, 61], fill=(231, 196, 148))
    d.rectangle([0, 56, 239, 63], fill=(150, 98, 62))
    # windows
    for left in (74, 150):
        d.rectangle([left, 8, left + 46, 40], fill=(112, 72, 46))
        d.rectangle([left + 2, 10, left + 44, 38], fill=(150, 208, 240))
        d.ellipse([left + 7, 14, left + 19, 20], fill=WHITE)
        d.ellipse([left + 13, 12, left + 27, 20], fill=WHITE)
        for bx, h in ((left + 4, 9), (left + 14, 13), (left + 28, 7), (left + 36, 11)):
            d.rectangle([bx, 38 - h, bx + 7, 38], fill=(120, 140, 170))
        d.line([left + 23, 10, left + 23, 38], fill=(112, 72, 46))
        d.line([left + 2, 24, left + 44, 24], fill=(112, 72, 46))
    # shelf with jars
    d.rectangle([6, 26, 58, 28], fill=(112, 72, 46))
    for i, fill in enumerate(((96, 58, 38), (214, 160, 90), (250, 236, 206), (160, 60, 60))):
        x = 10 + i * 12
        d.rectangle([x, 15, x + 8, 25], fill=fill)
        d.rectangle([x + 1, 13, x + 7, 14], fill=(90, 90, 100))
    # hanging lamps
    for x in (66, 135, 214):
        d.line([x, 0, x, 5], fill=INK)
        d.polygon([(x - 5, 11), (x - 2, 5), (x + 2, 5), (x + 5, 11)], fill=(196, 74, 60))
        d.line([x - 2, 12, x + 2, 12], fill=(255, 230, 140))
    # floor tiles
    for y in range(64, 90, 9):
        for x in range(0, 240, 12):
            light = ((x // 12) + (y // 9)) % 2 == 0
            d.rectangle([x, y, x + 11, y + 8], fill=(176, 122, 84) if light else (160, 108, 74))
    # counter with espresso machine, on the left where the front of the line is
    d.rectangle([0, 52, 22, 89], fill=(118, 74, 48))
    d.rectangle([0, 48, 25, 53], fill=(214, 176, 128))
    for y in (60, 72, 84):
        d.line([2, y, 20, y], fill=(96, 58, 38))
    d.rectangle([2, 34, 18, 47], fill=(188, 196, 204))
    d.rectangle([4, 36, 16, 39], fill=(74, 82, 96))
    d.rectangle([7, 41, 12, 42], fill=INK)
    d.rectangle([8, 44, 11, 47], fill=WHITE)
    d.point([(5, 37), (7, 37)], fill=(110, 230, 120))
    return img


def main():
    os.makedirs(OUT, exist_ok=True)
    for i, look in enumerate(LOOKS):
        save(customer(*look, angry=False), "customer%d" % i)
        save(customer(*look, angry=True), "customer%d_angry" % i)
    for name, make in (("coffee", ingredient_coffee), ("espresso", ingredient_espresso),
                       ("milk", ingredient_milk), ("foam", ingredient_foam),
                       ("chocolate", ingredient_chocolate), ("vanilla", ingredient_vanilla),
                       ("caramel", ingredient_caramel)):
        save(make(), "ingredient_" + name)
    for name, img in DRINKS.items():
        save(img, "drink_" + name)
    for name, make in (("heart", heart), ("clock", clock), ("calendar", calendar),
                       ("people", people), ("trophy", trophy), ("spilled", spilled),
                       ("logo", logo)):
        save(make(), name)
    save(scene(), "scene", edge=False)
    print("wrote", len(os.listdir(OUT)), "sprites to", os.path.normpath(OUT))


if __name__ == "__main__":
    main()
