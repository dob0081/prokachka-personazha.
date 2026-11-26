package com.liferpg.prokachka;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(13,18,15), PANEL = Color.rgb(25,33,28);
    private final int GREEN = Color.rgb(111,211,117), MUTED = Color.rgb(157,171,160), WHITE = Color.WHITE;
    private SharedPreferences prefs;
    private LinearLayout root, tasksBox;
    private int level, xp, totalXp;
    private String day;
    private final String[] taskNames = {
        "Силовая тренировка или полноценная физическая нагрузка",
        "Изучение иврита — минимум 25 минут",
        "День без сигарет",
        "Полезное питание и соблюдение режима",
        "Выполнить сложную задачу, которую откладывал",
        "Прочитать или изучить что-то новое — 30 минут",
        "Навести порядок и подготовить вещи на завтра"
    };
    private final int[] taskPoints = {20,15,25,15,20,15,10};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("character_save", MODE_PRIVATE);
        level = prefs.getInt("level", 1);
        xp = prefs.getInt("xp", 0);
        totalXp = prefs.getInt("totalXp", 0);
        day = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        if (!day.equals(prefs.getString("day", ""))) {
            prefs.edit().putString("day", day).apply();
            for (int i=0;i<taskNames.length;i++) prefs.edit().putBoolean("done_"+i, false).apply();
        }
        buildUi();
    }

    private int requirement() { return 100 + (level - 1) * 50; }
    private void save() {
        prefs.edit().putInt("level",level).putInt("xp",xp).putInt("totalXp",totalXp).apply();
    }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    private void pad(View v, int x, int y) { v.setPadding(x,y,x,y); }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        root = column(); root.setPadding(20,24,20,28); scroll.addView(root); setContentView(scroll);
        TextView eyebrow = text("LIFE RPG  /  ЛИЧНОЕ РАЗВИТИЕ",12,GREEN,true); root.addView(eyebrow);
        TextView title = text("Прокачка персонажа",27,WHITE,true); LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1,-2); tp.topMargin=8; root.addView(title,tp);
        TextView sub = text("Твоя жизнь. Твои решения. Твой прогресс.",14,MUTED,false); root.addView(sub);
        addSpace(root,20);
        LinearLayout card = column(); card.setPadding(18,18,18,18); card.setBackground(bg(PANEL,22)); root.addView(card);
        TextView lvl = text("ТЕКУЩИЙ УРОВЕНЬ",11,MUTED,true); card.addView(lvl);
        TextView levelText = text("УРОВЕНЬ "+level,31,GREEN,true); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=5; card.addView(levelText,lp);
        TextView xpText = text(xp+" / "+requirement()+" XP",16,WHITE,true); lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=5; card.addView(xpText,lp);
        ProgressBar bar = new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(requirement()); bar.setProgress(xp); bar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(53,66,56)));
        lp=new LinearLayout.LayoutParams(-1,12); lp.topMargin=14; card.addView(bar,lp);
        TextView hint = text("До следующего уровня: "+(requirement()-xp)+" XP",13,MUTED,false); lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=8; card.addView(hint,lp);
        addSpace(root,12);
        LinearLayout stats = new LinearLayout(this); stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.addView(statCard("ВСЕГО ЗАРАБОТАНО",String.valueOf(totalXp),"XP"),new LinearLayout.LayoutParams(0,-2,1));
        View gap=new View(this); stats.addView(gap,new LinearLayout.LayoutParams(10,1));
        stats.addView(statCard("ПРОЙДЕНО УРОВНЕЙ",String.valueOf(level-1),"ур."),new LinearLayout.LayoutParams(0,-2,1)); root.addView(stats);
        addSpace(root,22);
        TextView heading=text("Ежедневные испытания",20,WHITE,true); root.addView(heading);
        TextView explain=text("Отмечай только то, что действительно выполнил. Каждое задание приносит XP один раз в день.",13,MUTED,false);
        lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=5; root.addView(explain,lp);
        tasksBox=column(); lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=12; root.addView(tasksBox,lp);
        renderTasks();
        addSpace(root,20);
        TextView rules=text("СИСТЕМА УРОВНЕЙ",12,GREEN,true); root.addView(rules);
        TextView ruleText=text("Уровень 1: 100 XP   •   Уровень 2: 150 XP   •   Уровень 3: 200 XP\nКаждый новый уровень требует ещё на 50 XP больше. После повышения текущий XP обнуляется, а общий опыт и уровень сохраняются.",13,MUTED,false);
        lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=7; root.addView(ruleText,lp);
        addSpace(root,16);
        TextView footer=text("СОХРАНЕНИЕ АВТОМАТИЧЕСКОЕ  •  РАБОТАЕТ ОФЛАЙН",10,MUTED,true); footer.setGravity(Gravity.CENTER); root.addView(footer);
    }
    private View statCard(String label,String value,String unit) {
        LinearLayout c=column(); c.setPadding(14,14,14,14); c.setBackground(bg(PANEL,18));
        c.addView(text(label,10,MUTED,true)); LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.BASELINE);
        row.addView(text(value,25,WHITE,true)); TextView u=text(" "+unit,12,GREEN,true); row.addView(u); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=6; c.addView(row,p); return c;
    }
    private void renderTasks() {
        tasksBox.removeAllViews();
        for (int i=0;i<taskNames.length;i++) {
            final int index=i; boolean done=prefs.getBoolean("done_"+i,false);
            LinearLayout item=new LinearLayout(this); item.setGravity(Gravity.CENTER_VERTICAL); item.setPadding(12,10,12,10); item.setBackground(bg(PANEL,16));
            LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2); ip.bottomMargin=8; tasksBox.addView(item,ip);
            CheckBox cb=new CheckBox(this); cb.setButtonTintList(new android.content.res.ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},
                new int[]{GREEN,MUTED})); cb.setChecked(done);
            item.addView(cb,new LinearLayout.LayoutParams(42,-2));
            TextView name=text(taskNames[i],14,done?MUTED:WHITE,!done); name.setLineSpacing(1,1f);
            item.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            TextView points=text("+"+taskPoints[i]+" XP",13,GREEN,true); item.addView(points);
            cb.setOnCheckedChangeListener((button,isChecked)->{
                boolean was=prefs.getBoolean("done_"+index,false);
                if (isChecked && !was) {
                    prefs.edit().putBoolean("done_"+index,true).apply();
                    award(taskPoints[index]);
                } else if (!isChecked && was) {
                    prefs.edit().putBoolean("done_"+index,false).apply();
                    xp=Math.max(0,xp-taskPoints[index]); totalXp=Math.max(0,totalXp-taskPoints[index]);
                    save(); rebuild();
                }
            });
        }
    }
    private void award(int amount) {
        xp+=amount; totalXp+=amount;
        while (xp>=requirement()) { xp-=requirement(); level++; }
        save(); rebuild();
    }
    private void rebuild() { buildUi(); }
    private void addSpace(LinearLayout l,int h) { View v=new View(this); l.addView(v,new LinearLayout.LayoutParams(1,h)); }
}
