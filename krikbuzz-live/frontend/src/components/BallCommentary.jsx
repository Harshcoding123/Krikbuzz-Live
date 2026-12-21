import {EmptyState} from './Common'
export default function BallCommentary({balls=[]}){if(!balls.length)return <EmptyState text="Waiting for live deliveries..."/>
return <div className="ball-list">{balls.map(b=><article className="ball-row" key={b.seq}><div className={`ball-number ${b.wicket?'wicket':''}`}>{b.wicket?'W':b.runs===4?'4':b.runs===6?'6':b.runs||'•'}</div>
<div><b>{b.over}.{b.ball}</b><p>{b.commentary}</p></div><span className="seq">#{b.seq}</span></article>)}</div>}
