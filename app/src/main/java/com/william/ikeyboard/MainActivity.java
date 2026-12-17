package com.william.ikeyboard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1); root.setPadding(32,48,32,32);
        root.setBackgroundColor(0xFFF2F4F8);
        TextView title = new TextView(this);
        title.setText("iKeyboard Pro"); title.setTextSize(28); title.setTextColor(0xFF172033);
        TextView desc = new TextView(this);
        desc.setText("Teclado compacto tipo iPhone · Calculadora científica · Claro y oscuro");
        desc.setTextSize(16); desc.setTextColor(0xFF566176);
        Button enable = new Button(this); enable.setText("1. Activar iKeyboard Pro");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        Button choose = new Button(this); choose.setText("2. Seleccionar como teclado");
        choose.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        TextView note = new TextView(this);
        note.setText("Después de activarlo, abre WhatsApp o cualquier campo de texto y elige iKeyboard Pro en el selector de teclados. La aplicación no solicita acceso a Internet.");
        note.setTextSize(14); note.setTextColor(0xFF566176);
        root.addView(title); root.addView(desc); root.addView(enable); root.addView(choose); root.addView(note);
        setContentView(root);
    }
}
