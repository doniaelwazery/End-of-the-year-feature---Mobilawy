"""Turns shared/art/*.svg into the same vector layers for both platforms.

    python3 scripts/gen_art.py

Writes ios/.../Design/ArtData.swift and android/.../design/ArtData.kt.
Every shape becomes an absolute M/L/C/Z path, so the native parsers stay tiny.
Supported: path, rect, circle, ellipse, g[data-group], linear / radial gradients
(objectBoundingBox), opacity, strokes and Gaussian blur.
"""
import math, os, re
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
NS = "{http://www.w3.org/2000/svg}"
K = 0.5522847498


def n(v):
    s = f"{v:.2f}".rstrip("0").rstrip(".")
    return "0" if s in ("-0", "") else s


def arc(x1, y1, rx, ry, phi, large, sweep, x2, y2):
    """SVG arc -> list of cubic segments (W3C implementation notes F.6)."""
    if rx == 0 or ry == 0 or (x1 == x2 and y1 == y2):
        return [(x1, y1, x2, y2, x2, y2)]
    rx, ry, ph = abs(rx), abs(ry), math.radians(phi)
    c, s = math.cos(ph), math.sin(ph)
    dx, dy = (x1 - x2) / 2, (y1 - y2) / 2
    xp, yp = c * dx + s * dy, -s * dx + c * dy
    lam = xp * xp / rx ** 2 + yp * yp / ry ** 2
    if lam > 1:
        rx *= math.sqrt(lam); ry *= math.sqrt(lam)
    num = rx ** 2 * ry ** 2 - rx ** 2 * yp ** 2 - ry ** 2 * xp ** 2
    co = math.sqrt(max(0, num / (rx ** 2 * yp ** 2 + ry ** 2 * xp ** 2))) * (-1 if large == sweep else 1)
    cxp, cyp = co * rx * yp / ry, -co * ry * xp / rx
    cx, cy = c * cxp - s * cyp + (x1 + x2) / 2, s * cxp + c * cyp + (y1 + y2) / 2
    a1 = math.atan2((yp - cyp) / ry, (xp - cxp) / rx)
    a2 = math.atan2((-yp - cyp) / ry, (-xp - cxp) / rx)
    d = a2 - a1
    if sweep and d < 0: d += 2 * math.pi
    if not sweep and d > 0: d -= 2 * math.pi
    count = max(1, math.ceil(abs(d) / (math.pi / 2) - 1e-9))
    step, out = d / count, []
    k = 4 / 3 * math.tan(step / 4)
    def pt(a, da=0.0):
        px, py = rx * (math.cos(a) - da * math.sin(a)), ry * (math.sin(a) + da * math.cos(a))
        return c * px - s * py + cx, s * px + c * py + cy
    for i in range(count):
        a, b = a1 + i * step, a1 + (i + 1) * step
        out.append((*pt(a, k), *pt(b, -k), *pt(b)))
    return out


def normalise(d):
    """Any SVG path -> absolute [(cmd, *numbers)] with only M, L, C, Z."""
    toks = re.findall(r"[a-zA-Z]|[-+]?(?:\d*\.\d+|\d+\.?)(?:[eE][-+]?\d+)?", d)
    i, cmd, out = 0, None, []
    x = y = sx = sy = 0.0
    last = None
    def take(count):
        nonlocal i
        vals = [float(v) for v in toks[i:i + count]]
        i += count
        return vals
    while i < len(toks):
        if toks[i].isalpha():
            cmd = toks[i]; i += 1
        up, rel = cmd.upper(), cmd.islower()
        ox, oy = (x, y) if rel else (0, 0)
        if up == "Z":
            out.append(("Z",)); x, y, last = sx, sy, None
            continue
        if up == "M":
            a, b = take(2); x, y = a + ox, b + oy; sx, sy = x, y
            out.append(("M", x, y)); cmd = "l" if rel else "L"; last = None
        elif up in "LHV":
            if up == "L": a, b = take(2); x, y = a + ox, b + oy
            elif up == "H": x = take(1)[0] + ox
            else: y = take(1)[0] + oy
            out.append(("L", x, y)); last = None
        elif up in "CS":
            if up == "C": a, b, c2, d2, e, f = take(6)
            else:
                c2, d2, e, f = take(4)
                a, b = (2 * x - last[0] - ox, 2 * y - last[1] - oy) if last else (x - ox, y - oy)
            seg = (a + ox, b + oy, c2 + ox, d2 + oy, e + ox, f + oy)
            out.append(("C", *seg)); last = seg[2:4]; x, y = seg[4:]
        elif up == "A":
            rx, ry, phi, lg, sw, e, f = take(7)
            for seg in arc(x, y, rx, ry, phi, lg != 0, sw != 0, e + ox, f + oy):
                out.append(("C", *seg))
            x, y, last = e + ox, f + oy, None
        else:
            raise ValueError(cmd)
    return out


