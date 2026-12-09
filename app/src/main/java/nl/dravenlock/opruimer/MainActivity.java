package nl.dravenlock.opruimer;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * DraveOpruimer - laat zien welke (niet-systeem) apps op de achtergrond
 * kunnen draaien, en ruimt ze op. Voor oude telefoons.
 * Dravenlock - donationware - service@dravenlock.nl
 */
public class MainActivity extends Activity {

    static final int BG = Color.parseColor("#16131f");
    static final int KAART = Color.parseColor("#221d31");
    static final int RAND = Color.parseColor("#4a3d66");
    static final int ACCENT = Color.parseColor("#7F77DD");
    static final int LICHT = Color.parseColor("#b59cff");
    static final int TEKST = Color.parseColor("#f2eeff");
    static final int GRIJS = Color.parseColor("#a49cbf");
    static final int ROOD = Color.parseColor("#e0607a");
    static final int GROEN = Color.parseColor("#6fd39a");

    static final boolean NL = Locale.getDefault().getLanguage().startsWith("nl");

    static String T(String nl, String en) { return NL ? nl : en; }

    LinearLayout lijst;
    TextView status;
    final Set<String> opgeruimd = new HashSet<>();
    final List<App> apps = new ArrayList<>();

    static class App {
        String pkg, naam;
        Drawable icoon;
        long laatst;       // laatst gebruikt (ms), 0 = onbekend
        boolean dienst;    // draait een voorgronddienst
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        bouwScherm();
    }

    @Override
    protected void onResume() {
        super.onResume();
        vernieuw();
    }

