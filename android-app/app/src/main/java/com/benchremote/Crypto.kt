package com.benchremote
import android.util.Base64
import java.security.*
import javax.crypto.*
import javax.crypto.spec.*

// E2E simetrico: clave compartida derivada por PBKDF2 desde codigo de sala (6 digitos) + salt del servidor.
// Para E2E real navegador<->movil sin pasar por servidor usa WebRTC DTLS-SRTP (ver Peer.kt):
// el servidor solo ve SDP cifrado por TLS (WSS) y medios DTLS. Este AES-GCM cifra comandos de control.
object Crypto {
 fun keyFromCode(code:String,salt:ByteArray):SecretKey{
  val f=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
  val spec=PBEKeySpec(code.toCharArray(),salt,210_000,256)
  return SecretKeySpec(f.generateSecret(spec).encoded,"AES")
 }
 fun encrypt(key:SecretKey,plain:String):String{
  val iv=ByteArray(12).also{SecureRandom().nextBytes(it)}
  val c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE,key,GCMParameterSpec(128,iv))
  return Base64.encodeToString(iv+c.doFinal(plain.toByteArray(Charsets.UTF_8)),Base64.NO_WRAP)
 }
 fun decrypt(key:SecretKey,b64:String):String{
  val raw=Base64.decode(b64,Base64.NO_WRAP); val iv=raw.copyOfRange(0,12); val ct=raw.copyOfRange(12,raw.size)
  val c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.DECRYPT_MODE,key,GCMParameterSpec(128,iv))
  return String(c.doFinal(ct),Charsets.UTF_8)
 }
}
