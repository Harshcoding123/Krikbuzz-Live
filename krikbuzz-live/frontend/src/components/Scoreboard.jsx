import {LiveIndicator} from './Common'
export default function Scoreboard({match,balls=[]}){if(!match)return null
return <section className="card scoreboard"><div className="match-head"><div><LiveIndicator/><span className="muted"> Match demo</span></div><b>{match.status}</b></div>
<div className="score-main"><div><span className="team-badge">IND</span><h2>{match.team1}</h2></div><div className="big-score">{match.totalRuns}<span>/{match.wickets}</span></div><div className="team-right"><span className="team-badge australia">AUS</span><h2>{match.team2}</h2></div></div>
<div className="score-meta"><b>{Math.floor(match.legalBalls/6)}.{match.legalBalls%6} overs</b><b>CRR {match.currentRunRate?.toFixed(2)||'0.00'}</b><b>{balls[0]?`Latest: ${balls[0].runs} run(s)`:''}</b></div></section>}
