export function LoadingSpinner(){return <div className="spinner" role="status" aria-label="Loading"/>}
export function ErrorMessage({message}){return message?<div className="error" role="alert">{message}</div>:null}
export function EmptyState({text='No data available'}){return <div className="empty">{text}</div>}
export function LiveIndicator(){return <span className="live"><i/> LIVE</span>}
