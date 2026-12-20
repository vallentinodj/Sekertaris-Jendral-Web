import { useState, type FormEvent } from 'react'
import { Plus, Search, Users } from 'lucide-react'
import { Card, Badge, tone, Modal, Empty, Field, PageHead, Table, inp, btn, btn2, Lock } from '../ui'
import {
 proker0,
 memberStatus,
 prokerStatus,
 divisionRoles,
 getRoleRank,
 sortMembersByStructure,
 useMembers,
 useDivisions,
 addMember,
 updateMember,
 addDivision,
 updateDivision,
 type Member,
 type Division
} from '../data'

const fd = (e: FormEvent) => { e.preventDefault(); return Object.fromEntries(new FormData(e.target as HTMLFormElement)) as Record<string, string> }

const roleTone = (role: string) => {
 const rank = getRoleRank(role)
 if (rank === 1) return 'blue'
 if (rank === 2 || rank === 3 || rank === 4) return 'amber'
 return 'gray'
}

export function Members() {
 const list = useMembers()
 const divisions = useDivisions()
 const [q, setQ] = useState(''); const [d, setD] = useState(''); const [s, setS] = useState('')
 const [modal, setModal] = useState<Member | 'new' | null>(null); const [det, setDet] = useState<Member | null>(null)
 const rows = list.filter(m => (m.name + m.nim).toLowerCase().includes(q.toLowerCase()) && (!d || m.div === d) && (!s || m.status === s))
 const save = (e: FormEvent) => {
  const v = fd(e) as unknown as Omit<Member, 'id'>
  if (modal === 'new') addMember(v)
  else if (modal) updateMember(modal.id, v)
  setModal(null)
 }
 const cur = modal && modal !== 'new' ? modal : undefined
 return <div><PageHead title="Data Anggota" sub="Anggota yang ditambahkan otomatis tersusun ke struktural per divisi (Kadiv hingga Angdiv). Anggota keluar/diberhentikan hanya diubah statusnya." action={<button className={btn} onClick={() => setModal('new')}><Plus size={16} />Tambah anggota</button>} />
  <Card>
   <div className="mb-4 flex flex-wrap gap-3"><div className="relative min-w-52 flex-1"><Search size={16} className="absolute left-3 top-2.5 text-slate-400" /><input className={inp + ' pl-9'} placeholder="Cari nama atau NIM" value={q} onChange={e => setQ(e.target.value)} /></div>
    <select className={inp + ' w-auto'} value={d} onChange={e => setD(e.target.value)}><option value="">Semua divisi</option>{divisions.map(x => <option key={x.id}>{x.name}</option>)}</select>
    <select className={inp + ' w-auto'} value={s} onChange={e => setS(e.target.value)}><option value="">Semua status</option>{memberStatus.map(x => <option key={x}>{x}</option>)}</select></div>
   {rows.length === 0 ? <Empty title="Belum ada data anggota" text="Anggota kabinet belum direkrut. Klik “Tambah anggota” saat data sudah siap." /> :
    <Table head={['Nama', 'NIM', 'Divisi', 'Jabatan', 'Status', 'Aksi']}>{rows.map(m => <tr key={m.id}><td>{m.name}</td><td>{m.nim}</td><td>{m.div}</td><td><Badge t={roleTone(m.role)}>{m.role}</Badge></td>
     <td><select className="rounded border border-slate-200 text-xs" value={m.status} onChange={e => updateMember(m.id, { status: e.target.value })}>{memberStatus.map(x => <option key={x}>{x}</option>)}</select> <Badge t={tone(m.status)}>{m.status}</Badge></td>
     <td className="space-x-2"><button className="text-blue-600" onClick={() => setDet(m)}>Detail</button><button className="text-blue-600" onClick={() => setModal(m)}>Edit</button></td></tr>)}</Table>}
  </Card>
  {modal && <Modal title={cur ? 'Edit anggota' : 'Tambah anggota'} onClose={() => setModal(null)}><form onSubmit={save} className="space-y-3">
   <Field label="Nama lengkap"><input required name="name" defaultValue={cur?.name} className={inp} /></Field><Field label="NIM"><input required name="nim" defaultValue={cur?.nim} className={inp} /></Field>
   <Field label="Divisi"><select name="div" defaultValue={cur?.div || divisions[0]?.name} className={inp}>{divisions.map(x => <option key={x.id}>{x.name}</option>)}</select></Field>
   <Field label="Jabatan Struktural"><select name="role" defaultValue={cur?.role || 'Angdiv'} className={inp}>{divisionRoles.map(r => <option key={r} value={r}>{r}</option>)}</select></Field>
   <div className="grid grid-cols-2 gap-3"><Field label="Angkatan"><input required name="year" defaultValue={cur?.year} className={inp} /></Field><Field label="Tanggal bergabung"><input required type="date" name="join" defaultValue={cur?.join} className={inp} /></Field></div>
   <Field label="Status keanggotaan"><select name="status" defaultValue={cur?.status || 'Aktif'} className={inp}>{memberStatus.map(x => <option key={x}>{x}</option>)}</select></Field>
   <div className="flex justify-end gap-2"><button type="button" className={btn2} onClick={() => setModal(null)}>Batal</button><button className={btn}>Simpan</button></div></form></Modal>}
  {det && <Modal title={det.name} onClose={() => setDet(null)}><div className="space-y-3 text-sm"><p>{det.nim} · {det.div} · {det.role} · Angkatan {det.year}</p><p><b>Riwayat keanggotaan:</b> bergabung {det.join}, status saat ini {det.status}.</p>
   <p><b>Proker yang diikuti & tugas:</b> belum ada data.</p><p><b>Catatan evaluasi:</b> <Lock /></p></div></Modal>}
 </div>
}

