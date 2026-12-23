package net.scip;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class OperatingSystemActivity extends Activity {
    private static final int BACKGROUND = Color.rgb(10, 15, 13);
    private static final int PANEL = Color.rgb(24, 33, 28);
    private static final int PANEL_LIGHT = Color.rgb(32, 45, 37);
    private static final int GREEN = Color.rgb(130, 231, 153);
    private static final int MUTED = Color.rgb(160, 181, 165);
    private static final int AMBER = Color.rgb(248, 190, 94);
    private static final Pattern SCP_ID = Pattern.compile("^\\d{1,4}(?:-[A-Za-z0-9-]+)?$");

    private FrameLayout contentHost;
    private TextView dockLabel;
    private SharedPreferences preferences;
    private String activeApp = "home";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        preferences = getSharedPreferences("scipnet", MODE_PRIVATE);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildShell();
        showHome();
    }

    private void addFeaturedGrid(LinearLayout page) {
        String[][] apps = {
                {"store", "App Store", "Google Play", "AP", "#70A8F5"},
                {"google", "Google", "Search", "G", "#69C994"},
                {"chatgpt", "ChatGPT", "AI assistant", "AI", "#75C7B4"},
                {"muse", "Muse by Meta", "Meta AI", "M", "#A88CE8"},
                {"other", "Other App", "All other apps", "•••", "#E1AB5A"}
        };
        int screenDp = (int) (getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density);
        int columns = screenDp >= 700 ? 3 : 2;
        for (int start = 0; start < apps.length; start += columns) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int column = 0; column < columns; column++) {
                int index = start + column;
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
                params.setMargins(dp(4), dp(4), dp(4), dp(4));
                if (index < apps.length) {
                    row.addView(appTile(apps[index]), params);
                } else {
                    row.addView(new View(this), params);
                }
            }
            page.addView(row);
        }
    }

    @Override
    public void onBackPressed() {
        if (!"home".equals(activeApp)) {
            showHome();
        } else {
            super.onBackPressed();
        }
    }

    private void buildShell() {
        FrameLayout screen = new FrameLayout(this);
        screen.setBackgroundColor(BACKGROUND);

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setPadding(dp(18), dp(14), dp(18), dp(12));
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int shellWidth = Math.min(screenWidth - dp(20), dp(1000));
        screen.addView(shell, new FrameLayout.LayoutParams(
                shellWidth, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(14), dp(11), dp(14), dp(11));
        topBar.setBackground(rounded(PANEL, dp(14)));

        TextView brand = text("SCIPNET", 16, GREEN, true);
        brand.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        topBar.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        TextView status = text("●  SECURE", 11, GREEN, true);
        status.setTypeface(Typeface.MONOSPACE);
        topBar.addView(status);
        shell.addView(topBar);

        contentHost = new FrameLayout(this);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        contentParams.setMargins(0, dp(12), 0, dp(12));
        shell.addView(contentHost, contentParams);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER_VERTICAL);
        dock.setPadding(dp(12), dp(7), dp(12), dp(7));
        dock.setBackground(rounded(PANEL, dp(14)));

        Button homeButton = button("⌂  HOME", GREEN);
        dock.addView(homeButton);
        dockLabel = text("MOBILE ENVIRONMENT", 11, MUTED, false);
        dockLabel.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        dock.addView(dockLabel, new LinearLayout.LayoutParams(0, -2, 1));
        shell.addView(dock);

        homeButton.setOnClickListener(v -> showHome());
        setContentView(screen);
    }

    private void showHome() {
        activeApp = "home";
        dockLabel.setText("MOBILE ENVIRONMENT");
        contentHost.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = vertical();
        page.setPadding(dp(2), dp(2), dp(2), dp(10));

        TextView date = text(DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date())
                .toUpperCase(Locale.ROOT), 11, MUTED, true);
        date.setPadding(dp(4), dp(8), dp(4), dp(10));
        page.addView(date);
        LinearLayout hero = vertical();
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));
        GradientDrawable heroBackground = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(31, 69, 48), Color.rgb(19, 34, 27)});
        heroBackground.setCornerRadius(dp(18));
        heroBackground.setStroke(dp(1), Color.rgb(67, 117, 82));
        hero.setBackground(heroBackground);
        TextView heroTag = text("SCIPNET  /  RESEARCH DIVISION", 10, GREEN, true);
        heroTag.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hero.addView(heroTag);
        TextView welcome = text("Welcome back,\nResearcher.", 28, Color.WHITE, true);
        welcome.setPadding(0, dp(12), 0, dp(6));
        hero.addView(welcome);
        hero.addView(text("Your secure workspace is ready.", 13, MUTED, false));
        LinearLayout.LayoutParams heroParams = matchWrap();
        heroParams.setMargins(0, 0, 0, dp(16));
        page.addView(hero, heroParams);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        addStatCard(stats, "5", "SCIPNET APPS");
        addStatCard(stats, "LOCAL", "PRIVATE NOTES");
        LinearLayout.LayoutParams statsParams = matchWrap();
        statsParams.setMargins(0, 0, 0, dp(19));
        page.addView(stats, statsParams);

        TextView section = text("YOUR APPS", 12, MUTED, true);
        section.setPadding(dp(4), 0, 0, dp(8));
        page.addView(section);
        addFeaturedGrid(page);

        TextView footer = text("SCIPNET MOBILE  •  v1.3.0", 10, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, dp(10));
        page.addView(footer);

        scroll.addView(page);
        contentHost.addView(scroll);
    }

    private void addStatCard(LinearLayout row, String value, String label) {
        LinearLayout card = vertical();
        card.setPadding(dp(12), dp(11), dp(12), dp(11));
        card.setBackground(rounded(PANEL, dp(12)));
        card.addView(text(value, 16, GREEN, true));
        TextView caption = text(label, 9, MUTED, true);
        caption.setPadding(0, dp(3), 0, 0);
        card.addView(caption);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
        params.setMargins(dp(4), 0, dp(4), 0);
        row.addView(card, params);
    }

    private void addAppGrid(LinearLayout page) {
        String[][] apps = {
                {"database", "SCP Database", "Search records", "DB", "#63C88A"},
                {"terminal", "Research Terminal", "Command console", ">_", "#E7AD52"},
                {"notes", "Research Notes", "Private notes", "N", "#65A8D9"},
                {"archive", "Case Archive", "Saved records", "AR", "#B18BE0"},
                {"settings", "Settings", "System details", "⚙", "#71C7C4"}
        };
        int screenDp = (int) (getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density);
        int columns = screenDp >= 700 ? 3 : 2;
        for (int start = 0; start < apps.length; start += columns) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int column = 0; column < columns; column++) {
                int index = start + column;
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
                params.setMargins(dp(4), dp(4), dp(4), dp(4));
                if (index < apps.length) {
                    row.addView(appTile(apps[index]), params);
                } else {
                    View spacer = new View(this);
                    row.addView(spacer, params);
                }
            }
            page.addView(row);
        }
    }

    private View appTile(String[] app) {
        LinearLayout tile = vertical();
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(9), dp(14), dp(9), dp(14));
        tile.setBackground(rounded(PANEL, dp(14)));
        tile.setClickable(true);
        tile.setFocusable(true);

        Drawable installedIcon = featuredIcon(app[0]);
        if (installedIcon == null) {
            TextView icon = text(app[3], 18, Color.WHITE, true);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(rounded(Color.parseColor(app[4]), dp(16)));
            tile.addView(icon, new LinearLayout.LayoutParams(dp(54), dp(54)));
        } else {
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(installedIcon);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setPadding(dp(7), dp(7), dp(7), dp(7));
            icon.setBackground(rounded(PANEL_LIGHT, dp(16)));
            tile.addView(icon, new LinearLayout.LayoutParams(dp(54), dp(54)));
        }

        TextView label = text(app[1], 13, Color.WHITE, true);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(10), 0, dp(2));
        tile.addView(label);
        TextView detail = text(app[2], 11, MUTED, false);
        detail.setGravity(Gravity.CENTER);
        tile.addView(detail);
        tile.setOnClickListener(v -> {
            switch (app[0]) {
                case "store":
                    launchFeaturedApp("store");
                    break;
                case "google":
                    launchFeaturedApp("google");
                    break;
                case "chatgpt":
                    launchFeaturedApp("chatgpt");
                    break;
                case "muse":
                    launchFeaturedApp("muse");
                    break;
                case "other":
                    showOtherApps();
                    break;
                default:
                    openApp(app[0]);
            }
        });
        return tile;
    }

    private void openApp(String app) {
        switch (app) {
            case "database":
                showDatabase();
                break;
            case "terminal":
                launchTerminal(null);
                break;
            case "notes":
                showNotes();
                break;
            case "archive":
                showArchive();
                break;
            case "settings":
                showSettings();
                break;
            case "other":
                showOtherApps();
                break;
            default:
                showHome();
        }
    }

    private void showOtherApps() {
        LinearLayout page = createAppPage("other", "Other App",
                "Your tools and apps, all in one place.");
        TextView builtInTitle = text("SCIPNET APPS", 12, MUTED, true);
        builtInTitle.setPadding(dp(4), 0, 0, dp(8));
        page.addView(builtInTitle);
        addAppGrid(page);

        TextView deviceTitle = text("ON THIS DEVICE", 12, MUTED, true);
        deviceTitle.setPadding(dp(4), dp(14), 0, dp(8));
        page.addView(deviceTitle);

        EditText search = input("Search installed apps");
        search.setSingleLine(true);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        LinearLayout.LayoutParams searchParams = matchWrap();
        searchParams.setMargins(0, 0, 0, dp(10));
        page.addView(search, searchParams);

        Set<String> featuredPackages = new HashSet<>();
        featuredPackages.add("com.android.vending");
        featuredPackages.add("com.google.android.googlequicksearchbox");
        featuredPackages.add("com.openai.chatgpt");
        List<ResolveInfo> apps = getLauncherApps();
        ResolveInfo museApp = findMuseApp(apps);
        if (museApp != null) {
            featuredPackages.add(museApp.activityInfo.packageName);
        }
        LinearLayout appList = vertical();
        page.addView(appList, matchWrap());
        renderDeviceApps(appList, apps, featuredPackages, "");
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence value, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence value, int start, int before, int count) {
                renderDeviceApps(appList, apps, featuredPackages, value.toString());
            }

            @Override
            public void afterTextChanged(Editable value) {
            }
        });
    }

    private List<ResolveInfo> getLauncherApps() {
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolved = getPackageManager().queryIntentActivities(launcherIntent, 0);
        List<ResolveInfo> apps = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ResolveInfo app : resolved) {
            if (app.activityInfo == null) {
                continue;
            }
            String packageName = app.activityInfo.packageName;
            if (seen.add(packageName)) {
                apps.add(app);
            }
        }
        Collections.sort(apps, (left, right) ->
                appLabel(left).compareToIgnoreCase(appLabel(right)));
        return apps;
    }

    private void renderDeviceApps(LinearLayout container, List<ResolveInfo> apps,
                                  Set<String> featuredPackages, String filter) {
        container.removeAllViews();
        String query = filter.trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (ResolveInfo app : apps) {
            String packageName = app.activityInfo.packageName;
            if (getPackageName().equals(packageName) || featuredPackages.contains(packageName)) {
                continue;
            }
            String label = appLabel(app);
            if (!label.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            addDeviceApp(container, app);
            shown++;
        }
        if (shown == 0) {
            TextView empty = text(query.isEmpty()
                            ? "No other launchable apps found."
                            : "No apps match “" + filter.trim() + "”.",
                    13, MUTED, false);
            empty.setPadding(dp(8), dp(12), dp(8), dp(12));
            container.addView(empty);
        }
    }

    private void addDeviceApp(LinearLayout page, ResolveInfo app) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(9), dp(12), dp(9));
        row.setBackground(rounded(PANEL, dp(11)));
        row.setClickable(true);
        row.setFocusable(true);

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.loadIcon(getPackageManager()));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

        TextView label = text(appLabel(app), 14, Color.WHITE, true);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1);
        labelParams.setMargins(dp(12), 0, 0, 0);
        row.addView(label, labelParams);
        TextView arrow = text("›", 22, MUTED, false);
        row.addView(arrow);

        LinearLayout.LayoutParams rowParams = matchWrap();
        rowParams.setMargins(0, 0, 0, dp(7));
        page.addView(row, rowParams);
        row.setOnClickListener(v -> launchDeviceApp(app.activityInfo.packageName));
    }

    private String appLabel(ResolveInfo app) {
        CharSequence label = app.loadLabel(getPackageManager());
        String value = label == null ? "" : label.toString().trim();
        if (value.isEmpty() && app.activityInfo != null) {
            return app.activityInfo.packageName;
        }
        return value;
    }

    private Drawable featuredIcon(String key) {
        String packageName;
        switch (key) {
            case "store":
                packageName = "com.android.vending";
                break;
            case "google":
                packageName = "com.google.android.googlequicksearchbox";
                break;
            case "chatgpt":
                packageName = "com.openai.chatgpt";
                break;
            case "muse":
                ResolveInfo muse = findMuseApp();
                if (muse == null) {
                    return null;
                }
                return muse.loadIcon(getPackageManager());
            default:
                return null;
        }
        try {
            return getPackageManager().getApplicationIcon(packageName);
        } catch (android.content.pm.PackageManager.NameNotFoundException error) {
            return null;
        }
    }

    private void launchFeaturedApp(String key) {
        String packageName;
        String webUrl;
        switch (key) {
            case "store":
                packageName = "com.android.vending";
                webUrl = "https://play.google.com/store";
                break;
            case "google":
                packageName = "com.google.android.googlequicksearchbox";
                webUrl = "https://www.google.com";
                break;
            case "chatgpt":
                packageName = "com.openai.chatgpt";
                webUrl = "https://chatgpt.com";
                break;
            case "muse":
                ResolveInfo muse = findMuseApp();
                if (muse != null) {
                    launchDeviceApp(muse.activityInfo.packageName);
                } else {
                    openUrl("https://play.google.com/store/search?q=Muse%20by%20Meta&c=apps");
                }
                return;
            default:
                return;
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launch != null) {
            try {
                startActivity(launch);
            } catch (android.content.ActivityNotFoundException error) {
                openUrl(webUrl);
            }
        } else {
            openUrl(webUrl);
        }
    }

    private ResolveInfo findMuseApp() {
        return findMuseApp(getLauncherApps());
    }

    private ResolveInfo findMuseApp(List<ResolveInfo> apps) {
        for (ResolveInfo app : apps) {
            String label = appLabel(app).toLowerCase(Locale.ROOT);
            if (label.contains("muse") && label.contains("meta")) {
                return app;
            }
            if (label.contains("meta ai")) {
                return app;
            }
        }
        return null;
    }

    private void launchDeviceApp(String packageName) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launch == null) {
            Toast.makeText(this, "This app cannot be opened.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(launch);
        } catch (android.content.ActivityNotFoundException error) {
            Toast.makeText(this, "This app is no longer available.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void openUrl(String address) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(address)));
        } catch (android.content.ActivityNotFoundException error) {
            Toast.makeText(this, "No browser is available to open this link.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout createAppPage(String id, String title, String subtitle) {
        activeApp = id;
        dockLabel.setText(title.toUpperCase());
        contentHost.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = vertical();
        page.setPadding(dp(2), dp(4), dp(2), dp(12));
        page.addView(text(title, 25, Color.WHITE, true));
        TextView description = text(subtitle, 13, MUTED, false);
        description.setPadding(dp(2), dp(5), dp(2), dp(16));
        page.addView(description);
        scroll.addView(page);
        contentHost.addView(scroll);
        return page;
    }

    private void showDatabase() {
        LinearLayout page = createAppPage("database", "SCP Database",
                "Look up a file by its SCP number.");
        EditText idInput = input("Example: 049");
        idInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        page.addView(idInput, matchWrap());

        Button search = button("SEARCH RECORD", GREEN);
        LinearLayout.LayoutParams buttonParams = matchWrap();
        buttonParams.setMargins(0, dp(10), 0, dp(14));
        page.addView(search, buttonParams);
        search.setOnClickListener(v -> {
            String id = idInput.getText().toString().trim();
            if (!SCP_ID.matcher(id).matches()) {
                idInput.setError("Enter a valid SCP number, such as 049");
                return;
            }
            launchTerminal("svi -n " + id);
        });

        addInfoCard(page, "TIP", "Search opens the record in Research Terminal. "
                + "Successfully loaded records are added to Case Archive.");
    }

    private void showNotes() {
        LinearLayout page = createAppPage("notes", "Research Notes",
                "Private notes are saved locally on this device.");
        EditText notes = input("Write your research notes…");
        notes.setGravity(Gravity.TOP | Gravity.START);
        notes.setSingleLine(false);
        notes.setMinLines(8);
        notes.setMaxLines(16);
        notes.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        notes.setText(preferences.getString("notes", ""));
        page.addView(notes, matchWrap());

        Button save = button("SAVE NOTES", GREEN);
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, dp(10), 0, dp(12));
        page.addView(save, params);
        TextView saved = text("Saved on this device.", 12, MUTED, false);
        page.addView(saved);
        save.setOnClickListener(v -> {
            preferences.edit().putString("notes", notes.getText().toString()).apply();
            saved.setText("Notes saved.");
            notes.clearFocus();
        });
    }

    private void showArchive() {
        LinearLayout page = createAppPage("archive", "Case Archive",
                "SCP records you have looked up on this device.");
        JSONArray records;
        try {
            records = new JSONArray(preferences.getString("records", "[]"));
        } catch (JSONException error) {
            addInfoCard(page, "ARCHIVE ERROR", "Saved records could not be read: "
                    + error.getMessage());
            return;
        }

        if (records.length() == 0) {
            addInfoCard(page, "ARCHIVE EMPTY",
                    "Look up an SCP in the Database or Research Terminal to save it here.");
            return;
        }
        for (int i = records.length() - 1; i >= 0; i--) {
            JSONObject record = records.optJSONObject(i);
            if (record == null) {
                continue;
            }
            String id = record.optString("id");
            String objectClass = record.optString("objectClass", "Unclassified");
            LinearLayout card = vertical();
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(rounded(PANEL, dp(12)));
            card.setClickable(true);
            card.setFocusable(true);
            card.addView(text("SCP-" + id, 16, AMBER, true));
            TextView detail = text("Object class: " + objectClass, 12, MUTED, false);
            detail.setPadding(0, dp(4), 0, 0);
            card.addView(detail);
            LinearLayout.LayoutParams params = matchWrap();
            params.setMargins(0, 0, 0, dp(8));
            page.addView(card, params);
            card.setOnClickListener(v -> launchTerminal("svi -n " + id));
        }
    }

    private void showSettings() {
        LinearLayout page = createAppPage("settings", "Settings",
                "SCIPNet system information.");
        addInfoCard(page, "SYSTEM", "SCIPNet Mobile Environment • Version 1.3.0");
        addInfoCard(page, "ACCOUNT", "Signed in locally as researcher@scip.net");
        addInfoCard(page, "PRIVACY", "Notes and archived SCP records are stored on this device. "
                + "SCIPNet reads launchable app names to fill Other App; it does not transmit that list. "
                + "SCP lookups connect to scp-wiki.wikidot.com.");
        addInfoCard(page, "ABOUT", "This is an OS-style app running on Android, not a replacement "
                + "for Android itself.");
    }

    private void addInfoCard(LinearLayout page, String title, String description) {
        LinearLayout card = vertical();
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(rounded(PANEL, dp(12)));
        card.addView(text(title, 11, GREEN, true));
        TextView body = text(description, 13, Color.WHITE, false);
        body.setPadding(0, dp(5), 0, 0);
        card.addView(body);
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, 0, 0, dp(10));
        page.addView(card, params);
    }

    private void launchTerminal(String command) {
        Intent intent = new Intent(this, MainActivity.class);
        if (command != null) {
            intent.putExtra("initial_command", command);
        }
        startActivity(intent);
    }

    private EditText input(String hint) {
        EditText field = new EditText(this);
        field.setTextColor(Color.WHITE);
        field.setHintTextColor(MUTED);
        field.setHint(hint);
        field.setTextSize(15);
        field.setPadding(dp(13), dp(10), dp(13), dp(10));
        field.setBackground(rounded(PANEL, dp(10)));
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        return field;
    }

    private Button button(String label, int color) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(BACKGROUND);
        button.setTextSize(12);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setAllCaps(false);
        button.setMinHeight(dp(44));
        button.setBackground(rounded(color, dp(10)));
        return button;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        if (bold) {
            text.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return text;
    }

    private LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