def ellipse(cx, cy, rx, ry, rot=None):
    segs = [("M", cx + rx, cy)] + [("C", *s) for s in arc(cx + rx, cy, rx, ry, 0, False, True, cx - rx, cy)]
    segs += [("C", *s) for s in arc(cx - rx, cy, rx, ry, 0, False, True, cx + rx, cy)] + [("Z",)]
    if rot:
        deg, px, py = rot
        c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
        segs = [(q[0], *[v for i in range(1, len(q), 2) for v in
                         (c * (q[i] - px) - s * (q[i + 1] - py) + px, s * (q[i] - px) + c * (q[i + 1] - py) + py)]) for q in segs]
    return segs


def rect(x, y, w, h, r):
    r = min(r, w / 2, h / 2)
    if r == 0:
        return normalise(f"M{x} {y}h{w}v{h}h{-w}z")
    a = f"a{r} {r} 0 0 1 "
    return normalise(f"M{x + r} {y}h{w - 2 * r}{a}{r} {r}v{h - 2 * r}{a}{-r} {r}h{-(w - 2 * r)}{a}{-r} {-r}v{-(h - 2 * r)}{a}{r} {-r}z")


def bbox(segs):
    xs = [v for q in segs for v in q[1::2]]; ys = [v for q in segs for v in q[2::2]]
    return min(xs), min(ys), max(xs) - min(xs), max(ys) - min(ys)


def num(v, d=0.0):
    if v is None: return d
    return float(v[:-1]) / 100 if v.endswith("%") else float(v)


def colour(v, op=1.0):
    v = v.strip().lstrip("#")
    if v == "white": v = "ffffff"
    if len(v) == 3: v = "".join(ch * 2 for ch in v)
    return int(v, 16), round(op, 3)


def layers(path):
    root = ET.parse(path).getroot()
    vb = [float(v) for v in root.get("viewBox").split()]
    grads, blurs = {}, {}
    for g in root.iter():
        if g.tag in (NS + "linearGradient", NS + "radialGradient"):
            grads[g.get("id")] = g
        if g.tag == NS + "filter":
            blurs[g.get("id")] = float(g.find(NS + "feGaussianBlur").get("stdDeviation"))
    out = []

    def paint(v, op, box):
        if v is None or v == "none": return None
        m = re.match(r"url\(#(.+)\)", v)
        if not m: return ("solid", *colour(v, op))
        g = grads[m.group(1)]
        stops = [(num(s.get("offset")), *colour(s.get("stop-color"), num(s.get("stop-opacity"), 1) * op)) for s in g.findall(NS + "stop")]
        x, y, w, h = box
        if g.tag.endswith("linearGradient"):
            return ("linear", x + num(g.get("x1")) * w, y + num(g.get("y1")) * h, x + num(g.get("x2"), 1) * w, y + num(g.get("y2")) * h, stops)
        return ("radial", x + num(g.get("cx"), .5) * w, y + num(g.get("cy"), .5) * h, num(g.get("r"), .5) * w, stops)

    def walk(node, group):
        for e in node:
            t = e.tag.replace(NS, "")
            if t == "g": walk(e, e.get("data-group", group)); continue
            squash = 1.0
            if t == "path": segs = normalise(e.get("d"))
            elif t == "rect": segs = rect(num(e.get("x")), num(e.get("y")), num(e.get("width")), num(e.get("height")), num(e.get("rx")))
            elif t == "circle": segs = ellipse(num(e.get("cx")), num(e.get("cy")), num(e.get("r")), num(e.get("r")))
            elif t == "ellipse":
                rot = re.match(r"rotate\((\S+) (\S+) (\S+)\)", e.get("transform", ""))
                rx, ry = num(e.get("rx")), num(e.get("ry"))
                if "url" in e.get("fill", ""):   # squashed radial: draw a circle, scale it vertically
                    squash, ry = ry / rx, rx
                segs = ellipse(num(e.get("cx")), num(e.get("cy")), rx, ry, tuple(map(float, rot.groups())) if rot else None)
            else: continue
            op, box = num(e.get("opacity"), 1), bbox(segs)
            blur = blurs.get((re.match(r"url\(#(.+)\)", e.get("filter", "")) or [None, None])[1], 0)
            d = " ".join(q[0] + " ".join(n(v) for v in q[1:]) for q in segs)
            fill = paint(e.get("fill", None if e.get("stroke") else "#000"), op * num(e.get("fill-opacity"), 1), box)
            if fill: out.append(dict(d=d, paint=fill, stroke=0, cap=False, blur=blur, squash=squash, py=box[1] + box[3] / 2, group=group))
            st = paint(e.get("stroke"), op * num(e.get("stroke-opacity"), 1), box)
            if st: out.append(dict(d=d, paint=st, stroke=num(e.get("stroke-width"), 1), cap=e.get("stroke-linecap") == "round", blur=blur, squash=squash, py=box[1] + box[3] / 2, group=group))
    walk(root, "")
    return vb, out


