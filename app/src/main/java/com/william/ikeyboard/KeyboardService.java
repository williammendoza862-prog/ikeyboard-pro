package com.william.ikeyboard;

import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.InputConnection;
import android.widget.*;
import android.graphics.Typeface;
import android.graphics.Color;
import android.content.res.Configuration;
import java.util.*;

public class KeyboardService extends InputMethodService {
    LinearLayout root, panel, rows;
    boolean dark=false, calcMode=false, sci=true, radians=false;
    String expression="";
    double memory=0;
    ArrayList<String> history=new ArrayList<>();
    int blue=0xFF3478E5;

    int bg(){return dark?0xFF171B24:0xFFE9ECF2;}
    int keyColor(){return dark?0xFF394252:Color.WHITE;}
    int fg(){return dark?Color.WHITE:0xFF202938;}
    int muted(){return dark?0xFFB8C1D0:0xFF687386;}

    @Override public View onCreateInputView(){ return buildKeyboard(); }

    TextView label(String s,int size,int color){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); return t;
    }
    LinearLayout horizontal(){
        LinearLayout l=new LinearLayout(this); l.setOrientation(0); l.setGravity(Gravity.CENTER);
        return l;
    }
    Button button(String text, LinearLayout row, Runnable action, int weight){
        Button b=new Button(this); b.setText(text); b.setTextSize(15); b.setAllCaps(false);
        b.setTextColor(fg()); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(keyColor()));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(43),weight);
        p.setMargins(dp(2),dp(2),dp(2),dp(2)); row.addView(b,p);
        b.setOnClickListener(v->action.run()); return b;
    }
    int dp(int x){return (int)(x*getResources().getDisplayMetrics().density);}
    void insert(String s){ InputConnection ic=getCurrentInputConnection(); if(ic!=null)ic.commitText(s,1); }
    void delete(){InputConnection ic=getCurrentInputConnection(); if(ic!=null)ic.deleteSurroundingText(1,0);}
    void keyRow(String keys){
        LinearLayout r=horizontal(); rows.addView(r);
        for(String k:keys.split(" ")) button(k,r,()->{
            if(k.equals("⌫"))delete(); else if(k.equals("↵"))insert("\n");
            else if(k.equals("⇧")){} else insert(k);
        },1);
    }
    View buildKeyboard(){
        root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(3),dp(3),dp(3),dp(3)); root.setBackgroundColor(bg());
        LinearLayout top=horizontal();
        button("☻",top,()->{calcMode=false;showKeyboard();},1);
        button("▦",top,()->showCalculator(),1);
        button("📋",top,()->showHistory(),1);
        button(dark?"☀":"☾",top,()->{dark=!dark;showKeyboard();},1);
        button("⌄",top,()->requestHideSelf(0),1);
        root.addView(top,new LinearLayout.LayoutParams(-1,dp(38)));
        rows=new LinearLayout(this); rows.setOrientation(1); root.addView(rows);
        keyRow("q w e r t y u i o p");
        keyRow("a s d f g h j k l");
        keyRow("⇧ z x c v b n m ⌫");
        LinearLayout bottom=horizontal(); rows.addView(bottom);
        button("?123",bottom,()->showSymbols(),1);
        button(",",bottom,()->insert(","),1);
        button("Español",bottom,()->insert(" "),5);
        button(".",bottom,()->insert("."),1);
        button("↵",bottom,()->insert("\n"),1);
        return root;
    }
    void showKeyboard(){setInputView(buildKeyboard());}
    void showSymbols(){
        rows.removeAllViews();
        keyRow("1 2 3 4 5 6 7 8 9 0");
        keyRow("@ # $ % & - + ( ) /");
        keyRow("* @ # : ; ! ? ⌫");
        LinearLayout r=horizontal(); rows.addView(r);
        button("ABC",r,()->showKeyboard(),1); button(",",r,()->insert(","),1);
        button("Español",r,()->insert(" "),5); button(".",r,()->insert("."),1);
        button("↵",r,()->insert("\n"),1);
    }
    void showCalculator(){
        calcMode=true; root.removeView(rows);
        LinearLayout calc=new LinearLayout(this); calc.setOrientation(1); root.addView(calc);
        TextView display=label(expression.isEmpty()?"0":expression,20,fg()); display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        calc.addView(display,new LinearLayout.LayoutParams(-1,dp(42)));
        TextView result=label("Resultado: "+safeEval(expression),16,muted()); result.setGravity(Gravity.RIGHT);
        calc.addView(result,new LinearLayout.LayoutParams(-1,dp(28)));
        LinearLayout mem=horizontal(); calc.addView(mem);
        button("MC",mem,()->{memory=0;},1); button("MR",mem,()->{expression+=memory;showCalculator();},1);
        button("M+",mem,()->{memory+=safeEval(expression);},1); button("Historial",mem,()->showHistory(),2);
        if(sci){
            String[] funcs={"sin(","cos(","tan(","√(","log(","ln(","π","^","!","(" ,")","1/x"};
            for(int i=0;i<funcs.length;i+=4){LinearLayout r=horizontal();calc.addView(r);for(int j=i;j<Math.min(i+4,funcs.length);j++){String f=funcs[j];button(f,r,()->{expression+=f;showCalculator();},1);}}
        }
        String[][] grid={{"AC","⌫","÷","×"},{"7","8","9","−"},{"4","5","6","+"},{"1","2","3","="},{"0",".","DEG/RAD","ABC"}};
        for(String[] line:grid){LinearLayout r=horizontal();calc.addView(r);for(String k:line)button(k,r,()->{
            if(k.equals("AC"))expression="";
            else if(k.equals("⌫")&&!expression.isEmpty())expression=expression.substring(0,expression.length()-1);
            else if(k.equals("=")){double v=safeEval(expression);if(Double.isFinite(v)){history.add(0,expression+" = "+v);expression=String.valueOf(v);}}
            else if(k.equals("ABC")){showKeyboard();return;}
            else if(k.equals("DEG/RAD"))radians=!radians;
            else expression+=k;
            showCalculator();
        },1);}
        TextView hint=label("Científica · Memoria · Historial",11,muted());calc.addView(hint);
    }
    void showHistory(){
        root.removeAllViews(); root.setOrientation(1);
        TextView title=label("Historial de cálculos",18,fg());root.addView(title);
        for(String h:history){TextView t=label(h,14,fg());root.addView(t);}
        LinearLayout r=horizontal();root.addView(r);
        button("Volver",r,()->showCalculator(),1);button("Teclado",r,()->showKeyboard(),1);
    }
    double safeEval(String s){
        if(s==null||s.trim().isEmpty())return 0;
        try{return new Parser(s,radians).parse();}catch(Exception e){return Double.NaN;}
    }
    static class Parser{
        String s;int p=0;boolean rad;
        Parser(String x,boolean r){s=x.replace("×","*").replace("÷","/").replace("−","-").replace("√","sqrt").replace("π","pi");rad=r;}
        void ws(){while(p<s.length()&&Character.isWhitespace(s.charAt(p)))p++;}
        boolean eat(char c){ws();if(p<s.length()&&s.charAt(p)==c){p++;return true;}return false;}
        double parse(){double v=expr();ws();if(p<s.length())throw new RuntimeException();return v;}
        double expr(){double v=term();while(true){if(eat('+'))v+=term();else if(eat('-'))v-=term();else return v;}}
        double term(){double v=power();while(true){if(eat('*'))v*=power();else if(eat('/'))v/=power();else if(eat('%'))v%=power();else return v;}}
        double power(){double v=unary();if(eat('^'))v=Math.pow(v,power());return v;}
        double unary(){if(eat('+'))return unary();if(eat('-'))return -unary();double v=atom();while(eat('!')){if(v<0||v>170||v!=Math.floor(v))throw new RuntimeException();double f=1;for(int i=2;i<=v;i++)f*=i;v=f;}return v;}
        double atom(){
            ws();if(eat('(')){double v=expr();if(!eat(')'))throw new RuntimeException();return v;}
            int st=p;while(p<s.length()&&(Character.isDigit(s.charAt(p))||s.charAt(p)=='.'))p++;
            if(p>st)return Double.parseDouble(s.substring(st,p));
            st=p;while(p<s.length()&&Character.isLetter(s.charAt(p)))p++;
            if(p>st){String n=s.substring(st,p).toLowerCase();if(n.equals("pi"))return Math.PI;if(n.equals("e"))return Math.E;
                if(!eat('('))throw new RuntimeException();double x=expr();if(!eat(')'))throw new RuntimeException();
                double a=rad?x:Math.toRadians(x);
                switch(n){case "sin":return Math.sin(a);case "cos":return Math.cos(a);case "tan":return Math.tan(a);
                case "sqrt":case "raiz":return Math.sqrt(x);case "log":return Math.log10(x);case "ln":return Math.log(x);
                case "abs":return Math.abs(x);case "asin":return rad?Math.asin(x):Math.toDegrees(Math.asin(x));
                case "acos":return rad?Math.acos(x):Math.toDegrees(Math.acos(x));case "atan":return rad?Math.atan(x):Math.toDegrees(Math.atan(x));}
            }
            throw new RuntimeException();
        }
    }
}
