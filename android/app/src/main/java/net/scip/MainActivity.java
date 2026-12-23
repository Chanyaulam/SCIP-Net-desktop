package net.scip;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.text.Html;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final int BACKGROUND = Color.rgb(13, 17, 15);
    private static final int PANEL = Color.rgb(23, 30, 26);
    private static final int GREEN = Color.rgb(112, 220, 139);
    private static final int MUTED = Color.rgb(155, 176, 160);
    private static final int AMBER = Color.rgb(247, 185, 87);
    private static final int ERROR = Color.rgb(255, 117, 117);
    private static final Pattern SCP_ID = Pattern.compile("^\\d{1,4}(?:-[A-Za-z0-9-]+)?$");

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private LinearLayout transcript;
    private ScrollView transcriptScroll;
    private EditText commandInput;
    private Button sendButton;
    private boolean viewingScp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildLayout();
        print("SCIPNet mobile terminal ready.", GREEN);
        print("Type help to see available commands.", MUTED);
        String initialCommand = getIntent().getStringExtra("initial_command");
        if (initialCommand != null && !initialCommand.trim().isEmpty()) {
            runCommand(initialCommand);
            getIntent().removeExtra("initial_command");
        }
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    private void buildLayout() {
        FrameLayout screen = new FrameLayout(this);
        screen.setBackgroundColor(BACKGROUND);

        LinearLayout app = new LinearLayout(this);
        app.setOrientation(LinearLayout.VERTICAL);
        app.setPadding(dp(20), dp(18), dp(20), dp(16));
        app.setBackgroundColor(BACKGROUND);

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int width = Math.min(screenWidth - dp(24), dp(900));
        FrameLayout.LayoutParams appParams = new FrameLayout.LayoutParams(
                width, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER);
        screen.addView(app, appParams);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(12), dp(16), dp(12));
        header.setBackground(rounded(PANEL, dp(12)));

        TextView title = new TextView(this);
        title.setText("SCIPNET");
        title.setTextColor(GREEN);
        title.setTextSize(17);
        title.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));

        TextView user = new TextView(this);
        user.setText("researcher@scip.net");
        user.setTextColor(MUTED);
        user.setTextSize(12);
        user.setTypeface(Typeface.MONOSPACE);
        header.addView(user);
        app.addView(header);

        TextView hint = new TextView(this);
        hint.setText("SECURE CONTAINMENT INFORMATION TERMINAL");
        hint.setTextColor(MUTED);
        hint.setTextSize(10);
        hint.setLetterSpacing(0.08f);
        hint.setPadding(dp(4), dp(12), dp(4), dp(10));
        app.addView(hint);

        transcriptScroll = new ScrollView(this);
        transcriptScroll.setFillViewport(true);
        transcriptScroll.setClipToPadding(false);
        transcriptScroll.setPadding(dp(16), dp(14), dp(16), dp(14));
        transcriptScroll.setBackground(rounded(PANEL, dp(12)));
        transcript = new LinearLayout(this);
        transcript.setOrientation(LinearLayout.VERTICAL);
        transcriptScroll.addView(transcript);
        app.addView(transcriptScroll, new LinearLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 0, 1));

        HorizontalScrollView actionsScroll = new HorizontalScrollView(this);
        actionsScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setPadding(0, dp(12), 0, dp(10));
        addQuickCommand(actions, "help");
        addQuickCommand(actions, "whoami");
        addQuickCommand(actions, "svi -n 049");
        actionsScroll.addView(actions);
        app.addView(actionsScroll);

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setPadding(dp(12), dp(4), dp(4), dp(4));
        inputRow.setBackground(rounded(PANEL, dp(12)));

        TextView prompt = new TextView(this);
        prompt.setText("> ");
        prompt.setTextColor(GREEN);
        prompt.setTextSize(16);
        prompt.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        inputRow.addView(prompt);

        commandInput = new EditText(this);
        commandInput.setSingleLine(true);
        commandInput.setTextColor(Color.WHITE);
        commandInput.setHintTextColor(MUTED);
        commandInput.setHint("Enter a command");
        commandInput.setTextSize(15);
        commandInput.setTypeface(Typeface.MONOSPACE);
        commandInput.setPadding(dp(6), dp(10), dp(6), dp(10));
        commandInput.setBackgroundColor(Color.TRANSPARENT);
        commandInput.setImeOptions(EditorInfo.IME_ACTION_SEND);
        inputRow.addView(commandInput, new LinearLayout.LayoutParams(0, -2, 1));

        sendButton = new Button(this);
        sendButton.setText("RUN");
        sendButton.setTextColor(BACKGROUND);
        sendButton.setTextSize(12);
        sendButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        sendButton.setAllCaps(false);
        sendButton.setBackground(rounded(GREEN, dp(9)));
        inputRow.addView(sendButton);
        app.addView(inputRow);

        sendButton.setOnClickListener(v -> submitCommand());
        commandInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND
                    || (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER)) {
                submitCommand();
                return true;
            }
            return false;
        });

        setContentView(screen);
    }

    private void addQuickCommand(LinearLayout row, String command) {
        Button button = new Button(this);
        button.setText(command);
        button.setTextColor(GREEN);
        button.setTextSize(11);
        button.setTypeface(Typeface.MONOSPACE);
        button.setAllCaps(false);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setPadding(dp(12), dp(5), dp(12), dp(5));
        button.setBackground(rounded(PANEL, dp(9)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.setMargins(0, 0, dp(8), 0);
        row.addView(button, params);
        button.setOnClickListener(v -> runCommand(command));
    }

    private void submitCommand() {
        String command = commandInput.getText().toString().trim();
        commandInput.setText("");
        if (!command.isEmpty()) {
            runCommand(command);
        }
    }

    private void runCommand(String command) {
        if (viewingScp) {
            runViewerCommand(command);
            return;
        }
        String[] parts = command.trim().split("\\s+");
        String name = parts[0].toLowerCase();
        switch (name) {
            case "help":
                print("> " + command, MUTED);
                print("help             Show available commands", GREEN);
                print("clear            Clear the terminal", GREEN);
                print("whoami           Display the current user", GREEN);
                print("svi -n <number>  Open an SCP article (example: svi -n 049)", GREEN);
                break;
            case "clear":
                transcript.removeAllViews();
                break;
            case "whoami":
                print("> " + command, MUTED);
                print("researcher", GREEN);
                break;
            case "svi":
            case "scp":
                if (parts.length == 3 && "-n".equals(parts[1])
                        && SCP_ID.matcher(parts[2]).matches()) {
                    fetchScp(parts[2]);
                } else {
                    print("> " + command, MUTED);
                    print("Usage: svi -n <number> (example: svi -n 049)", ERROR);
                }
                break;
            case "quit":
            case "exit":
                print("> " + command, MUTED);
                print("You are already at the terminal.", GREEN);
                break;
            default:
                print("> " + command, MUTED);
                print("Unknown command: " + parts[0] + " (type help)", ERROR);
        }
    }

    private void fetchScp(String id) {
        print("> svi -n " + id, MUTED);
        print("Connecting to SCP database...", AMBER);
        sendButton.setEnabled(false);
        executor.execute(() -> {
            try {
                String html = readArticle(id);
                String objectClass = extractSectionValue(html, "Object Class:");
                String procedures = extractSectionValue(html, "Special Containment Procedures:");
                if (objectClass.isEmpty() && procedures.isEmpty()) {
                    throw new IllegalStateException("Article format was not recognized.");
                }
                saveArchiveRecord(id, objectClass, procedures);
                runOnUiThread(() -> {
                    sendButton.setEnabled(true);
                    viewingScp = true;
                    print("SUBJECT NUMBER: SCP-" + id, AMBER);
                    print("OBJECT CLASS: " + (objectClass.isEmpty() ? "Unavailable" : objectClass), GREEN);
                    print("", GREEN);
                    print("SPECIAL CONTAINMENT PROCEDURES", AMBER);
                    print(procedures.isEmpty() ? "No procedure text was found." : procedures, Color.WHITE);
                    print("Type q to return to the terminal.", MUTED);
                });
            } catch (Exception error) {
                runOnUiThread(() -> {
                    sendButton.setEnabled(true);
                    print("Unable to load SCP-" + id + ": " + error.getMessage(), ERROR);
                });
            }
        });
    }

    private void saveArchiveRecord(String id, String objectClass, String procedures)
            throws JSONException {
        SharedPreferences preferences = getSharedPreferences("scipnet", MODE_PRIVATE);
        JSONArray previous = new JSONArray(preferences.getString("records", "[]"));
        JSONArray updated = new JSONArray();
        for (int i = 0; i < previous.length(); i++) {
            JSONObject record = previous.getJSONObject(i);
            if (!id.equals(record.optString("id"))) {
                updated.put(record);
            }
        }
        JSONObject record = new JSONObject();
        record.put("id", id);
        record.put("objectClass", objectClass);
        record.put("procedures", procedures);
        record.put("savedAt", System.currentTimeMillis());
        updated.put(record);
        preferences.edit().putString("records", updated.toString()).apply();
    }

    private void runViewerCommand(String command) {
        print("> " + command, MUTED);
        if ("q".equalsIgnoreCase(command) || "quit".equalsIgnoreCase(command)
                || "exit".equalsIgnoreCase(command)) {
            viewingScp = false;
            print("Returned to SCIPNet terminal.", GREEN);
        } else {
            print("Type q to return to the terminal.", ERROR);
        }
    }

    private String readArticle(String id) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(
                "https://scp-wiki.wikidot.com/scp-" + id).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(20000);
        connection.setRequestProperty("User-Agent", "SCIPNet-Android/1.0");
        try {
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IllegalStateException("Server returned HTTP " + status + ".");
            }
            try (InputStream stream = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                StringBuilder body = new StringBuilder();
                char[] buffer = new char[8192];
                int count;
                while ((count = reader.read(buffer)) != -1) {
                    body.append(buffer, 0, count);
                    if (body.length() > 5_000_000) {
                        throw new IllegalStateException("Article is too large to load.");
                    }
                }
                return body.toString();
            }
        } finally {
            connection.disconnect();
        }
    }

    private String extractSectionValue(String html, String label) {
        String pattern = "(?is)<strong[^>]*>\\s*" + Pattern.quote(label)
                + "\\s*</strong>(.*?)(?:<strong[^>]*>|<h[1-6][^>]*>|</p>)";
        Matcher matcher = Pattern.compile(pattern).matcher(html);
        if (!matcher.find()) {
            return "";
        }
        String text = Html.fromHtml(matcher.group(1)).toString();
        return text.replaceAll("\\s+", " ").trim();
    }

    private void print(String text, int color) {
        TextView line = new TextView(this);
        line.setText(text);
        line.setTextColor(color);
        line.setTextSize(14);
        line.setTypeface(Typeface.MONOSPACE);
        line.setLineSpacing(dp(2), 1.0f);
        line.setPadding(0, dp(2), 0, dp(5));
        transcript.addView(line);
        transcriptScroll.post(() -> transcriptScroll.fullScroll(ScrollView.FOCUS_DOWN));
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
