# Rebrand patch for the unofficial "مافيا" client. Run from the repo root.
# Reads TG_API_ID and TG_API_HASH from the environment (GitHub Actions secrets).
import os, re, glob, sys
from PIL import Image, ImageDraw

api_id = os.environ.get("TG_API_ID", "").strip()
api_hash = os.environ.get("TG_API_HASH", "").strip()
if not re.fullmatch(r"\d{4,10}", api_id) or not re.fullmatch(r"[0-9a-fA-F]{32}", api_hash):
    sys.exit("TG_API_ID or TG_API_HASH has a wrong format")

def sub_file(path, pattern, repl, count=1, flags=0):
    s = open(path, encoding="utf-8").read()
    n, k = re.subn(pattern, repl, s, count=count, flags=flags)
    if k == 0:
        sys.exit("pattern not found in %s: %s" % (path, pattern))
    open(path, "w", encoding="utf-8").write(n)

# package id
sub_file("gradle.properties", r"^APP_PACKAGE=.*$", "APP_PACKAGE=com.mafia.tgapp", flags=re.M)
# api id and hash
bv = "TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java"
sub_file(bv, r"public static int APP_ID = \d+;", "public static int APP_ID = %s;" % api_id)
sub_file(bv, r'public static String APP_HASH = "[0-9a-f]+";', 'public static String APP_HASH = "%s";' % api_hash.lower())
# app name
for p in ["TMessagesProj/src/main/res/values/strings.xml"]:
    sub_file(p, r'(<string name="AppName">)[^<]*(</string>)', r"\1مافيا\2")
    sub_file(p, r'(<string name="AppNameBeta">)[^<]*(</string>)', r"\1مافيا\2")
# no Firebase (dummy google-services.json): drop the plugin
for g in glob.glob("TMessagesProj_App*/build.gradle"):
    s = open(g, encoding="utf-8").read()
    s = re.sub(r"^apply plugin: 'com\.google\.gms\.google-services'\s*$", "", s, flags=re.M)
    open(g, "w", encoding="utf-8").write(s)
# ABIs: phones only
for g in glob.glob("TMessagesProj_App*/build.gradle"):
    s = open(g, encoding="utf-8").read()
    s = s.replace('abiFilters "armeabi-v7a", "arm64-v8a", "x86", "x86_64"', 'abiFilters "armeabi-v7a", "arm64-v8a"')
    open(g, "w", encoding="utf-8").write(s)
# icons
src = Image.open("mafia/icon.png").convert("RGBA")
sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
resdirs = ["TMessagesProj/src/main/res", "TMessagesProj_AppStandalone/src/main/res", "TMessagesProj_App/src/main/res"]
n = 0
for res in resdirs:
    for x in glob.glob(res + "/mipmap-anydpi-v26/*.xml"):
        os.remove(x)
    for dens, px in sizes.items():
        for f in glob.glob("%s/mipmap-%s/*launcher*.png" % (res, dens)):
            im = src.resize((px, px), Image.LANCZOS)
            if "_round" in os.path.basename(f):
                mask = Image.new("L", (px, px), 0); ImageDraw.Draw(mask).ellipse((0, 0, px - 1, px - 1), fill=255)
                out = Image.new("RGBA", (px, px), (0, 0, 0, 0)); out.paste(im, (0, 0), mask); im = out
            im.save(f); n += 1
        for f in glob.glob("%s/drawable-%s/ic_launcher_dr.webp" % (res, dens)):
            src.resize((px, px), Image.LANCZOS).save(f, "WEBP"); n += 1
print("icons replaced:", n)
print("patched ok")

# ---- build 2: inner branding ----
import shutil
os.makedirs("TMessagesProj/src/main/assets", exist_ok=True)
shutil.copy("mafia/Mafia.attheme", "TMessagesProj/src/main/assets/Mafia.attheme")
for _t in ("MafiaRed", "MafiaBlue", "MafiaGold"):
    shutil.copy("mafia/%s.attheme" % _t, "TMessagesProj/src/main/assets/%s.attheme" % _t)
