import {Link,NavLink} from 'react-router-dom'
import {useAuth} from '../context/AuthContext'
export default function Navbar(){
 const {user,logout}=useAuth()
 return <nav className="navbar"><Link className="brand" to="/"><span>KR</span> Krikbuzz Live</Link>
 <button className="menu-label" aria-label="Open navigation">☰</button>
 <div className="navlinks">
 <NavLink to="/">Home</NavLink><NavLink to="/live">Live Matches</NavLink><NavLink to="/predictions">Predictions</NavLink>
 <NavLink to="/leaderboard">Leaderboard</NavLink><NavLink to="/chat">Fan Chat</NavLink>
 {user?<><NavLink to="/profile">{user.name}</NavLink><button className="link-button" onClick={logout}>Logout</button></>:<NavLink to="/login">Login</NavLink>}
 </div></nav>
}
