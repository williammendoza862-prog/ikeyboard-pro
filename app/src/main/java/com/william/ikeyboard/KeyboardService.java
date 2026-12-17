package com.william.ikeyboard;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

public class KeyboardService extends InputMethodService {
    private LinearLayout root;
    private static KeyboardService activeService;
    private boolean dark = false;
    private boolean caps = false;
    private boolean symbols = false;
    private boolean radians = false;
    private boolean scientificExpanded = false;
    private String expression = "";
    private double memory = 0.0;
    private final ArrayList<String> history = new ArrayList<>();

    private static final int BLUE = 0xFF3478F6;
    private static final int BLUE_DARK = 0xFF245FCC;
    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int bg() { return dark ? 0xFF111722 : 0xFFE7EBF2; }
    private int keyBg() { return dark ? 0xFF293342 : 0xFFFFFFFF; }
    private int specialBg() { return dark ? 0xFF354255 : 0xFFD4DCE8; }
    private int textColor() { return dark ? 0xFFF5F7FB : 0xFF202B3B; }
    private int mutedColor() { return dark ? 0xFFB7C2D2 : 0xFF647187; }
    private int displayBg() { return dark ? 0xFF202A38 : 0xFFFFFFFF; }

    @Override public void onCreate() {
        super.onCreate();
        activeService = this;
        SharedPreferences prefs = getSharedPreferences("ikeyboard", MODE_PRIVATE);
        dark = prefs.getBoolean("dark", false);
        radians = prefs.getBoolean("radians", false);
        memory = Double.longBitsToDouble(prefs.getLong("memory", Double.doubleToLongBits(0.0)));
        String saved = prefs.getString("history", "");
        if (!saved.isEmpty()) {
            for (String item : saved.split("\n")) {
                if (!item.trim().isEmpty() && history.size() < 30) history.add(item);
            }
        }
    }

    @Override public View onCreateInputView() {
        return buildKeyboard();
    }

    private void persist() {
        StringBuilder joined = new StringBuilder();
        for (String item : history) {
            if (joined.length() > 0) joined.append('\n');
            joined.append(item.replace('\n', ' '));
        }
        getSharedPreferences("ikeyboard", MODE_PRIVATE).edit()
                .putBoolean("dark", dark)
                .putBoolean("radians", radians)
                .putLong("memory", Double.doubleToLongBits(memory))
                .putString("history", joined.toString())
                .apply();
    }

    private GradientDrawable shape(int color, int radiusDp, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private LinearLayout newRoot() {
        if (root == null) {
            root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(dp(4), dp(2), dp(4), dp(26));
        } else {
            root.removeAllViews();
        }
        root.setBackgroundColor(bg());
        root.setClipToPadding(false);
        root.setClipChildren(false);
        return root;
    }

    private LinearLayout row(LinearLayout parent, int heightDp) {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(heightDp));
        p.setMargins(0, dp(1), 0, dp(1));
        parent.addView(line, p);
        return line;
    }

    private int keyHeight() {
        int width = getResources().getDisplayMetrics().widthPixels;
        float density = getResources().getDisplayMetrics().density;
        int widthDp = Math.round(width / density);
        if (widthDp < 360) return 23;
        if (widthDp < 420) return 24;
        return 26;
    }

