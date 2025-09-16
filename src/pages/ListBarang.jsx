"use client"

import { useEffect, useState, useContext } from "react"
import { Link, useNavigate } from "react-router-dom"
import { AuthContext } from "../context/AuthContext"
import "../styles/listBarang.css"

const ListBarang = () => {
  const { isLoggedIn, isLoading, user } = useContext(AuthContext)
  const navigate = useNavigate()
  const [listings, setListings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState("")
  const [searchTerm, setSearchTerm] = useState("")

  // Check login status on component mount
  useEffect(() => {
    if (!isLoading && !isLoggedIn) {
      alert("Silakan login terlebih dahulu untuk mengakses halaman List Barang")
      navigate("/login")
    }
  }, [isLoggedIn, isLoading, navigate])

  useEffect(() => {
    if (isLoggedIn && !isLoading) {
      fetchListings()
      // Refresh listings every minute
      const interval = setInterval(fetchListings, 60000)
      return () => clearInterval(interval)
    }
  }, [isLoggedIn, isLoading])

  // Show loading while AuthContext is checking login status
  if (isLoading) {
    return (
      <div className="beranda-wrapper">
        <header>
          <Link to="/beranda_login" className="logo-header">
            EZBID
          </Link>
          <nav className="right-side">
            <div className="menu">
              <span className="menu-item">Loading...</span>
            </div>
          </nav>
          <div className="header-bg"></div>
          <div className="header-bg-black"></div>
        </header>
        <div style={{ color: "white", textAlign: "center", padding: "50px" }}>
          Checking authentication...
        </div>
      </div>
    )
  }

  // Don't render if user is not logged in
  if (!isLoggedIn) {
    return (
      <div className="beranda-wrapper">
        <header>
          <Link to="/beranda_login" className="logo-header">
            EZBID
          </Link>
          <nav className="right-side">
            <div className="menu">
              <span className="menu-item">Redirecting...</span>
            </div>
          </nav>
          <div className="header-bg"></div>
          <div className="header-bg-black"></div>
        </header>
        <div style={{ color: "white", textAlign: "center", padding: "50px" }}>
          Redirecting to login...
        </div>
      </div>
    )
  }

  const username = user?.name || "Nama Akun"

  const fetchListings = async () => {
    try {
      setLoading(true)
      setError("")

      const token = localStorage.getItem("token")
      const response = await fetch("http://localhost:8080/api/user/listings", {
        method: "GET",
        headers: {
          "Content-Type": "application/json",
          ...(token && { Authorization: `Bearer ${token}` }),
        },
      })

      if (!response.ok) {
        throw new Error("Failed to fetch listings")
      }

      const data = await response.json()
      if (data.success && data.data) {
        setListings(data.data)
      } else {
        setListings([])
      }
    } catch (error) {
      console.error("Error fetching listings:", error)
      setError("Gagal memuat data listing")
      setListings([])
    } finally {
      setLoading(false)
    }
  }

  const formatPrice = (price) => {
    if (!price && price !== 0) return "Rp 0,-"
    return `Rp ${Number(price).toLocaleString("id-ID")},-`
  }

  const formatDate = (dateString) => {
    if (!dateString) return "-"
    try {
      const date = new Date(dateString)
      return date.toLocaleDateString("id-ID", {
        day: "2-digit",
        month: "long",
        year: "numeric",
      })
    } catch (error) {
      console.error("Error formatting date:", error)
      return "-"
    }
  }

  const getStatusClass = (status) => {
    switch ((status || "").toLowerCase()) {
      case "active":
        return "active"
      case "not active":
      case "inactive":
        return "not-active"
      case "sold":
        return "sold"
      case "baru":
        return "baru"
      default:
        return ""
    }
  }

  const handleLogout = () => {
    localStorage.removeItem("user")
    localStorage.removeItem("token")
    window.location.href = "/"
  }

  const filteredListings = listings.filter((item) => (item.name || "").toLowerCase().includes(searchTerm.toLowerCase()))

  return (
    <div className="beranda-wrapper">
      <header>
        <Link to="/beranda_login" className="logo-header">
          EZBID
        </Link>
        <nav className="right-side">
          <div className="menu">
            <Link to="/beranda_login" className="menu-item">
              Beranda
            </Link>
            <Link to="/titip_jual" className="menu-item">
              Titip Jual
            </Link>
            <Link to="/FAQ" className="menu-item">
              FAQ
            </Link>
          </div>
          <div className="logo-container">
            <Link to="/notif">
              <img src="/Bell.svg" alt="Notifikasi" className="notif" />
            </Link>
            <Link to="/ProfileSettings">
              <img src="/account_circle.svg" alt="Profil" className="profil" />
            </Link>
          </div>
        </nav>
        <div className="header-bg"></div>
        <div className="header-bg-black"></div>
      </header>

      <div className="main-content">
        <div className="sidebar">
          <div className="profile-section">
            <div className="profile-icon">👤</div>
            <div className="profile-name">{username}</div>
          </div>

          <div className="sidebar-menu">
            <Link to="/ProfileSettings" className="sidebar-item">
              Pengaturan Profil
            </Link>
            <Link to="/ACCtransaksi" className="sidebar-item">
              Transaksi
            </Link>
            <Link to="/listBarang" className="sidebar-item active">
              Listing
            </Link>
            <button
              onClick={handleLogout}
              className="sidebar-item logout"
              style={{
                background: "none",
                border: "none",
                textAlign: "left",
                width: "100%",
                display: "flex",
                alignItems: "center",
                gap: "8px",
              }}
            >
              <span>🚪</span>
              Log out
            </button>
          </div>
        </div>

        <div className="content">
          <input
            className="search-bar"
            placeholder="Cari listing..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />

          {loading ? (
            <div style={{ color: "white", textAlign: "center", padding: "50px" }}>Loading listings...</div>
          ) : error ? (
            <div style={{ color: "#ff6666", textAlign: "center", padding: "50px" }}>{error}</div>
          ) : (
            <div className="table-container">
              <table className="listing-table">
                <thead>
                  <tr>
                    <th>Nama Barang</th>
                    <th>Harga Terkini</th>
                    <th>Tanggal Mulai</th>
                    <th>Tanggal Berakhir</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredListings.length === 0 ? (
                    <>
                      {[...Array(8)].map((_, index) => (
                        <tr key={`empty-${index}`}>
                          <td colSpan="5" style={{ textAlign: "center", padding: "20px" }}>
                            {index === 0 &&
                              (searchTerm ? "Tidak ada listing yang sesuai pencarian" : "Belum ada barang yang dititipkan")}
                            {index > 0 && "\u00A0"}
                          </td>
                        </tr>
                      ))}
                    </>
                  ) : (
                    <>
                      {filteredListings.map((item) => (
                        <tr key={item.id}>
                          <td>
                            <Link to={`/listEdit/${item.id}`} className="item-name">
                              {item.name}
                            </Link>
                          </td>
                          <td>{formatPrice(item.currentPrice || item.basePrice)}</td>
                          <td>{formatDate(item.startDate)}</td>
                          <td>{formatDate(item.endDate)}</td>
                          <td>
                            <span className={`status ${getStatusClass(item.status)}`}>
                              {item.status === "Active" ? "Aktif" : 
                               item.status === "Not Active" ? "Tidak Aktif" :
                               item.status === "Sold" ? "Terjual" :
                               item.status === "Baru" ? "Baru" : item.status}
                            </span>
                          </td>
                        </tr>
                      ))}
                      {[...Array(Math.max(0, 8 - filteredListings.length))].map((_, index) => (
                        <tr key={`fill-${index}`}>
                          <td>&nbsp;</td>
                          <td>&nbsp;</td>
                          <td>&nbsp;</td>
                          <td>&nbsp;</td>
                          <td>&nbsp;</td>
                        </tr>
                      ))}
                    </>
                  )}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

export default ListBarang
