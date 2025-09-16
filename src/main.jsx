// src/main.jsx
import React from "react"
import ReactDOM from "react-dom/client"
import { BrowserRouter, Routes, Route } from "react-router-dom"
import { AuthProvider } from './context/AuthContext';

import Dashboard from "./pages/Dashboard.jsx"
import "./styles/dashboard.css"
import Login from "./pages/Login.jsx"
import "./styles/login.css"
import Signin from "./pages/Signin.jsx"
import Beranda from "./pages/Beranda.jsx"
import "./styles/beranda.css"
import BerandaLogin from "./pages/BerandaLogin.jsx"
import "./styles/beranda_login.css"
import FAQ from "./pages/FAQ.jsx"
import "./styles/FAQ.css"
import Titipjual from "./pages/TitipJual.jsx"
import "./styles/titip_jual.css"
import ProfileSettings from "./pages/ProfileSettings.jsx"
import "./styles/ProfileSettings.css"
import Notif from "./pages/Notif.jsx"
import "./styles/notif.css"
import Lelang from "./pages/Lelang.jsx"
import "./styles/lelang.css"
import Preview from "./pages/Preview.jsx"
import "./styles/preview.css"
import ACCtransaksi from "./pages/ACCtransaksi.jsx"
import "./styles/ACCtransaksi.css"
import DetailBarang from "./pages/DetailBarang.jsx"
import "./styles/detailBarang.css"
import ViewTransaksi from "./pages/ViewTransaksi.jsx"
import "./styles/viewTransaksi.css"
import ListBarang from "./pages/ListBarang.jsx"
import "./styles/listBarang.css"
import ListEdit from "./pages/ListEdit.jsx"
import "./styles/listEdit.css"

ReactDOM.createRoot(document.getElementById("root")).render(
  <React.StrictMode>
    <AuthProvider>
      <BrowserRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/login" element={<Login />} />
          <Route path="/signin" element={<Signin />} />
          <Route path="/beranda" element={<Beranda />} />
          <Route path="/beranda_login" element={<BerandaLogin />} />
          <Route path="/FAQ" element={<FAQ />} />
          <Route path="/titip_jual" element={<Titipjual />} />
          <Route path="/ProfileSettings" element={<ProfileSettings />} />
          <Route path="/notif" element={<Notif />} />
          <Route path="/lelang" element={<Lelang />} />
          <Route path="/preview" element={<Preview />} />
          <Route path="/ACCtransaksi" element={<ACCtransaksi />} />
          <Route path="/detailBarang/:id" element={<DetailBarang />} />
          <Route path="/viewTransaksi/:id" element={<ViewTransaksi />} />
          <Route path="/listBarang" element={<ListBarang />} />
          <Route path="/listEdit/:id" element={<ListEdit />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  </React.StrictMode>,
)