function DivisionStructureList({ members }: { members: Member[] }) {
 const ordered = sortMembersByStructure(members)
 if (ordered.length === 0) {
  return <p className="text-sm text-slate-400">Belum ada anggota terdaftar di divisi ini.</p>
 }
 return <div className="space-y-2">
  {ordered.map((m, idx) => (
   <div key={m.id} className={`flex flex-wrap items-center justify-between gap-2 rounded-lg border px-3 py-2 text-sm ${getRoleRank(m.role) === 1 ? 'border-blue-200 bg-blue-50/50' : 'border-slate-200 bg-slate-50/50'}`}>
    <div className="flex items-center gap-2.5">
     <span className="flex h-6 w-6 items-center justify-center rounded-full bg-slate-200 text-xs font-semibold text-slate-700">{idx + 1}</span>
     <div>
      <p className="font-medium text-slate-800">{m.name}</p>
      <p className="text-xs text-slate-500">{m.nim} · Angkatan {m.year}</p>
     </div>
    </div>
    <div className="flex items-center gap-2">
     <Badge t={roleTone(m.role)}>{m.role}</Badge>
     <Badge t={tone(m.status)}>{m.status}</Badge>
    </div>
   </div>
  ))}
 </div>
}

export function Divisions() {
 const list = useDivisions()
 const members = useMembers()
 const [m, setM] = useState<Division | 'new' | null>(null)
 const [structDiv, setStructDiv] = useState<Division | null>(null)
 const cur = m && m !== 'new' ? m : undefined
 const save = (e: FormEvent) => {
  const v = fd(e)
  const o = { name: v.name, head: v.head, active: v.active === '1' }
  if (m === 'new') addDivision(o)
  else if (cur) updateDivision(cur.id, o)
  setM(null)
 }
 return <div className="space-y-6">
  <PageHead title="Data Divisi" sub="Struktural per divisi otomatis tersusun dari Kadiv hingga Angdiv berdasarkan Data Anggota." action={<button className={btn} onClick={() => setM('new')}><Plus size={16} />Tambah divisi</button>} />
  <Card><Table head={['Divisi', 'Ketua (Kadiv)', 'Anggota Aktif', 'Status', 'Aksi']}>{list.map(x => {
   const divMembers = members.filter(mb => mb.div === x.name)
   const activeCount = divMembers.filter(mb => mb.status === 'Aktif').length
   return <tr key={x.id}><td>{x.name}</td><td>{x.head}</td><td>{activeCount}</td><td><Badge t={x.active ? 'green' : 'gray'}>{x.active ? 'Aktif' : 'Nonaktif'}</Badge></td><td className="space-x-3"><button className="text-blue-600" onClick={() => setStructDiv(x)}>Struktural ({divMembers.length})</button><button className="text-blue-600" onClick={() => setM(x)}>Detail / Edit</button></td></tr>
  })}</Table></Card>

  <div>
   <h3 className="mb-3 flex items-center gap-2 text-base font-semibold text-slate-800"><Users size={18} />Struktural Per Divisi (Kadiv → Angdiv)</h3>
   <div className="grid gap-4 md:grid-cols-2">
    {list.map(x => {
     const divMembers = members.filter(mb => mb.div === x.name)
     return <Card key={x.id}>
      <div className="mb-3 flex items-center justify-between gap-2 border-b border-slate-100 pb-2">
       <div>
        <h4 className="font-semibold text-slate-900">{x.name}</h4>
        <p className="text-xs text-slate-500">Kadiv: {x.head}</p>
       </div>
       <Badge t={x.active ? 'green' : 'gray'}>{divMembers.length} Anggota</Badge>
      </div>
      <DivisionStructureList members={divMembers} />
     </Card>
    })}
   </div>
  </div>

  {structDiv && <Modal title={`Struktural ${structDiv.name}`} onClose={() => setStructDiv(null)}>
   <DivisionStructureList members={members.filter(mb => mb.div === structDiv.name)} />
  </Modal>}

  {m && <Modal title={cur ? 'Detail & edit divisi' : 'Tambah divisi'} onClose={() => setM(null)}><form onSubmit={save} className="space-y-3">
   <Field label="Nama divisi"><input required name="name" defaultValue={cur?.name} className={inp} /></Field><Field label="Ketua divisi"><input required name="head" defaultValue={cur?.head} className={inp} /></Field>
   <Field label="Status"><select name="active" defaultValue={cur?.active === false ? '0' : '1'} className={inp}><option value="1">Aktif</option><option value="0">Nonaktif</option></select></Field>
   <div className="flex justify-end gap-2"><button type="button" className={btn2} onClick={() => setM(null)}>Batal</button><button className={btn}>Simpan</button></div></form></Modal>}
 </div>
}
export function Proker(){
 const divisions = useDivisions()
 const [list,setList]=useState(proker0); const [s,setS]=useState(''); const [m,setM]=useState<typeof proker0[0]|'new'|null>(null); const [det,setDet]=useState<typeof proker0[0]|null>(null)
 const cur=m&&m!=='new'?m:undefined
 const save=(e:FormEvent)=>{const v=fd(e) as unknown as typeof proker0[0]; if(m==='new')setList([...list,{...v,id:Date.now()}]); else if(cur)setList(list.map(x=>x.id===cur.id?{...x,...v}:x)); setM(null)}
 return <div><PageHead title="Program Kerja" action={<button className={btn} onClick={()=>setM('new')}><Plus size={16}/>Tambah proker</button>}/>
  <Card><select className={inp+' mb-4 w-auto'} value={s} onChange={e=>setS(e.target.value)}><option value="">Semua status</option>{prokerStatus.map(x=><option key={x}>{x}</option>)}</select>
   <Table head={['Program','Divisi','Ketua pelaksana','Tanggal','Status','Aksi']}>{list.filter(p=>!s||p.status===s).map(p=><tr key={p.id}><td>{p.name}</td><td>{p.div}</td><td>{p.lead}</td><td>{p.date} {p.time}</td><td><Badge t={tone(p.status)}>{p.status}</Badge></td><td className="space-x-2"><button className="text-blue-600" onClick={()=>setDet(p)}>Detail</button><button className="text-blue-600" onClick={()=>setM(p)}>Edit</button></td></tr>)}</Table></Card>
  {m&&<Modal title={cur?'Edit program kerja':'Tambah program kerja'} onClose={()=>setM(null)}><form onSubmit={save} className="space-y-3">
   <Field label="Nama program"><input required name="name" defaultValue={cur?.name} className={inp}/></Field>
   <Field label="Divisi penyelenggara"><select name="div" defaultValue={cur?.div} className={inp}>{divisions.map(x=><option key={x.id}>{x.name}</option>)}</select></Field>
   <Field label="Ketua pelaksana"><input required name="lead" defaultValue={cur?.lead} className={inp}/></Field>
   <div className="grid grid-cols-2 gap-3"><Field label="Tanggal"><input required type="date" name="date" defaultValue={cur?.date} className={inp}/></Field><Field label="Waktu"><input required type="time" name="time" defaultValue={cur?.time} className={inp}/></Field></div>
   <Field label="Tempat"><input required name="place" defaultValue={cur?.place} className={inp}/></Field><Field label="Deskripsi"><textarea name="desc" defaultValue={cur?.desc} className={inp}/></Field>
   <Field label="Status"><select name="status" defaultValue={cur?.status} className={inp}>{prokerStatus.map(x=><option key={x}>{x}</option>)}</select></Field>
   <div className="flex justify-end gap-2"><button type="button" className={btn2} onClick={()=>setM(null)}>Batal</button><button className={btn}>Simpan</button></div></form></Modal>}
  {det&&<Modal title={det.name} onClose={()=>setDet(null)}><div className="space-y-2 text-sm"><p>{det.div} · {det.place} · {det.date} {det.time}</p><p>{det.desc}</p><p className="font-medium">Anggota pelaksana & pembagian tugas</p><Empty title="Belum ada pelaksana" text="Muncul setelah anggota kabinet ditambahkan."/></div></Modal>}</div>}
