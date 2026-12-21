import {useEffect,useState} from 'react'
import api from '../services/api'
import Scoreboard from '../components/Scoreboard'
import BallCommentary from '../components/BallCommentary'
import PredictionCard from '../components/PredictionCard'
import AskMatch from '../components/AskMatch'
import {useLiveBalls} from '../hooks/useLiveBalls'
export default function LivePage(){const [match,setMatch]=useState(null);const {balls,connected}=useLiveBalls('demo')
 useEffect(()=>{api.get('/api/matches').then(r=>setMatch(r.data.find(m=>m.id==='demo')||r.data[0]))},[])
 useEffect(()=>{if(!match)return;const t=setInterval(()=>api.get('/api/matches').then(r=>setMatch(r.data.find(m=>m.id==='demo')||r.data[0])),2500);return()=>clearInterval(t)},[match?.id])
 return <main className="container"><div className="connection">{connected?'Live connection':'Reconnecting...'}</div><Scoreboard match={match} balls={balls}/><div className="dashboard-grid"><section className="card"><h2>Ball-by-ball</h2><BallCommentary balls={balls}/></section><aside><PredictionCard match={match}/><AskMatch/></aside></div></main>}
