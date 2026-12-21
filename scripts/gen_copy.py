"""Single source for every word in the Wrap-up.

    python3 scripts/gen_copy.py

Writes iOS Localizable.strings / .stringsdict and Android strings.xml / plurals.xml.
{1}, {2}… are text arguments, {1d} an integer. **…** marks an emphasised word.
Keys use dots on iOS and become wrapped_a_b on Android.
"""
import os, re
from xml.sax.saxutils import escape

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

COPY = [
    ("Shared", {
        "money": "{1} {2}",
        "tag": "Your {1} Wrap-up",
        "share.pill": "Share this story",
        "a11y.close": "Close",
        "a11y.paused": "Paused",
        "a11y.next": "Next story",
        "a11y.previous": "Previous story",
        "a11y.progress": "Story {1d} of {2d}",
    }),
    ("Marquees (shown in capitals)", {
        "marquee.wrapUp": "WRAP-UP {1}",
        "marquee.fullTank": "FULL TANK",
        "marquee.brand": "MOBILAWY",
        "marquee.onTheRoad": "ON THE ROAD",
    }),
    ("1 · Intro", {
        "intro.title": "{1}, your {2} Wrap-up is here.",
        "intro.body": "Fuel, oil, kilometres and points. Let’s rev through it.",
        "intro.cta": "Start the ride",
    }),
    ("2 · Time on Mobilawy", {
        "time.eyebrow": "Time on Mobilawy",
        "time.since": "With Mobilawy since",
        "time.makes": "That makes",
        "time.foot": "Thanks for every fill-up, oil change and road trip along the way.",
        "time.joined": "You joined this year",
        "time.welcome": "Welcome on board",
        "time.firstYear": "Your first year",
        "time.footJoined": "Here’s to many more roads together.",
    }),
    ("3 · Your car", {
        "car.eyebrow": "Your ride",
        "car.title": "Your {1} co-pilot",
        "car.strip": "MOBILAWY · MY GARAGE",
        "car.modelYear": "MODEL YEAR",
        "car.primary": "Primary car",
        "car.garage.caption": "in your garage",
        "car.drivers.caption": "share this car",
        "car.a11y": "{1} {2}, {3}",
    }),
    ("4 and 6 · Quizzes", {
        "quiz.fuel.question": "Guess your {1} fills",
        "quiz.fuel.questionNoGrade": "Guess your fuel fill-ups",
        "quiz.oil.question": "Guess your oil changes count",
        "quiz.a11y.right": "{1}, right answer",
        "quiz.a11y.wrong": "{1}, not quite",
    }),
    ("5 · Fuel", {
        "fuel.fills": "{1} fills",
        "fuel.fillsNoGrade": "fuel fill-ups",
        "fuel.favoriteGrade": "{1} fan",
        "fuel.peakMonth": "Peak month: {1}",
    }),
    ("7 · Oil", {
        "oil.points": "**{1}** points earned",
        "oil.min": "MIN",
        "oil.max": "MAX",
    }),
    ("8 · Kilometres (latest odometer reading, not km driven this year)", {
        "km.eyebrow": "Your car’s odometer reading",
        "km.caption": "KM on your {1}",
        "km.captionNoCar": "KM on your car",
    }),
    ("9 · Roadside assistance", {
        "roadside.eyebrow": "Roadside assistance",
        "roadside.title": "We had your back",
        "roadside.most": "Most requested",
        "roadside.other": "{1} × {2}",
        "roadside.completed": "{1} of {2} completed",
    }),
    ("10 · Loyalty", {
        "loyalty.eyebrow": "Loyalty program",
        "loyalty.title": "Your loyalty paid you back",
        "loyalty.points": "Points",
        "loyalty.points.caption": "earned, {1} redeemed",
        "loyalty.points.captionNoRedeem": "earned this year",
        "loyalty.money": "Money",
        "loyalty.money.caption": "back in your wallet",
    }),
    ("11 and 12 · Rank", {
        "suspense.title": "Out of every Mobilawy driver in Egypt, you ranked…",
        "rank.eyebrow": "Drumroll over",
        "rank.top": "TOP",
        "rank.value": "{1}%",
        "rank.caption": "of Mobilawy drivers in {1}",
        "rank.basis": "Based on your fill-ups, points and oil changes.",
        "rank.a11y": "Top {1} percent",
    }),
    ("13 · Summary (also on the share image)", {
        "summary.who": "{1} · {2} Wrap-up",
        "summary.top": "You’re in the top",
        "summary.noRank": "Your {1} on the road",
        "summary.oil": "Oil changes",
        "summary.points": "Points",
        "summary.km": "Odometer (km)",
        "summary.tagline": "{1}: more roads ahead",
        "summary.share": "Share My Wrap-up",
        "summary.replay": "Watch Again",
        "share.footer": "See your {1} Wrap-up in the Mobilawy app",
        "share.text": "My {1} Wrap-up on Mobilawy",
    }),
    ("14 · Happy new year. {1} is the new year (in Arabic digits in the Arabic wishes). One wish is picked at random.", {
        "newYear.title": "Happy {1}!",
        "newYear.share": "Share this wish",
        "wish.1.en": "May every fill-up earn you more points, and every trip bring you home safe.",
        "wish.1.ar": "كل سنة وانت طيب! كل تفويلة تكسّبك نقط أكتر، وكل مشوار ترجع منه بالسلامة.",
        "wish.2.en": "Here’s to a full tank, a full points balance and rewards waiting at every Mobil station.",
        "wish.2.ar": "سنة سعيدة! تانك مليان، رصيد نقط مليان، ومكافآت مستنياك في كل محطة موبيل.",
        "wish.3.en": "New year, new kilometres. Log them on Mobilawy and we’ll remind you when your oil is due.",
        "wish.3.ar": "سنة جديدة وكيلومترات جديدة. سجّلها على موبيلاوي وإحنا نفكّرك بميعاد تغيير الزيت.",
        "wish.4.en": "Drive easy in {1}: your coins, offers and roadside help are one tap away.",
        "wish.4.ar": "سوق وانت مطمّن في {1}: كوينزك وعروضك ومساعدة الطريق في ضغطة.",
    }),
    ("Home banner", {
        "banner.marquee": "YOUR {1} WRAP-UP · FULL TANK ·",
        "banner.title": "Your {1} Wrap-up is here",
        "banner.cta": "See your year →",
        "banner.new": "NEW",
        "banner.a11y": "Open your {1} Wrap-up",
        "banner.mini.title": "Your {1} Wrap-up",
        "banner.mini.top": "Top {1}%",
        "banner.mini.cta": "Watch again →",
        "banner.mini.a11y": "Watch your {1} Wrap-up again",
    }),
]

