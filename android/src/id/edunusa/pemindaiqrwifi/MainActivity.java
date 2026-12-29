package id.edunusa.pemindaiqrwifi;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private PermissionRequest pendingPermission;
    private static final int REQ_CAMERA = 1001;
    private static final int REQ_FILE = 1002;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                // Kamera untuk memindai QR: minta izin runtime dulu bila belum diberikan
                if (checkSelfPermission(Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED) {
                    request.grant(request.getResources());
                } else {
                    pendingPermission = request;
                    requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA);
                }
            }

            @Override
            public boolean onShowFileChooser(WebView view,
                    ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                try {
                    startActivityForResult(
                            Intent.createChooser(intent, "Pilih Gambar QR"), REQ_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }
        });
        setContentView(web);
        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl("file:///android_asset/index.html");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
            int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CAMERA && pendingPermission != null) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pendingPermission.grant(pendingPermission.getResources());
            } else {
                pendingPermission.deny();
            }
            pendingPermission = null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_FILE && fileCallback != null) {
            // Baca gambar di sisi native: File dari pemilih foto Android kadang
            // gagal dimuat WebView lewat blob URL ("Gambar tidak bisa dibuka").
            // Di sini gambar dikecilkan (maks 2000px), diputar sesuai EXIF,
            // lalu dikirim ke halaman sebagai data URL JPEG.
            final Uri uri = (resultCode == RESULT_OK && data != null) ? data.getData() : null;
            fileCallback.onReceiveValue(null);
            fileCallback = null;
            if (uri != null) kirimGambarKeHalaman(uri);
        }
    }


    private void kirimGambarKeHalaman(final Uri uri) {
        new Thread(new Runnable() {
            @Override public void run() {
                String js;
                try {
                    int orientasi = ExifInterface.ORIENTATION_NORMAL;
                    InputStream exifIn = getContentResolver().openInputStream(uri);
                    if (exifIn != null) {
                        try {
                            orientasi = new ExifInterface(exifIn).getAttributeInt(
                                    ExifInterface.TAG_ORIENTATION,
                                    ExifInterface.ORIENTATION_NORMAL);
                        } catch (Exception ignored) {}
                        exifIn.close();
                    }
                    BitmapFactory.Options batas = new BitmapFactory.Options();
                    batas.inJustDecodeBounds = true;
                    InputStream in1 = getContentResolver().openInputStream(uri);
                    BitmapFactory.decodeStream(in1, null, batas);
                    if (in1 != null) in1.close();
                    if (batas.outWidth <= 0 || batas.outHeight <= 0)
                        throw new Exception("format tidak dikenal");
                    int sampel = 1;
                    while (Math.max(batas.outWidth, batas.outHeight) / (sampel * 2) >= 2000)
                        sampel *= 2;
                    BitmapFactory.Options opt = new BitmapFactory.Options();
                    opt.inSampleSize = sampel;
                    InputStream in2 = getContentResolver().openInputStream(uri);
                    Bitmap bmp = BitmapFactory.decodeStream(in2, null, opt);
                    if (in2 != null) in2.close();
                    if (bmp == null) throw new Exception("gagal decode");
                    int maks = Math.max(bmp.getWidth(), bmp.getHeight());
                    if (maks > 2000) {
                        float skala = 2000f / maks;
                        bmp = Bitmap.createScaledBitmap(bmp,
                                Math.round(bmp.getWidth() * skala),
                                Math.round(bmp.getHeight() * skala), true);
                    }
                    Matrix m = new Matrix();
                    if (orientasi == ExifInterface.ORIENTATION_ROTATE_90) m.postRotate(90);
                    else if (orientasi == ExifInterface.ORIENTATION_ROTATE_180) m.postRotate(180);
                    else if (orientasi == ExifInterface.ORIENTATION_ROTATE_270) m.postRotate(270);
                    else if (orientasi == ExifInterface.ORIENTATION_FLIP_HORIZONTAL) m.postScale(-1, 1);
                    else if (orientasi == ExifInterface.ORIENTATION_FLIP_VERTICAL) m.postScale(1, -1);
                    if (!m.isIdentity())
                        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    bmp.compress(Bitmap.CompressFormat.JPEG, 92, out);
                    String b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
                    js = "window.__gambarDariGaleri && window.__gambarDariGaleri("
                            + "'data:image/jpeg;base64," + b64 + "')";
                } catch (Exception e) {
                    String alasan = e.getMessage() == null ? "" : e.getMessage().replace("'", "");
                    js = "window.__gambarGaleriGagal && window.__gambarGaleriGagal('" + alasan + "')";
                }
                final String jsFinal = js;
                runOnUiThread(new Runnable() {
                    @Override public void run() { web.evaluateJavascript(jsFinal, null); }
                });
            }
        }).start();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (web != null) web.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
