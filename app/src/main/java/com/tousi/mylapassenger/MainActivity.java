package com.tousi.mylapassenger;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Message;
import android.speech.RecognizerIntent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Myla Browser v2.2 - browser for the MAIN car screen through
 * Android Auto parked-app support (game category,
 * CAR_LAUNCHER, no driving-use metadata: system blocks driving use).
 * Home card: Browser only. Any site, including YouTube, opens through search/browser.
 * Original code. Built by MITHAIGHAR TOUFIQ
 */
public class MainActivity extends Activity {

    private static final int ACCENT = Color.parseColor("#2EE6A8");
    private static final int GOLD = Color.parseColor("#F5C542");
    // Theme: Auto by time by default (6 AM-6 PM light, 6 PM-6 AM dark),
    // manual cycle Auto -> Dark -> Light -> Auto, persisted.
    // Website content is unchanged.
    private static final int THEME_AUTO = 0;
    private static final int THEME_DARK = 1;
    private static final int THEME_LIGHT = 2;
    private int themeMode = THEME_AUTO;
    private boolean lightMode = false;
    private void applyThemeMode() {
        if (themeMode == THEME_LIGHT) lightMode = true;
        else if (themeMode == THEME_DARK) lightMode = false;
        else {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            lightMode = hour >= 6 && hour < 18;
        }
    }
    private String themeLabel() {
        if (themeMode == THEME_DARK) return "Theme: Dark";
        if (themeMode == THEME_LIGHT) return "Theme: Light";
        return "Theme: Auto";
    }
    private int bg() { return Color.parseColor(lightMode ? "#F4F8F6" : "#050807"); }
    private int panel() { return Color.parseColor(lightMode ? "#FFFFFF" : "#0E241A"); }
    private int panelFocus() { return Color.parseColor(lightMode ? "#D9F2E6" : "#173D2C"); }
    private int textColor() { return Color.parseColor(lightMode ? "#0B1F16" : "#EAFFF5"); }
    private int mutedColor() { return Color.parseColor(lightMode ? "#4A6B5C" : "#8FB8A6"); }
    // Custom dark dialogs: system dialog renders as a blank white box
    // with invisible text on the car screen, so every dialog is built by
    // hand - black panel, white/mint text, large touch rows.
    private interface ItemAction { void run(int which); }

