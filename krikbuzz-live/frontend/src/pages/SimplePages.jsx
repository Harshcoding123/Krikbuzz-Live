import {useEffect,useState} from 'react'
import api from '../services/api'
import PredictionCard from '../components/PredictionCard'
import LeaderboardTable from '../components/LeaderboardTable'
import ChatWindow from '../components/ChatWindow'
import {useAuth} from '../context/AuthContext'
export function PredictionsPage(){const [match,setMatch]=useState(null);useEffect(()=>api.get('/api/matches/demo').catch(()=>{}),[]);useEffect(()=>api.get('/api/matches').then(r=>setMatch(r.data[0])),[]);return <main className="container page"><h1>Match predictions</h1><PredictionCard match={match}/></main>}
export function LeaderboardPage(){const [rows,setRows]=useState([]);useEffect(()=>api.get('/api/matches/demo/leaderboard').then(r=>setRows(r.data)),[]);return <main className="container page"><h1>Leaderboard</h1><section className="card"><LeaderboardTable rows={rows}/></section></main>}
export function ChatPage(){return <main className="container page"><h1>Fan Chat</h1><ChatWindow/></main>}
export function ProfilePage(){const {user,logout}=useAuth();return <main className="container page"><section className="card profile"><h1>{user?.name||'Guest profile'}</h1>{user?<><p>{user.email}</p><p>Role: {user.role}</p><button onClick={logout}>Logout</button></>:<p>Please login to access your profile.</p>}</section></main>}
