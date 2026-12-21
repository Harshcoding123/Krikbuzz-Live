import api from '../services/api'
import {useState} from 'react'
export default function AskMatch(){const [question,setQuestion]=useState('Who is the top scorer?');const [answer,setAnswer]=useState('');const [loading,setLoading]=useState(false)
 const ask=async e=>{e.preventDefault();setLoading(true);try{const r=await api.post('/api/matches/demo/ask',{question});setAnswer(r.data.answer)}catch(e){setAnswer(e.response?.data?.message||'Could not ask match')}finally{setLoading(false)}}
 return <section className="card ask"><h2>Ask the match</h2><form onSubmit={ask}><label htmlFor="question">Question</label><input id="question" value={question} onChange={e=>setQuestion(e.target.value)}/><button disabled={loading}>{loading?'Thinking...':'Ask AI'}</button></form>{answer&&<div className="answer">{answer}</div>}</section>}
