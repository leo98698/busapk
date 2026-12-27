package com.bustw.app;
import android.app.*;
import android.content.*;
import android.location.*;
import android.os.*;
public class GpsService extends Service implements LocationListener {
  public static double lat = 0, lon = 0;
  @override public int onStartCommand(Intent i, int f, int id) {
    NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
    if (Build.VERSION.SDK_INT >= 26) {
      nm.createNotificationChannel(new NotificationChannel("gps", "GPS", NotificationManager.IMPORTANCE_LOW));
    }
    Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "gps") : new Notification.Builder(this);
    startForeground(1, b.setContentTitle("Bus TW GPS").setSmallIcon(android.R.drawable.ic_menu_mylocation).build());
    try {
      LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
      lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 1f, this);
      lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 3000, 5f, this);
    } catch (Exception e) {}
    return START_STICKY;
  }
  @override public void onLocationChanged(Location l) {
    lat = l.getLatitude();
    lon = l.getLongitude();
  }
  @Override public IBinder onBind(Intent i) { return null; }
}
