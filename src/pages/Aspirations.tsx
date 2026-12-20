import { useState, type FormEvent } from 'react'
import { Copy } from 'lucide-react'
import { Card,Badge,tone,Modal,Empty,Field,PageHead,Table,inp,btn,btn2,Lock } from '../ui'
import { useAsp,addAsp,setAspStatus,categories,aspStatus,divisions0,type Asp } from '../data'
import { publicAspirationsApi } from '../services/immapaApi'

const catMap: Record<string, string> = {
 'Kepengurusan': 'KEPENGURUSAN',
 'Divisi': 'DIVISI',
 'Program kerja': 'PROGRAM_KERJA',
 'Komunikasi antaranggota': 'KOMUNIKASI_ANTARANGGOTA',
 'Lingkungan organisasi': 'LINGKUNGAN_ORGANISASI',
 'Lainnya': 'LAINNYA',
}
export function AspDashboard(){
 const asp=useAsp(); const [c,setC]=useState(''); const [sel,setSel]=useState<Asp|null>(null)
 const rows=asp.filter(a=>!c||a.cat===c); const link=`${location.origin}/aspirasi`
 return <div><PageHead title="Aspirasi Anggota" sub="Identitas pengirim hanya terlihat oleh Sekjen berwenang." action={<button className={btn2} onClick={()=>navigator.clipboard?.writeText(link)}><Copy size={16}/>Salin tautan publik</button>}/>
  <div className="mb-4 grid grid-cols-2 gap-3 lg:grid-cols-4"><Card><p className="text-sm text-slate-500">Total masuk</p><p className="text-2xl font-semibold">{asp.length}</p></Card>
   {aspStatus.map(s=><Card key={s}><p className="text-sm text-slate-500">{s}</p><p className="text-2xl font-semibold">{asp.filter(a=>a.status===s).length}</p></Card>)}</div>
  <Card><div className="mb-3 flex flex-wrap gap-3"><select className={inp+' w-auto'}><option>Kabinet 2026/2027</option></select><select className={inp+' w-auto'} value={c} onChange={e=>setC(e.target.value)}><option value="">Semua kategori</option>{categories.map(x=><option key={x}>{x}</option>)}</select></div>
   {rows.length===0?<Empty title="Belum ada aspirasi" text="Bagikan tautan publik kepada anggota."/>:<Table head={['Tanggal','Judul','Kategori','Status','']}>{rows.map(a=><tr key={a.id}><td>{a.date}</td><td>{a.title}</td><td>{a.cat}</td><td><Badge t={tone(a.status)}>{a.status}</Badge></td><td><button className="text-blue-600" onClick={()=>setSel(a)}>Detail</button></td></tr>)}</Table>}</Card>
  {sel&&<Modal title={sel.title} onClose={()=>setSel(null)}><div className="space-y-3 text-sm"><p><Badge>{sel.cat}</Badge> <Lock text="Identitas: hanya Sekjen"/></p><p><b>Pengirim:</b> {sel.anon?'Anonim (tidak ada identitas tersimpan)':`${sel.name} — ${sel.div}`}</p><p>{sel.body}</p>{sel.tip&&<p><b>Saran:</b> {sel.tip}</p>}
   <Field label="Status pengelolaan (internal)"><select className={inp} value={asp.find(a=>a.id===sel.id)?.status} onChange={e=>setAspStatus(sel.id,e.target.value)}>{aspStatus.map(s=><option key={s}>{s}</option>)}</select></Field></div></Modal>}</div>}
export function AspPublic(){
 const [anon,setAnon]=useState(true); const [done,setDone]=useState(false); const [err,setErr]=useState('')
 const token = new URLSearchParams(location.search).get('token')
 const submit=async(e:FormEvent)=>{e.preventDefault(); setErr(''); const v=Object.fromEntries(new FormData(e.target as HTMLFormElement)) as Record<string,string>
  if(token){
   try{
    await publicAspirationsApi.submit(token,{isAnonymous:anon,senderName:anon?null:v.name,category:catMap[v.cat]||'LAINNYA',title:v.title,body:v.body,suggestion:v.tip||null})
   }catch(ex){setErr(ex instanceof Error?ex.message:'Gagal mengirim aspirasi'); return}
  }
  addAsp({anon,name:anon?undefined:v.name,div:anon?undefined:v.div,cat:v.cat,title:v.title,body:v.body,tip:v.tip||undefined}); setDone(true)}
 return <div className="min-h-screen bg-slate-50 px-4 py-8"><div className="mx-auto max-w-lg">
  <h1 className="text-2xl font-semibold text-[#0f2447]">Aspirasi Anggota IMMAPA</h1><p className="mb-5 text-sm text-slate-600">Ikatan Mahasiswa Maluku Papua dan NTT. Suaramu penting untuk kemajuan organisasi.</p>
  {err&&<Card className="mb-4 text-sm text-red-600">{err}</Card>}
  {done?<Card className="text-center"><p className="font-medium">Terima kasih, aspirasimu sudah terkirim.</p><button className={btn+' mt-4'} onClick={()=>setDone(false)}>Kirim aspirasi lain</button></Card>:
  <Card><form onSubmit={submit} className="space-y-4"><div className="grid grid-cols-2 gap-2">{[[true,'Anonim'],[false,'Pakai identitas']].map(([v,l])=><button type="button" key={String(v)} onClick={()=>setAnon(v as boolean)} className={`rounded-lg border px-3 py-2 text-sm ${anon===v?'border-blue-600 bg-blue-50 text-blue-700':'border-slate-300'}`}>{l as string}</button>)}</div>
   {anon?<p className="text-xs text-slate-500">Identitasmu tidak disimpan.</p>:<><Field label="Nama lengkap"><input required name="name" className={inp}/></Field><Field label="Divisi"><select name="div" className={inp}>{divisions0.map(d=><option key={d.id}>{d.name}</option>)}</select></Field></>}
   <Field label="Kategori"><select name="cat" className={inp}>{categories.map(c=><option key={c}>{c}</option>)}</select></Field><Field label="Judul"><input required name="title" className={inp}/></Field>
   <Field label="Isi aspirasi"><textarea required name="body" rows={4} className={inp}/></Field><Field label="Saran atau solusi (opsional)"><textarea name="tip" rows={2} className={inp}/></Field>
   <button className={btn+' w-full justify-center'}>Kirim aspirasi</button></form></Card>}</div></div>}
