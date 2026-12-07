import re, json, os, sys
root = sys.argv[1]
blue = open(os.path.join(root, "shared/brand/logo-blue.svg"), encoding="utf8").read()
white = re.sub(r'fill="#(0C479D|FE000C)"', 'fill="#FFFFFF"', blue)
open(os.path.join(root, "shared/brand/logo-white.svg"), "w", encoding="utf8", newline="\n").write(white)

def to_vector(svg):
    out = []
    for m in re.finditer(r'<path ([^>]*)/>', svg):
        a = m.group(1)
        d = re.search(r' ?d="([^"]+)"', " " + a).group(1)
        fill = re.search(r'fill="(#[0-9A-Fa-f]{6})"', a).group(1)
        eo = 'fill-rule="evenodd"' in a
        out.append((d, fill, eo))
    for m in re.finditer(r'<ellipse cx="([\d.]+)" cy="([\d.]+)" rx="([\d.]+)" ry="([\d.]+)" fill="(#\w+)"/>', svg):
        cx, cy, rx, ry = map(float, m.groups()[:4])
        d = f"M{cx-rx:.4f},{cy:.4f}a{rx:.4f},{ry:.4f} 0 1,0 {2*rx:.4f},0a{rx:.4f},{ry:.4f} 0 1,0 {-2*rx:.4f},0Z"
        out.append((d, m.group(5), False))
    paths = "\n".join(
        f'    <path\n        android:fillColor="{f}"\n' + ('        android:fillType="evenOdd"\n' if eo else '') + f'        android:pathData="{d}" />'
        for d, f, eo in out)
    return ('<?xml version="1.0" encoding="utf-8"?>\n<!-- Generated from shared/brand/*.svg. Do not edit by hand. -->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="152dp"\n    android:height="30dp"\n'
            '    android:viewportWidth="152"\n    android:viewportHeight="30">\n' + paths + '\n</vector>\n')

dr = os.path.join(root, "android/wrapped/src/main/res/drawable"); os.makedirs(dr, exist_ok=True)
for name, svg in (("wrapped_logo_blue", blue), ("wrapped_logo_white", white)):
    open(os.path.join(dr, name + ".xml"), "w", encoding="utf8", newline="\n").write(to_vector(svg))

assets = os.path.join(root, "ios/Sources/MobilawyWrapped/Resources/WrappedAssets.xcassets")
os.makedirs(assets, exist_ok=True)
json.dump({"info": {"author": "xcode", "version": 1}}, open(os.path.join(assets, "Contents.json"), "w"), indent=2)
for name, svg in (("WrappedLogoBlue", blue), ("WrappedLogoWhite", white)):
    d = os.path.join(assets, name + ".imageset"); os.makedirs(d, exist_ok=True)
    fn = name + ".svg"
    open(os.path.join(d, fn), "w", encoding="utf8", newline="\n").write(svg)
    json.dump({"images": [{"filename": fn, "idiom": "universal"}], "info": {"author": "xcode", "version": 1},
               "properties": {"preserves-vector-representation": True, "template-rendering-intent": "original"}},
              open(os.path.join(d, "Contents.json"), "w"), indent=2)
print("done")
