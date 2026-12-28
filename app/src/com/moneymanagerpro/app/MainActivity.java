package com.moneymanagerpro.app;
import android.app.Activity;
import android.content.*;
import android.graphics.Color;
import android.content.ClipData;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private static final int REQ_FILE = 1001;

    public class Bridge {
        @JavascriptInterface public void saveBackup(String base64, String filename) {
            try { saveBytes(Base64.decode(base64, Base64.DEFAULT), filename); toast("Backup saved to Downloads: " + filename); }
            catch (Exception e) { toast("Save failed: " + e.getMessage()); }
        }
        @JavascriptInterface public void saveJSON(String json, String filename) {
            try { saveBytes(json.getBytes("UTF-8"), filename); toast("Saved to Downloads: " + filename); }
            catch (Exception e) { toast("Save failed: " + e.getMessage()); }
        }
        @JavascriptInterface public void shareJSON(String json, String filename) {
            // Backup data file (JSON) — only used from Settings > Backup.
            sendBytes(json.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                      ensureExt(filename, ".json"), "application/json", false, "Share backup file");
        }

        @JavascriptInterface public void sharePDFWhatsApp(String base64, String filename) {
            shareFile(base64, filename, "application/pdf", true);
        }
        @JavascriptInterface public void sharePDF(String base64, String filename) {
            shareFile(base64, filename, "application/pdf", false);
        }
        @JavascriptInterface public void savePDF(String base64, String filename) {
            try { saveBytes(Base64.decode(base64, Base64.DEFAULT), filename, "application/pdf");
                  toast("PDF saved to Downloads: " + filename); }
            catch (Exception e) { toast("Save failed: " + e.getMessage()); }
        }
        @JavascriptInterface public void shareJPGWhatsApp(String base64, String filename) {
            shareFile(base64, filename, "image/jpeg", true);
        }
        @JavascriptInterface public void shareJPG(String base64, String filename) {
            shareFile(base64, filename, "image/jpeg", false);
        }
        @JavascriptInterface public void saveJPG(String base64, String filename) {
            try { saveBytes(Base64.decode(base64, Base64.DEFAULT), filename, "image/jpeg");
                  toast("JPG saved to Downloads: " + filename); }
            catch (Exception e) { toast("Save failed: " + e.getMessage()); }
        }
        private void shareFile(String base64, String filename, String mime, boolean whatsapp) {
            // Report files: enforce extension matching the MIME type so the
            // receiving app (WhatsApp) always sees a real .jpg / .pdf.
            String ext = "image/jpeg".equals(mime) ? ".jpg"
                       : "application/pdf".equals(mime) ? ".pdf" : "";
            try {
                sendBytes(Base64.decode(base64, Base64.DEFAULT),
                          ensureExt(filename, ext), mime, whatsapp, "Share report");
            } catch (Exception e) { toast("Share failed: " + e.getMessage()); }
        }
        private String ensureExt(String filename, String ext) {
            String n = (filename == null || filename.trim().isEmpty()) ? "MoneyManager_Report" : filename.trim();
            n = n.replaceAll("[^A-Za-z0-9._-]", "_");
            if (!ext.isEmpty() && !n.toLowerCase().endsWith(ext)) {
                int dot = n.lastIndexOf('.');
                n = (dot > 0 ? n.substring(0, dot) : n) + ext;
            }
            return n;
        }
        private void sendBytes(byte[] data, String filename, String mime, boolean whatsapp, String chooserTitle) {
            try {
                File f = new File(FileShareProvider.sharedDir(MainActivity.this), filename);
                FileOutputStream o = new FileOutputStream(f); o.write(data); o.close();
                Uri uri = Uri.parse("content://com.moneymanagerpro.app.fileprovider/"
                        + Uri.encode(filename));
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType(mime);
                i.putExtra(Intent.EXTRA_STREAM, uri);
                i.putExtra(Intent.EXTRA_SUBJECT, "Money Manager Pro Report");
                i.setClipData(ClipData.newUri(getContentResolver(), filename, uri));
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                if (whatsapp) {
                    for (String pkg : new String[]{"com.whatsapp", "com.whatsapp.w4b"}) {
                        try {
                            grantUriPermission(pkg, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            Intent w = new Intent(i); w.setPackage(pkg);
                            w.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            startActivity(w); return;
                        } catch (Exception ignored) {}
                    }
                    toast("WhatsApp not found - choose an app to share");
                }
                Intent chooser = Intent.createChooser(i, chooserTitle);
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(chooser);
            } catch (Exception e) { toast("Share failed: " + e.getMessage()); }
        }
    }
    private void toast(final String m){ runOnUiThread(() -> Toast.makeText(this, m, Toast.LENGTH_LONG).show()); }
    private void saveBytes(byte[] data, String filename) throws Exception { saveBytes(data, filename, "application/json"); }
    private void saveBytes(byte[] data, String filename, String mime) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues v = new ContentValues();
            v.put(MediaStore.Downloads.DISPLAY_NAME, filename);
            v.put(MediaStore.Downloads.MIME_TYPE, mime);
            v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (uri == null) throw new IOException("Cannot create file");
            OutputStream o = getContentResolver().openOutputStream(uri); o.write(data); o.close();
        } else {
            File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS); if (dir != null) dir.mkdirs();
            FileOutputStream o = new FileOutputStream(new File(dir, filename)); o.write(data); o.close();
        }
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTheme(R.style.AppTheme);
        getWindow().setStatusBarColor(Color.parseColor("#06573B"));
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        Bridge bridge = new Bridge();
        web.addJavascriptInterface(bridge, "MoneyManagerAndroid");
        web.addJavascriptInterface(bridge, "AndroidBridge");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                return handleExternal(req.getUrl().toString());
            }
            @SuppressWarnings("deprecation")
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleExternal(url);
            }
            private boolean handleExternal(String url) {
                if (url == null) return false;
                String u = url.toLowerCase();
                if (u.startsWith("upi://") || u.startsWith("intent://") || u.startsWith("tel:") || u.startsWith("mailto:")) {
                    try {
                        Intent i;
                        if (u.startsWith("intent://")) {
                            i = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                        } else {
                            i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        }
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    } catch (Exception e) {
                        // Specific app (GPay/PhonePe) not installed -> fall back to any UPI app
                        try {
                            String q = url.substring(url.indexOf('?') + 1);
                            if (q.contains("#")) q = q.substring(0, q.indexOf('#'));
                            Intent i2 = new Intent(Intent.ACTION_VIEW, Uri.parse("upi://pay?" + q));
                            i2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(i2);
                        } catch (Exception e2) {
                            toast("No UPI app found. Install Google Pay or PhonePe.");
                        }
                    }
                    return true;
                }
                return false;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                try { startActivityForResult(p.createIntent(), REQ_FILE); return true; }
                catch (Exception e) { fileCallback = null; return false; }
            }
        });
        setContentView(web);
        if (b == null) web.loadUrl("file:///android_asset/index.html");
        else web.restoreState(b);
    }
    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_FILE && fileCallback != null) {
            Uri[] r = null;
            if (res == RESULT_OK && data != null && data.getData() != null) r = new Uri[]{data.getData()};
            fileCallback.onReceiveValue(r); fileCallback = null;
        }
    }
    @Override protected void onSaveInstanceState(Bundle o){ super.onSaveInstanceState(o); web.saveState(o); }
    @Override public void onBackPressed(){ if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
