package com.antoshy.waiternotebook;
import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.*;
import android.provider.Settings;
import android.media.AudioAttributes;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;
@CapacitorPlugin(name="OrderVibration")
public class OrderVibrationPlugin extends Plugin {
 @PluginMethod public void vibrate(PluginCall call) {
  try {
   Context c=getContext();
   Vibrator v=Build.VERSION.SDK_INT>=31 ? ((VibratorManager)c.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)).getDefaultVibrator() : (Vibrator)c.getSystemService(Context.VIBRATOR_SERVICE);
   JSObject r=new JSObject();
   boolean permission=c.checkSelfPermission(Manifest.permission.VIBRATE)==PackageManager.PERMISSION_GRANTED;
   boolean motor=v!=null && v.hasVibrator();
   boolean amplitude=motor && Build.VERSION.SDK_INT>=26 && v.hasAmplitudeControl();
   r.put("permission",permission); r.put("motor",motor); r.put("amplitude",amplitude);
   r.put("sdk",Build.VERSION.SDK_INT);
   r.put("touch",Settings.System.getInt(c.getContentResolver(),Settings.System.HAPTIC_FEEDBACK_ENABLED,-1));
   r.put("requested",false);
   if(permission && motor) {
    int ms=Math.max(20,Math.min(1000,call.getInt("duration",100)));
    int strength=Math.max(1,Math.min(255,call.getInt("strength",255)));
    if(Build.VERSION.SDK_INT>=33) v.vibrate(VibrationEffect.createOneShot(ms,amplitude?strength:VibrationEffect.DEFAULT_AMPLITUDE),new VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_TOUCH).build());
    else if(Build.VERSION.SDK_INT>=26) v.vibrate(VibrationEffect.createOneShot(ms,amplitude?strength:VibrationEffect.DEFAULT_AMPLITUDE),new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build());
    else v.vibrate(ms);
    r.put("requested",true);
   }
   call.resolve(r);
  } catch(Exception e) { call.reject(e.toString()); }
 }
}
