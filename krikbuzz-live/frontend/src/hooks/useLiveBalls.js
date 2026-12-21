import {useEffect,useRef,useState} from 'react'
import {API_BASE} from '../services/api'
export function useLiveBalls(matchId='demo'){
 const [balls,setBalls]=useState([])
 const [connected,setConnected]=useState(false)
 const last=useRef(0)
 useEffect(()=>{
  let socket
  let stopped=false
  const connect=()=>{
   const wsUrl=API_BASE.replace(/^http/,'ws')+'/ws?matchId='+encodeURIComponent(matchId)+'&since='+last.current
   socket=new WebSocket(wsUrl)
   socket.onopen=()=>setConnected(true)
   socket.onclose=()=>{setConnected(false);if(!stopped)setTimeout(connect,1500)}
   socket.onmessage=e=>{const ball=JSON.parse(e.data);if(ball.seq>last.current){last.current=ball.seq;setBalls(prev=>[ball,...prev].filter((v,i,a)=>a.findIndex(x=>x.seq===v.seq)===i))}}
  }
  connect()
  return()=>{stopped=true;socket?.close()}
 },[matchId])
 return {balls,connected}
}