    private TextView addKey(LinearLayout parent, String label, float weight,
                            int heightDp, int tone, Runnable action) {
        TextView key = new TextView(this);
        key.setText(label);
        key.setTextSize(label.length() > 5 ? 11 : (label.length() > 3 ? 13 : 17));
        key.setTypeface(Typeface.DEFAULT, tone == 2 ? Typeface.BOLD : Typeface.NORMAL);
        key.setTextColor(tone == 3 ? Color.WHITE : textColor());
        key.setGravity(Gravity.CENTER);
        key.setIncludeFontPadding(false);
        int fill = tone == 1 ? specialBg() : (tone == 3 ? BLUE : keyBg());
        key.setBackground(shape(fill, tone == 3 ? 13 : 11,
                tone == 0 && !dark ? 0xFFE3E8F0 : 0));
        key.setElevation(dp(tone == 0 ? 1.6f : 0.4f));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(heightDp), weight);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        parent.addView(key, p);
        key.setOnClickListener(v -> {
            if (action != null) action.run();
        });
        return key;
    }

    private void addToolbar(LinearLayout screen, String mode) {
        LinearLayout bar = row(screen, 23);
        addKey(bar, "☺", 0.9f, 21, 1, this::showEmoji);
        addKey(bar, "ƒx", 1.0f, 21, mode.equals("calc") ? 3 : 1, this::showCalculator);
        addKey(bar, "▦", 0.9f, 21, 1, this::showSymbols);
        addKey(bar, "🎤", 0.9f, 21, 1, this::startVoiceInput);
        addKey(bar, dark ? "☀" : "☾", 0.9f, 21, 1, () -> {
            dark = !dark;
            persist();
            redrawCurrent(mode);
        });
        addKey(bar, "⌄", 0.65f, 21, 1, () -> requestHideSelf(0));
    }

    private void redrawCurrent(String mode) {
        if ("calc".equals(mode)) showCalculator();
        else if ("emoji".equals(mode)) showEmoji();
        else if ("symbols".equals(mode)) showSymbols();
        else showKeyboard();
    }

    private void showKeyboard() { buildKeyboard(); }

    private View buildKeyboard() {
        LinearLayout screen = newRoot();
        addToolbar(screen, "keyboard");
        int h = keyHeight();
        addLetterRow(screen, "q w e r t y u i o p", h, 0);
        addLetterRow(screen, "a s d f g h j k l", h, 1);
        LinearLayout third = row(screen, h);
        addKey(third, "⇧", 1.35f, h - 4, 1, () -> {
            caps = !caps;
            showKeyboard();
        });
        for (String k : new String[]{"z", "x", "c", "v", "b", "n", "m"}) {
            String value = caps ? k.toUpperCase(Locale.ROOT) : k;
            addKey(third, value, 1, h - 4, 0, () -> commit(value));
        }
        addKey(third, "⌫", 1.35f, h - 4, 1, this::delete);

        LinearLayout bottom = row(screen, h + 1);
        addKey(bottom, "?123", 1.35f, h - 4, 1, this::showSymbols);
        addKey(bottom, "☺", 0.9f, h - 4, 1, this::showEmoji);
        addKey(bottom, ",", 0.72f, h - 4, 1, () -> commit(","));
        addKey(bottom, "Español", 4.1f, h - 4, 0, () -> commit(" "));
        addKey(bottom, ".", 0.72f, h - 4, 1, () -> commit("."));
        addKey(bottom, "↵", 1.15f, h - 4, 3, this::enter);
        return screen;
    }

    private void addLetterRow(LinearLayout screen, String letters, int height, int indent) {
        LinearLayout line = row(screen, height);
        if (indent == 1) {
            TextView spacer = new TextView(this);
            line.addView(spacer, new LinearLayout.LayoutParams(dp(12), 1));
        }
        for (String key : letters.split(" ")) {
            String shown = caps ? key.toUpperCase(Locale.ROOT) : key;
            addKey(line, shown, 1, height - 4, 0, () -> commit(shown));
        }
        if (indent == 1) {
            TextView spacer = new TextView(this);
            line.addView(spacer, new LinearLayout.LayoutParams(dp(12), 1));
        }
    }

    private void showSymbols() {
        symbols = true;
        LinearLayout screen = newRoot();
        addToolbar(screen, "symbols");
        int h = keyHeight();
        addSymbolRow(screen, "1 2 3 4 5 6 7 8 9 0", h);
        addSymbolRow(screen, "@ # $ % & - + ( ) /", h);
        LinearLayout third = row(screen, h);
        addKey(third, "=\\<", 1.15f, h - 4, 1, () -> commit("="));
        for (String k : new String[]{"*", "\"", "'", ":", ";", "!", "?"}) {
            addKey(third, k, 1, h - 4, 0, () -> commit(k));
        }
        addKey(third, "⌫", 1.25f, h - 4, 1, this::delete);
        LinearLayout bottom = row(screen, h + 1);
        addKey(bottom, "ABC", 1.35f, h - 4, 1, this::showKeyboard);
        addKey(bottom, "☺", 0.9f, h - 4, 1, this::showEmoji);
        addKey(bottom, ",", 0.72f, h - 4, 1, () -> commit(","));
        addKey(bottom, "Español", 4.1f, h - 4, 0, () -> commit(" "));
        addKey(bottom, ".", 0.72f, h - 4, 1, () -> commit("."));
        addKey(bottom, "↵", 1.15f, h - 4, 3, this::enter);

    }

    private void addSymbolRow(LinearLayout screen, String values, int height) {
        LinearLayout line = row(screen, height);
        for (String key : values.split(" ")) addKey(line, key, 1, height - 4, 0, () -> commit(key));
    }

    private void showEmoji() {
        LinearLayout screen = newRoot();
        addToolbar(screen, "emoji");
        String[] emojis = {"😀","😃","😂","🤣","😍","🥰","😘","😎","😭","🙏","👍","❤️",
                "🔥","🎉","💪","🤔","👏","💯","😉","😊","😅","🙌","👌","✨"};
        int height = keyHeight();
        for (int i = 0; i < emojis.length; i += 6) {
            LinearLayout line = row(screen, height);
            for (int j = i; j < Math.min(i + 6, emojis.length); j++) {
                String emoji = emojis[j];
                addKey(line, emoji, 1, height - 4, 0, () -> commit(emoji));
            }
        }
        LinearLayout bottom = row(screen, 29);
        addKey(bottom, "ABC", 1, 26, 1, this::showKeyboard);
        addKey(bottom, "Calculadora", 1.5f, 26, 3, this::showCalculator);
        setInputView(screen);
    }

    private void showCalculator() {
        LinearLayout screen = newRoot();
        addToolbar(screen, "calc");

        LinearLayout calcHeader = new LinearLayout(this);
        calcHeader.setOrientation(LinearLayout.VERTICAL);
        calcHeader.setPadding(dp(12), dp(5), dp(12), dp(5));
        calcHeader.setBackground(shape(displayBg(), 14, dark ? 0 : 0xFFE0E6EF));
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(-1, dp(58));
        headerParams.setMargins(dp(2), dp(2), dp(2), dp(3));
        screen.addView(calcHeader, headerParams);

        TextView expressionView = label(expression.isEmpty() ? "0" : expression, 15, mutedColor());
        expressionView.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        calcHeader.addView(expressionView, new LinearLayout.LayoutParams(-1, dp(22)));
        TextView resultView = label(format(evaluate(expression)), 22, textColor());
        resultView.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        resultView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        calcHeader.addView(resultView, new LinearLayout.LayoutParams(-1, dp(27)));

        LinearLayout memoryRow = row(screen, 29);
        addKey(memoryRow, "MC", 1, 27, 1, () -> { memory = 0; persist(); });
        addKey(memoryRow, "MR", 1, 27, 1, () -> { expression += format(memory); showCalculator(); });
        addKey(memoryRow, "M+", 1, 27, 1, () -> { double v = evaluate(expression); if (Double.isFinite(v)) memory += v; persist(); });
        addKey(memoryRow, "M−", 1, 27, 1, () -> { double v = evaluate(expression); if (Double.isFinite(v)) memory -= v; persist(); });
        addKey(memoryRow, "MS", 1, 27, 1, () -> { double v = evaluate(expression); if (Double.isFinite(v)) memory = v; persist(); });

        LinearLayout functionToggle = row(screen, 30);
        addKey(functionToggle, scientificExpanded ? "Funciones científicas  −" : "Funciones científicas  +",
                1, 28, 1, () -> { scientificExpanded = !scientificExpanded; showCalculator(); });

        if (scientificExpanded) {
            addFunctionRow(screen, new String[]{"sin(", "cos(", "tan(", "√("}, 29);
            addFunctionRow(screen, new String[]{"log(", "ln(", "π", "e"}, 29);
            addFunctionRow(screen, new String[]{"asin(", "acos(", "atan(", "^"}, 29);
            addFunctionRow(screen, new String[]{"cbrt(", "abs(", "exp(", "1/x"}, 29);
        }

        String[][] keys = {
                {"AC", "⌫", "(", ")", "÷"},
                {"7", "8", "9", "%", "×"},
                {"4", "5", "6", "^", "−"},
                {"1", "2", "3", "!", "+"},
                {"0", "00", ".", "±", "="}
        };
        for (String[] lineKeys : keys) {
            LinearLayout line = row(screen, 36);
            for (String key : lineKeys) {
                int tone = "=".equals(key) ? 3 : (isOperator(key) ? 1 : 0);
                addKey(line, key, 1, 33, tone, () -> calculatorKey(key));
            }
        }
        LinearLayout footer = row(screen, 31);
        addKey(footer, "ABC · volver al teclado", 1.5f, 29, 1, this::showKeyboard);
        addKey(footer, "Historial", 1, 29, 1, this::showHistory);
        addKey(footer, radians ? "RAD" : "DEG", 0.8f, 29, 1, () -> { radians = !radians; persist(); showCalculator(); });
        setInputView(screen);
    }

    private TextView label(String value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setGravity(Gravity.CENTER);
        text.setIncludeFontPadding(false);
        return text;
    }

    private void addFunctionRow(LinearLayout parent, String[] functions, int height) {
        LinearLayout line = row(parent, height);
        for (String function : functions) {
            addKey(line, function, 1, height - 3, 1, () -> {
                switch (function) {
                    case "π": expression += "pi"; break;
                    case "e": expression += "e"; break;
                    case "√(": expression += "sqrt("; break;
                    case "!": expression += "!"; break;
                    case "1/x": expression = "1/(" + expression + ")"; break;
                    default: expression += function;
                }
                showCalculator();
            });
        }
    }

    private boolean isOperator(String value) {
        return "AC".equals(value) || "⌫".equals(value) || "÷".equals(value) || "×".equals(value)
                || "−".equals(value) || "+".equals(value) || "=".equals(value)
                || "%".equals(value) || "^".equals(value) || "!".equals(value);
    }

    private void calculatorKey(String key) {
        if ("AC".equals(key)) expression = "";
        else if ("⌫".equals(key)) {
            if (!expression.isEmpty()) expression = expression.substring(0, expression.length() - 1);
        } else if ("DEG/RAD".equals(key)) {
            radians = !radians; persist();
        } else if ("±".equals(key)) {
            if (!expression.isEmpty()) expression = "-(" + expression + ")";
        } else if ("=".equals(key)) {
            double value = evaluate(expression);
            if (Double.isFinite(value)) {
                history.add(0, expression + " = " + format(value));
                while (history.size() > 30) history.remove(history.size() - 1);
                expression = format(value);
                persist();
            }
        } else expression += key;
        showCalculator();
    }

    private void showHistory() {
        LinearLayout screen = newRoot();
        addToolbar(screen, "history");
        TextView title = label("Historial de operaciones", 16, textColor());
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        screen.addView(title, new LinearLayout.LayoutParams(-1, dp(36)));
        ScrollView scroll = new ScrollView(this);
        screen.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        if (history.isEmpty()) {
            list.addView(label("Aquí aparecerán tus cálculos.", 13, mutedColor()));
        } else {
            for (String item : new ArrayList<>(history)) {
                TextView entry = label(item, 14, textColor());
                entry.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
                entry.setPadding(dp(10), dp(7), dp(10), dp(7));
                entry.setBackground(shape(keyBg(), 10, dark ? 0 : 0xFFE0E6EF));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(38));
                p.setMargins(dp(2), dp(2), dp(2), dp(2));
                list.addView(entry, p);
                entry.setOnClickListener(v -> {
                    int split = item.indexOf(" = ");
                    expression = split >= 0 ? item.substring(0, split) : item;
                    showCalculator();
                });
            }
        }
        LinearLayout footer = row(screen, 34);
        addKey(footer, "Volver", 1, 32, 1, this::showCalculator);
        addKey(footer, "Borrar historial", 1.5f, 32, 1, () -> {
            history.clear(); persist(); showHistory();
        });
        addKey(footer, "ABC", 1, 32, 3, this::showKeyboard);
        setInputView(screen);
    }

    public static void deliverVoiceText(String value) {
        if (activeService != null && value != null && !value.trim().isEmpty()) {
            InputConnection connection = activeService.getCurrentInputConnection();
            if (connection != null) connection.commitText(value.trim() + " ", 1);
        }
    }

    private void startVoiceInput() {
        try {
            android.content.Intent intent = new android.content.Intent(this, VoiceInputActivity.class);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception ignored) {
            android.widget.Toast.makeText(this, "No se pudo iniciar el dictado por voz", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onDestroy() {
        if (activeService == this) activeService = null;
        super.onDestroy();
    }

    private void commit(String value) {
        InputConnection connection = getCurrentInputConnection();
        if (connection != null) connection.commitText(value, 1);
        boolean wasCaps = caps;
        caps = false;
        if (wasCaps) showKeyboard();
    }

    private void delete() {
        InputConnection connection = getCurrentInputConnection();
        if (connection != null) connection.deleteSurroundingText(1, 0);
    }

    private void enter() {
        InputConnection connection = getCurrentInputConnection();
        if (connection == null) return;
        EditorInfo info = getCurrentInputEditorInfo();
        if (info != null) {
            int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
            if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                connection.performEditorAction(action);
                return;
            }
        }
        connection.commitText("\n", 1);
    }

    private double evaluate(String value) {
        if (value == null || value.trim().isEmpty()) return 0.0;
        try { return CalculatorEngine.evaluate(value, radians); }
        catch (Exception e) { return Double.NaN; }
    }

    private String format(double value) {
        if (!Double.isFinite(value)) return "—";
        if (Math.abs(value) < 1e-12) value = 0;
        if (value == Math.rint(value) && Math.abs(value) < 1e15)
            return String.format(Locale.US, "%.0f", value);
        return String.format(Locale.US, "%.10g", value);
    }
}
