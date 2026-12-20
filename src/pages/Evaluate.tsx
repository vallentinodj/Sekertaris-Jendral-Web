import { useState } from 'react'
import { BarChart,Bar,XAxis,YAxis,Tooltip,ResponsiveContainer } from 'recharts'
import { Card,Badge,Field,PageHead,Table,Empty,inp,btn,Lock } from '../ui'
import { divisions0,proker0 } from '../data'
const ind=['Target peserta tercapai','Tepat waktu','Keterlibatan anggota','Kualitas pelaksanaan kegiatan','Tujuan kegiatan tercapai']
const cat=(n:number)=>n>=85?['Sangat Baik','green']:n>=70?['Baik','blue']:n>=60?['Cukup','amber']:['Perlu Perbaikan','red']
export function Monitoring(){
 const [sc,setSc]=useState<number[]>([0,0,0,0,0]); const total=sc.reduce((a,b)=>a+b,0); const [c,t]=cat(total)
 return <div><PageHead title="Pengawasan Proker" sub="PENGAWASAN PROGRAM KERJA IMMAPA" action={<Lock/>}/>
  <Card className="space-y-4"><div className="grid gap-3 sm:grid-cols-2">
   <Field label="Nama program kerja"><select className={inp}>{proker0.map(p=><option key={p.id}>{p.name}</option>)}</select></Field>
   <Field label="Bidang/divisi"><select className={inp}>{divisions0.map(d=><option key={d.id}>{d.name}</option>)}</select></Field>
   <Field label="Ketua pelaksana"><input className={inp}/></Field><Field label="Waktu pelaksanaan"><input type="datetime-local" className={inp}/></Field>
   <Field label="Tempat pelaksanaan"><input className={inp}/></Field><Field label="Tanggal monitoring"><input type="date" className={inp}/></Field><Field label="Pengawas"><input className={inp}/></Field></div>
   <h3 className="pt-2 font-medium">Indikator penilaian (1–20)</h3>
   {ind.map((l,i)=><div key={l} className="grid gap-2 rounded-lg border border-slate-200 p-3 sm:grid-cols-[1fr_90px_2fr] sm:items-center"><span className="text-sm font-medium">{i+1}. {l}</span>
    <input type="number" min={1} max={20} placeholder="1–20" className={inp} onChange={e=>setSc(sc.map((x,j)=>j===i?Math.min(20,Math.max(0,+e.target.value||0)):x))}/><input placeholder="Catatan evaluasi" className={inp}/></div>)}
   <div className="flex items-center justify-between rounded-lg bg-slate-50 p-4"><span>Total nilai: <b className="text-2xl">{total}</b> / 100</span><Badge t={t}>{c}</Badge></div>
   {['Kelebihan kegiatan','Kekurangan kegiatan','Rekomendasi perbaikan'].map(l=><Field key={l} label={l}><textarea className={inp} rows={2}/></Field>)}
   <button className={btn} onClick={()=>alert('Mode demo: belum tersimpan permanen.')}>Simpan monitoring</button></Card></div>}
export function Evaluation(){
 const [v,setV]=useState({k:0,p:0,t:0,c:0}); const avg=(v.k+v.p+v.t+v.c)/4
 return <div><PageHead title="Evaluasi Anggota" sub="Dinilai per keterlibatan di program kerja, terpisah dari nilai proker." action={<Lock/>}/>
  <Card className="mb-4"><Empty title="Belum ada data evaluasi" text="Tabel (nama, divisi, proker, tugas, kehadiran, nilai, catatan) terisi setelah anggota ditambahkan."/></Card>
  <Card><h3 className="mb-3 font-medium">Simulasi penilaian (0–100)</h3><div className="grid grid-cols-2 gap-3 lg:grid-cols-4">{([['k','Kehadiran'],['p','Partisipasi'],['t','Tanggung jawab'],['c','Kontribusi']] as const).map(([k,l])=><Field key={k} label={l}><input type="number" min={0} max={100} className={inp} onChange={e=>setV({...v,[k]:Math.min(100,+e.target.value||0)})}/></Field>)}</div>
   <p className="mt-3 text-sm">Nilai evaluasi: <b>{avg.toFixed(1)}</b></p></Card></div>}
const staff=[['Q1',[['(contoh) Anggota 1',88],['(contoh) Anggota 2',84],['(contoh) Anggota 3',79]]],['Q2',[]],['Q3',[]],['Q4',[]]] as [string,[string,number][]][]
const divs=[{n:'Kesekretariatan',v:86},{n:'Seni dan Budaya',v:82},{n:'PSDA',v:77},{n:'Humas',v:74}]
export function Awards(){
 const [q,setQ]=useState('Q1'); const rows=staff.find(s=>s[0]===q)![1]
 return <div className="space-y-4"><PageHead title="Penghargaan"/>
  <Card><div className="mb-3 flex items-center justify-between"><h3 className="font-medium">Best Staff</h3><div className="flex gap-1">{staff.map(s=><button key={s[0]} onClick={()=>setQ(s[0])} className={`rounded-lg px-3 py-1 text-sm ${q===s[0]?'bg-[#0f2447] text-white':'bg-slate-100'}`}>{s[0]}</button>)}</div></div>
   {rows.length?<Table head={['#','Kandidat','Nilai akhir']}>{rows.map((r,i)=><tr key={i}><td>{i+1}</td><td>{r[0]}</td><td>{r[1]}</td></tr>)}</Table>:<Empty title={`Belum ada kandidat ${q}`} text="Ranking muncul setelah evaluasi tersedia."/>}</Card>
  <Card><h3 className="mb-3 font-medium">Best Division (akhir periode)</h3><div className="h-56"><ResponsiveContainer><BarChart data={divs} layout="vertical"><XAxis type="number" domain={[0,100]}/><YAxis type="category" dataKey="n" width={110}/><Tooltip/><Bar dataKey="v" fill="#2563eb" radius={4}/></BarChart></ResponsiveContainer></div></Card>
  <Card><h3 className="mb-2 font-medium">Riwayat penerima</h3><Empty title="Belum ada riwayat" text="Penerima penghargaan periode sebelumnya akan tampil di sini."/></Card></div>}
