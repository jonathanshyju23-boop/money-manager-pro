package com.moneymanagerpro.app;
import android.content.*;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;
import java.util.Locale;

/**
 * Serves shared files (report JPG/PDF, backup JSON) from cacheDir/shared.
 * v3.2 fix: getType() previously returned "application/json" for EVERY file,
 * so WhatsApp received the JPG/PDF report as a JSON document it could not
 * display. Type is now derived from the file extension, and query() reports
 * the real display name + size so receiving apps show the correct file.
 */
public class FileShareProvider extends ContentProvider {
    public boolean onCreate(){ return true; }

    static File sharedDir(Context ctx){
        File d = new File(ctx.getCacheDir(), "shared");
        if (!d.exists()) d.mkdirs();
        return d;
    }
    static String safeName(Uri uri){
        String n = uri.getLastPathSegment();
        if (n == null) n = "file";
        return n.replaceAll("[^A-Za-z0-9._-]", "_");
    }
    static String mimeFor(String name){
        String n = name.toLowerCase(Locale.US);
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".pdf")) return "application/pdf";
        if (n.endsWith(".json")) return "application/json";
        return "application/octet-stream";
    }

    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File f = new File(sharedDir(getContext()), safeName(uri));
        if (!f.exists()) { // legacy location (pre-3.2 cache root)
            File old = new File(getContext().getCacheDir(), safeName(uri));
            if (old.exists()) f = old;
        }
        return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
    }
    public String getType(Uri uri){ return mimeFor(safeName(uri)); }
    public Cursor query(Uri uri, String[] projection, String sel, String[] args, String sort){
        String name = safeName(uri);
        File f = new File(sharedDir(getContext()), name);
        if (!f.exists()) f = new File(getContext().getCacheDir(), name);
        MatrixCursor c = new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
        c.addRow(new Object[]{name, f.exists() ? f.length() : 0L});
        return c;
    }
    public Uri insert(Uri u, ContentValues v){ return null; }
    public int delete(Uri u, String s, String[] a){ return 0; }
    public int update(Uri u, ContentValues v, String s, String[] a){ return 0; }
}
