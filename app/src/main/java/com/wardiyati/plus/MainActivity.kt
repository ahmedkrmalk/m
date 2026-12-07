package com.wardiyati.plus
import android.annotation.SuppressLint; import android.content.Intent; import android.os.Bundle; import android.webkit.JavascriptInterface; import android.webkit.WebView; import android.webkit.WebViewClient; import androidx.appcompat.app.AppCompatActivity
class MainActivity: AppCompatActivity(){
  private lateinit var web:WebView
  @SuppressLint("SetJavaScriptEnabled")
  override fun onCreate(b:Bundle?){ super.onCreate(b)
    web=WebView(this); setContentView(web)
    web.settings.javaScriptEnabled=true; web.settings.domStorageEnabled=true; web.settings.databaseEnabled=true; web.settings.mediaPlaybackRequiresUserGesture=false
    web.webViewClient=WebViewClient(); web.addJavascriptInterface(NativeBridge(),"WardiyatiNative")
    web.loadUrl("file:///android_asset/index.html")
    AlarmScheduler.scheduleAll(this)
  }
  inner class NativeBridge{
    @JavascriptInterface fun scheduleEvents(json:String):String{ AlarmScheduler.saveEvents(this@MainActivity,json); AlarmScheduler.scheduleAll(this@MainActivity); return "scheduled" }
    @JavascriptInterface fun showNotification(msg:String,mode:String){ if(msg.contains("صل") && msg.contains("النبي")) return; Notifier.post(this@MainActivity,"native_"+System.currentTimeMillis(),msg,"normal",mode) }
    @JavascriptInterface fun openAlarmSettings(){ startActivity(Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply{ data=android.net.Uri.parse("package:$packageName") }) }
    @JavascriptInterface fun onAppReady(){ AlarmScheduler.scheduleAll(this@MainActivity) }
  }
  override fun onResume(){ super.onResume(); AlarmScheduler.scheduleAll(this) }
}
