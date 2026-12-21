import {useEffect,useState} from 'react'
import api from '../services/api'
import MatchCard from '../components/MatchCard'
import {LoadingSpinner,ErrorMessage} from '../components/Common'
export default function HomePage(){const [matches,setMatches]=useState([]);const [loading,setLoading]=useState(true);const [error,setError]=useState('')
 useEffect(()=>{api.get('/api/matches').then(r=>setMatches(r.data)).catch(e=>setError(e.message)).finally(()=>setLoading(false))},[])
 return <main><section className="hero"><div><span className="eyebrow">LIVE CRICKET, EVERY BALL</span><h1>Your match centre<br/><em>for the moments.</em></h1><p>Live scores, predictions and fan conversation — all in real time.</p></div></section><section className="container"><h2 className="section-title">Live matches</h2>{loading?<LoadingSpinner/>:<><ErrorMessage message={error}/>{matches.map(m=><MatchCard key={m.id} match={m}/>)}</>}</section></main>}
