package com.mostafa.mergenumbers;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    static final int N = 4;
    final int[][] g = new int[N][N];
    final TextView[][] tv = new TextView[N][N];
    final Random rnd = new Random();
    TextView info;
    int score;
    boolean over;
    float sx, sy;
    SharedPreferences sp;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Merge Numbers", "دمج الأرقام"));
        sp = getSharedPreferences("mn", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));
        info = new TextView(this);
        info.setTextSize(18);
        info.setGravity(Gravity.CENTER);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        for (int r = 0; r < N; r++) {
            LinearLayout row = new LinearLayout(this);
            for (int c = 0; c < N; c++) {
                TextView x = new TextView(this);
                x.setGravity(Gravity.CENTER);
                x.setTextSize(26);
                x.setTextColor(Color.BLACK);
                tv[r][c] = x;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                row.addView(x, lp);
            }
            grid.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        }
        grid.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) { sx = e.getX(); sy = e.getY(); return true; }
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    float dx = e.getX() - sx, dy = e.getY() - sy;
                    if (Math.max(Math.abs(dx), Math.abs(dy)) < dp(24)) return true;
                    if (Math.abs(dx) > Math.abs(dy)) swipe(0, dx > 0 ? 1 : -1);
                    else swipe(dy > 0 ? 1 : -1, 0);
                    return true;
                }
                return true;
            }
        });
        root.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));
        Button nw = new Button(this);
        nw.setText(t("New game", "لعبة جديدة"));
        nw.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { start(); } });
        root.addView(nw, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
        start();
    }

    void start() {
        for (int r = 0; r < N; r++) for (int c = 0; c < N; c++) g[r][c] = 0;
        score = 0;
        over = false;
        spawn();
        spawn();
        draw();
    }

    void spawn() {
        int cnt = 0;
        for (int r = 0; r < N; r++) for (int c = 0; c < N; c++) if (g[r][c] == 0) cnt++;
        if (cnt == 0) return;
        int k = rnd.nextInt(cnt);
        for (int r = 0; r < N; r++) for (int c = 0; c < N; c++) {
            if (g[r][c] == 0) {
                if (k == 0) { g[r][c] = rnd.nextInt(10) == 0 ? 4 : 2; return; }
                k--;
            }
        }
    }

    // dr, dc: direction of movement
    void swipe(int dr, int dc) {
        if (over) return;
        boolean moved = false;
        for (int line = 0; line < N; line++) {
            int[] vals = new int[N];
            int n = 0;
            for (int i = 0; i < N; i++) {
                int pos = (dr + dc > 0) ? N - 1 - i : i;
                int r = dr != 0 ? pos : line;
                int c = dr != 0 ? line : pos;
                if (g[r][c] != 0) vals[n++] = g[r][c];
            }
            int[] res = new int[N];
            int m = 0;
            for (int i = 0; i < n; i++) {
                if (i + 1 < n && vals[i] == vals[i + 1]) {
                    res[m++] = vals[i] * 2;
                    score += vals[i] * 2;
                    i++;
                } else {
                    res[m++] = vals[i];
                }
            }
            for (int i = 0; i < N; i++) {
                int pos = (dr + dc > 0) ? N - 1 - i : i;
                int r = dr != 0 ? pos : line;
                int c = dr != 0 ? line : pos;
                if (g[r][c] != res[i]) moved = true;
                g[r][c] = res[i];
            }
        }
        if (moved) {
            spawn();
            if (score > sp.getInt("best", 0)) sp.edit().putInt("best", score).apply();
            if (!canMove()) over = true;
        }
        draw();
    }

    boolean canMove() {
        for (int r = 0; r < N; r++) for (int c = 0; c < N; c++) {
            if (g[r][c] == 0) return true;
            if (r + 1 < N && g[r][c] == g[r + 1][c]) return true;
            if (c + 1 < N && g[r][c] == g[r][c + 1]) return true;
        }
        return false;
    }

    int color(int v) {
        if (v == 0) return Color.parseColor("#CFD8DC");
        int[] cs = {0xFFFFF3E0, 0xFFFFE0B2, 0xFFFFCC80, 0xFFFFB74D, 0xFFFFA726, 0xFFFF9800, 0xFFFB8C00, 0xFFF57C00, 0xFFEF6C00, 0xFFE65100, 0xFFBF360C};
        int k = 0;
        while (v > 2 && k < cs.length - 1) { v /= 2; k++; }
        return cs[k];
    }

    void draw() {
        for (int r = 0; r < N; r++) for (int c = 0; c < N; c++) {
            tv[r][c].setText(g[r][c] == 0 ? "" : String.valueOf(g[r][c]));
            tv[r][c].setBackgroundColor(color(g[r][c]));
        }
        String s = t("Score: ", "النتيجة: ") + score + "   " + t("Best: ", "الأفضل: ") + sp.getInt("best", 0);
        if (over) s += "\n" + t("Game over! Tap New game.", "خلصت اللعبة! اضغط لعبة جديدة.");
        info.setText(s);
    }
}
