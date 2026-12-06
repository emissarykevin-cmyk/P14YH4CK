package jp.example.playgramauto;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import org.json.JSONTokener;

import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {

    static final String URL = "https://typing.playgram.jp/advanced/play/easy";
    static final int MAX_REPEAT = 5;   // 同じ問題を何回検出したら止めるか
    static final int MAX_EMPTY = 6;    // 問題が取れない回数の上限

    static final String READ_JS =
        "(function(){var p=document.querySelector('.phonetic');if(!p)return '';" +
        "var c=p.querySelector('.phonetic-current');" +
        "var r=p.querySelectorAll('.phonetic-before-type');" +
        "var t=c?c.innerText:'';" +
        "for(var i=0;i<r.length;i++)t+=r[i].innerText;" +
        "return t.trim();})()";

    WebView web;
    Button btn;
    TextView status;
    SeekBar seek;
    final Handler h = new Handler(Looper.getMainLooper());
    final Random rnd = new Random();
    final KeyCharacterMap kcm = KeyCharacterMap.load(KeyCharacterMap.VIRTUAL_KEYBOARD);
    final ArrayList<String> logs = new ArrayList<>();

    boolean running = false;
    String lastText = "";
    int repeat = 0, empty = 0;
    double speed = 0.06; // 秒

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        web = new WebView(this);
        WebSettings ws = web.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                + "(KHTML, like Gecko) Chrome/100.0.0.0 Safari/537.36");
        web.setWebViewClient(new WebViewClient());
        web.setFocusable(true);
        web.setFocusableInTouchMode(true);
        root.addView(web, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setBackgroundColor(Color.parseColor("#EEEEEE"));
        bar.setPadding(16, 8, 16, 8);

        status = new TextView(this);
        status.setTextSize(11);
        status.setText("停止中");
        bar.addView(status);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        btn = new Button(this);
        btn.setText("起動 (Start)");
        btn.setFocusable(false);
        btn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { if (running) stop("停止しました"); else start(); }
        });
        row.addView(btn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView lbl = new TextView(this);
        lbl.setText(" 間隔:");
        row.addView(lbl);

        seek = new SeekBar(this);
        seek.setMax(19);          // 0.01〜0.20秒
        seek.setProgress(5);      // 0.06秒
        seek.setFocusable(false);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { speed = (p + 1) / 100.0; }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        row.addView(seek, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        bar.addView(row);
        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
        web.loadUrl(URL);
    }

    // ---------- ログ ----------
    void log(String m) {
        logs.add(m);
        while (logs.size() > 4) logs.remove(0);
        StringBuilder sb = new StringBuilder();
        for (String s : logs) sb.append(s).append('\n');
        status.setText(sb.toString().trim());
    }

    // ---------- 起動・停止 ----------
    void start() {
        running = true;
        lastText = "";
        repeat = 0;
        empty = 0;
        btn.setText("停止 (Stop)");
        web.requestFocus();
        log("開始: Spaceキー送信");
        pressKey(KeyEvent.KEYCODE_SPACE);
        h.postDelayed(tick, 1000);
    }

    void stop(String msg) {
        running = false;
        h.removeCallbacksAndMessages(null);
        btn.setText("起動 (Start)");
        log(msg);
    }

    // ---------- メインループ ----------
    final Runnable tick = new Runnable() {
        public void run() {
            if (!running) return;
            web.evaluateJavascript(READ_JS, new ValueCallback<String>() {
                public void onReceiveValue(String value) { onProblem(parse(value)); }
            });
        }
    };

    String parse(String v) {
        try {
            Object o = new JSONTokener(v).nextValue();
            return o == null ? "" : o.toString().trim();
        } catch (Exception e) { return ""; }
    }

    void onProblem(String t) {
        if (!running) return;

        if (t.isEmpty()) {
            empty++;
            log("問題待機 " + empty + "/" + MAX_EMPTY);
            if (empty >= MAX_EMPTY) {
                web.loadUrl(URL);
                stop("問題を確認できず停止。ページを開き直しました");
                return;
            }
            web.requestFocus();
            pressChar('r');
            h.postDelayed(new Runnable() {
                public void run() { if (running) pressKey(KeyEvent.KEYCODE_SPACE); }
            }, 1000);
            h.postDelayed(tick, 2500);
            return;
        }
        empty = 0;

        if (t.equals(lastText)) repeat++; else { lastText = t; repeat = 1; }
        if (repeat >= MAX_REPEAT) {
            web.loadUrl(URL);
            stop("同じ問題を" + MAX_REPEAT + "回検出。停止しました");
            return;
        }

        String ro = Romaji.convert(t);
        log(t + " → " + ro);
        web.requestFocus();
        typeString(ro, 0);
    }

    void typeString(final String s, final int i) {
        if (!running) return;
        if (i >= s.length()) {
            h.postDelayed(tick, 400);
            return;
        }
        pressChar(s.charAt(i));
        long d = (long) (speed * 1000 * (0.5 + rnd.nextDouble()));
        h.postDelayed(new Runnable() {
            public void run() { typeString(s, i + 1); }
        }, d);
    }

    // ---------- キー送信（本物のキーイベント） ----------
    void pressChar(char c) {
        KeyEvent[] evs = kcm.getEvents(new char[]{c});
        if (evs == null) return;
        for (KeyEvent e : evs) web.dispatchKeyEvent(e);
    }

    void pressKey(int code) {
        web.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
        web.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
    }

    @Override
    protected void onDestroy() {
        h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
