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
    public static void applyDefaultTheme(Activity a) {
        try {
            SharedPreferences sp = a.getSharedPreferences("mafia_brand", Context.MODE_PRIVATE);
            if (sp.getBoolean("themed2", false)) return;
            sp.edit().putBoolean("themed2", true).apply();
            java.io.File f = new java.io.File(a.getCacheDir(), "Mafia.attheme");
            java.io.InputStream in = a.getAssets().open("Mafia.attheme");
            java.io.FileOutputStream out = new java.io.FileOutputStream(f);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.close();
            in.close();
            org.telegram.ui.ActionBar.Theme.ThemeInfo info = org.telegram.ui.ActionBar.Theme.applyThemeFile(f, "Mafia.attheme", null, false);
            if (info != null) {
                org.telegram.ui.ActionBar.Theme.selectedAutoNightType = org.telegram.ui.ActionBar.Theme.AUTO_NIGHT_TYPE_NONE;
                org.telegram.ui.ActionBar.Theme.saveAutoNightThemeConfig();
                org.telegram.ui.ActionBar.Theme.setCurrentNightTheme(info);
            }
        } catch (Throwable ignore) {
        }
    }

    public static void openPanel(final org.telegram.ui.ActionBar.BaseFragment fr) {
        final Activity a = fr.getParentActivity();
        if (a == null) return;
        final String[] names = new String[]{
            "الثيمات والمظهر (Chat Settings)",
            "الإشعارات والأصوات",
            "الخصوصية والأمان (قفل التطبيق، آخر ظهور)",
            "البيانات والتخزين (التحميل التلقائي)",
            "المجلدات (Folders)",
            "الأجهزة المتصلة",
            "عن مافيا (تطبيق غير رسمي)"};
        new AlertDialog.Builder(a).setTitle("لوحة تحكم مافيا")
            .setItems(names, (d, w) -> {
                try {
                    switch (w) {
                        case 0: fr.presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC)); break;
                        case 1: fr.presentFragment(new NotificationsSettingsActivity()); break;
                        case 2: fr.presentFragment(new PrivacySettingsActivity()); break;
                        case 3: fr.presentFragment(new DataSettingsActivity()); break;
                        case 4: fr.presentFragment(new FiltersSetupActivity()); break;
                        case 5: fr.presentFragment(new SessionsActivity(0)); break;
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
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            box.addView(iv, new LinearLayout.LayoutParams((int) (150 * d), (int) (150 * d)));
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
