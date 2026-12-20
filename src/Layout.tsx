import { useState, type FormEvent } from 'react'
import { NavLink, Outlet, useLocation } from 'react-router-dom'
import { LayoutDashboard,Users,Network,CalendarCheck,ClipboardCheck,UserCheck,Trophy,MessageSquare,FileText,Archive,KeyRound,Settings,Bell,Menu,PanelLeftClose } from 'lucide-react'
import { authApi } from './services/immapaApi'
import { tokenStorage } from './services/apiClient'
import { Modal, Field, inp, btn, btn2 } from './ui'
export const nav=[
 ['/','Dashboard',LayoutDashboard],['/anggota','Data Anggota',Users],['/divisi','Data Divisi',Network],['/proker','Program Kerja',CalendarCheck],
 ['/pengawasan','Pengawasan Proker',ClipboardCheck],['/evaluasi','Evaluasi Anggota',UserCheck],['/penghargaan','Penghargaan',Trophy],
 ['/aspirasi-anggota','Aspirasi Anggota',MessageSquare],['/laporan','Laporan',FileText],['/arsip','Arsip Kabinet',Archive],
 ['/akses','Pengaturan Akses',KeyRound],['/pengaturan','Pengaturan',Settings]] as const
export default function Layout(){
 const [col,setCol]=useState(false); const [open,setOpen]=useState(false); const {pathname}=useLocation()
 const [authModal,setAuthModal]=useState(false); const [authErr,setAuthErr]=useState(''); const [user,setUser]=useState(()=>tokenStorage.getUser())
 const title=nav.find(n=>n[0]===pathname)?.[1]??'IMMAPA'
 const onLogin=async(e:FormEvent)=>{e.preventDefault(); setAuthErr(''); const fd=new FormData(e.target as HTMLFormElement)
  try{const res=await authApi.login(String(fd.get('u')||''),String(fd.get('p')||'')); setUser(res.user); setAuthModal(false)}
  catch(err){setAuthErr(err instanceof Error?err.message:'Login gagal')}}
 const onLogout=async()=>{await authApi.logout(); setUser(null); setAuthModal(false)}
 return <div className="min-h-screen">
  {open&&<div className="fixed inset-0 z-30 bg-black/30 lg:hidden" onClick={()=>setOpen(false)}/>}
  <aside className={`fixed inset-y-0 left-0 z-40 flex flex-col bg-[#0f2447] text-slate-200 transition-all ${col?'lg:w-16':'lg:w-64'} w-64 ${open?'translate-x-0':'-translate-x-full lg:translate-x-0'}`}>
   <div className="flex h-16 items-center justify-between px-4"><span className={`font-bold text-white ${col?'lg:hidden':''}`}>IMMAPA</span>
    <button className="hidden lg:block" onClick={()=>setCol(!col)} aria-label="Ciutkan sidebar"><PanelLeftClose size={18} className={col?'rotate-180':''}/></button></div>
   <nav className="flex-1 space-y-1 overflow-y-auto px-2 pb-4">{nav.map(([to,label,Icon])=>
    <NavLink key={to} to={to} end={to==='/'} onClick={()=>setOpen(false)} title={label} className={({isActive})=>`flex items-center gap-3 rounded-lg px-3 py-2 text-sm ${isActive?'bg-blue-600 text-white':'hover:bg-white/10'}`}>
     <Icon size={18} className="shrink-0"/><span className={col?'lg:hidden':''}>{label}</span></NavLink>)}</nav>
  </aside>
  <div className={`transition-all ${col?'lg:pl-16':'lg:pl-64'}`}>
   <header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-slate-200 bg-white px-4 lg:px-8">
    <div className="flex items-center gap-3"><button className="lg:hidden" onClick={()=>setOpen(true)} aria-label="Menu"><Menu/></button><h1 className="font-semibold">{title}</h1></div>
    <div className="flex items-center gap-4"><Bell size={20} className="text-slate-500"/>
     <button type="button" onClick={()=>setAuthModal(true)} className="flex items-center gap-2 text-left"><div className="flex h-9 w-9 items-center justify-center rounded-full bg-blue-600 text-sm text-white">{user?user.fullName.slice(0,2).toUpperCase():'SJ'}</div>
      <div className="hidden text-sm sm:block"><p className="font-medium leading-4">{user?user.fullName:'Sekjen (contoh)'}</p><p className="text-xs text-emerald-600">{user?user.role:'Owner'}</p></div></button></div>
   </header>
   <main className="p-4 lg:p-8"><Outlet/></main>
   <footer className="px-8 pb-6 text-xs text-slate-400">{user?`Terhubung ke API (${user.username})`:'Mode demo: data contoh lokal, klik profil untuk login API.'}</footer>
   {authModal&&<Modal title={user?'Akun Terhubung':'Masuk ke Backend API'} onClose={()=>setAuthModal(false)}>
    {user?<div className="space-y-3 text-sm"><p>Masuk sebagai <b>{user.fullName}</b> ({user.role})</p><div className="flex justify-end gap-2"><button type="button" className={btn2} onClick={()=>setAuthModal(false)}>Tutup</button><button type="button" className={btn} onClick={onLogout}>Logout</button></div></div>:
    <form onSubmit={onLogin} className="space-y-3">{authErr&&<p className="text-xs text-red-600">{authErr}</p>}
     <Field label="Username atau Email"><input required name="u" className={inp} placeholder="sekjen"/></Field>
     <Field label="Password"><input required type="password" name="p" className={inp}/></Field>
     <div className="flex justify-end gap-2"><button type="button" className={btn2} onClick={()=>setAuthModal(false)}>Batal</button><button className={btn}>Login</button></div></form>}
   </Modal>}
  </div></div>}
