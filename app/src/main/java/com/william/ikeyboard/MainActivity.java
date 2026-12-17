package com.william.ikeyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable surface(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setIncludeFontPadding(false);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private TextView action(String value, boolean primary, Runnable click) {
        TextView b = text(value, 15, primary ? Color.WHITE : 0xFF26364D, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(surface(primary ? 0xFF3478F6 : 0xFFE9EFF8, 14));
        b.setPadding(dp(15), 0, dp(15), 0);
        b.setElevation(dp(primary ? 2 : 0));
        b.setOnClickListener(v -> click.run());
        return b;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout card() {
        LinearLayout l = vertical();
        l.setPadding(dp(18), dp(16), dp(18), dp(16));
        l.setBackground(surface(Color.WHITE, 20));
        l.setElevation(dp(1));
        return l;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Window window = getWindow();
        window.setStatusBarColor(0xFFF3F6FB);
        window.setNavigationBarColor(0xFFF3F6FB);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFFF3F6FB);
        LinearLayout page = vertical();
        page.setPadding(dp(20), dp(22), dp(20), dp(22));
        scroll.addView(page);

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.HORIZONTAL);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = text("⌨", 27, Color.WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(surface(0xFF3478F6, 17));
        brand.addView(icon, new LinearLayout.LayoutParams(dp(54), dp(54)));
        LinearLayout titleStack = vertical();
        titleStack.setPadding(dp(12), 0, 0, 0);
        TextView title = text("iKeyboard Pro", 23, 0xFF182438, true);
        TextView subtitle = text("Un teclado cómodo, limpio y rápido", 13, 0xFF718097, false);
        titleStack.addView(title);
        LinearLayout.LayoutParams subP = new LinearLayout.LayoutParams(-1, dp(22));
        titleStack.addView(subtitle, subP);
        brand.addView(titleStack, new LinearLayout.LayoutParams(0, -2, 1));
        page.addView(brand);

        TextView hero = text("Escribe a tu manera.", 26, 0xFF17243A, true);
        LinearLayout.LayoutParams heroP = new LinearLayout.LayoutParams(-1, dp(42));
        heroP.topMargin = dp(25);
        page.addView(hero, heroP);
        TextView intro = text("Diseño compacto tipo iPhone con modo claro, modo oscuro y calculadora científica integrada.", 15, 0xFF65748B, false);
        intro.setGravity(Gravity.TOP);
        intro.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams introP = new LinearLayout.LayoutParams(-1, -2);
        introP.bottomMargin = dp(18);
        page.addView(intro, introP);

        LinearLayout stateCard = card();
        LinearLayout.LayoutParams cardP = new LinearLayout.LayoutParams(-1, -2);
        cardP.bottomMargin = dp(13);
        page.addView(stateCard, cardP);
        TextView stateTitle = text("PREPARA TU TECLADO", 11, 0xFF3478F6, true);
        stateCard.addView(stateTitle);
        TextView stateBody = text("Solo necesitas activarlo una vez en los ajustes de Android.", 14, 0xFF52627A, false);
        stateBody.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams bodyP = new LinearLayout.LayoutParams(-1, -2);
        bodyP.topMargin = dp(7);
        stateCard.addView(stateBody, bodyP);

        LinearLayout step1 = card();
        step1.addView(text("01  ·  Activar iKeyboard Pro", 17, 0xFF1C2A40, true));
        TextView step1Desc = text("Permite que Android muestre iKeyboard Pro entre tus teclados.", 13, 0xFF718097, false);
        step1Desc.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams descP = new LinearLayout.LayoutParams(-1, -2);
        descP.topMargin = dp(7);
        step1.addView(step1Desc, descP);
        TextView enable = action("Abrir ajustes de teclado", true,
                () -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        LinearLayout.LayoutParams enableP = new LinearLayout.LayoutParams(-1, dp(48));
        enableP.topMargin = dp(14);
        step1.addView(enable, enableP);
        LinearLayout.LayoutParams stepP = new LinearLayout.LayoutParams(-1, -2);
        stepP.bottomMargin = dp(12);
        page.addView(step1, stepP);

        LinearLayout step2 = card();
        step2.addView(text("02  ·  Elegir como predeterminado", 17, 0xFF1C2A40, true));
        TextView step2Desc = text("Selecciona iKeyboard Pro en la lista que muestra Android.", 13, 0xFF718097, false);
        step2Desc.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams desc2P = new LinearLayout.LayoutParams(-1, -2);
        desc2P.topMargin = dp(7);
        step2.addView(step2Desc, desc2P);
        TextView choose = action("Seleccionar teclado", false, () -> {
            InputMethodManager manager = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if (manager != null) manager.showInputMethodPicker();
        });
        LinearLayout.LayoutParams chooseP = new LinearLayout.LayoutParams(-1, dp(48));
        chooseP.topMargin = dp(14);
        step2.addView(choose, chooseP);
        page.addView(step2);

        LinearLayout privacy = new LinearLayout(this);
        privacy.setOrientation(LinearLayout.HORIZONTAL);
        privacy.setGravity(Gravity.CENTER_VERTICAL);
        privacy.setPadding(dp(4), dp(17), dp(4), dp(4));
        TextView lock = text("●", 12, 0xFF2C9B76, true);
        privacy.addView(lock, new LinearLayout.LayoutParams(dp(22), dp(22)));
        TextView privacyText = text("No solicita permiso de Internet. Tus textos se escriben en la aplicación que estés usando.", 12, 0xFF718097, false);
        privacyText.setGravity(Gravity.TOP);
        privacy.addView(privacyText, new LinearLayout.LayoutParams(0, -2, 1));
        page.addView(privacy);

        setContentView(scroll);
    }
}
