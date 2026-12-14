package com.maxlevel.fitness;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.view.WindowManager;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView web;
    private ToneGenerator tone;
    private ValueCallback<Uri[]> fileCallback;
    private String pendingBackup;
    private static final int OPEN = 101, SAVE = 102;
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        try { tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 60); } catch(Exception ignored) {}
        getWindow().setStatusBarColor(0xff151b18);
        getWindow().setNavigationBarColor(0xff151b18);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setBlockNetworkLoads(true);
        web.addJavascriptInterface(new BackupBridge(), "AndroidBackup");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) { return true; }
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) { return true; }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                try { startActivityForResult(i, OPEN); } catch(Exception e) { fileCallback.onReceiveValue(null); fileCallback = null; }
                return true;
            }
        });
        web.loadUrl("file:///android_asset/index.html");
    }
    private class BackupBridge {
        @JavascriptInterface public void signal() { runOnUiThread(() -> { if(tone != null) try { tone.startTone(ToneGenerator.TONE_PROP_BEEP, 180); } catch(Exception ignored) {} }); }
        @JavascriptInterface public void save(String data, String name) {
            runOnUiThread(() -> {
                pendingBackup = data;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE, name);
                try { startActivityForResult(i, SAVE); } catch(Exception e) { pendingBackup = null; Toast.makeText(MainActivity.this,"Cannot open backup destination",Toast.LENGTH_LONG).show(); }
            });
        }
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request,result,data);
        Uri uri = result == RESULT_OK && data != null ? data.getData() : null;
        if (request == OPEN && fileCallback != null) {
            fileCallback.onReceiveValue(uri == null ? null : new Uri[]{uri}); fileCallback = null;
        } else if (request == SAVE) {
            if (uri != null && pendingBackup != null) {
                try (OutputStream out = getContentResolver().openOutputStream(uri,"wt")) {
                    if(out == null) throw new java.io.IOException("No output stream");
                    out.write(pendingBackup.getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this,"Backup saved",Toast.LENGTH_SHORT).show();
                } catch(Exception e) { Toast.makeText(this,"Backup could not be saved",Toast.LENGTH_LONG).show(); }
            }
            pendingBackup = null;
        }
    }
    @Override protected void onDestroy() {
        if (fileCallback != null) { fileCallback.onReceiveValue(null); fileCallback = null; }
        if(web != null) { web.removeJavascriptInterface("AndroidBackup"); web.destroy(); }
        if(tone != null) { tone.release(); tone = null; }
        super.onDestroy();
    }
}
