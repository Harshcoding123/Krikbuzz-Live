import {useState} from 'react'
import {useNavigate,Link} from 'react-router-dom'
import api from '../services/api'
import {useAuth} from '../context/AuthContext'
function AuthPage({signup=false}){const [form,setForm]=useState({name:'',email:'',password:''});const [error,setError]=useState('');const {login}=useAuth();const navigate=useNavigate()
 const submit=async e=>{e.preventDefault();setError('');try{const r=await api.post('/api/auth/'+(signup?'signup':'login'),form);login(r.data.token,r.data.user);navigate('/profile')}catch(e){setError(e.response?.data?.message||'Authentication failed')}}
 return <main className="auth-layout"><form className="card auth-card" onSubmit={submit}><h1>{signup?'Create account':'Welcome back'}</h1>{signup&&<label>Name<input required value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/></label>}<label>Email<input type="email" required value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/></label><label>Password<input type="password" required minLength={8} value={form.password} onChange={e=>setForm({...form,password:e.target.value})}/></label>{error&&<div className="error" role="alert">{error}</div>}<button className="primary">{signup?'Sign up':'Login'}</button><p>{signup?<Link to="/login">Already have an account?</Link>:<Link to="/signup">Create a new account</Link>}</p></form></main>
}
export function LoginPage(){return <AuthPage/>}
export function SignupPage(){return <AuthPage signup/>}
