package tv.geceekrani;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/**
 * TV uygulaması sadece bir kabuk: internetteki gece ekranını tam ekran açar.
 * Ekranın kendisi oradan güncellendiği için bu uygulamayı tekrar kurmak gerekmez.
 */
public class MainActivity extends Activity {
    private WebView web;
    private final Handler h = new Handler(Looper.getMainLooper());
    private long sonGeri = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_FULLSCREEN);

        web = new WebView(this);
        web.setBackgroundColor(0xFF000000);
        setContentView(web);
        tamEkran();

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                 // giriş bir kez yapılır, hatırlanır
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false); // video kendiliğinden sesli başlar
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setUserAgentString(s.getUserAgentString().replace("; wv", ""));
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);

        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) h.postDelayed(() -> v.loadUrl(getString(R.string.adres)), 10000); // internet gelince tekrar dene
            }
        });
        if (b != null) web.restoreState(b); else web.loadUrl(getString(R.string.adres));
    }

    private void tamEkran() {
        web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    @Override
    public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) tamEkran(); }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        if (e.getAction() != KeyEvent.ACTION_DOWN) {
            return (k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_MENU) || super.dispatchKeyEvent(e);
        }
        if (k == KeyEvent.KEYCODE_MENU || k == KeyEvent.KEYCODE_SETTINGS || k == KeyEvent.KEYCODE_PROG_RED) {
            web.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:'m'}))", null);
            return true;
        }
        if (k == KeyEvent.KEYCODE_PROG_GREEN) { web.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:'k'}))", null); return true; }
        if (k == KeyEvent.KEYCODE_PROG_YELLOW) { web.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:'s'}))", null); return true; }
        if (k == KeyEvent.KEYCODE_BACK) {
            // Önce açık ayar panelini kapat; kapalıysa iki kez Geri = çıkış
            web.evaluateJavascript(
                "(function(){var a=document.getElementById('ayar');if(a&&!a.hidden){document.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape'}));return 1}return 0})()",
                v -> {
                    if ("1".equals(v)) return;
                    long t = System.currentTimeMillis();
                    if (t - sonGeri < 2000) finish();
                    else { sonGeri = t; Toast.makeText(this, "Çıkmak için tekrar Geri'ye bas", Toast.LENGTH_SHORT).show(); }
                });
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    @Override
    protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); web.saveState(b); }

    @Override
    protected void onDestroy() { if (web != null) web.destroy(); super.onDestroy(); }
}
