package home.tv;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.KeyEvent;
import android.webkit.*;
import org.json.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private WebView web;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(true);
        web.addJavascriptInterface(this, "TV");
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView v, String url) {
                try (InputStream in = getAssets().open("tv.js")) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                    v.evaluateJavascript(out.toString("UTF-8"), null);
                } catch (IOException ignored) {}
            }
        });
        setContentView(web);
        web.requestFocus();
        web.loadUrl("file:///android_asset/index.html");
    }

    @JavascriptInterface public String apps() throws JSONException {
        PackageManager pm = getPackageManager();
        Set<String> seen = new HashSet<>();
        seen.add(getPackageName());
        JSONArray list = new JSONArray();
        for (String cat : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(cat), 0)) {
                if (!seen.add(r.activityInfo.packageName)) continue;
                Drawable d = r.activityInfo.loadBanner(pm);
                if (d == null) d = r.loadIcon(pm);
                Bitmap bmp = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888);
                int w = Math.max(1, d.getIntrinsicWidth()), h = Math.max(1, d.getIntrinsicHeight());
                float s = Math.min(320f / w, 180f / h);
                int dw = (int) (w * s), dh = (int) (h * s);
                d.setBounds((320 - dw) / 2, (180 - dh) / 2, (320 + dw) / 2, (180 + dh) / 2);
                d.draw(new Canvas(bmp));
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
                list.put(new JSONObject().put("pkg", r.activityInfo.packageName)
                        .put("name", r.loadLabel(pm).toString())
                        .put("art", Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)));
            }
        }
        return list.toString();
    }

    @JavascriptInterface public void open(String pkg) {
        PackageManager pm = getPackageManager();
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = pm.getLaunchIntentForPackage(pkg);
        if (i != null) startActivity(i);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        String key = k == KeyEvent.KEYCODE_BACK ? "Escape" : k == KeyEvent.KEYCODE_MENU ? "m"
                : k == KeyEvent.KEYCODE_DPAD_LEFT ? "ArrowLeft" : k == KeyEvent.KEYCODE_DPAD_RIGHT ? "ArrowRight"
                : k == KeyEvent.KEYCODE_DPAD_UP ? "ArrowUp" : k == KeyEvent.KEYCODE_DPAD_DOWN ? "ArrowDown" : null;
        if (key == null) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN)
            web.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:'" + key + "'}))", null);
        return true;
    }
}
