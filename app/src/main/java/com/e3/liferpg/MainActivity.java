package com.e3.liferpg;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;
import java.io.OutputStream;

public class MainActivity extends Activity {
  WebView wv;
  ValueCallback<Uri[]> fileCb;
  String pending;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().setStatusBarColor(Color.parseColor("#070914"));
    getWindow().getDecorView().setBackgroundColor(Color.parseColor("#070914"));
    getWindow().setNavigationBarColor(Color.parseColor("#080B1C"));
    wv = new WebView(this);
    wv.setBackgroundColor(Color.parseColor("#070914"));
    setContentView(wv);
    WebSettings s = wv.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(true);
    s.setSupportZoom(false);
    s.setBuiltInZoomControls(false);
    s.setDisplayZoomControls(false);
    s.setTextZoom(100);
    wv.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
    wv.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (fileCb != null) fileCb.onReceiveValue(null);
        fileCb = cb;
        try { startActivityForResult(p.createIntent(), 1); }
        catch (Exception e) { fileCb = null; return false; }
        return true;
      }
    });
    wv.addJavascriptInterface(new Object() {
      @JavascriptInterface public void save(String json) {
        pending = json;
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE, "life-rpg-backup.json");
        runOnUiThread(() -> startActivityForResult(i, 2));
      }
      @JavascriptInterface public void schedule(String json) { Reminders.set(MainActivity.this, json); }
      @JavascriptInterface public void askNotif() {
        runOnUiThread(() -> {
          if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 5);
        });
      }
      @JavascriptInterface public void test() {
        runOnUiThread(() -> {
          if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 5);
            Toast.makeText(MainActivity.this, "Acepta el permiso y vuelve a probar", Toast.LENGTH_LONG).show();
          } else {
            Reminders.notifyNow(MainActivity.this, 999, "Life RPG", "Así se verán tus recordatorios");
          }
        });
      }
    }, "Android");
    wv.loadUrl("file:///android_asset/index.html");
  }

  @Override protected void onActivityResult(int r, int c, Intent d) {
    if (r == 1) {
      if (fileCb != null) { fileCb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c, d)); fileCb = null; }
    } else if (r == 2 && c == RESULT_OK && d != null && pending != null) {
      try (OutputStream o = getContentResolver().openOutputStream(d.getData())) {
        o.write(pending.getBytes("UTF-8"));
      } catch (Exception e) { }
      pending = null;
    }
  }

  @Override public void onBackPressed() {
    wv.evaluateJavascript("window.appBack()", v -> { if (!"true".equals(v)) finish(); });
  }
}
