package com.benchremote
import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.*
import org.json.JSONObject
class MainActivity:Activity(){
 private val REQ=42
 override fun onCreate(b:Bundle?){
  val layout=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  val server=EditText(this).apply{hint="wss://tu-servidor:8443"; setText("wss://192.168.1.10:8443")}
  val room=EditText(this).apply{hint="Codigo sala (6 digitos)"}
  val btn=Button(this).apply{text="Iniciar compartir + control"}
  val help=TextView(this).apply{text="1) Activa Accesibilidad > BenchRemote\n2) Permiso grabacion pantalla\n3) Comparte el codigo con tu web"}
  layout.addView(server); layout.addView(room); layout.addView(btn); layout.addView(help); setContentView(layout)
  btn.setOnClickListener{
   Peer.Room.room=room.text.toString().ifBlank{"123456"}
   Peer.init(this,server.text.toString(),Peer.Room.room){ raw->
    try{ val o=JSONObject(raw); val svc=RemoteAccessibilityService.instance
     when(o.getString("cmd")){
      "tap"->svc?.tap(o.getDouble("x").toFloat(),o.getDouble("y").toFloat())
      "swipe"->svc?.swipe(o.getDouble("x1").toFloat(),o.getDouble("y1").toFloat(),o.getDouble("x2").toFloat(),o.getDouble("y2").toFloat())
      "back"->svc?.back(); "home"->svc?.home(); "recents"->svc?.recents()
      "media"->MediaCtl.cmd(this,o.getString("action"))
     }}catch(e:Exception){ e.printStackTrace() }
   }
   val mgr=getSystemService(MediaProjectionManager::class.java)
   startActivityForResult(mgr.createScreenCaptureIntent(),REQ)
  }
 }
 override fun onActivityResult(rc:Int,res:Int,data:Intent?){
  super.onActivityResult(rc,res,data)
  if(rc==REQ&&res==RESULT_OK){
   val i=Intent(this,CaptureService::class.java).apply{putExtra("code",res);putExtra("data",data)}
   startForegroundService(i)
  }
 }
}