# key: (one, other)
PLURALS = {
    "time.years": ("{1} year together", "{1} years together"),
    "car.garage": ("{1} car", "{1} cars"),
    "car.drivers": ("{1} driver", "{1} drivers"),
    "quiz.oil.option": ("{1} oil change", "{1} oil changes"),
    "fuel.monthly": ("That’s about {1} fill-up every month.", "That’s about {1} fill-ups every month."),
    "oil.caption": ("oil change on Mobilawy", "oil changes on Mobilawy"),
    "roadside.times": ("time we came to the rescue", "times we came to the rescue"),
    "roadside.share": ("{1} of your {2} request", "{1} of your {2} requests"),
}

HAS_ARG = re.compile(r"\{\d+d?\}")


def ios(s, shift=0):
    if HAS_ARG.search(s): s = s.replace("%", "%%")
    s = re.sub(r"\{(\d+)d\}", lambda m: f"%{int(m[1]) + shift}$ld", s)
    return re.sub(r"\{(\d+)\}", lambda m: f"%{int(m[1]) + shift}$@", s)


def android(s):
    if HAS_ARG.search(s): s = s.replace("%", "%%")
    s = re.sub(r"\{(\d+)d\}", r"%\1$d", s)
    s = re.sub(r"\{(\d+)\}", r"%\1$s", s)
    return escape(s.replace("'", "\\'").replace('"', '\\"').replace("\n", "\\n"))


def write(path, lines):
    path = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf8", newline="\n") as f:
        f.write("\n".join(lines) + "\n")


def main():
    lproj = "ios/Sources/MobilawyWrapped/Resources/en.lproj/"
    values = "android/wrapped/src/main/res/values/"
    name = lambda k: "wrapped_" + k.replace(".", "_")

    st = ["/* Mobilawy Wrap-up, English copy. Generated by scripts/gen_copy.py: edit there, then run it. */"]
    xm = ['<?xml version="1.0" encoding="utf-8"?>', "<!-- Mobilawy Wrap-up, English copy. Generated by scripts/gen_copy.py: edit there, then run it. -->", "<resources>"]
    for title, items in COPY:
        st += ["", f"/* {title} */"]
        xm += ["", f"    <!-- {title} -->"]
        for k, v in items.items():
            quoted = ios(v).replace("\\", "\\\\").replace('"', '\\"').replace("\n", "\\n")
            st.append(f'"{k}" = "{quoted}";')
            xm.append(f'    <string name="{name(k)}">{android(v)}</string>')
    write(lproj + "Localizable.strings", st)
    write(values + "strings.xml", xm + ["</resources>"])

    sd = ['<?xml version="1.0" encoding="UTF-8"?>',
          '<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">',
          "<!-- Generated by scripts/gen_copy.py. Argument 1 is the count that picks the form. -->", '<plist version="1.0">', "<dict>"]
    pl = ['<?xml version="1.0" encoding="utf-8"?>', "<!-- Generated by scripts/gen_copy.py. -->", "<resources>"]
    for k, (one, other) in PLURALS.items():
        sd += [f"\t<key>{k}</key>", "\t<dict>", "\t\t<key>NSStringLocalizedFormatKey</key>", "\t\t<string>%#@value@</string>",
               "\t\t<key>value</key>", "\t\t<dict>", "\t\t\t<key>NSStringFormatSpecTypeKey</key>", "\t\t\t<string>NSStringPluralRuleType</string>",
               "\t\t\t<key>NSStringFormatValueTypeKey</key>", "\t\t\t<string>ld</string>",
               "\t\t\t<key>one</key>", f"\t\t\t<string>{escape(ios(one, 1))}</string>",
               "\t\t\t<key>other</key>", f"\t\t\t<string>{escape(ios(other, 1))}</string>", "\t\t</dict>", "\t</dict>"]
        pl += [f'    <plurals name="{name(k)}">', f'        <item quantity="one">{android(one)}</item>',
               f'        <item quantity="other">{android(other)}</item>', "    </plurals>"]
    write(lproj + "Localizable.stringsdict", sd + ["</dict>", "</plist>"])
    write(values + "plurals.xml", pl + ["</resources>"])
    print("copy:", sum(len(i) for _, i in COPY), "strings,", len(PLURALS), "plurals")


if __name__ == "__main__":
    main()
