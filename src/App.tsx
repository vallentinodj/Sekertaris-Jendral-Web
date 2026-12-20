import { Routes, Route } from 'react-router-dom'
import Layout from './Layout'
import Dashboard from './pages/Dashboard'
import { Members, Divisions, Proker } from './pages/Manage'
import { Monitoring, Evaluation, Awards } from './pages/Evaluate'
import { AspDashboard, AspPublic } from './pages/Aspirations'
import { Reports, Archive, Access, SettingsPage } from './pages/Admin'
export default function App(){
 return <Routes>
  <Route path="/aspirasi" element={<AspPublic/>}/>
  <Route element={<Layout/>}>
   <Route index element={<Dashboard/>}/><Route path="anggota" element={<Members/>}/><Route path="divisi" element={<Divisions/>}/>
   <Route path="proker" element={<Proker/>}/><Route path="pengawasan" element={<Monitoring/>}/><Route path="evaluasi" element={<Evaluation/>}/>
   <Route path="penghargaan" element={<Awards/>}/><Route path="aspirasi-anggota" element={<AspDashboard/>}/><Route path="laporan" element={<Reports/>}/>
   <Route path="arsip" element={<Archive/>}/><Route path="akses" element={<Access/>}/><Route path="pengaturan" element={<SettingsPage/>}/>
  </Route></Routes>}
