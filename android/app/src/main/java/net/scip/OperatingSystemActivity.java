package net.scip;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.util.Date;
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

        TextView date = text(DateFormat.getDateInstance(DateFormat.FULL).format(new Date()),
                12, MUTED, false);
        date.setPadding(dp(4), dp(8), dp(4), dp(8));
        page.addView(date);
        page.addView(text("Welcome, Researcher", 27, Color.WHITE, true));
        TextView subtitle = text("Your secure SCP workspace is ready.", 14, MUTED, false);
        subtitle.setPadding(dp(2), dp(4), dp(2), dp(16));
        page.addView(subtitle);

        LinearLayout statusCard = vertical();
        statusCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        statusCard.setBackground(rounded(PANEL_LIGHT, dp(14)));
        statusCard.addView(text("SYSTEM STATUS", 11, GREEN, true));
        TextView statusText = text("All local apps operational", 16, Color.WHITE, true);
        statusText.setPadding(0, dp(6), 0, dp(3));
        statusCard.addView(statusText);
        statusCard.addView(text("Notes and case records stay on this device.", 12, MUTED, false));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.setMargins(0, 0, 0, dp(20));
        page.addView(statusCard, statusParams);

        TextView section = text("APPLICATIONS", 12, MUTED, true);
        section.setPadding(dp(4), 0, 0, dp(10));
        page.addView(section);
        addAppGrid(page);

        TextView footer = text("SCIPNET MOBILE  •  v1.1.0", 10, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, dp(10));
        page.addView(footer);

        scroll.addView(page);
        contentHost.addView(scroll);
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
        tile.setPadding(dp(10), dp(14), dp(10), dp(14));
        tile.setBackground(rounded(PANEL, dp(14)));
        tile.setClickable(true);
        tile.setFocusable(true);

        TextView icon = text(app[3], 18, Color.WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(rounded(Color.parseColor(app[4]), dp(16)));
        tile.addView(icon, new LinearLayout.LayoutParams(dp(54), dp(54)));

        TextView label = text(app[1], 13, Color.WHITE, true);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(10), 0, dp(2));
        tile.addView(label);
        TextView detail = text(app[2], 11, MUTED, false);
        detail.setGravity(Gravity.CENTER);
        tile.addView(detail);
        tile.setOnClickListener(v -> openApp(app[0]));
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
            default:
                showHome();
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
        addInfoCard(page, "SYSTEM", "SCIPNet Mobile Environment • Version 1.1.0");
        addInfoCard(page, "ACCOUNT", "Signed in locally as researcher@scip.net");
        addInfoCard(page, "PRIVACY", "Notes and archived SCP records are stored on this device. "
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