shutil.copy("mafia/MafiaBrand.java", "TMessagesProj/src/main/java/org/telegram/ui/MafiaBrand.java")
os.makedirs("TMessagesProj/src/main/res/drawable-nodpi", exist_ok=True)
Image.open("mafia/logo.png").convert("RGB").save("TMessagesProj/src/main/res/drawable-nodpi/mafia_hero.png")
sub_file("TMessagesProj/src/main/java/org/telegram/ui/LaunchActivity.java",
         r"(protected void onResume\(\) \{\s*super\.onResume\(\);)", r"\1\n        MafiaBrand.maybeWelcome(this);")
def brand(path, words):
    s = open(path, encoding="utf-8").read()
    def f(m):
        t = m.group(2)
        for w in words:
            t = t.replace(w, "مافيا")
        return m.group(1) + t + m.group(3)
    s = re.sub(r'(<string name="(?!.*Url)[^"]*"[^>]*>)([^<]*)(</string>)', f, s)
    open(path, "w", encoding="utf-8").write(s)
brand("TMessagesProj/src/main/res/values/strings.xml", ["Telegram"])
for ar in glob.glob("TMessagesProj/src/main/res/values-ar/strings.xml"):
    brand(ar, ["تيليجرام", "تليجرام", "تيليغرام", "تلغرام"])
for p in glob.glob("TMessagesProj/src/main/res/values*/strings.xml"):
    s = open(p, encoding="utf-8").read()
    s = re.sub(r'(<string name="(?:TelegramFaq|TelegramFeatures)">)[^<]*(</string>)', r"\1عن مافيا - عمك الهولندي (غير رسمي)\2", s)
    open(p, "w", encoding="utf-8").write(s)
print("brand2 ok")

sub_file("TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java",
         r"(position == faqRow\) \{\s*)Browser\.openUrl\(getParentActivity\(\), LocaleController\.getString\(R\.string\.TelegramFaqUrl\)\);",
         r"\1MafiaBrand.openPanel(ProfileActivity.this);")
print("panel ok")

pa = "TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java"
sub_file(pa, r"if \(!getMessagesController\(\)\.premiumFeaturesBlocked\(\)\) \{(\s*)premiumRow = rowCount\+\+;",
         r"if (!getMessagesController().premiumFeaturesBlocked() && !MafiaBrand.HIDE_PREMIUM) {\1premiumRow = rowCount++;")
sub_file(pa, r"if \(getMessagesController\(\)\.starsPurchaseAvailable\(\)\) \{(\s*)starsRow = rowCount\+\+;",
         r"if (getMessagesController().starsPurchaseAvailable() && !MafiaBrand.HIDE_STARS) {\1starsRow = rowCount++;")
print("hide rows ok")

# ---- build 6: Arabic bold font + local crown avatar ----
shutil.copy("mafia/Tajawal-Medium.ttf", "TMessagesProj/src/main/assets/fonts/rmedium.ttf")
Image.open("mafia/crown.png").convert("RGB").save("TMessagesProj/src/main/res/drawable-nodpi/mafia_crown.png")
av = "TMessagesProj/src/main/java/org/telegram/ui/Components/AvatarDrawable.java"
sub_file(av, r"(public void setInfo\(long id, String firstName, String lastName, String custom, Integer customColor, MessagesController\.PeerColor profileColor, boolean advancedGradient\) \{\n        invalidateTextLayout = true;)",
         r"\1\n        mafiaId = id;")
sub_file(av, r"(public class AvatarDrawable [^{]*\{)", r"\1\n    private long mafiaId;")
sub_file(av, r"(\n        if \(avatarType == AVATAR_TYPE_ARCHIVED\) \{\n            if \(archivedAvatarProgress != 0\))",
         "\n        if (avatarType == AVATAR_TYPE_NORMAL && customIconDrawable == null && org.telegram.ui.MafiaBrand.isSelf(mafiaId)) {\n            org.telegram.ui.MafiaBrand.drawCrown(canvas, size);\n            canvas.restore();\n            return;\n        }\\1")
print("build6 ok")