def swift_colour(c, op): return f"Color(hex: 0x{c:06X})" if op == 1 else f"Color(hex: 0x{c:06X}, opacity: {n3(op)})"
def kt_colour(c, op): return f"Color(0xFF{c:06X})" if op == 1 else f"Color(0xFF{c:06X}).copy(alpha = {n3(op)}f)"
def n3(v): return f"{v:.3f}".rstrip("0").rstrip(".") or "0"


def swift_paint(p):
    if p[0] == "solid": return f".solid({swift_colour(*p[1:])})"
    st = ", ".join(f".init(color: {swift_colour(c, o)}, location: {n3(l)})" for l, c, o in p[-1])
    if p[0] == "linear": return f".linear(CGPoint(x: {n(p[1])}, y: {n(p[2])}), CGPoint(x: {n(p[3])}, y: {n(p[4])}), [{st}])"
    return f".radial(CGPoint(x: {n(p[1])}, y: {n(p[2])}), {n(p[3])}, [{st}])"


def kt_paint(p):
    if p[0] == "solid": return f"SolidColor({kt_colour(*p[1:])})"
    st = ", ".join(f"{n3(l)}f to {kt_colour(c, o)}" for l, c, o in p[-1])
    if p[0] == "linear": return f"Brush.linearGradient({st}, start = Offset({n(p[1])}f, {n(p[2])}f), end = Offset({n(p[3])}f, {n(p[4])}f))"
    return f"Brush.radialGradient({st}, center = Offset({n(p[1])}f, {n(p[2])}f), radius = {n(p[3])}f)"


def main():
    names = sorted(f[:-4] for f in os.listdir(os.path.join(ROOT, "shared/art")) if f.endswith(".svg"))
    sw = ["// Generated by scripts/gen_art.py from shared/art/*.svg. Do not edit by hand.", "import SwiftUI", "", "enum ArtData {"]
    kt = ["// Generated by scripts/gen_art.py from shared/art/*.svg. Do not edit by hand.", "package com.mobilawy.wrapped.design", "",
          "import androidx.compose.ui.geometry.Offset", "import androidx.compose.ui.geometry.Size", "import androidx.compose.ui.graphics.Brush",
          "import androidx.compose.ui.graphics.Color", "import androidx.compose.ui.graphics.SolidColor", "", "internal object ArtData {"]
    for name in names:
        vb, ls = layers(os.path.join(ROOT, "shared/art", name + ".svg"))
        camel = re.sub(r"_(.)", lambda m: m.group(1).upper(), name)
        pascal = camel[0].upper() + camel[1:]
        sw.append(f"    static let {camel} = Art(size: CGSize(width: {n(vb[2])}, height: {n(vb[3])}), layers: [")
        kt.append(f"    val {pascal} = Art(Size({n(vb[2])}f, {n(vb[3])}f), listOf(")
        for l in ls:
            se, ke = "", ""
            if l["stroke"]: se += f", lineWidth: {n(l['stroke'])}"; ke += f", strokeWidth = {n(l['stroke'])}f"
            if l["cap"]: se += ", roundCap: true"; ke += ", roundCap = true"
            if l["blur"]: se += f", blur: {n(l['blur'])}"; ke += f", blur = {n(l['blur'])}f"
            if l["squash"] != 1: se += f", squash: {n3(l['squash'])}, pivotY: {n(l['py'])}"; ke += f", squash = {n3(l['squash'])}f, pivotY = {n(l['py'])}f"
            if l["group"]: se += f", group: \"{l['group']}\""; ke += f", group = \"{l['group']}\""
            sw.append(f"        ArtLayer(\"{l['d']}\", {swift_paint(l['paint'])}{se}),")
            kt.append(f"        ArtLayer(\"{l['d']}\", {kt_paint(l['paint'])}{ke}),")
        sw += ["    ])", ""]; kt += ["    ))", ""]
    sw[-1] = "}"; kt[-1] = "}"
    for path, lines in (("ios/Sources/MobilawyWrapped/Design/ArtData.swift", sw),
                        ("android/wrapped/src/main/java/com/mobilawy/wrapped/design/ArtData.kt", kt)):
        with open(os.path.join(ROOT, path), "w", encoding="utf8", newline="\n") as f:
            f.write("\n".join(lines) + "\n")
    print("art:", ", ".join(names))


if __name__ == "__main__":
    main()
