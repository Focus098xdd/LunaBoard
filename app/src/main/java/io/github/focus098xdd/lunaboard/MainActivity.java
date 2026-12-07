package io.github.focus098xdd.lunaboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import io.github.focus098xdd.lunaboard.keyboard.Language;
import io.github.focus098xdd.lunaboard.settings.BoardPrefs;
import io.github.focus098xdd.lunaboard.ui.IosSwitch;

/**
 * "LunaBoard Settings", styled like iPad Settings: the two set-up steps (turn the keyboard on,
 * switch to it), a field to try it in, and the typing, feedback and appearance options.
 */
public final class MainActivity extends Activity {
    private static final int[] THEME_LABELS = {R.string.theme_system, R.string.theme_light, R.string.theme_dark};

    private BoardPrefs prefs;
    private InputMethodManager inputMethods;
    private float density;
    private TextView enabledStatus;
    private TextView selectedStatus;
    private final TextView[] themeChecks = new TextView[THEME_LABELS.length];

    /** Builds the settings page in code. */
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new BoardPrefs(this);
        inputMethods = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        density = getResources().getDisplayMetrics().density;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(32));

        TextView title = label(getString(R.string.app_name), 34f, R.color.settings_text);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        page.addView(title);
        page.addView(label(getString(R.string.settings_subtitle), 15f, R.color.settings_secondary));

        page.addView(header(R.string.section_setup));
        LinearLayout setup = card();
        enabledStatus = addRow(setup, getString(R.string.setup_enable), true,
                view -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        addSeparator(setup);
        selectedStatus = addRow(setup, getString(R.string.setup_select), true,
                view -> inputMethods.showInputMethodPicker());
        page.addView(setup);
        page.addView(footer(getString(R.string.setup_footer)));

        page.addView(header(R.string.section_try));
        LinearLayout tryCard = card();
        tryCard.addView(tryField());
        page.addView(tryCard);

        page.addView(header(R.string.section_languages));
        LinearLayout languages = card();
        for (Language language : Language.all()) {
            if (languages.getChildCount() > 0) addSeparator(languages);
            addLanguage(languages, language);
        }
        page.addView(languages);
        page.addView(footer(getString(R.string.languages_footer)));

        page.addView(header(R.string.section_typing));
        LinearLayout typing = card();
        addSwitch(typing, R.string.pref_auto_capitalize, BoardPrefs.AUTO_CAPITALIZE);
        addSeparator(typing);
        addSwitch(typing, R.string.pref_auto_correct, BoardPrefs.AUTO_CORRECT);
        addSeparator(typing);
        addSwitch(typing, R.string.pref_predictive, BoardPrefs.PREDICTIVE);
        addSeparator(typing);
        addSwitch(typing, R.string.pref_double_space, BoardPrefs.DOUBLE_SPACE);
        addSeparator(typing);
        addSwitch(typing, R.string.pref_flicks, BoardPrefs.FLICKS);
        page.addView(typing);
        page.addView(footer(getString(R.string.typing_footer)));

        page.addView(header(R.string.section_feedback));
        LinearLayout feedback = card();
        addSwitch(feedback, R.string.pref_sound, BoardPrefs.SOUND);
        addSeparator(feedback);
        addSwitch(feedback, R.string.pref_haptics, BoardPrefs.HAPTICS);
        page.addView(feedback);

        page.addView(header(R.string.section_appearance));
        LinearLayout appearance = card();
        for (int i = 0; i < THEME_LABELS.length; i++) {
            int theme = i;
            if (i > 0) addSeparator(appearance);
            themeChecks[i] = addRow(appearance, getString(THEME_LABELS[i]), false, view -> {
                prefs.setTheme(theme);
                refreshTheme();
            });
            themeChecks[i].setText("✓");
            themeChecks[i].setTextColor(getColor(R.color.settings_accent));
            themeChecks[i].setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19f);
        }
        page.addView(appearance);
        page.addView(footer(getString(R.string.about_footer, versionName())));

        // Centre the page at a readable width on tablets.
        FrameLayout frame = new FrameLayout(this);
        int width = Math.min(getResources().getDisplayMetrics().widthPixels, dp(680));
        frame.addView(page, new FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.addView(frame, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            applyInsets(view, insets);
            return insets;
        });
        setContentView(scroll);
        refreshTheme();
    }

    /** Re-reads whether the keyboard is on and selected. */
    @Override protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    /** The keyboard picker is a dialog: when it closes, focus comes back and the status is re-read. */
    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) refreshStatus();
    }

    /** Shows On/Off for the keyboard being enabled, and whether it is the current keyboard. */
    private void refreshStatus() {
        boolean enabled = false;
        for (InputMethodInfo method : inputMethods.getEnabledInputMethodList()) {
            if (method.getPackageName().equals(getPackageName())) enabled = true;
        }
        String current = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        boolean selected = current != null && current.startsWith(getPackageName() + "/");
        enabledStatus.setText(enabled ? R.string.settings_on : R.string.settings_off);
        selectedStatus.setText(selected ? R.string.setup_selected : R.string.setup_not_selected);
    }

    /** Puts the checkmark on the chosen theme's row. */
    private void refreshTheme() {
        for (int i = 0; i < themeChecks.length; i++) {
            themeChecks[i].setVisibility(i == prefs.theme() ? View.VISIBLE : View.INVISIBLE);
        }
    }

    /** Keeps the page clear of the status bar, navigation bar and the keyboard. */
    private void applyInsets(View view, WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
        } else {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        }
    }

    /** A grey upper-case section header. */
    private TextView header(int text) {
        TextView view = label(getString(text).toUpperCase(java.util.Locale.ROOT), 13f, R.color.settings_secondary);
        view.setPadding(dp(16), dp(28), dp(16), dp(7));
        return view;
    }

    /** A grey explanation under a card. */
    private TextView footer(String text) {
        TextView view = label(text, 13f, R.color.settings_secondary);
        view.setPadding(dp(16), dp(8), dp(16), 0);
        return view;
    }

    /** A plain text view. */
    private TextView label(String text, float size, int color) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        view.setTextColor(getColor(color));
        return view;
    }

    /** A rounded group of rows. */
    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(getColor(R.color.settings_cell));
        background.setCornerRadius(dp(12));
        card.setBackground(background);
        card.setClipToOutline(true);
        return card;
    }

    /** Adds a tappable row with a title; returns its right-hand text (with a chevron when asked). */
    private TextView addRow(LinearLayout card, String title, boolean chevron, View.OnClickListener onClick) {
        LinearLayout row = row(title);
        StateListDrawable background = new StateListDrawable();
        background.addState(new int[] {android.R.attr.state_pressed},
                new ColorDrawable(getColor(R.color.settings_cell_pressed)));
        row.setBackground(background);
        row.setOnClickListener(onClick);
        TextView value = label("", 17f, R.color.settings_secondary);
        row.addView(value);
        if (chevron) {
            TextView arrow = label("›", 22f, R.color.settings_secondary);
            arrow.setPadding(dp(8), 0, 0, dp(3));
            row.addView(arrow);
        }
        card.addView(row);
        return value;
    }

    /** Adds a row with an iOS switch bound to an on/off option. */
    private void addSwitch(LinearLayout card, int title, String key) {
        LinearLayout row = row(getString(title));
        IosSwitch toggle = new IosSwitch(this);
        toggle.setOn(prefs.isOn(key), false);
        toggle.setListener(on -> prefs.set(key, on));
        row.addView(toggle);
        card.addView(row);
    }

    /** Adds a language row (its own name, then its English name) with a switch; the last one on stays on. */
    private void addLanguage(LinearLayout card, Language language) {
        boolean same = language.name.equals(language.englishName);
        LinearLayout row = row(same ? language.name : language.name + "  ·  " + language.englishName);
        IosSwitch toggle = new IosSwitch(this);
        toggle.setOn(prefs.languages().contains(language), false);
        toggle.setListener(on -> {
            if (!prefs.setLanguageOn(language, on)) toggle.setOn(true, false);
        });
        row.addView(toggle);
        card.addView(row);
    }

    /** A 52dp row with its title on the left; the caller adds what goes on the right. */
    private LinearLayout row(String title) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(52));
        row.setPadding(dp(16), dp(6), dp(16), dp(6));
        row.addView(label(title, 17f, R.color.settings_text),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    /** Adds the inset hairline between two rows. */
    private void addSeparator(LinearLayout card) {
        View line = new View(this);
        line.setBackgroundColor(getColor(R.color.settings_separator));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(density * 0.5f)));
        params.leftMargin = dp(16);
        card.addView(line, params);
    }

    /** The text field for trying the keyboard. */
    private EditText tryField() {
        EditText field = new EditText(this);
        field.setHint(R.string.try_hint);
        field.setBackground(null);
        field.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17f);
        field.setTextColor(getColor(R.color.settings_text));
        field.setHintTextColor(getColor(R.color.settings_secondary));
        field.setMinLines(2);
        field.setGravity(Gravity.TOP | Gravity.START);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setPadding(dp(16), dp(14), dp(16), dp(14));
        return field;
    }

    /** The app's version name, e.g. "1.0". */
    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    /** Density-independent pixels to pixels. */
    private int dp(float value) {
        return Math.round(value * density);
    }
}
