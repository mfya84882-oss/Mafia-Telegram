package org.telegram.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MafiaBrand {
    private static android.graphics.Bitmap crownBmp;
    private static final android.graphics.Paint crownPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG | android.graphics.Paint.FILTER_BITMAP_FLAG);

    public static boolean isSelf(long id) {
        try {
            if (id == 0) return false;
            return org.telegram.messenger.UserConfig.getInstance(org.telegram.messenger.UserConfig.selectedAccount).getClientUserId() == id;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void drawCrown(android.graphics.Canvas canvas, int size) {
        try {
            if (crownBmp == null) {
                Context c = org.telegram.messenger.ApplicationLoader.applicationContext;
                int resId = c.getResources().getIdentifier("mafia_crown", "drawable", c.getPackageName());
                crownBmp = android.graphics.BitmapFactory.decodeResource(c.getResources(), resId);
            }
            if (crownBmp == null) return;
            android.graphics.BitmapShader shader = new android.graphics.BitmapShader(crownBmp, android.graphics.Shader.TileMode.CLAMP, android.graphics.Shader.TileMode.CLAMP);
            android.graphics.Matrix mt = new android.graphics.Matrix();
            float sc = size / (float) crownBmp.getWidth();
            mt.setScale(sc, sc);
            shader.setLocalMatrix(mt);
            crownPaint.setShader(shader);
            canvas.drawCircle(size / 2.0f, size / 2.0f, size / 2.0f, crownPaint);
        } catch (Throwable ignore) {
        }
    }

    public static final boolean HIDE_PREMIUM = true;
    public static final boolean HIDE_STARS = true;

    public static void applyDefaultTheme(Activity a) {
        try {
            SharedPreferences sp = a.getSharedPreferences("mafia_brand", Context.MODE_PRIVATE);
            if (sp.getBoolean("themed3", false)) return;
            sp.edit().putBoolean("themed3", true).apply();
            applyThemeAsset(a, "Mafia.attheme");
        } catch (Throwable ignore) {
        }
    }

    public static void applyThemeAsset(Activity a, String name) {
        try {
            java.io.File f = new java.io.File(a.getCacheDir(), name);
            java.io.InputStream in = a.getAssets().open(name);
            java.io.FileOutputStream out = new java.io.FileOutputStream(f);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.close();
            in.close();
            org.telegram.ui.ActionBar.Theme.ThemeInfo info = org.telegram.ui.ActionBar.Theme.applyThemeFile(f, name, null, false);
            if (info != null) {
                org.telegram.ui.ActionBar.Theme.selectedAutoNightType = org.telegram.ui.ActionBar.Theme.AUTO_NIGHT_TYPE_NONE;
                org.telegram.ui.ActionBar.Theme.saveAutoNightThemeConfig();
                org.telegram.ui.ActionBar.Theme.setCurrentNightTheme(info);
            }
        } catch (Throwable ignore) {
        }
    }

    public static void openThemes(final Activity a) {
        final String[] n = new String[]{"مافيا بنفسجي (الأصلي)", "مافيا أحمر", "مافيا أزرق", "مافيا ذهبي"};
        final String[] f = new String[]{"Mafia.attheme", "MafiaRed.attheme", "MafiaBlue.attheme", "MafiaGold.attheme"};
        new AlertDialog.Builder(a).setTitle("ثيمات مافيا").setItems(n, (d, w) -> applyThemeAsset(a, f[w])).setNegativeButton("إغلاق", null).show();
    }

    public static void openFeatures(final Activity a) {
        final LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (16 * a.getResources().getDisplayMetrics().density);
        box.setPadding(p, p, p, 0);
        final String[] t = new String[]{
            "رفع الموبايل للأذن لتسجيل صوتي",
            "إيموجي كبير في الرسايل",
            "عرض المحادثات بثلاث سطور",
            "استخدام خط النظام للعناوين بدل Tajawal (بيحتاج إعادة فتح التطبيق)",
            "تكرار الاستيكرز المتحركة"};
        boolean[] v = new boolean[]{
            org.telegram.messenger.SharedConfig.raiseToSpeak,
            org.telegram.messenger.SharedConfig.allowBigEmoji,
            org.telegram.messenger.SharedConfig.useThreeLinesLayout,
            org.telegram.messenger.SharedConfig.useSystemBoldFont,
            org.telegram.messenger.SharedConfig.loopStickers()};
        for (int i = 0; i < t.length; i++) {
            final int idx = i;
            android.widget.CheckBox cb = new android.widget.CheckBox(a);
            cb.setText(t[i]);
            cb.setChecked(v[i]);
            cb.setTextSize(15);
            cb.setPadding(0, p / 4, 0, p / 4);
            cb.setOnCheckedChangeListener((x, on) -> {
                try {
                    switch (idx) {
                        case 0: org.telegram.messenger.SharedConfig.toggleRaiseToSpeak(); break;
                        case 1: org.telegram.messenger.SharedConfig.toggleBigEmoji(); break;
                        case 2: org.telegram.messenger.SharedConfig.setUseThreeLinesLayout(on); break;
                        case 3: org.telegram.messenger.SharedConfig.toggleUseSystemBoldFont(); break;
                        default: org.telegram.messenger.SharedConfig.toggleLoopStickers();
                    }
                } catch (Throwable ignore) {
                }
            });
            box.addView(cb);
        }
        ScrollView sv = new ScrollView(a);
        sv.addView(box);
        new AlertDialog.Builder(a).setTitle("ميزات مافيا").setView(sv).setPositiveButton("تمام", null).show();
    }

    public static void openPanel(final org.telegram.ui.ActionBar.BaseFragment fr) {
        final Activity a = fr.getParentActivity();
        if (a == null) return;
        final String[] names = new String[]{
            "ميزات مافيا (تشغيل وإيقاف)",
            "ثيمات مافيا (بنفسجي، أحمر، أزرق، ذهبي)",
            "قفل التطبيق (PIN / بصمة)",
            "الثيمات والمظهر (Chat Settings)",
            "الإشعارات والأصوات",
            "الخصوصية والأمان (قفل التطبيق، آخر ظهور)",
            "البيانات والتخزين (التحميل التلقائي)",
            "المجلدات (Folders)",
            "الأجهزة المتصلة",
            "عن مافيا (تطبيق غير رسمي)"};
        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setGravity(Gravity.CENTER_HORIZONTAL);
        float dd = a.getResources().getDisplayMetrics().density;
        ImageView logo = new ImageView(a);
        logo.setImageResource(a.getResources().getIdentifier("mafia_hero", "drawable", a.getPackageName()));
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        head.addView(logo, new LinearLayout.LayoutParams((int) (200 * dd), (int) (190 * dd)));
        TextView ht = new TextView(a);
        ht.setText("لوحة تحكم مافيا");
        ht.setTextSize(20);
        ht.setTypeface(Typeface.DEFAULT_BOLD);
        ht.setGravity(Gravity.CENTER);
        ht.setTextColor(Color.rgb(168, 85, 255));
        ht.setPadding(0, 0, 0, (int) (8 * dd));
        head.addView(ht);
        new AlertDialog.Builder(a).setCustomTitle(head)
            .setItems(names, (d, w) -> {
                try {
                    switch (w) {
                        case 0: openFeatures(a); break;
                        case 1: openThemes(a); break;
                        case 2: fr.presentFragment(org.telegram.ui.PasscodeActivity.determineOpenFragment()); break;
                        case 3: fr.presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC)); break;
                        case 4: fr.presentFragment(new NotificationsSettingsActivity()); break;
                        case 5: fr.presentFragment(new PrivacySettingsActivity()); break;
                        case 6: fr.presentFragment(new DataSettingsActivity()); break;
                        case 7: fr.presentFragment(new FiltersSetupActivity()); break;
                        case 8: fr.presentFragment(new SessionsActivity(0)); break;
                        default:
                            new AlertDialog.Builder(a).setTitle("مافيا")
                                .setMessage("تطبيق غير رسمي مبني على كود تيليجرام المفتوح (GPL v2). مش تابع لتيليجرام.\nالكود: github.com/mfya84882-oss/Mafia-Telegram")
                                .setPositiveButton("تمام", null).show();
                    }
                } catch (Throwable ignore) {
                }
            }).setNegativeButton("إغلاق", null).show();
    }

    public static void maybeWelcome(Activity a) {
        applyDefaultTheme(a);
        try {
            SharedPreferences sp = a.getSharedPreferences("mafia_brand", Context.MODE_PRIVATE);
            if (sp.getBoolean("welcomed", false)) return;
            sp.edit().putBoolean("welcomed", true).apply();
            float d = a.getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(a);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER_HORIZONTAL);
            int p = (int) (20 * d);
            box.setPadding(p, p, p, p);
            ImageView iv = new ImageView(a);
            iv.setImageResource(a.getResources().getIdentifier("mafia_hero", "drawable", a.getPackageName()));
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            box.addView(iv, new LinearLayout.LayoutParams((int) (230 * d), (int) (240 * d)));
            TextView t = new TextView(a);
            t.setText("أهلاً بيك في مافيا\nبتاع عمك الهولندي");
            t.setTextSize(22);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setGravity(Gravity.CENTER);
            t.setTextColor(Color.rgb(200, 30, 30));
            t.setPadding(0, p, 0, p / 2);
            box.addView(t);
            TextView m = new TextView(a);
            m.setText("نورت يا باشا! ده تطبيق مراسلة شغال على شبكة تيليجرام الحقيقية، بس نسخة غير رسمية معمولة بمعرفة عمك الهولندي. مش تابعة لتيليجرام ولا معتمدة منها.\nالكود مفتوح (GPL v2): github.com/mfya84882-oss/Mafia-Telegram");
            m.setTextSize(15);
            m.setGravity(Gravity.CENTER);
            box.addView(m);
            ScrollView sv = new ScrollView(a);
            sv.addView(box);
            new AlertDialog.Builder(a).setView(sv).setPositiveButton("يلا نبدأ", null).show();
        } catch (Throwable ignore) {
        }
    }
}
