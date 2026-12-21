import {Link} from 'react-router-dom'
import {LiveIndicator} from './Common'
export default function MatchCard({match}){return <article className="card match-card"><div className="match-head"><LiveIndicator/><b>{match.status}</b></div>
<div className="teams"><div><span className="team-badge">IND</span><strong>{match.team1}</strong></div><span className="vs">vs</span><div><span className="team-badge australia">AUS</span><strong>{match.team2}</strong></div></div>
<div className="score">{match.totalRuns}/{match.wickets}<small>{Math.floor(match.legalBalls/6)}.{match.legalBalls%6} overs</small></div>
<Link className="primary" to="/live">Open match</Link></article>}
