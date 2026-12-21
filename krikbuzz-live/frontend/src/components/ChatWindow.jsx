import api from '../services/api'
import {useAuth} from '../context/AuthContext'
import {useEffect,useRef,useState} from 'react'
export default function ChatWindow(){
 const {user}=useAuth();const [messages,setMessages]=useState([]);const [text,setText]=useState('');const [error,setError]=useState('')
 const load=()=>api.get('/api/matches/demo/chat').then(r=>setMessages(r.data.reverse())).catch(()=>{})
 useEffect(()=>{load()},[])
 useEffect(()=>{
  const wsUrl=(api.defaults.baseURL||'http://localhost:8080').replace(/^http/,'ws')+'/ws?matchId=demo&since=0'
  const socket=new WebSocket(wsUrl)
  socket.onmessage=e=>{const event=JSON.parse(e.data);if(event.type==='chat')setMessages(prev=>[...prev,{id:Date.now(),username:event.username,text:event.text,timestamp:event.timestamp}])}
  return()=>socket.close()
 },[])
 const send=async e=>{e.preventDefault();if(!user){setError('Please login to chat');return}try{const r=await api.post('/api/matches/demo/chat',{text});setMessages(prev=>[...prev,r.data]);setText('');setError('')}catch(e){setError(e.response?.data?.message||'Could not send message')}}
 return <section className="card chat-window"><div className="chat-messages" aria-live="polite">{messages.map(m=><div className="chat-message" key={m.id}><b>{m.username}</b><p>{m.text}</p><small>{m.timestamp?new Date(m.timestamp).toLocaleTimeString():''}</small></div>)}</div>
 {error&&<div className="error" role="alert">{error}</div>}<form onSubmit={send}><label className="sr-only" htmlFor="chat">Chat message</label><input id="chat" value={text} onChange={e=>setText(e.target.value)} placeholder="Say something..." maxLength={500}/><button>Send</button></form></section>
}