    // ---------- scherm ----------

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    GradientDrawable vlak(int kleur, int rand) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(kleur);
        g.setCornerRadius(dp(14));
        if (rand != 0) g.setStroke(dp(2), rand);
        return g;
    }

    TextView tekst(String s, int sp, int kleur, boolean vet) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(kleur);
        if (vet) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    Button knop(String s, int kleur, int sp) {
        Button k = new Button(this);
        k.setText(s);
        k.setAllCaps(false);
        k.setTextSize(sp);
        k.setTextColor(Color.WHITE);
        k.setTypeface(Typeface.DEFAULT_BOLD);
        k.setBackground(vlak(kleur, 0));
        k.setPadding(dp(14), dp(10), dp(14), dp(10));
        return k;
    }

    void bouwScherm() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(24));
        sv.addView(root);

        LinearLayout kop = new LinearLayout(this);
        kop.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        kop.addView(logo, new LinearLayout.LayoutParams(dp(56), dp(56)));
        TextView titel = tekst("DraveOpruimer", 28, LICHT, true);
        titel.setPadding(dp(12), 0, 0, 0);
        kop.addView(titel);
        root.addView(kop);

        TextView uitleg = tekst(T(
                "Deze apps kunnen stiekem op de achtergrond draaien. Ruim ze op, dan wordt je telefoon sneller en gaat de batterij langer mee.",
                "These apps may be running in the background. Clean them up to make your phone faster and save battery."),
                18, TEKST, false);
        uitleg.setPadding(0, dp(12), 0, dp(12));
        root.addView(uitleg);

        Button ruim = knop(T("🧹  Ruim alles op", "🧹  Clean up all"), ACCENT, 24);
        ruim.setOnClickListener(v -> ruimOp());
        root.addView(ruim, vol(dp(76)));

        status = tekst("", 18, GROEN, true);
        status.setPadding(0, dp(10), 0, dp(6));
        root.addView(status);

        lijst = new LinearLayout(this);
        lijst.setOrientation(LinearLayout.VERTICAL);
        root.addView(lijst);

        TextView tip = tekst(T(
                "Tip: werkt een app daarna nog door? Tik dan op 'Stop' bij die app en kies 'Gedwongen stoppen'.",
                "Tip: app still running? Tap 'Stop' next to it and choose 'Force stop'."),
                16, GRIJS, false);
        tip.setPadding(0, dp(16), 0, dp(16));
        root.addView(tip);

        Button doneer = knop(T("❤  Doneer (vrijwillig)", "❤  Donate (optional)"), RAND, 18);
        doneer.setOnClickListener(v -> open(Uri.parse("https://paypal.me/roger076")));
        root.addView(doneer, vol(dp(60)));

        TextView over = tekst("Dravenlock · service@dravenlock.nl · v0.1.0", 14, GRIJS, false);
        over.setGravity(Gravity.CENTER);
        over.setPadding(0, dp(12), 0, 0);
        over.setOnClickListener(v -> open(Uri.parse("mailto:service@dravenlock.nl")));
        root.addView(over);

        setContentView(sv);
    }

    LinearLayout.LayoutParams vol(int h) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, h);
        lp.topMargin = dp(8);
        return lp;
    }

    void open(Uri u) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
    }

    // ---------- gegevens ----------

    boolean heeftGebruik() {
        try {
            AppOpsManager ao = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
            int m = ao.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), getPackageName());
            return m == AppOpsManager.MODE_ALLOWED;
        } catch (Exception e) { return false; }
    }

    void laad() {
        apps.clear();
        PackageManager pm = getPackageManager();
        Map<String, Long> laatst = new HashMap<>();
        Set<String> diensten = new HashSet<>();
        long nu = System.currentTimeMillis();

        if (heeftGebruik()) {
            try {
                UsageStatsManager us = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
                Map<String, UsageStats> m = us.queryAndAggregateUsageStats(nu - 24L * 3600_000L, nu);
                for (Map.Entry<String, UsageStats> e : m.entrySet())
                    laatst.put(e.getKey(), e.getValue().getLastTimeUsed());
                if (Build.VERSION.SDK_INT >= 29) {
                    UsageEvents ev = us.queryEvents(nu - 24L * 3600_000L, nu);
                    UsageEvents.Event e = new UsageEvents.Event();
                    while (ev.hasNextEvent()) {
                        ev.getNextEvent(e);
                        if (e.getEventType() == 19) diensten.add(e.getPackageName());       // FOREGROUND_SERVICE_START
                        else if (e.getEventType() == 20) diensten.remove(e.getPackageName()); // FOREGROUND_SERVICE_STOP
                    }
                }
            } catch (Exception ignored) { }
        }

        for (ApplicationInfo ai : pm.getInstalledApplications(0)) {
            if ((ai.flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0) continue;
            if ((ai.flags & ApplicationInfo.FLAG_STOPPED) != 0) continue;   // al gestopt
            if (ai.packageName.equals(getPackageName())) continue;
            App a = new App();
            a.pkg = ai.packageName;
            a.naam = String.valueOf(pm.getApplicationLabel(ai));
            try { a.icoon = pm.getApplicationIcon(ai); } catch (Exception ignored) { }
            Long l = laatst.get(a.pkg);
            a.laatst = l == null ? 0 : l;
            a.dienst = diensten.contains(a.pkg);
            apps.add(a);
        }
        Collections.sort(apps, (x, y) -> {
            if (x.dienst != y.dienst) return x.dienst ? -1 : 1;
            if (x.laatst != y.laatst) return Long.compare(y.laatst, x.laatst);
            return x.naam.compareToIgnoreCase(y.naam);
        });
    }

    String hoeLang(long t) {
        if (t <= 0) return T("niet gebruikt vandaag", "not used today");
        long min = (System.currentTimeMillis() - t) / 60000;
        if (min < 1) return T("zojuist gebruikt", "used just now");
        if (min < 60) return T(min + " min geleden gebruikt", "used " + min + " min ago");
        long u = min / 60;
        return T(u + " uur geleden gebruikt", "used " + u + " h ago");
    }

    void vernieuw() {
        laad();
        lijst.removeAllViews();

        if (!heeftGebruik()) {
            LinearLayout k = new LinearLayout(this);
            k.setOrientation(LinearLayout.VERTICAL);
            k.setBackground(vlak(KAART, LICHT));
            k.setPadding(dp(14), dp(12), dp(14), dp(12));
            k.addView(tekst(T(
                    "Eenmalig nodig: geef 'Gebruikstoegang'. Dan zie ik welke apps het laatst actief waren.",
                    "One time: allow 'Usage access'. Then I can see which apps were active lately."), 18, TEKST, false));
            Button g = knop(T("Geef toegang", "Allow access"), ACCENT, 20);
            g.setOnClickListener(v -> {
                try { startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)); }
                catch (Exception e) { Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show(); }
            });
            k.addView(g, vol(dp(64)));
            LinearLayout.LayoutParams lp = vol(LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(8);
            lijst.addView(k, lp);
        }

        int open = 0;
        for (App a : apps) if (!opgeruimd.contains(a.pkg)) open++;
        if (apps.isEmpty()) status.setText(T("✓ Alles is netjes! Niets draait op de achtergrond.", "✓ All clean! Nothing in the background."));
        else status.setText(T(open + " apps kunnen op de achtergrond draaien", open + " apps may run in the background"));

        for (App a : apps) lijst.addView(rij(a), vol(LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    View rij(App a) {
        boolean klaar = opgeruimd.contains(a.pkg);
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setBackground(vlak(KAART, a.dienst ? ROOD : RAND));
        r.setPadding(dp(10), dp(10), dp(10), dp(10));
        if (klaar) r.setAlpha(0.55f);

        ImageView ic = new ImageView(this);
        if (a.icoon != null) ic.setImageDrawable(a.icoon);
        r.addView(ic, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.VERTICAL);
        mid.setPadding(dp(10), 0, dp(6), 0);
        mid.addView(tekst(a.naam, 20, TEKST, true));
        String sub = klaar ? T("✓ opgeruimd", "✓ cleaned")
                : (a.dienst ? T("⚠ draait nu een dienst", "⚠ running a service now") : hoeLang(a.laatst));
        mid.addView(tekst(sub, 15, klaar ? GROEN : (a.dienst ? ROOD : GRIJS), false));
        r.addView(mid, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button stop = knop(T("Stop", "Stop"), a.dienst ? ROOD : RAND, 18);
        stop.setOnClickListener(v -> {
            try {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + a.pkg));
                startActivity(i);
            } catch (Exception ignored) { }
        });
        r.addView(stop, new LinearLayout.LayoutParams(dp(96), dp(56)));
        return r;
    }

    void ruimOp() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        int n = 0;
        for (App a : apps) {
            try { am.killBackgroundProcesses(a.pkg); opgeruimd.add(a.pkg); n++; } catch (Exception ignored) { }
        }
        Toast.makeText(this, T(n + " apps opgeruimd", n + " apps cleaned up"), Toast.LENGTH_LONG).show();
        vernieuw();
        status.setText(T("🧹 " + n + " apps opgeruimd!", "🧹 " + n + " apps cleaned up!"));
    }
}
