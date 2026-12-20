import type { ReactNode } from 'react'
import { X, Inbox } from 'lucide-react'
export const inp='w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm focus:border-blue-500 focus:outline-none'
export const btn='inline-flex items-center gap-2 rounded-lg bg-[#0f2447] px-4 py-2 text-sm font-medium text-white hover:bg-[#17346a]'
export const btn2='inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm hover:bg-slate-50'
export const Card=({children,className=''}:{children:ReactNode;className?:string})=><div className={`rounded-xl border border-slate-200 bg-white p-5 ${className}`}>{children}</div>
const tones:Record<string,string>={green:'bg-emerald-50 text-emerald-700',blue:'bg-blue-50 text-blue-700',amber:'bg-amber-50 text-amber-700',red:'bg-red-50 text-red-700',gray:'bg-slate-100 text-slate-600'}
export const Badge=({t='gray',children}:{t?:string;children:ReactNode})=><span className={`whitespace-nowrap rounded-full px-2.5 py-0.5 text-xs font-medium ${tones[t]}`}>{children}</span>
export const tone=(s:string)=>({Aktif:'green',Selesai:'green','Selesai ditindaklanjuti':'green',Berjalan:'blue','Sedang ditinjau':'amber',Perencanaan:'amber','Baru masuk':'blue','Belum aktif':'gray',Diberhentikan:'red','Mengundurkan diri':'red',Dibatalkan:'red'} as Record<string,string>)[s]||'gray'
export const Modal=({title,onClose,children}:{title:string;onClose:()=>void;children:ReactNode})=>(
 <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4" onClick={onClose}>
  <div className="max-h-[90vh] w-full max-w-lg overflow-auto rounded-xl bg-white p-6" onClick={e=>e.stopPropagation()}>
   <div className="mb-4 flex items-center justify-between"><h3 className="text-lg font-semibold">{title}</h3><button onClick={onClose} aria-label="Tutup"><X size={18}/></button></div>{children}</div></div>)
export const Empty=({title,text}:{title:string;text:string})=><div className="flex flex-col items-center py-14 text-center"><Inbox className="mb-3 text-slate-300" size={44}/><p className="font-medium">{title}</p><p className="mt-1 max-w-sm text-sm text-slate-500">{text}</p></div>
export const Field=({label,children}:{label:string;children:ReactNode})=><label className="block text-sm"><span className="mb-1 block font-medium text-slate-700">{label}</span>{children}</label>
export const PageHead=({title,sub,action}:{title:string;sub?:string;action?:ReactNode})=><div className="mb-5 flex flex-wrap items-start justify-between gap-3"><div><h2 className="text-xl font-semibold">{title}</h2>{sub&&<p className="text-sm text-slate-500">{sub}</p>}</div>{action}</div>
export const Table=({head,children}:{head:string[];children:ReactNode})=><div className="overflow-x-auto"><table className="w-full text-left text-sm"><thead className="border-b border-slate-200 text-slate-500"><tr>{head.map(h=><th key={h} className="px-3 py-2 font-medium">{h}</th>)}</tr></thead><tbody className="divide-y divide-slate-100 [&>tr>td]:px-3 [&>tr>td]:py-3">{children}</tbody></table></div>
export const Lock=({text='Rahasia — hanya Sekjen pemilik data'}:{text?:string})=><Badge t="red">🔒 {text}</Badge>
