import { useSyncExternalStore } from 'react'
export type Asp = { id: number; anon: boolean; name?: string; div?: string; cat: string; title: string; body: string; tip?: string; status: string; date: string }
export const categories = ['Kepengurusan','Divisi','Program kerja','Komunikasi antaranggota','Lingkungan organisasi','Lainnya']
export const memberStatus = ['Aktif','Mengundurkan diri','Diberhentikan','Belum aktif']
export const prokerStatus = ['Perencanaan','Berjalan','Selesai','Dibatalkan']
export const aspStatus = ['Baru masuk','Sedang ditinjau','Selesai ditindaklanjuti']
export const divisions0 = [
 {id:1,name:'Kesekretariatan',head:'(contoh) Ketua A',count:0,active:true},
 {id:2,name:'Pengembangan Sumber Daya Anggota',head:'(contoh) Ketua B',count:0,active:true},
 {id:3,name:'Hubungan Masyarakat',head:'(contoh) Ketua C',count:0,active:true},
 {id:4,name:'Seni dan Budaya',head:'(contoh) Ketua D',count:0,active:true},
 {id:5,name:'Kewirausahaan',head:'(contoh) Ketua E',count:0,active:false}]
export const divisionRoles = ['Kadiv','Wakil Kadiv','Sekretaris Divisi','Bendahara Divisi','Koordinator','Angdiv'] as const
export type Member = { id: number; name: string; nim: string; div: string; role: string; year: string; join: string; status: string }
export type Division = { id: number; name: string; head: string; count: number; active: boolean }
export function getRoleRank(role: string): number {
 const r = role.trim().toLowerCase()
 if (r === 'kadiv' || r.includes('ketua divisi')) return 1
 if (r.includes('wakil kadiv') || r.includes('wakadiv') || r.includes('wakil ketua')) return 2
 if (r.includes('sekretaris')) return 3
 if (r.includes('bendahara')) return 4
 if (r.includes('koordinator') || r.startsWith('koor')) return 5
 if (r === 'angdiv' || r.includes('anggota divisi') || r.includes('anggota') || r.includes('staf')) return 6
 return 7
}
export function sortMembersByStructure(list: Member[]): Member[] {
 return [...list].sort((a, b) => {
  const rankDiff = getRoleRank(a.role) - getRoleRank(b.role)
  if (rankDiff !== 0) return rankDiff
  const aActive = a.status === 'Aktif' ? 0 : 1
  const bActive = b.status === 'Aktif' ? 0 : 1
  if (aActive !== bActive) return aActive - bActive
  return a.name.localeCompare(b.name, 'id')
 })
}
export const proker0 = [
 {id:1,name:'Orientasi Anggota Baru',div:'Kesekretariatan',lead:'Contoh A',date:'2027-01-18',time:'09:00',place:'Aula Kampus',desc:'Pengenalan organisasi.',status:'Perencanaan'},
 {id:2,name:'Malam Budaya Nusantara Timur',div:'Seni dan Budaya',lead:'Contoh D',date:'2026-12-27',time:'18:30',place:'Gedung Serbaguna',desc:'Pentas budaya Maluku, Papua, dan NTT.',status:'Berjalan'},
 {id:3,name:'Pelatihan Kepemimpinan',div:'Pengembangan Sumber Daya Anggota',lead:'Contoh B',date:'2026-11-08',time:'08:00',place:'Ruang Seminar',desc:'Pelatihan dasar.',status:'Selesai'}]
export const periods = [{n:'Kabinet 2026/2027',s:'Aktif',a:'Owner'},{n:'Kabinet 2027/2028',s:'Belum dimulai',a:'—'},{n:'Kabinet 2028/2029',s:'Belum dimulai',a:'—'}]
let asp: Asp[] = [
 {id:1,anon:true,cat:'Komunikasi antaranggota',title:'Informasi kegiatan terlambat',body:'Info sering datang mendadak.',tip:'Jadwal bulanan di grup.',status:'Baru masuk',date:'2026-12-10'},
 {id:2,anon:false,name:'Contoh Fiktif',div:'Seni dan Budaya',cat:'Program kerja',title:'Usulan pelatihan rutin',body:'Mohon ada pelatihan tiap semester.',status:'Sedang ditinjau',date:'2026-12-05'}]
const ls = new Set<() => void>()
export const addAsp = (a: Omit<Asp,'id'|'status'|'date'>) => { asp = [{...a,id:Date.now(),status:'Baru masuk',date:new Date().toISOString().slice(0,10)},...asp]; ls.forEach(f=>f()) }
export const setAspStatus = (id:number,status:string) => { asp = asp.map(a=>a.id===id?{...a,status}:a); ls.forEach(f=>f()) }
export const useAsp = () => useSyncExternalStore(f=>{ls.add(f);return()=>{ls.delete(f)}},()=>asp)

let membersStore: Member[] = []
let divisionsStore: Division[] = [...divisions0]
const orgListeners = new Set<() => void>()
const emitOrg = () => orgListeners.forEach(f => f())

const syncDivisionHeadFromMembers = (divName: string) => {
 const activeKadiv = membersStore.find(m => m.div === divName && m.status === 'Aktif' && getRoleRank(m.role) === 1)
 if (activeKadiv) {
  divisionsStore = divisionsStore.map(d => d.name === divName ? { ...d, head: activeKadiv.name } : d)
 }
}

export const useMembers = () => useSyncExternalStore(f => { orgListeners.add(f); return () => { orgListeners.delete(f) } }, () => membersStore)
export const useDivisions = () => useSyncExternalStore(f => { orgListeners.add(f); return () => { orgListeners.delete(f) } }, () => divisionsStore)

export const addMember = (m: Omit<Member, 'id'>) => {
 const created: Member = { ...m, id: Date.now() }
 membersStore = [...membersStore, created]
 syncDivisionHeadFromMembers(created.div)
 emitOrg()
}
export const updateMember = (id: number, patch: Partial<Member>) => {
 membersStore = membersStore.map(m => m.id === id ? { ...m, ...patch } : m)
 const updated = membersStore.find(m => m.id === id)
 if (updated) syncDivisionHeadFromMembers(updated.div)
 emitOrg()
}
export const addDivision = (d: Omit<Division, 'id' | 'count'>) => {
 divisionsStore = [...divisionsStore, { ...d, id: Date.now(), count: 0 }]
 emitOrg()
}
export const updateDivision = (id: number, patch: Partial<Division>) => {
 divisionsStore = divisionsStore.map(d => d.id === id ? { ...d, ...patch } : d)
 emitOrg()
}
