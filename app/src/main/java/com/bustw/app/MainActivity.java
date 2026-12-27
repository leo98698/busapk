package com.bustw.app;
import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.util.Rational;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import java.util.Locale;
public class MainActivity extends Activity {
  WebView wv; TextToSpeech tts; Handler h = new Handler(Looper.getMainLooper());
  @Override protected void onCreate(Bundle s) {
    super.onCreate(s); wv = new WebView(this); setContentView(wv);
    tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
      @Override public void onInit(int st) { if (st == TextToSpeech.SUCCESS) tts.setLanguage(Locale.TAIWAN); }
    });
    WebSettings ws = wv.getSettings(); ws.setJavaScriptEnabled(true);
    ws.setDomStorageEnabled(true); ws.setAllowFileAccess(true);
    ws.setMediaPlaybackRequiresUserGesture(false);
    wv.addJavascriptInterface(new Object() {
      @JavascriptInterface public void pip() {
        if (Build.VERSION.SDK_INT >= 24) try { enterPictureInPictureMode(new PictureInPictureParams.Builder().setAspectRatio(new Rational(360, 230)).build()); } catch (Exception e) {}
      }
      @JavascriptInterface public void speak(String t) {
        if (tts != null) tts.speak(t, TextToSpeech.QUEUE_FLUSH, null, "bus");
      }
    }, "AndroidApp");
    wv.loadUrl("file:///android_asset/index.html");
    if (Build.VERSION.SDK_INT >= 23) requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_BACKGROUND_LOCATION"}, 1);
    if (Build.VERSION.SDK_INT >= 26) startForegroundService(new Intent(this, GpsService.class)); else startService(new Intent(this, GpsService.class));
    h.postDelayed(new Runnable() { @Override public void run() {
      if (GpsService.lat != 0) wv.evaluateJavascript("if(typeof find==='function')find("+GpsService.lat+","+GpsService.lon+")", null);
      h.postDelayed(this, 1500);
    }}, 1500);
  }
  @Override public void onPictureInPictureModeChanged(boolean p, Configuration c) {
    super.onPictureInPictureModeChanged(p, c);
    String js = "document.body.style.padding='"+(p?"4px":"12px")+"';";
    js += "document.querySelector('.card').style.padding='"+(p?"6px 10px":"18px")+"';";
    js += "document.querySelector('.badge').style.display='"+(p?"none":"inline-block")+"';";
    js += "document.querySelector('.ctrl').style.display='"+(p?"none":"block")+"';";
    js += "document.querySelector('.bell-box').style.display='"+(p?"none":"block")+"';";
    js += "sname.style.fontSize='"+(p?"22px":"36px")+"';sname.style.margin='"+(p?"2px 0":"10px 0")+"';";
    js += "document.querySelectorAll('.b').forEach(e=='"+(p?"13px":"20px")+"';e.style.padding='"+(p?"2px 8px":"6px 14px")+"';e.style.margin='2px 4px 2px 0';});";
    wv.evaluateJavascript(js, null);
  }
  @Override protected void onDestroy() { if (tts != null) { tts.stop(); tts.shutdown(); } super.onDestroy(); }
}
