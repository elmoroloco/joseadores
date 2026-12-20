package com.benchremote
import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.hardware.display.*
import android.media.*
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*
import org.webrtc.*

// Foreground service: sigue capturando con la app cerrada/minimizada (notificacion persistente obligatoria en Android 14).
class CaptureService: Service(){
 private var projection:MediaProjection?=null
 private var capturer:SurfaceTextureHelper?=null
 var videoSource:VideoSource?=null
 override fun onBind(i:Intent?)=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
  val code=intent!!.getIntExtra("code",0); val data:Intent=intent.getParcelableExtra("data")!!
  val mgr=getSystemService(MediaProjectionManager::class.java)
  projection=mgr.getMediaProjection(code,data)
  val ch=NotificationChannel("cap","BenchRemote",NotificationManager.IMPORTANCE_LOW)
  (getSystemService(NotificationManager::class.java)).createNotificationChannel(ch)
  val n=Notification.Builder(this,"cap").setContentTitle("Compartiendo pantalla").setContentText("Toca para detener").setSmallIcon(android.R.drawable.presence_video_online).build()
  // Android 14+: tipo mediaProjection
  startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
  Peer.startCapture(projection!!,this)
  projection!!.registerCallback(object:MediaProjection.Callback(){ override fun onStop(){ stopSelf() } },Handler(Looper.getMainLooper()))
  return START_NOT_STICKY
 }
 override fun onDestroy(){ projection?.stop(); Peer.stop(); super.onDestroy() }
}
