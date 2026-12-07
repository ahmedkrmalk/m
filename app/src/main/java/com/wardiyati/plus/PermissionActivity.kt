package com.wardiyati.plus
import android.Manifest; import android.content.Intent; import android.content.pm.PackageManager; import android.net.Uri; import android.os.Build; import android.os.Bundle; import android.os.PowerManager; import android.provider.Settings; import android.widget.Button; import android.widget.LinearLayout; import android.widget.TextView; import android.widget.Toast; import androidx.activity.result.contract.ActivityResultContracts; import androidx.appcompat.app.AppCompatActivity; import androidx.core.content.ContextCompat
class PermissionActivity: AppCompatActivity(){
  private var step=0; private var returning=false
  private val notifLauncher=registerForActivityResult(ActivityResultContracts.RequestPermission()){ next() }
  override fun onCreate(b:Bundle?){ super.onCreate(b)
    val layout=LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL; setPadding(48,96,48,48) }
    val tv=TextView(this).apply{ text="قبل ما نبدأ...\n\nالتطبيق محتاج الأذونات دي عشان التنبيهات ترن في معادها حتى لو الهاتف في وضع الخمول أو مقفول:\n\n- إرسال الإشعارات\n- التنبيهات الدقيقة (Exact Alarms)\n- تجاوز تحسين البطارية\n- العمل في الخلفية\n\nتنبيه الصلاة على النبي صلى الله عليه وسلم: صوت فقط - بدون أي إشعار."; textSize=17f }
    val btn=Button(this).apply{ text="ابدأ طلب الأذونات"; setOnClickListener{ step=0; next() } }
    layout.addView(tv); layout.addView(btn); setContentView(layout)
  }
  private fun next(){
    when(step){
      0->{ step=1; if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(this,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){ notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS); return } else next() }
      1->{ step=2; if(Build.VERSION.SDK_INT>=31){ val am=getSystemService(android.app.AlarmManager::class.java); if(!am.canScheduleExactAlarms()){ returning=true; startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply{ data=Uri.parse("package:$packageName") }); Toast.makeText(this,"فعّل: السماح بالتنبيهات الدقيقة",Toast.LENGTH_LONG).show(); return } }; next() }
      2->{ step=3; val pm=getSystemService(PowerManager::class.java); if(!pm.isIgnoringBatteryOptimizations(packageName)){ returning=true; startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply{ data=Uri.parse("package:$packageName") }); Toast.makeText(this,"اختر: السماح بتجاوز تحسين البطارية",Toast.LENGTH_LONG).show(); return }; next() }
      else->{ startActivity(Intent(this,MainActivity::class.java)); finish() }
    }
  }
  override fun onResume(){ super.onResume(); if(returning){ returning=false; next() } }
}
