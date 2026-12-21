import {Routes,Route} from 'react-router-dom'
import Navbar from './components/Navbar'
import HomePage from './pages/HomePage'
import LivePage from './pages/LivePage'
import {LoginPage,SignupPage} from './pages/AuthPages'
import {PredictionsPage,LeaderboardPage,ChatPage,ProfilePage} from './pages/SimplePages'
export default function App(){return <><Navbar/><Routes><Route path="/" element={<HomePage/>}/><Route path="/live" element={<LivePage/>}/><Route path="/login" element={<LoginPage/>}/><Route path="/signup" element={<SignupPage/>}/><Route path="/predictions" element={<PredictionsPage/>}/><Route path="/leaderboard" element={<LeaderboardPage/>}/><Route path="/chat" element={<ChatPage/>}/><Route path="/profile" element={<ProfilePage/>}/></Routes></>}
