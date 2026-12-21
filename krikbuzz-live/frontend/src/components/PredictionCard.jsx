import api from '../services/api'
import {useAuth} from '../context/AuthContext'
import {useState} from 'react'
export default function PredictionCard({match}){const {user}=useAuth();const [status,setStatus]=useState('')
 const predict=async bucket=>{if(!user){setStatus('Please login to predict');return}const next=Math.floor((match?.legalBalls||0)/6)+1;try{await api.post('/api/matches/demo/predictions',{innings:match?.currentInnings||1,over:next,bucket});setStatus('Prediction saved!')}catch(e){setStatus(e.response?.data?.message||'Could not save prediction')}}
 return <section className="card prediction-card"><h2>Predict the next over</h2><p>Next over runs</p><div className="prediction-options">{['0-5','6-10','11+'].map(b=><button key={b} onClick={()=>predict(b)}>{b}</button>)}</div>{status&&<p role="status">{status}</p>}</section>}
