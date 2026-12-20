import { BarChart,Bar,LineChart,Line,PieChart,Pie,Cell,XAxis,YAxis,Tooltip,ResponsiveContainer,CartesianGrid } from 'recharts'
import { Card,Badge,tone } from '../ui'
import { useAsp,categories,proker0,divisions0 } from '../data'
const C=['#0f2447','#2563eb','#60a5fa','#94a3b8']
export default function Dashboard(){
 const asp=useAsp()
 const stats=[['Anggota aktif','0'],['Total divisi',divisions0.length],['Total proker',proker0.length],['Proker selesai',proker0.filter(p=>p.status==='Selesai').length],['Proker berjalan',proker0.filter(p=>p.status==='Berjalan').length],['Aspirasi masuk',asp.length],['Rata-rata monitoring','78'],['Kinerja kabinet','Baik']]
 const pk=['Perencanaan','Berjalan','Selesai','Dibatalkan'].map(s=>({s,n:proker0.filter(p=>p.status===s).length}))
 const mon=[{b:'Okt',v:70},{b:'Nov',v:74},{b:'Des',v:78}]
 const ms=[{n:'Aktif',v:0},{n:'Belum aktif',v:1},{n:'Keluar',v:0}]
 const ac=categories.map(c=>({c:c.split(' ')[0],n:asp.filter(a=>a.cat===c).length}))
 return <div className="space-y-6">
  <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">{stats.map(([l,v])=><Card key={l}><p className="text-sm text-slate-500">{l}</p><p className="mt-1 text-2xl font-semibold text-[#0f2447]">{v}</p></Card>)}</div>
  <div className="grid gap-4 lg:grid-cols-2">
   <Card><h3 className="mb-3 font-medium">Pelaksanaan program kerja</h3><div className="h-56"><ResponsiveContainer><BarChart data={pk}><CartesianGrid strokeDasharray="3 3" vertical={false}/><XAxis dataKey="s"/><YAxis allowDecimals={false}/><Tooltip/><Bar dataKey="n" fill="#2563eb" radius={[4,4,0,0]}/></BarChart></ResponsiveContainer></div></Card>
   <Card><h3 className="mb-3 font-medium">Perkembangan nilai monitoring</h3><div className="h-56"><ResponsiveContainer><LineChart data={mon}><CartesianGrid strokeDasharray="3 3" vertical={false}/><XAxis dataKey="b"/><YAxis domain={[0,100]}/><Tooltip/><Line dataKey="v" stroke="#0f2447" strokeWidth={2}/></LineChart></ResponsiveContainer></div></Card>
   <Card><h3 className="mb-3 font-medium">Distribusi status anggota</h3><div className="h-56"><ResponsiveContainer><PieChart><Pie data={ms} dataKey="v" nameKey="n" outerRadius={80} label>{ms.map((_,i)=><Cell key={i} fill={C[i]}/>)}</Pie><Tooltip/></PieChart></ResponsiveContainer></div></Card>
   <Card><h3 className="mb-3 font-medium">Aspirasi per kategori</h3><div className="h-56"><ResponsiveContainer><BarChart data={ac}><XAxis dataKey="c" fontSize={11}/><YAxis allowDecimals={false}/><Tooltip/><Bar dataKey="n" fill="#60a5fa" radius={[4,4,0,0]}/></BarChart></ResponsiveContainer></div></Card>
  </div>
  <div className="grid gap-4 lg:grid-cols-2">
   <Card><h3 className="mb-3 font-medium">Program kerja terdekat</h3>{proker0.filter(p=>p.status!=='Selesai').map(p=><div key={p.id} className="flex justify-between border-b border-slate-100 py-2 text-sm last:border-0"><span>{p.name}<br/><span className="text-slate-500">{p.date}</span></span><Badge t={tone(p.status)}>{p.status}</Badge></div>)}</Card>
   <Card><h3 className="mb-3 font-medium">Aktivitas terbaru</h3>{asp.slice(0,4).map(a=><p key={a.id} className="border-b border-slate-100 py-2 text-sm last:border-0">Aspirasi baru: {a.title}<span className="block text-slate-500">{a.date}</span></p>)}</Card>
  </div></div>}