    private void styleDarkInput(EditText input) {
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.parseColor("#8FB8A6"));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#12291D"));
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), ACCENT);
        input.setBackground(bg);
        input.setPadding(dp(16), dp(14), dp(16), dp(14));
        input.setTextSize(18);
    }

    private Dialog darkDialog(String title, View content,
                              String[] labels, Runnable[] actions) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(18), dp(22), dp(14));
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(Color.parseColor("#0A1410"));
        panelBg.setCornerRadius(dp(18));
        panelBg.setStroke(dp(2), ACCENT);
        root.setBackground(panelBg);
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(ACCENT);
        titleView.setTextSize(22);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setPadding(0, 0, 0, dp(12));
        root.addView(titleView);
        if (content != null) root.addView(content);
        if (labels != null && labels.length > 0) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(labels.length > 3
                    ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            row.setGravity(labels.length > 3 ? Gravity.END : Gravity.END);
            row.setPadding(0, dp(10), 0, 0);
            for (int i = 0; i < labels.length; i++) {
                final Runnable action = actions != null && i < actions.length
                        ? actions[i] : null;
                Button btn = new Button(this);
                btn.setText(labels[i]);
                btn.setTextColor(ACCENT);
                btn.setTextSize(17);
                btn.setAllCaps(false);
                btn.setBackgroundColor(Color.TRANSPARENT);
                btn.setMinHeight(dp(56));
                btn.setPadding(dp(18), dp(10), dp(18), dp(10));
                btn.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (action != null) action.run();
                });
                row.addView(btn);
            }
            root.addView(row);
        }
        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT));
            int screenW = getResources().getDisplayMetrics().widthPixels;
            int screenH = getResources().getDisplayMetrics().heightPixels;
            dialog.getWindow().setLayout(
                    Math.min((int) (screenW * 0.92f), dp(560)),
                    Math.min((int) (screenH * 0.92f),
                            ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        dialog.show();
        return dialog;
    }

    private void showDarkItems(String title, String[] items, ItemAction action) {
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        final Dialog[] holder = new Dialog[1];
        for (int i = 0; i < items.length; i++) {
            final int which = i;
            TextView row = new TextView(this);
            row.setText(items[i]);
            row.setTextColor(Color.WHITE);
            row.setTextSize(19);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinHeight(dp(64));
            row.setPadding(dp(14), dp(14), dp(14), dp(14));
            row.setBackgroundColor(Color.parseColor("#0E241A"));
            row.setOnClickListener(v -> {
                if (holder[0] != null) holder[0].dismiss();
                action.run(which);
            });
            list.addView(row);
            if (i < items.length - 1) {
                View divider = new View(this);
                divider.setBackgroundColor(Color.parseColor("#1E3D2E"));
                list.addView(divider, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            }
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        holder[0] = darkDialog(title, scroll,
                new String[]{"Close"}, new Runnable[]{null});
    }

    private void showDarkMessage(String title, String message,
                                 String[] labels, Runnable[] actions) {
        TextView msg = new TextView(this);
        msg.setText(message);
        msg.setTextColor(Color.WHITE);
        msg.setTextSize(17);
        msg.setLineSpacing(dp(4), 1f);
        darkDialog(title, msg, labels, actions);
    }

    private static final String DESKTOP_UA =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) "
                    + "Chrome/131.0.0.0 Safari/537.36";
    // Modern Chrome mobile UA, no "; wv" WebView marker: Google serves a
    // blank/captcha page to the default WebView UA.
    private static final String MOBILE_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/131.0.6778.200 Mobile Safari/537.36";
    private static final String HOME = "about:home";
    private static final String SETUP_URL = "myla://setup";
    private static final String HISTORY_URL = "myla://history";
    private static final String ADD_PIN_URL = "myla://addpin";
    private static final int PINNED_CAP = 50;
    private static final int HISTORY_CAP = 100;
    private static final int ENGINE_GOOGLE = 0;
    private static final int ENGINE_DUCKDUCKGO = 1;
    private static final int ENGINE_BING = 2;
    private static final int REQ_VOICE = 7001;

    private final List<WebView> tabs = new ArrayList<>();
    private int active = 0;
    private boolean desktopMode = false;
    private int searchEngine = ENGINE_GOOGLE;
    private String mobileUa = MOBILE_UA;
    private boolean browserShowing = false;

    private FrameLayout root;
    private LinearLayout chromeTop;
    private LinearLayout chromeBar;
    private LinearLayout floatingMenu;
    private LinearLayout tabBar;
    private FrameLayout webHolder;
    private EditText address;
    private ProgressBar progress;
    private Button desktopBtn;
    private Button incognitoBtn;
    private TextView incognitoBanner;
    private boolean incognito = false;
    private List<String> savedNormalUrls = null;
    private int savedNormalActive = 0;
    private TextView clockView;
    private TextView dateView;
    private Button themeBtn;
    private float nightBrightness = 1f;
    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private final Runnable clockTick = new Runnable() {
        @Override public void run() {
            updateClock();
            if (themeMode == THEME_AUTO && browserShowing && root != null
                    && customView == null) {
                boolean before = lightMode;
                applyThemeMode();
                if (before != lightMode) {
                    root = null;
                    showBrowser(null);
                    refreshHomeIfShowing();
                }
            }
            clockHandler.postDelayed(this, 20000);
        }
    };
    private View customView;
    private WebChromeClient.CustomViewCallback customCallback;
    private boolean introDone = false;
    private Bundle pendingState;
    private final Handler introHandler = new Handler(Looper.getMainLooper());
    private final Runnable introFinish = new Runnable() {
        @Override public void run() { finishIntro(); }
    };

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private boolean compact() {
        android.content.res.Configuration c =
                getResources().getConfiguration();
        // Phone portrait (narrow) and car landscape (short height)
        // both get the compact, non-congested chrome.
        return c.screenWidthDp < 720 || c.screenHeightDp < 520;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        CookieManager.getInstance().setAcceptCookie(true);

        SharedPreferences prefs = getSharedPreferences("myla", MODE_PRIVATE);
        desktopMode = prefs.getBoolean("desktop_mode", false);
        searchEngine = prefs.getInt("search_engine", ENGINE_GOOGLE);
        if (searchEngine < ENGINE_GOOGLE || searchEngine > ENGINE_BING) {
            searchEngine = ENGINE_GOOGLE;
        }
        themeMode = prefs.getInt("theme_mode", THEME_AUTO);
        applyThemeMode();
        nightBrightness = prefs.getFloat("night_brightness", 1f);
        applyBrightness();
        // No handbrake/parked/motion gating: browser opens immediately,
        // moving or stopped. First launch shows a dismissible info strip.
        Intent intent = getIntent();
        boolean linkOpen = intent != null
                && Intent.ACTION_VIEW.equals(intent.getAction())
                && intent.getData() != null;
        if (linkOpen || savedInstanceState != null) {
            introDone = true;
            showBrowser(savedInstanceState);
            handleIntent(intent);
        } else {
            pendingState = savedInstanceState;
            showIntro();
        }
    }

    // ---------- Animated glitch intro (tap to skip) ----------
    private void showIntro() {
        FrameLayout intro = new FrameLayout(this);
        intro.setBackgroundColor(Color.BLACK);
        intro.setClickable(true);
        intro.setContentDescription("Myla Browser intro. Tap to skip.");
        intro.setOnClickListener(v -> finishIntro());

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER_HORIZONTAL);

        boolean shortScreen =
                getResources().getConfiguration().screenHeightDp < 500;
        // Original glitch intro: big MYLA text, mint A. Logo is icon only.
        final TextView name = new TextView(this);
        SpannableString nameText = new SpannableString("MYLA");
        nameText.setSpan(new ForegroundColorSpan(ACCENT), 3, 4,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        name.setText(nameText);
        name.setTextColor(Color.WHITE);
        name.setTextSize(shortScreen ? 64 : 96);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setLetterSpacing(0.18f);
        name.setGravity(Gravity.CENTER);
        name.setContentDescription("MYLA");
        name.setShadowLayer(18f, 0f, 0f, ACCENT);
        name.setAlpha(0f);
        name.setScaleX(0.7f);
        name.setScaleY(0.7f);
        center.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        View line = new View(this);
        line.setBackgroundColor(ACCENT);
        line.setScaleX(0f);
        LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(
                dp(260), dp(4));
        lineLp.setMargins(0, dp(16), 0, dp(18));
        center.addView(line, lineLp);

        TextView sub = new TextView(this);
        sub.setText("CAR BROWSER");
        sub.setTextColor(Color.parseColor("#D7FFF0"));
        sub.setTextSize(17);
        sub.setLetterSpacing(0.35f);
        sub.setGravity(Gravity.CENTER);
        sub.setAlpha(0f);
        sub.setTranslationY(dp(18));
        center.addView(sub, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout.LayoutParams centerLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        intro.addView(center, centerLp);

        TextView credit = new TextView(this);
        credit.setText("Built by MITHAIGHAR TOUFIQ");
        credit.setTextColor(Color.parseColor("#9FB8AB"));
        credit.setTextSize(13);
        credit.setLetterSpacing(0.15f);
        credit.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams creditLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        creditLp.setMargins(dp(16), 0, dp(16), dp(30));
        intro.addView(credit, creditLp);

        setContentView(intro);

        // Zoom in, then glitch: jitter, skew feel via rotation, flicker.
        name.animate().alpha(1f).scaleX(1.06f).scaleY(1.06f)
                .setDuration(650).withEndAction(() ->
                        name.animate().scaleX(1f).scaleY(1f)
                                .setDuration(200).start()).start();
        final float[] jitterX = {-8f, 8f, -6f, 0f, 10f, -10f, 4f, 0f};
        final float[] jitterY = {4f, -4f, 0f, 0f, 2f, -2f, 0f, 0f};
        for (int i = 0; i < jitterX.length; i++) {
            final int idx = i;
            introHandler.postDelayed(() -> {
                if (introDone) return;
                name.setTranslationX(jitterX[idx]);
                name.setTranslationY(jitterY[idx]);
                name.setRotation(idx % 2 == 0 ? -1.2f : 1.2f);
                name.setShadowLayer(10f, idx % 2 == 0 ? -8f : 8f, 0f,
                        idx % 2 == 0 ? Color.parseColor("#FF004C") : ACCENT);
                name.setAlpha(idx == 4 ? 0.35f : idx == 6 ? 0.55f : 1f);
            }, 800 + i * 110L);
        }
        introHandler.postDelayed(() -> {
            if (introDone) return;
            name.setTranslationX(0f);
            name.setTranslationY(0f);
            name.setRotation(0f);
            name.setShadowLayer(18f, 0f, 0f, ACCENT);
            name.setAlpha(1f);
        }, 800 + jitterX.length * 110L + 80);
        line.animate().scaleX(1f).setStartDelay(500)
                .setDuration(800).start();
        sub.animate().alpha(1f).translationY(0f).setStartDelay(1000)
                .setDuration(600).start();
        introHandler.postDelayed(introFinish, 3000);
    }

    private void finishIntro() {
        if (introDone) return;
        introDone = true;
        introHandler.removeCallbacksAndMessages(null);
        clockHandler.removeCallbacks(clockTick);
        showBrowser(pendingState);
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (browserShowing) handleIntent(intent);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Rotation / car screen size change: rebuild chrome, keep tabs alive.
        if (browserShowing && customView == null) {
            root = null;
            showBrowser(null);
        }
    }

    private void handleIntent(Intent intent) {
        if (intent != null && Intent.ACTION_VIEW.equals(intent.getAction())
                && intent.getData() != null) {
            newTab(intent.getData().toString());
        }
    }

    // ---------- Focus-visible backgrounds (DPAD / rotary / remote) ----------
    private StateListDrawable focusBg(int normal, int focused) {
        StateListDrawable s = new StateListDrawable();
        GradientDrawable f = new GradientDrawable();
        f.setColor(focused);
        f.setCornerRadius(dp(10));
        f.setStroke(dp(3), ACCENT);
        GradientDrawable p = new GradientDrawable();
        p.setColor(ACCENT);
        p.setCornerRadius(dp(10));
        GradientDrawable n = new GradientDrawable();
        n.setColor(normal);
        n.setCornerRadius(dp(10));
        s.addState(new int[]{android.R.attr.state_focused}, f);
        s.addState(new int[]{android.R.attr.state_pressed}, p);
        s.addState(new int[]{}, n);
        return s;
    }

    private Button bigButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.BLACK);
        b.setTextSize(18);
        b.setBackground(focusBg(ACCENT, Color.parseColor("#5FF2C4")));
        b.setFocusable(true);
        b.setMinHeight(dp(64));
        b.setPadding(dp(20), dp(14), dp(20), dp(14));
        return b;
    }

    private Button toolButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(textColor());
        b.setTextSize(compact() ? 15 : 17);
        b.setBackground(focusBg(panel(), panelFocus()));
        b.setFocusable(true);
        b.setMinWidth(dp(compact() ? 48 : 64));
        b.setMinHeight(dp(compact() ? 48 : 60));
        b.setPadding(dp(10), dp(10), dp(10), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(3), dp(3), dp(3), dp(3));
        b.setLayoutParams(lp);
        return b;
    }

    // ---------- Browser UI ----------
    // Clean minimal layout: top bar (MYLA, clock/date, three-lines menu),
    // minimal toolbar, web content. No bottom dock, no icon rows.
    // History/Incognito/Theme/Translate/Night/Add Pin/Settings/Tabs
    // all live inside the three-lines menu.
    private LinearLayout menuButton() {
        LinearLayout btn = new LinearLayout(this);
        btn.setOrientation(LinearLayout.VERTICAL);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(focusBg(panel(), panelFocus()));
        btn.setFocusable(true);
        btn.setClickable(true);
        btn.setContentDescription("Menu");
        btn.setPadding(dp(14), dp(12), dp(14), dp(12));
        for (int i = 0; i < 3; i++) {
            View bar = new View(this);
            bar.setBackgroundColor(ACCENT);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(26), dp(3));
            if (i > 0) lp.setMargins(0, dp(6), 0, 0);
            btn.addView(bar, lp);
        }
        btn.setOnClickListener(v -> showMenu());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(56), dp(56));
        lp.setMargins(dp(8), dp(4), dp(8), dp(4));
        btn.setLayoutParams(lp);
        return btn;
    }

    private LinearLayout floatingMenuButton() {
        LinearLayout btn = new LinearLayout(this);
        btn.setOrientation(LinearLayout.VERTICAL);
        btn.setGravity(Gravity.CENTER);
        GradientDrawable bgd = new GradientDrawable();
        bgd.setColor(Color.argb(165, 4, 18, 12));
        bgd.setCornerRadius(dp(22));
        bgd.setStroke(dp(1), Color.argb(160, 46, 230, 168));
        btn.setBackground(bgd);
        btn.setAlpha(0.85f);
        btn.setFocusable(true);
        btn.setClickable(true);
        btn.setContentDescription("Menu");
        for (int i = 0; i < 3; i++) {
            View bar = new View(this);
            bar.setBackgroundColor(ACCENT);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(18), dp(2));
            if (i > 0) lp.setMargins(0, dp(4), 0, 0);
            btn.addView(bar, lp);
        }
        btn.setOnClickListener(v -> showMenu());
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(44), dp(44),
                Gravity.BOTTOM | Gravity.END);
        lp.setMargins(0, 0, dp(14), dp(14));
        btn.setLayoutParams(lp);
        btn.setVisibility(View.GONE);
        return btn;
    }

    private boolean isHomeUrl(String url) {
        return url == null || url.startsWith("data:")
                || url.contains("home.local") || HOME.equals(url);
    }

    // Website open = 100% fullscreen. No top bar, tabs, toolbar,
    // address bar or dock. Only the small floating menu button.
    private void updateChromeVisibility(String url) {
        boolean home = isHomeUrl(url);
        if (chromeTop != null) chromeTop.setVisibility(home ? View.VISIBLE : View.GONE);
        if (chromeBar != null) chromeBar.setVisibility(home ? View.VISIBLE : View.GONE);
        if (floatingMenu != null) floatingMenu.setVisibility(home ? View.GONE : View.VISIBLE);
        if (incognitoBanner != null) {
            incognitoBanner.setVisibility(home && incognito ? View.VISIBLE : View.GONE);
        }
    }

    private void showSearchDialog() {
        EditText input = new EditText(this);
        input.setHint("Search or type website");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        if (!tabs.isEmpty() && !isHomeUrl(current().getUrl())) {
            input.setText(current().getUrl());
            input.setSelection(input.getText().length());
        }
        styleDarkInput(input);
        Dialog dialog = darkDialog("Search", input,
                new String[]{"Cancel", "Go"},
                new Runnable[]{null,
                        () -> navigate(input.getText().toString())});
        input.setOnEditorActionListener((v, actionId, event) -> {
            navigate(input.getText().toString());
            dialog.dismiss();
            return true;
        });
        input.requestFocus();
    }

    private void showMenu() {
        String themeText = themeMode == THEME_AUTO ? "Auto"
                : themeMode == THEME_DARK ? "Dark" : "Light";
        String[] items = {"Home", "Search", "Back", "Forward", "Reload",
                "Pin this page", "New Tab", "Close Tab", "History",
                incognito ? "Incognito: On" : "Incognito: Off",
                "Theme: " + themeText + " (tap to change)",
                "Translate", "Night Brightness", "+ Add Pin", "Settings",
                desktopMode ? "Desktop: On" : "Desktop: Off"};
        showDarkItems("Menu", items, which -> {
                    if (which == 0) { if (!tabs.isEmpty()) loadHome(current()); }
                    else if (which == 1) showSearchDialog();
                    else if (which == 2) { if (current().canGoBack()) current().goBack(); }
                    else if (which == 3) { if (current().canGoForward()) current().goForward(); }
                    else if (which == 4) current().reload();
                    else if (which == 5) pinCurrentPage();
                    else if (which == 6) newTab(HOME);
                    else if (which == 7) closeTab(active);
                    else if (which == 8) showHistory();
                    else if (which == 9) toggleIncognito();
                    else if (which == 10) cycleTheme();
                    else if (which == 11) showTranslateDialog();
                    else if (which == 12) showNightDialog();
                    else if (which == 13) showAddPinDialog();
                    else if (which == 14) showSettings();
                    else toggleDesktop();
                });
    }

    private String searchEngineName() {
        if (searchEngine == ENGINE_DUCKDUCKGO) return "DuckDuckGo";
        if (searchEngine == ENGINE_BING) return "Bing";
        return "Google";
    }

    private void showSearchEngineDialog() {
        String[] items = {
                (searchEngine == ENGINE_GOOGLE ? "Google (selected)" : "Google"),
                (searchEngine == ENGINE_DUCKDUCKGO ? "DuckDuckGo (selected)" : "DuckDuckGo"),
                (searchEngine == ENGINE_BING ? "Bing (selected)" : "Bing")};
        showDarkItems("Search Engine", items, which -> {
            searchEngine = which;
            getSharedPreferences("myla", MODE_PRIVATE).edit()
                    .putInt("search_engine", searchEngine).apply();
            Toast.makeText(this, "Search engine: " + searchEngineName(),
                    Toast.LENGTH_SHORT).show();
            refreshHomeIfShowing();
        });
    }

    private void showSettings() {
        String themeText = themeMode == THEME_AUTO
                ? "Auto (day light, night dark)"
                : themeMode == THEME_DARK ? "Dark" : "Light";
        showDarkMessage("Settings",
                "Myla Browser v1.0\n"
                        + "Search engine: " + searchEngineName() + "\n"
                        + "Theme: " + themeText + "\n"
                        + "Desktop mode: " + (desktopMode ? "On" : "Off") + "\n"
                        + "Main car screen: parked only, handbrake on. "
                        + "Android Auto blocks Myla while driving.\n\n"
                        + "Built by MITHAIGHAR TOUFIQ",
                new String[]{"Close", "Search Engine",
                        desktopMode ? "Mobile Mode" : "Desktop Mode",
                        "Car Setup"},
                new Runnable[]{null, () -> showSearchEngineDialog(),
                        () -> toggleDesktop(), () -> showSetup()});
    }

    private void showBrowser(Bundle savedInstanceState) {
        browserShowing = true;
        if (root != null) {           // back from Setup/History: keep everything
            setContentView(root);
            showActive();
            refreshTabBar();
            return;
        }
        boolean compact = compact();
        root = new FrameLayout(this);
        root.setBackgroundColor(bg());
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setBackgroundColor(bg());
        root.addView(main, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Top bar: MYLA logo, clock/date, three-lines menu.
        LinearLayout top = new LinearLayout(this);
        chromeTop = top;
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(18), dp(6), dp(6), dp(2));
        TextView logo = new TextView(this);
        SpannableString logoText = new SpannableString("MYLA");
        logoText.setSpan(new ForegroundColorSpan(ACCENT), 3, 4,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        logo.setText(logoText);
        logo.setTextColor(textColor());
        logo.setTextSize(compact ? 24 : 30);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        logo.setLetterSpacing(0.08f);
        logo.setFocusable(true);
        logo.setContentDescription("Myla home");
        logo.setOnClickListener(v -> { if (!tabs.isEmpty()) loadHome(current()); });
        top.addView(logo, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout clockCol = new LinearLayout(this);
        clockCol.setOrientation(LinearLayout.VERTICAL);
        clockCol.setGravity(Gravity.END);
        clockView = new TextView(this);
        clockView.setTextColor(textColor());
        clockView.setTextSize(compact ? 15 : 17);
        clockView.setTypeface(Typeface.DEFAULT_BOLD);
        clockView.setGravity(Gravity.END);
        clockCol.addView(clockView);
        dateView = new TextView(this);
        dateView.setTextColor(mutedColor());
        dateView.setTextSize(13);
        dateView.setGravity(Gravity.END);
        clockCol.addView(dateView);
        top.addView(clockCol);
        top.addView(menuButton());
        main.addView(top, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        updateClock();
        clockHandler.removeCallbacks(clockTick);
        clockHandler.postDelayed(clockTick, 20000);

        HorizontalScrollView tabScroll = new HorizontalScrollView(this);
        tabScroll.setFocusable(false);
        tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(dp(6), dp(6), dp(6), dp(2));
        tabScroll.addView(tabBar);
        tabScroll.setVisibility(View.GONE); // tabs live in the menu, no icon rows

        Button back = toolButton("<");
        back.setContentDescription("Back");
        back.setOnClickListener(v -> { if (current().canGoBack()) current().goBack(); });
        Button fwd = toolButton(">");
        fwd.setContentDescription("Forward");
        fwd.setOnClickListener(v -> { if (current().canGoForward()) current().goForward(); });
        Button reload = toolButton(compact ? "R" : "Reload");
        reload.setContentDescription("Reload");
        reload.setOnClickListener(v -> current().reload());
        Button pinBtn = toolButton("Pin");
        pinBtn.setContentDescription("Pin current page to home");
        pinBtn.setTextColor(Color.BLACK);
        pinBtn.setBackground(focusBg(ACCENT, panelFocus()));
        pinBtn.setOnClickListener(v -> pinCurrentPage());

        address = new EditText(this);
        address.setHint("Search or type address");
        address.setHintTextColor(mutedColor());
        address.setTextColor(textColor());
        address.setTextSize(18);
        address.setSingleLine(true);
        address.setBackground(focusBg(panel(), panelFocus()));
        address.setFocusable(true);
        address.setMinHeight(dp(compact ? 52 : 60));
        address.setPadding(dp(16), dp(14), dp(16), dp(14));
        address.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        address.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        address.setOnEditorActionListener((v, actionId, event) -> {
            navigate(address.getText().toString());
            return true;
        });
        address.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN) {
                navigate(address.getText().toString());
                return true;
            }
            return false;
        });

        LinearLayout bar = new LinearLayout(this);
        chromeBar = bar;
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(10), dp(4), dp(10), dp(8));
        bar.addView(back); bar.addView(fwd); bar.addView(reload);
        bar.addView(address, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        bar.addView(pinBtn);
        main.addView(bar);

        incognitoBanner = new TextView(this);
        incognitoBanner.setText("Incognito ON - history and recent sites are not saved");
        incognitoBanner.setTextColor(Color.BLACK);
        incognitoBanner.setTextSize(16);
        incognitoBanner.setTypeface(Typeface.DEFAULT_BOLD);
        incognitoBanner.setGravity(Gravity.CENTER);
        incognitoBanner.setBackgroundColor(ACCENT);
        incognitoBanner.setPadding(dp(12), dp(8), dp(12), dp(8));
        incognitoBanner.setVisibility(incognito ? View.VISIBLE : View.GONE);
        main.addView(incognitoBanner, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);

        // Content: single WebView.
        webHolder = new FrameLayout(this);
        main.addView(webHolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        floatingMenu = floatingMenuButton();
        root.addView(floatingMenu);
        FrameLayout.LayoutParams progressLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3), Gravity.TOP);
        root.addView(progress, progressLp);

        updateIncognitoUi();

        setContentView(root);
        if (tabs.isEmpty()) {
            restoreTabs(savedInstanceState);
        } else {
            showActive();
            refreshTabBar();
        }
    }

    private String desktopLabel() {
        if (compact()) return desktopMode ? "Desk: On" : "Desk: Off";
        return desktopMode ? "Desktop: On" : "Desktop: Off";
    }

    // ---------- Incognito mode ----------
    // ON: separate fresh tabs, no History/Recent recording, no tab-state
    // saving, no cache, no form/password saving. Normal tabs are kept in
    // memory and restored on exit; normal History/Pins are never wiped.
    // WebView has one shared cookie/storage profile, so isolation is not
    // perfect: on exit we clear cache, WebView history, form data, session
    // cookies and web storage. Persistent cookies are kept so normal
    // logins survive, which means a persistent cookie set in incognito
    // may also survive.
    private String incognitoLabel() {
        return incognito ? "Incognito ON" : "Incognito";
    }

    private void updateIncognitoUi() {
        if (incognitoBtn != null) {
            incognitoBtn.setText(incognitoLabel());
            incognitoBtn.setBackground(focusBg(
                    incognito ? ACCENT : panel(), panelFocus()));
            incognitoBtn.setTextColor(incognito ? Color.BLACK : textColor());
            incognitoBtn.setTextSize(15);
        }
        if (incognitoBanner != null) {
            boolean home = tabs.isEmpty() || isHomeUrl(current().getUrl());
            incognitoBanner.setVisibility(home && incognito ? View.VISIBLE : View.GONE);
        }
    }

    private List<String> captureTabUrls() {
        List<String> urls = new ArrayList<>();
        for (WebView w : tabs) {
            String u = w.getUrl();
            if (u == null || u.startsWith("data:") || u.contains("home.local")) u = HOME;
            urls.add(u);
        }
        return urls;
    }

    private void destroyAllTabs() {
        for (WebView w : tabs) {
            if (w.getParent() != null) ((ViewGroup) w.getParent()).removeView(w);
            w.destroy();
        }
        tabs.clear();
        active = 0;
    }

    private void clearIncognitoData() {
        for (WebView w : tabs) {
            w.clearCache(true);
            w.clearHistory();
            w.clearFormData();
        }
        CookieManager cm = CookieManager.getInstance();
        cm.removeSessionCookies(null);
        cm.flush();
        WebStorage.getInstance().deleteAllData();
    }

    private void toggleIncognito() {
        if (!incognito) {
            saveState(); // persist normal tabs before switching away
            savedNormalUrls = captureTabUrls();
            savedNormalActive = active;
            destroyAllTabs();
            incognito = true;
            updateIncognitoUi();
            newTab(HOME);
            Toast.makeText(this,
                    "Incognito on - history will not be saved",
                    Toast.LENGTH_LONG).show();
        } else {
            clearIncognitoData();
            destroyAllTabs();
            incognito = false;
            updateIncognitoUi();
            if (savedNormalUrls == null || savedNormalUrls.isEmpty()) {
                newTab(HOME);
            } else {
                for (String u : savedNormalUrls) addTab(u, false);
                active = Math.max(0, Math.min(savedNormalActive, tabs.size() - 1));
                showActive();
                refreshTabBar();
            }
            savedNormalUrls = null;
            saveState();
            Toast.makeText(this,
                    "Incognito off - session data cleared",
                    Toast.LENGTH_LONG).show();
        }
    }

    private String searchEngineHome() {
        if (searchEngine == ENGINE_DUCKDUCKGO) return "https://duckduckgo.com/";
        if (searchEngine == ENGINE_BING) return "https://www.bing.com/";
        return "https://www.google.com/";
    }

    private String duckSearchUrl(String query) {
        try {
            return "https://lite.duckduckgo.com/lite/?q="
                    + URLEncoder.encode(query, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "https://lite.duckduckgo.com/lite/?q=" + query;
        }
    }

    private String webSearchUrl(String query) {
        if (searchEngine == ENGINE_DUCKDUCKGO) return duckSearchUrl(query);
        String base = searchEngine == ENGINE_BING
                ? "https://www.bing.com/search?q="
                : "https://www.google.com/search?q=";
        String suffix = searchEngine == ENGINE_BING ? "" : "&udm=14&hl=en";
        try {
            return base + URLEncoder.encode(query, "UTF-8") + suffix;
        } catch (UnsupportedEncodingException e) {
            return base + query + suffix;
        }
    }

    // Google sometimes answers WebView with a blank page, a captcha, or an
    // HTTP error. Detect that and fall back so search always shows results.
    private String googleSearchQuery(String url) {
        if (url == null) return null;
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null) return null;
            if (!(host.equals("google.com") || host.contains(".google."))
                    || !path.startsWith("/search")) return null;
            String q = uri.getQueryParameter("q");
            return q == null || q.trim().isEmpty() ? null : q;
        } catch (Exception e) {
            return null;
        }
    }

    private void fallbackToDuck(WebView view, String query) {
        String marker = "google-fallback:" + query;
        if (marker.equals(view.getTag())) return; // already fell back once
        view.setTag(marker);
        Toast.makeText(this, "Google blocked, switched to DuckDuckGo",
                Toast.LENGTH_LONG).show();
        view.loadUrl(duckSearchUrl(query));
    }

    private void checkGooglePage(final WebView view, final String url) {
        final String query = googleSearchQuery(url);
        if (query == null) return;
        // Give Google's JS a moment to render, then look at what is shown.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            String now = view.getUrl();
            if (now == null || googleSearchQuery(now) == null) return;
            view.evaluateJavascript(
                    "(function(){var t=(document.body?document.body.innerText:'')||'';"
                    + "var blocked=/unusual traffic|captcha|not a robot|"
                    + "before you continue/i.test(t);"
                    + "return t.trim().length+'|'+(blocked?'blocked':'ok');})()",
                    value -> {
                        String v = value == null ? ""
                                : value.replace("\"", "");
                        int len = 0;
                        try {
                            len = Integer.parseInt(v.split("\\|")[0]);
                        } catch (Exception ignored) { }
                        if (v.contains("blocked") || len < 200) {
                            fallbackToDuck(view, query);
                        }
                    });
        }, 2500);
    }

    // Resolve typed/spoken input to a real URL that loads in WebView.
    // Known site names open directly; domains open directly;
    // everything else goes to the selected search engine
    // (Google default; changeable in Settings).
    private String resolveInput(String input) {
        String q = input == null ? "" : input.trim();
        String low = q.toLowerCase(Locale.US);
        if (low.equals("youtube") || low.equals("yt")
                || low.equals("youtube.com") || low.equals("www.youtube.com")) {
            return "https://m.youtube.com/";
        }
        if (low.startsWith("youtube ")) {
            try {
                return "https://m.youtube.com/results?search_query="
                        + URLEncoder.encode(q.substring(8).trim(), "UTF-8");
            } catch (UnsupportedEncodingException e) {
                return "https://m.youtube.com/";
            }
        }
        if (low.equals("google")) return "https://www.google.com/";
        if (low.equals("whatsapp")) return "https://web.whatsapp.com/";
        if (low.equals("instagram")) return "https://www.instagram.com/";
        if (low.equals("facebook")) return "https://m.facebook.com/";
        if (low.equals("telegram")) return "https://web.telegram.org/";
        if (low.equals("amazon")) return "https://www.amazon.in/";
        if (low.equals("flipkart")) return "https://www.flipkart.com/";
        if (q.startsWith("http://") || q.startsWith("https://")) return q;
        if (!q.contains(" ") && q.contains(".") && !q.endsWith(".")) {
            return "https://" + q;
        }
        return webSearchUrl(q);
    }

    // ---------- State save / restore (car disconnect, reopen) ----------
    private void saveState() {
        if (incognito || tabs.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (WebView w : tabs) {
            String u = w.getUrl();
            if (u == null || u.startsWith("data:") || u.contains("home.local")) u = HOME;
            if (sb.length() > 0) sb.append('\n');
            sb.append(u);
        }
        getSharedPreferences("myla", MODE_PRIVATE).edit()
                .putString("tab_urls", sb.toString())
                .putInt("active_tab", active)
                .putBoolean("desktop_mode", desktopMode)
                .apply();
    }

    private void restoreTabs(Bundle savedInstanceState) {
        String urls = null;
        int savedActive = 0;
        if (savedInstanceState != null) {
            urls = savedInstanceState.getString("tab_urls");
            savedActive = savedInstanceState.getInt("active_tab", 0);
        }
        if (urls == null || urls.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("myla", MODE_PRIVATE);
            urls = prefs.getString("tab_urls", "");
            savedActive = prefs.getInt("active_tab", 0);
        }
        if (urls == null || urls.trim().isEmpty()) {
            newTab(HOME);
            return;
        }
        for (String u : urls.split("\n")) {
            if (!u.trim().isEmpty()) addTab(u.trim(), false);
        }
        if (tabs.isEmpty()) { newTab(HOME); return; }
        active = Math.max(0, Math.min(savedActive, tabs.size() - 1));
        showActive();
        refreshTabBar();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        StringBuilder sb = new StringBuilder();
        for (WebView w : tabs) {
            String u = w.getUrl();
            if (u == null || u.startsWith("data:") || u.contains("home.local")) u = HOME;
            if (sb.length() > 0) sb.append('\n');
            sb.append(u);
        }
        outState.putString("tab_urls", incognito ? HOME : sb.toString());
        outState.putInt("active_tab", incognito ? 0 : active);
    }

    // ---------- Car Setup help ----------
    @SuppressWarnings("deprecation")
    private boolean internetConnected() {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    getSystemService(CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();
        } catch (Exception e) {
            return false;
        }
    }

    private void showSetup() {
        browserShowing = false;
        boolean leanback = getPackageManager()
                .hasSystemFeature(PackageManager.FEATURE_LEANBACK);
        int sdk = Build.VERSION.SDK_INT;
        boolean online = internetConnected();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg());
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(32), dp(28), dp(32), dp(32));

        TextView title = new TextView(this);
        title.setText("Car Setup");
        title.setTextColor(textColor());
        title.setTextSize(32);
        col.addView(title);

        TextView info = new TextView(this);
        info.setText("\nPhone Android version: " + Build.VERSION.RELEASE
                + " (API " + sdk + ")"
                + "\nInternet connected: " + (online ? "Yes" : "No")
                + "\nTV / head-unit launcher mode: " + (leanback ? "Yes" : "No")
                + "\n\nMyla Browser is for the MAIN car screen through "
                + "Android Auto."
                + "\n\nParked rule: on the main screen, Myla works ONLY "
                + "when the car is parked with the handbrake on. Android "
                + "Auto blocks it while driving. There is no driving mode."
                + (online ? "" : "\n\nNo internet found: connect the phone "
                        + "to mobile data or Wi-Fi, then open Myla Browser "
                        + "again. Videos need internet.")
                + "\n\nSetup steps (one time):"
                + "\n1. Install Myla Browser on an Android 15+ phone. "
                + "If asked, allow installing unknown apps."
                + "\n2. Open Android Auto settings on the phone, tap "
                + "Version 10 times to enable developer settings."
                + "\n3. In Android Auto developer settings, turn ON "
                + "Unknown sources."
                + "\n4. Park the car, handbrake on, connect the phone, "
                + "and open Myla Browser from the car screen app list."
                + "\n\nYouTube login: videos play without signing in. "
                + "Signing in to Google/YouTube inside this browser may "
                + "work, and cookies are saved, but Google sometimes "
                + "blocks sign-in inside embedded browsers. If that "
                + "happens, keep watching without login."
                + "\n\nSafety: never use Myla on the main screen while "
                + "driving. Park first, handbrake on, then browse.\n");
        info.setTextColor(mutedColor());
        info.setTextSize(19);
        col.addView(info);

        Button backBtn = bigButton("Back to browser");
        backBtn.setOnClickListener(v -> showBrowser(null));
        col.addView(backBtn);
        backBtn.requestFocus();

        TextView credit = new TextView(this);
        credit.setText("\nMyla Browser v2.1\nBuilt by MITHAIGHAR TOUFIQ");
        credit.setTextColor(mutedColor());
        credit.setTextSize(14);
        col.addView(credit);

        scroll.addView(col);
        setContentView(scroll);
    }


    // ---------- History + Recent Sites (generic browser history) ----------
    // Records only sites the user actually opens. Nothing is pre-seeded.
    private static class HistoryEntry {
        long time; String url; String title;
        HistoryEntry(long t, String u, String ti) { time = t; url = u; title = ti; }
    }

    private List<HistoryEntry> loadHistory() {
        List<HistoryEntry> out = new ArrayList<>();
        String raw = getSharedPreferences("myla", MODE_PRIVATE)
                .getString("history", "");
        if (raw == null || raw.isEmpty()) return out;
        for (String line : raw.split("\n")) {
            String[] parts = line.split("\t", 3);
            if (parts.length < 2) continue;
            try {
                out.add(new HistoryEntry(Long.parseLong(parts[0]), parts[1],
                        parts.length > 2 ? parts[2] : ""));
            } catch (NumberFormatException ignored) { }
        }
        return out;
    }

    private void recordHistory(String url, String title) {
        if (incognito) return;
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return;
        if (url.contains("home.local")) return;
        String cleanTitle = title == null ? "" : title.replace('\t', ' ').replace('\n', ' ').trim();
        List<HistoryEntry> entries = loadHistory();
        // Dedupe by URL, latest first.
        List<HistoryEntry> kept = new ArrayList<>();
        for (HistoryEntry e : entries) if (!e.url.equals(url)) kept.add(e);
        kept.add(0, new HistoryEntry(System.currentTimeMillis(), url, cleanTitle));
        while (kept.size() > HISTORY_CAP) kept.remove(kept.size() - 1);
        StringBuilder sb = new StringBuilder();
        for (HistoryEntry e : kept) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(e.time).append('\t').append(e.url).append('\t').append(e.title);
        }
        getSharedPreferences("myla", MODE_PRIVATE).edit()
                .putString("history", sb.toString()).apply();
    }

    private void clearHistory() {
        getSharedPreferences("myla", MODE_PRIVATE).edit().remove("history").apply();
    }

    private String hostOf(String url) {
        try {
            String h = Uri.parse(url).getHost();
            return h == null ? url : h;
        } catch (Exception e) { return url; }
    }

    private String esc(String t) {
        if (t == null) return "";
        return t.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("'", "&#39;")
                .replace("\"", "&quot;");
    }

    private String recentSitesHtml() {
        if (incognito) {
            return "<h2>Recent Sites</h2>"
                    + "<div style='color:%MUTED%;font-size:17px'>"
                    + "Hidden in Incognito. Sites you open now are not saved.</div>";
        }
        List<HistoryEntry> entries = loadHistory();
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>Recent Sites</h2>");
        Set<String> seenHosts = new LinkedHashSet<>();
        int shown = 0;
        for (HistoryEntry e : entries) {
            String host = hostOf(e.url);
            if (!seenHosts.add(host)) continue;
            String name = e.title.isEmpty() ? host : e.title;
            if (name.length() > 42) name = name.substring(0, 42) + "...";
            sb.append("<a class='link recent-link' data-url='").append(esc(e.url))
              .append("' data-title='").append(esc(name)).append("' href='")
              .append(esc(e.url)).append("'>")
              .append(esc(name)).append(" <span style='opacity:.65'>")
              .append(esc(host)).append("</span></a>");
            if (++shown >= 6) break;
        }
        if (shown == 0) {
            sb.append("<div style='color:%MUTED%;font-size:17px'>")
              .append("No recent sites yet. Sites you open will appear here.</div>");
        } else {
            sb.append("<a class='link' href='").append(HISTORY_URL)
              .append("'>Full History</a>");
        }
        return sb.toString();
    }


    // ---------- Pinned Sites (user bookmarks, Chrome-like) ----------
    // Fully user-controlled: nothing is pre-seeded. The user pins sites
    // from the toolbar Pin button, by long-pressing History/Recent items,
    // or with the manual Add Pin dialog on home.
    private static class PinEntry {
        String name; String url;
        PinEntry(String n, String u) { name = n; url = u; }
    }

    private List<PinEntry> loadPinned() {
        List<PinEntry> out = new ArrayList<>();
        String raw = getSharedPreferences("myla", MODE_PRIVATE)
                .getString("pinned_sites", "");
        if (raw == null || raw.isEmpty()) return out;
        for (String line : raw.split("\n")) {
            String[] parts = line.split("\t", 2);
            if (parts.length < 2 || parts[1].isEmpty()) continue;
            out.add(new PinEntry(parts[0], parts[1]));
        }
        return out;
    }

    private void savePinned(List<PinEntry> pins) {
        StringBuilder sb = new StringBuilder();
        for (PinEntry e : pins) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(e.name).append('\t').append(e.url);
        }
        getSharedPreferences("myla", MODE_PRIVATE).edit()
                .putString("pinned_sites", sb.toString()).apply();
    }

    private String normalizeUrl(String input) {
        if (input == null) return null;
        String q = input.trim();
        if (q.isEmpty() || q.contains(" ")) return null;
        if (q.startsWith("http://") || q.startsWith("https://")) return q;
        if (!q.contains(".") || q.endsWith(".")) return null;
        return "https://" + q;
    }

    private void pinSite(String name, String url) {
        String cleanUrl = normalizeUrl(url);
        if (cleanUrl == null) {
            Toast.makeText(this, "Open a site first, then tap Pin",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String cleanName = name == null ? "" : name.replace('\t', ' ')
                .replace('\n', ' ').trim();
        if (cleanName.isEmpty()) cleanName = hostOf(cleanUrl);
        List<PinEntry> pins = loadPinned();
        for (PinEntry e : pins) {
            if (e.url.equals(cleanUrl)) {
                Toast.makeText(this, "Already pinned: " + e.name,
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }
        pins.add(new PinEntry(cleanName, cleanUrl));
        while (pins.size() > PINNED_CAP) pins.remove(0);
        savePinned(pins);
        Toast.makeText(this, "Pinned: " + cleanName, Toast.LENGTH_SHORT).show();
        refreshHomeIfShowing();
    }

    private void pinCurrentPage() {
        if (tabs.isEmpty()) return;
        String url = current().getUrl();
        if (url == null || url.contains("home.local") || HOME.equals(url)
                || url.startsWith("data:")) {
            Toast.makeText(this, "Open a site first, then tap Pin",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        pinSite(current().getTitle(), url);
    }

    private void unpinSite(final String url) {
        PinEntry found = null;
        for (PinEntry e : loadPinned()) if (e.url.equals(url)) found = e;
        if (found == null) return;
        final PinEntry target = found;
        showDarkMessage("Remove pin?",
                target.name + "\n" + hostOf(target.url),
                new String[]{"Cancel", "Remove"},
                new Runnable[]{null, () -> {
                    List<PinEntry> pins = loadPinned();
                    List<PinEntry> kept = new ArrayList<>();
                    for (PinEntry e : pins) if (!e.url.equals(target.url)) kept.add(e);
                    savePinned(kept);
                    Toast.makeText(this, "Pin removed: " + target.name,
                            Toast.LENGTH_SHORT).show();
                    refreshHomeIfShowing();
                }});
    }

    private void showAddPinDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(0, dp(4), 0, dp(4));
        final EditText nameInput = new EditText(this);
        nameInput.setHint("Name (optional)");
        styleDarkInput(nameInput);
        form.addView(nameInput);
        final EditText urlInput = new EditText(this);
        urlInput.setHint("Website address, e.g. example.com");
        styleDarkInput(urlInput);
        LinearLayout.LayoutParams urlLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        urlLp.topMargin = dp(12);
        urlInput.setLayoutParams(urlLp);
        urlInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_URI);
        form.addView(urlInput);
        darkDialog("Add Pin", form,
                new String[]{"Cancel", "Pin"},
                new Runnable[]{null, () -> {
                    String url = normalizeUrl(urlInput.getText().toString());
                    if (url == null) {
                        Toast.makeText(this, "Type a valid website address",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    pinSite(nameInput.getText().toString(), url);
                }});
    }

    private void refreshHomeIfShowing() {
        if (!tabs.isEmpty()) {
            String u = current().getUrl();
            if (u != null && u.contains("home.local")) loadHome(current());
        }
    }

    private String pinnedSitesHtml() {
        List<PinEntry> pins = loadPinned();
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>Pinned Sites</h2>");
        if (pins.isEmpty()) {
            sb.append("<div style='color:%MUTED%;font-size:17px;flex:1 1 100%'>")
              .append("No pinned sites yet. Open a site and tap Pin, or use Menu, + Add Pin.</div>");
        } else {
            for (PinEntry e : pins) {
                String name = e.name.length() > 42
                        ? e.name.substring(0, 42) + "..." : e.name;
                sb.append("<a class='link pin-tile' data-url='").append(esc(e.url))
                  .append("' href='").append(esc(e.url)).append("'>")
                  .append(esc(name)).append(" <span style='opacity:.65'>")
                  .append(esc(hostOf(e.url))).append("</span></a>");
            }
            sb.append("<div style='color:%MUTED%;font-size:15px;flex:1 1 100%'>")
              .append("Long-press a pinned site to remove it.</div>");
        }
        return sb.toString();
    }

    private void showHistory() {
        browserShowing = false;
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg());
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(28), dp(24), dp(28), dp(28));

        TextView title = new TextView(this);
        title.setText("History");
        title.setTextColor(textColor());
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Recent used sites, latest first. Tap to open, long-press to pin.");
        sub.setTextColor(mutedColor());
        sub.setTextSize(17);
        sub.setPadding(0, dp(6), 0, dp(16));
        col.addView(sub);

        List<HistoryEntry> entries = loadHistory();
        if (entries.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No history yet. Sites you open will appear here.");
            empty.setTextColor(mutedColor());
            empty.setTextSize(19);
            empty.setPadding(0, dp(10), 0, dp(20));
            col.addView(empty);
        } else {
            SimpleDateFormat fmt = new SimpleDateFormat("dd MMM, h:mm a", Locale.US);
            for (HistoryEntry e : entries) {
                final String url = e.url;
                Button b = new Button(this);
                String name = e.title.isEmpty() ? hostOf(e.url) : e.title;
                b.setText(name + "\n" + hostOf(e.url) + "  -  " + fmt.format(new Date(e.time)));
                b.setTextColor(textColor());
                b.setTextSize(17);
                b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                b.setBackground(focusBg(panel(), panelFocus()));
                b.setFocusable(true);
                b.setMinHeight(dp(72));
                b.setPadding(dp(18), dp(12), dp(18), dp(12));
                final String histTitle = e.title;
                b.setOnClickListener(v -> {
                    showBrowser(null);
                    if (!tabs.isEmpty()) current().loadUrl(url);
                });
                b.setOnLongClickListener(v -> {
                    pinSite(histTitle, url);
                    return true;
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 0, 0, dp(10));
                col.addView(b, lp);
            }
        }

        Button clear = bigButton("Clear History");
        clear.setOnClickListener(v -> {
            clearHistory();
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
            showHistory();
        });
        col.addView(clear);

        Button backBtn = toolButton("Back to browser");
        backBtn.setMinHeight(dp(64));
        backBtn.setOnClickListener(v -> showBrowser(null));
        col.addView(backBtn);

        TextView credit = new TextView(this);
        credit.setText("\nBuilt by MITHAIGHAR TOUFIQ");
        credit.setTextColor(mutedColor());
        credit.setTextSize(14);
        col.addView(credit);

        scroll.addView(col);
        setContentView(scroll);
    }


    private void updateClock() {
        if (clockView == null) return;
        Date now = new Date();
        clockView.setText(new SimpleDateFormat("h:mm a", Locale.US).format(now));
        if (dateView != null) {
            dateView.setText(new SimpleDateFormat("EEE, d MMM yyyy", Locale.US).format(now));
        }
    }

    // ---------- Theme: Auto (day light, night dark) / Dark / Light ----------
    private void cycleTheme() {
        themeMode = themeMode == THEME_AUTO ? THEME_DARK
                : themeMode == THEME_DARK ? THEME_LIGHT : THEME_AUTO;
        applyThemeMode();
        getSharedPreferences("myla", MODE_PRIVATE).edit()
                .putInt("theme_mode", themeMode).apply();
        root = null;
        showBrowser(null);
        refreshHomeIfShowing();
        Toast.makeText(this, themeLabel()
                        + (themeMode == THEME_AUTO ? " - day light, night dark" : ""),
                Toast.LENGTH_SHORT).show();
    }

    // ---------- Night Brightness ----------
    private void applyBrightness() {
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = nightBrightness >= 0.99f ? -1f
                : Math.max(0.05f, Math.min(1f, nightBrightness));
        getWindow().setAttributes(lp);
    }

    private void showNightDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(0, dp(4), 0, dp(4));
        final TextView label = new TextView(this);
        label.setText("Brightness: " + Math.round(nightBrightness * 100) + "%");
        label.setTextColor(Color.WHITE);
        label.setTextSize(18);
        form.addView(label);
        SeekBar seek = new SeekBar(this);
        seek.setMax(95);
        seek.setProgress(Math.max(0, Math.round(nightBrightness * 100) - 5));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                nightBrightness = (progress + 5) / 100f;
                label.setText("Brightness: " + (progress + 5) + "%");
                applyBrightness();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) {
                getSharedPreferences("myla", MODE_PRIVATE).edit()
                        .putFloat("night_brightness", nightBrightness).apply();
            }
        });
        form.addView(seek);
        darkDialog("Night Brightness", form,
                new String[]{"Reset", "Done"},
                new Runnable[]{() -> {
                    nightBrightness = 1f;
                    applyBrightness();
                    getSharedPreferences("myla", MODE_PRIVATE).edit()
                            .putFloat("night_brightness", 1f).apply();
                    Toast.makeText(this, "Brightness normal", Toast.LENGTH_SHORT).show();
                }, () -> getSharedPreferences("myla", MODE_PRIVATE).edit()
                        .putFloat("night_brightness", nightBrightness).apply()});
    }

    // ---------- Voice Search (system speech service, no mic permission) ----------
    private void startVoiceSearch() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Search Myla");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault().toString());
        if (intent.resolveActivity(getPackageManager()) == null) {
            Toast.makeText(this, "Voice search is not available on this screen",
                    Toast.LENGTH_LONG).show();
            return;
        }
        try {
            startActivityForResult(intent, REQ_VOICE);
        } catch (Exception e) {
            Toast.makeText(this, "Voice search could not start",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_VOICE) return;
        if (resultCode != RESULT_OK || data == null) {
            Toast.makeText(this, "Voice search cancelled", Toast.LENGTH_SHORT).show();
            return;
        }
        ArrayList<String> results =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results == null || results.isEmpty() || results.get(0).trim().isEmpty()) {
            Toast.makeText(this, "Could not hear that, try again",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String query = results.get(0).trim();
        if (tabs.isEmpty()) return;
        if (address != null) address.setText(query);
        navigate(query);
    }

    private void showTranslateDialog() {
        if (tabs.isEmpty()) return;
        final String url = current().getUrl();
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))
                || url.contains("home.local")) {
            Toast.makeText(this, "Open a website first, then tap Translate",
                    Toast.LENGTH_LONG).show();
            return;
        }
        final String[] names = {"Hindi", "Telugu", "English", "Urdu", "Malayalam"};
        final String[] codes = {"hi", "te", "en", "ur", "ml"};
        showDarkItems("Translate page to", names, which -> {
                    String translated = translateUrl(url, codes[which]);
                    if (translated == null) {
                        Toast.makeText(this, "This page cannot be translated",
                                Toast.LENGTH_LONG).show();
                    } else {
                        current().loadUrl(translated);
                        Toast.makeText(this, "Translating to " + names[which]
                                + " - some sites may not translate",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String translateUrl(String url, String lang) {
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (host == null) return null;
            if (host.endsWith(".translate.goog")) {
                // Already translated: just switch the target language.
                return url.replaceAll("([?&]_x_tr_tl=)[^&]*", "$1" + lang);
            }
            String proxyHost = host.replace('.', '-') + ".translate.goog";
            Uri.Builder b = new Uri.Builder()
                    .scheme("https")
                    .authority(proxyHost)
                    .encodedPath(uri.getEncodedPath() == null
                            || uri.getEncodedPath().isEmpty()
                            ? "/" : uri.getEncodedPath());
            String query = uri.getEncodedQuery();
            StringBuilder q = new StringBuilder();
            if (query != null && !query.isEmpty()) q.append(query).append('&');
            q.append("_x_tr_sl=auto&_x_tr_tl=").append(lang).append("&_x_tr_hl=en");
            b.encodedQuery(q.toString());
            if (uri.getEncodedFragment() != null) {
                b.encodedFragment(uri.getEncodedFragment());
            }
            return b.build().toString();
        } catch (Exception e) {
            return null;
        }
    }

    // ---------- Tabs / WebView ----------
    private WebView current() {
        return tabs.get(active);
    }

    private WebView makeWebView() {
        WebView w = new WebView(this);
        w.setFocusable(true);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setSupportZoom(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        if (incognito) {
            s.setCacheMode(WebSettings.LOAD_NO_CACHE);
            s.setSaveFormData(false);
            //noinspection deprecation
            s.setSavePassword(false);
        } else {
            s.setCacheMode(WebSettings.LOAD_DEFAULT);
            s.setSaveFormData(true);
        }
        // Login popups (Google sign-in) open as a new tab instead of failing.
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        // Strip any "; wv" WebView marker, then use the clean Chrome UA.
        mobileUa = MOBILE_UA.replace("; wv", "");
        s.setUserAgentString(desktopMode ? DESKTOP_UA : mobileUa);
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);

        w.setWebViewClient(new WebViewClient() {
            // Old Android (below API 24) calls this String version.
            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                return handleUrl(req.getUrl().toString());
            }

            private boolean handleUrl(String url) {
                if (SETUP_URL.equals(url)) {
                    showSetup();
                    return true;
                }
                if (HISTORY_URL.equals(url)) {
                    showHistory();
                    return true;
                }
                if (ADD_PIN_URL.equals(url)) {
                    showAddPinDialog();
                    return true;
                }
                if (url.startsWith("myla://search")) {
                    String q = Uri.parse(url).getQueryParameter("q");
                    if (q != null && !q.trim().isEmpty()) navigate(q);
                    return true;
                }
                if ("myla://voice".equals(url)) {
                    startVoiceSearch();
                    return true;
                }
                if (url.startsWith("myla://pin?")) {
                    Uri u = Uri.parse(url);
                    pinSite(u.getQueryParameter("t"), u.getQueryParameter("u"));
                    return true;
                }
                if (url.startsWith("myla://unpin?")) {
                    unpinSite(Uri.parse(url).getQueryParameter("u"));
                    return true;
                }
                if (url.startsWith("http://") || url.startsWith("https://")) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this,
                            "Cannot open this link type", Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url,
                                      android.graphics.Bitmap favicon) {
                if (!tabs.isEmpty() && view == current()) {
                    syncAddress(url);
                    if (progress != null) {
                        progress.setProgress(15);
                        progress.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest req,
                                        android.webkit.WebResourceError error) {
                if (req != null && req.isForMainFrame()) {
                    String gq = googleSearchQuery(req.getUrl().toString());
                    if (gq != null) { fallbackToDuck(view, gq); return; }
                    if (progress != null) progress.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this,
                            "Page could not load. Check internet and try again.",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest req,
                                            WebResourceResponse resp) {
                if (req != null && req.isForMainFrame()
                        && resp != null && resp.getStatusCode() >= 400) {
                    String gq = googleSearchQuery(req.getUrl().toString());
                    if (gq != null) fallbackToDuck(view, gq);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                checkGooglePage(view, url);
                if (progress != null) progress.setVisibility(View.GONE);
                recordHistory(url, view.getTitle());
                if (!tabs.isEmpty() && view == current()) {
                    syncAddress(url);
                }
                // Persist cookies so a YouTube/Google login survives reopen.
                // Never flush in incognito.
                if (!incognito) CookieManager.getInstance().flush();
                refreshTabBar();
                saveState();
            }
        });
        w.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int p) {
                if (tabs.isEmpty() || view != current() || progress == null) return;
                progress.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
                progress.setProgress(p);
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                refreshTabBar();
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog,
                                          boolean isUserGesture, Message resultMsg) {
                WebView popup = makeWebView();
                tabs.add(popup);
                active = tabs.size() - 1;
                showActive();
                refreshTabBar();
                WebView.WebViewTransport transport =
                        (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(popup);
                resultMsg.sendToTarget();
                return true;
            }

            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                customView = view;
                customCallback = callback;
                FrameLayout decor = (FrameLayout) getWindow().getDecorView();
                decor.addView(customView, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN
                        | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                // Video fullscreen goes landscape, like a video app.
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            }

            @Override
            public void onHideCustomView() {
                exitFullscreen();
            }
        });
        w.setDownloadListener((url, ua, disposition, mime, length) ->
                Toast.makeText(MainActivity.this,
                        "This file cannot be opened in Myla",
                        Toast.LENGTH_LONG).show());
        return w;
    }

    private void exitFullscreen() {
        if (customView == null) return;
        FrameLayout decor = (FrameLayout) getWindow().getDecorView();
        decor.removeView(customView);
        customView = null;
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (customCallback != null) {
            customCallback.onCustomViewHidden();
            customCallback = null;
        }
    }

    private void addTab(String url, boolean activate) {
        WebView w = makeWebView();
        tabs.add(w);
        if (HOME.equals(url)) loadHome(w); else w.loadUrl(url);
        if (activate) {
            active = tabs.size() - 1;
            showActive();
            refreshTabBar();
            saveState();
        }
    }

    private void newTab(String url) {
        addTab(url, true);
    }

    private void showActive() {
        if (webHolder == null || tabs.isEmpty()) return;
        webHolder.removeAllViews();
        WebView w = current();
        if (w.getParent() != null) ((ViewGroup) w.getParent()).removeView(w);
        webHolder.addView(w, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        syncAddress(w.getUrl());
    }

    private void closeTab(int index) {
        if (tabs.size() <= 1) {
            loadHome(current());
            saveState();
            return;
        }
        WebView w = tabs.remove(index);
        w.destroy();
        if (active >= tabs.size()) active = tabs.size() - 1;
        else if (index < active) active--;
        showActive();
        refreshTabBar();
        saveState();
    }

    private void refreshTabBar() {
        if (tabBar == null) return;
        tabBar.removeAllViews();
        for (int i = 0; i < tabs.size(); i++) {
            final int idx = i;
            String title = tabs.get(i).getTitle();
            if (title == null || title.trim().isEmpty()) title = "New tab";
            if (title.length() > 22) title = title.substring(0, 22) + "...";
            LinearLayout chip = new LinearLayout(this);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setBackground(focusBg(i == active ? ACCENT : panel(), panelFocus()));
            chip.setPadding(dp(4), dp(2), dp(4), dp(2));

            Button label = new Button(this);
            label.setText(title);
            label.setTextSize(15);
            label.setTextColor(i == active ? Color.BLACK : textColor());
            label.setBackgroundColor(Color.TRANSPARENT);
            label.setFocusable(true);
            label.setMinHeight(dp(52));
            label.setOnClickListener(v -> {
                active = idx;
                showActive();
                refreshTabBar();
                saveState();
            });
            Button close = new Button(this);
            close.setText("X");
            close.setTextSize(15);
            close.setTextColor(i == active ? Color.BLACK : mutedColor());
            close.setBackgroundColor(Color.TRANSPARENT);
            close.setFocusable(true);
            close.setContentDescription("Close tab");
            close.setMinWidth(dp(48));
            close.setMinHeight(dp(52));
            close.setOnClickListener(v -> closeTab(idx));
            chip.addView(label);
            chip.addView(close);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), 0, dp(4), 0);
            tabBar.addView(chip, lp);
        }
        Button add = toolButton("+ Tab");
        add.setOnClickListener(v -> newTab(HOME));
        tabBar.addView(add);
    }

    private void syncAddress(String url) {
        updateChromeVisibility(url);
        if (address == null) return;
        if (isHomeUrl(url)) {
            address.setText("");
        } else {
            address.setText(url);
        }
    }

    private void navigate(String input) {
        String q = input == null ? "" : input.trim();
        if (q.isEmpty() || tabs.isEmpty()) return;
        address.setHint("Search or type address");
        String url = resolveInput(q);
        showActive();
        syncAddress(url);
        if (progress != null) {
            progress.setProgress(10);
            progress.setVisibility(View.VISIBLE);
        }
        current().loadUrl(url);
        address.clearFocus();
    }

    private void toggleDesktop() {
        desktopMode = !desktopMode;
        if (desktopBtn != null) desktopBtn.setText(desktopLabel());
        for (WebView w : tabs) {
            w.getSettings().setUserAgentString(desktopMode ? DESKTOP_UA : mobileUa);
            w.getSettings().setLoadWithOverviewMode(true);
        }
        current().reload();
        saveState();
        Toast.makeText(this, desktopMode ? "Desktop mode on" : "Mobile mode on",
                Toast.LENGTH_SHORT).show();
    }

    private void loadHome(WebView w) {
        // Home: Welcome Boss, search + Voice, Browser card only,
        // Pinned Sites, Recent Sites. Words search the web.
        String cBg = lightMode ? "#F4F8F6" : "#050807";
        String cPanel = lightMode ? "#FFFFFF" : "#0E241A";
        String cText = lightMode ? "#0B1F16" : "#EAFFF5";
        String cMuted = lightMode ? "#4A6B5C" : "#8FB8A6";
        String cBorder = lightMode ? "#CBE3D6" : "#173D2C";
        String html = "<!DOCTYPE html><html><head><meta charset='utf-8'>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1'>"
                + "<style>"
                + "*{box-sizing:border-box}"
                + "body{background:" + cBg + ";color:" + cText + ";"
                + "font-family:sans-serif;margin:0;padding:4vw}"
                + "h1{font-size:clamp(28px,5vw,44px);margin:0}"
                + "h1 span{color:#0E9F6E}"
                + ".sub{color:" + cMuted + ";font-size:16px;margin:4px 0 0}"
                + "form{display:flex;gap:10px;margin:24px 0 18px}"
                + "input{flex:1;min-width:0;background:" + cPanel + ";color:" + cText + ";"
                + "border:2px solid " + cBorder + ";border-radius:999px;"
                + "padding:18px 24px;font-size:21px;outline:none}"
                + "input:focus{border-color:#2EE6A8}"
                + "button{background:#2EE6A8;color:#04110D;border:0;border-radius:999px;"
                + "padding:18px 30px;font-size:20px;font-weight:bold}"
                + "button:focus,button:active{background:#F5C542;outline:none}"
                + ".voice{display:inline-flex;align-items:center;background:" + cPanel + ";"
                + "color:" + cText + ";text-decoration:none;border:2px solid " + cBorder + ";"
                + "border-radius:999px;padding:18px 26px;font-size:20px;font-weight:bold}"
                + ".voice:focus,.voice:active{border-color:#2EE6A8}"
                + ".grid{display:flex;flex-wrap:wrap;gap:16px;margin-top:8px}"
                + ".tile{color:#EAFFF5;text-decoration:none;border-radius:22px;"
                + "padding:28px 26px;flex:1 1 100%;min-height:0;"
                + "border:2px solid " + cBorder + ";outline:none;display:block}"
                + ".tile.web{background:linear-gradient(160deg,#0B2E20,#04120C)}"
                + ".tile:active,.tile:focus{border-color:#2EE6A8}"
                + "border-radius:50%;position:relative;margin-bottom:18px}"
                + "width:32px;height:32px;border:3px solid #06281D;border-radius:50%}"
                + ".t{display:block;font-size:34px;font-weight:bold}"
                + ".d{display:block;color:#B9D8C9;font-size:18px;margin-top:6px}"
                + "h2{font-size:21px;color:" + cMuted + ";margin:34px 0 12px;flex:1 1 100%}"
                + ".links{display:flex;flex-wrap:wrap;gap:10px}"
                + ".link{background:" + cPanel + ";color:" + cMuted + ";text-decoration:none;"
                + "font-size:17px;padding:13px 20px;border-radius:999px;"
                + "border:1px solid " + cBorder + ";outline:none}"
                + ".link:active,.link:focus{background:#2EE6A8;color:#04110D}"
                + ".credit{color:" + cMuted + ";margin-top:36px;font-size:15px;"
                + "letter-spacing:1px}"
                + ".pin-tile{background:" + cPanel + ";color:" + cText + ";"
                + "min-height:0;padding:24px 22px;flex:1 1 220px}"
                + ".pin-tile .t{font-size:22px}"
                + ".pin-tile .d{color:" + cMuted + ";font-size:15px}"
                + "border-radius:50%;position:relative;margin-bottom:14px}"
                + "width:14px;height:14px;border:3px solid #06281D;border-radius:50%}"
                + ".pin-tile,.recent-link{-webkit-touch-callout:none;"
                + "-webkit-user-select:none;user-select:none}"
                + "html,body{overflow-y:auto;-webkit-overflow-scrolling:touch}"
                + "body{max-width:860px;margin:0 auto;width:100%}"
                + "@media(max-width:640px){body{padding:16px}"
                + "h1{font-size:30px}.sub{font-size:14px}"
                + "form{flex-wrap:wrap;margin:16px 0 12px}"
                + "input{flex:1 1 100%;padding:14px 18px;font-size:18px}"
                + "button,.voice{flex:1;padding:14px 10px;font-size:17px;text-align:center}"
                + ".tile{flex:1 1 100%;min-height:130px;padding:24px 20px}"
                + ".t{font-size:27px}.d{font-size:16px}h2{margin:22px 0 10px}}"
                + "@media(max-height:520px){body{padding:14px 22px}"
                + "h1{font-size:28px}.sub{font-size:14px}"
                + "form{margin:12px 0 10px}input{padding:12px 18px;font-size:18px}"
                + "button,.voice{padding:12px 20px;font-size:17px}"
                + ".tile{min-height:104px;padding:18px 20px}"
                + ".t{font-size:25px}.d{font-size:15px}"
                + "h2{margin:18px 0 8px}.credit{margin-top:20px}}"
                + "</style></head><body>"
                + "<h1>Welcome, <span>Boss</span></h1>"
                + "<div class='sub'>" + (incognito
                        ? "Incognito - history is not saved"
                        : "Car Browser - main screen, parked only") + "</div>"
                + "<form onsubmit='return mylaSearch()'>"
                + "<input id='q' type='search' "
                + "placeholder='Search the web or type website'>"
                + "<button type='submit'>Search</button>"
                + "<a class='voice' href='myla://voice'>Voice</a></form>"
                + "<div class='grid'>"
                + "<a class='tile web' href='" + searchEngineHome() + "'>"
                + "<span class='t'>Browser</span>"
                + "<span class='d'>Open any website and pin it</span></a>"
                + "</div>"
                + "<div class='links'>" + pinnedSitesHtml() + "</div>"
                + "<div class='links'>" + recentSitesHtml() + "</div>"
                + "<div class='credit'>Built by MITHAIGHAR TOUFIQ</div>"
                + "<script>"
                + "function mylaSearch(){var q=document.getElementById('q').value.trim();"
                + "if(!q)return false;"
                + "location.href='myla://search?q='+encodeURIComponent(q);"
                + "return false;}"
                + "function longPress(el,fn){var t=null,fired=false;"
                + "function start(e){fired=false;t=setTimeout(function(){fired=true;fn();},700);}"
                + "function cancel(){if(t)clearTimeout(t);}"
                + "el.addEventListener('touchstart',start,{passive:true});"
                + "el.addEventListener('touchend',cancel);"
                + "el.addEventListener('touchmove',cancel);"
                + "el.addEventListener('mousedown',start);"
                + "el.addEventListener('mouseup',cancel);"
                + "el.addEventListener('contextmenu',function(e){e.preventDefault();fn();});"
                + "el.addEventListener('click',function(e){if(fired){e.preventDefault();fired=false;}});}"
                + "var pins=document.querySelectorAll('.pin-tile');"
                + "for(var i=0;i<pins.length;i++){(function(el){"
                + "longPress(el,function(){location.href='myla://unpin?u='"
                + "+encodeURIComponent(el.getAttribute('data-url'));});})(pins[i]);}"
                + "var recs=document.querySelectorAll('.recent-link');"
                + "for(var j=0;j<recs.length;j++){(function(el){"
                + "longPress(el,function(){location.href='myla://pin?u='"
                + "+encodeURIComponent(el.getAttribute('data-url'))+'&t='"
                + "+encodeURIComponent(el.getAttribute('data-title')||'');});})(recs[j]);}"
                + "</script>"
                + "</body></html>";
        html = html.replace("%MUTED%", cMuted);
        w.loadDataWithBaseURL("https://home.local/", html, "text/html", "UTF-8", HOME);
        syncAddress(HOME);
        refreshTabBar();
    }

    @Override
    public void onBackPressed() {
        if (customView != null) {
            exitFullscreen();
        } else if (!browserShowing && root != null) {
            showBrowser(null);
        } else if (browserShowing && !tabs.isEmpty() && current().canGoBack()) {
            current().goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        saveState();
        if (!incognito) CookieManager.getInstance().flush();
        for (WebView w : tabs) w.onPause();
        if (!tabs.isEmpty()) tabs.get(0).pauseTimers();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!tabs.isEmpty()) tabs.get(0).resumeTimers();
        for (WebView w : tabs) w.onResume();
    }

    @Override
    protected void onDestroy() {
        introHandler.removeCallbacks(introFinish);
        if (incognito) clearIncognitoData();
        saveState();
        for (WebView w : tabs) w.destroy();
        tabs.clear();
        super.onDestroy();
    }
}
