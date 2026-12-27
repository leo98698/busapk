package com.bustw.app;
import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Rational;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
public class MainActivity extends Activity {
  WebView wv;
  Handler h = new Handler(Looper.getMainLooper());
  @Override protected void onCreate(Bundle s) {
    super.onCreate(s);
    wv = new WebView(this);
    setContentView(wv);
    WebSettings ws = wv.getSettings();
    ws.setJavaScriptEnabled(true);
    ws.setDomStorageEnabled(true);
    ws.setAllowFileAccess(true);
    ws.setMediaPlaybackRequiresUserGesture(false);
    wv.addJavascriptInterface(new Object() {
      @JavascriptInterface public void pip() {
        if (Build.VERSION.SDK_INT >= 24) {
          try {
            enterPictureInPictureMode(new PictureInPictureParams.Builder().setAspectRatio(new Rational(360, 230)).build());
          } catch (Exception e) {}
        }
      }
    }, "AndroidApp");
    wv.loadUrl("file:///android_asset/index.html");
    if (Build.VERSION.SDK_INT >= 23) {
      requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_BACKGROUND_LOCATION"}, 1);
    }
    if (Build.VERSION.SDK_INT >= 26) {
      startForegroundService(new Intent(this, GpsService.class));
    } else {
      startService(new Intent(this, GpsService.class));
    }
    h.postDelayed(new Runnable() {
      @Override public void run() {
        if (GpsService.lat != 0) {
          wv.evaluateJavascript("if(typeof find==='function')find(" + GpsService.lat + "," + GpsService.lon + ")", null);
        }
        h.postDelayed(this, 1500);
      }
    }, 1500);
  }
  @Override public void onPictureInPictureModeChanged(boolean inPiP, Configuration c) {
    super.onPictureInPictureModeChanged(inPiP, c);
    wv.evaluateJavascript("if(document.querySelector('.ctrl'))document.querySelector('.ctrl').style.display='" + (inPiP ? "none" : "block") + "';if(document.querySelector('.bell-box'))document.querySelector('.bell-box').style.display='" + (inPiP ? "none" : "block") + "';", null);
  }
}
