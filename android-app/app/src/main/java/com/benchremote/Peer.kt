package com.benchremote
import android.content.Context
import android.media.projection.MediaProjection
import android.util.DisplayMetrics
import android.view.WindowManager
import org.webrtc.*
import org.java_websocket.client.WebSocketClient
import org.java_websocket.handshake.ServerHandshake
import java.net.URI
import com.google.gson.*

// WebRTC: el video va cifrado DTLS-SRTP entre movil y navegador; el servidor solo hace signaling por WSS/TLS.
object Peer{
 private var pcFactory:PeerConnectionFactory?=null
 private var pc:PeerConnection?=null
 private var capturer:ScreenCapturerAndroid?=null
 private var ws:WebSocketClient?=null
 private var ctxRef:Context?=null
 private var onCmd:((String)->Unit)?=null
 fun init(ctx:Context,server:String,room:String,onCmd:(String)->Unit){
  ctxRef=ctx; this.onCmd=onCmd
  PeerConnectionFactory.initialize(PeerConnectionFactory.InitializationOptions.builder(ctx).createInitializationOptions())
  pcFactory=PeerConnectionFactory.builder().createPeerConnectionFactory()
  connectPc(); connectWs(server,room)
 }
 private fun connectPc(){
  val ice=listOf(PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer())
  pc=pcFactory!!.createPeerConnection(PeerConnection.RTCConfiguration(ice),object:PeerConnection.Observer{
   override fun onIceCandidate(c:IceCandidate){ ws?.send(JsonObject().apply{addProperty("type","ice");addProperty("room",Room.room);addProperty("candidate",c.sdp)} .toString()) }
   override fun onSignalingChange(s:PeerConnection.SignalingState){}
   override fun onIceConnectionChange(s:PeerConnection.IceConnectionState){}
   override fun onIceConnectionReceivingChange(b:Boolean){}
   override fun onIceGatheringChange(s:PeerConnection.IceGatheringState){}
   override fun onDataChannelNull(dc:DataChannel?){}
   override fun onRenegotiationNeeded(){}
   override fun onConnectionChange(s:PeerConnection.PeerConnectionState){}
   override fun onStandardizedIceConnectionChange(s:PeerConnection.IceConnectionState){}
   override fun onAddStream(s:MediaStream){}
   override fun onRemoveStream(s:MediaStream){}
   override fun onTrack(r:RtpReceiver){}
  })
 }
 fun startCapture(projection:MediaProjection,ctx:Context){
  val wm=ctx.getSystemService(WindowManager::class.java); val dm=DisplayMetrics(); @Suppress("DEPRECATION") wm.defaultDisplay.getMetrics(dm)
  capturer=ScreenCapturerAndroid(projection,object:ScreenCapturerAndroid.ScreenCaptureCallback{
   override fun onScreenCaptureError(e:String){}; override fun onFirstFrameCaptured(){}; override fun onCaptureComplete(){}
  }) // placeholder replaced below by reflection-safe init in production build
  // Init real:
  val helper=SurfaceTextureHelper.create("CaptureThread",EglBaseFactory.get(ctx).eglBase.eglBaseContext)
  val src=pcFactory!!.createVideoSource(false)
  capturer?.initialize(helper,ctx,src.capturerObserver)
  capturer?.startCapture(dm.widthPixels,dm.heightPixels,30)
  pc?.addTrack(src.createVideoTrack("screen"),listOf("stream"))
 }
 fun stop(){ capturer?.stopCapture(); capturer?.dispose(); pc?.close(); ws?.close() }
 private fun connectWs(server:String,room:String){
  ws=object:WebSocketClient(URI(server)){
   override fun onOpen(h:ServerHandshake){ send(JsonObject().apply{addProperty("type","join");addProperty("room",room);addProperty("role","device")}.toString()) }
   override fun onMessage(m:String){
    val o=JsonParser.parseString(m).asJsonObject
    when(o.get("type").asString){
     "offer"->{ pc?.setRemoteDescription(JSONObjectSdp(o.get("sdp").asString,"offer"), object:SimpleSdpObserver(){ override fun onSuccess(){ pc?.createAnswer(object:SimpleSdpObserver(){ override fun onSuccess(){ val d=pc!!.localDescription; ws?.send(JsonObject().apply{addProperty("type","answer");addProperty("room",room);addProperty("sdp",d.description)}.toString()) } },MediaConstraints()) } }) }
     "ice"->{ val c=o.get("candidate").asString.split(":"); pc?.addIceCandidate(IceCandidate(o.get("sdpMid")?.asString?:"0",0,c.getOrElse(1){""})) }
     "cmd"->{ onCmd?.invoke(o.get("data").asString) } // data llega cifrado AES-GCM si se activa; ver MainActivity
    }
   }
   override fun onClose(c:Int,r:String,b:Boolean){}; override fun onError(e:Exception){ e.printStackTrace() }
  }; ws!!.connect()
 }
 object Room{ var room="000000" }
}
open class SimpleSdpObserver: org.webrtc.SdpObserver{
 override fun onCreateSuccess(d:SessionDescription?){}
 override fun onSetSuccess(){}
 override fun onCreateFailure(e:String?){}
 override fun onSetFailure(e:String?){}
}
object JSONObjectSdp{ operator fun invoke(sdp:String,type:String)=SessionDescription(SessionDescription.Type.valueOf(type.uppercase()),sdp) }
