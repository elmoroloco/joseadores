// Servidor TLS/WSS de signaling. Uso: openssl req -x509 -newkey rsa:2048 -keyout key.pem -out cert.pem -days 365 -nodes
// Luego: HOST=0.0.0.0 PORT=8443 KEY=key.pem CERT=cert.pem node signaling.mjs
import {createServer} from 'https'; import {readFileSync} from 'fs'; import {WebSocketServer} from 'ws';
const port=+(process.env.PORT||8443), host=process.env.HOST||'0.0.0.0';
const opts={key:readFileSync(process.env.KEY||'key.pem'),cert:readFileSync(process.env.CERT||'cert.pem')};
const srv=createServer(opts,(req,res)=>{ // sirve la web por HTTPS en el mismo puerto
  if(req.url==='/'||req.url==='/index.html'){res.writeHead(200,{'Content-Type':'text/html'});return res.end(readFileSync(new URL(process.env.WEB_DIR?('file://'+process.env.WEB_DIR+'/index.html'):'../public/index.html',import.meta.url)));}
  res.writeHead(404);res.end();
});
const rooms=new Map(); // room -> Set<ws>
const wss=new WebSocketServer({server:srv});
wss.on('connection',ws=>{
 ws.on('message',buf=>{
  let m; try{m=JSON.parse(buf)}catch{return}
  if(m.type==='join'){ ws._room=m.room; if(!rooms.has(m.room))rooms.set(m.room,new Set()); rooms.get(m.room).add(ws); return; }
  const set=rooms.get(m.room); if(!set)return;
  for(const peer of set){ if(peer!==ws&&peer.readyState===1) peer.send(JSON.stringify(m)); }
 });
 ws.on('close',()=>{const s=rooms.get(ws._room); if(s){s.delete(ws); if(!s.size)rooms.delete(ws._room);}});
});
srv.listen(port,host,()=>console.log(`WSS+HTTPS https://${host}:${port}`));
