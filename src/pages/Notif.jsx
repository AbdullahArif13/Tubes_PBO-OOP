"use client"

import { useEffect, useState, useContext } from "react"
import { Link, useNavigate } from "react-router-dom"
import { AuthContext } from "../context/AuthContext"
import "../styles/notif.css"

const Notif = () => {
  const { isLoggedIn, isLoading } = useContext(AuthContext)
  const navigate = useNavigate()
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState("")
  const [filter, setFilter] = useState("all")

  // Check login status on component mount
  useEffect(() => {
    if (!isLoading && !isLoggedIn) {
      alert("Silakan login terlebih dahulu untuk mengakses halaman Notifikasi")
      navigate("/login")
    }
  }, [isLoggedIn, isLoading, navigate])

  useEffect(() => {
    if (isLoggedIn && !isLoading) {
      fetchNotifications()
    }
  }, [isLoggedIn, isLoading])

  // Show loading while AuthContext is checking login status
  if (isLoading) {
    return (
      <div className="notif-container">
        <header>
          <h1 className="logo">EZBID</h1>
          <nav className="right-side">
            <div className="menu">
              <span className="menu-item">Loading...</span>
            </div>
          </nav>
          <div className="header-bg"></div>
          <div className="header-bg-black"></div>
        </header>
        <main className="notification-page">
          <div style={{ textAlign: "center", padding: "50px", color: "white" }}>
            Checking authentication...
          </div>
        </main>
      </div>
    )
  }

  // Don't render if user is not logged in
  if (!isLoggedIn) {
    return (
      <div className="notif-container">
        <header>
          <h1 className="logo">EZBID</h1>
          <nav className="right-side">
            <div className="menu">
              <span className="menu-item">Redirecting...</span>
            </div>
          </nav>
          <div className="header-bg"></div>
          <div className="header-bg-black"></div>
        </header>
        <main className="notification-page">
          <div style={{ textAlign: "center", padding: "50px", color: "white" }}>
            Redirecting to login...
          </div>
        </main>
      </div>
    )
  }

  const fetchNotifications = async () => {
    try {
      setLoading(true)
      setError("")

      const token = localStorage.getItem("token")
      
      if (!token) {
        setError("Token tidak ditemukan. Silakan login ulang.")
        return
      }

      const response = await fetch("http://localhost:8080/api/notifications", {
        method: "GET",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
      })

      if (response.status === 403) {
        setError("Sesi login telah berakhir. Silakan login ulang.")
        localStorage.removeItem("token")
        localStorage.removeItem("user")
        window.location.href = "/login"
        return
      }

      if (response.status === 401) {
        setError("Token tidak valid. Silakan login ulang.")
        localStorage.removeItem("token")
        localStorage.removeItem("user")
        window.location.href = "/login"
        return
      }

      if (!response.ok) {
        throw new Error("Failed to fetch notifications")
      }

      const data = await response.json()
      setNotifications(data.data || [])
    } catch (error) {
      console.error("Error fetching notifications:", error)
      setError("Gagal memuat notifikasi")
      setNotifications([])
    } finally {
      setLoading(false)
    }
  }

  const formatDateTime = (dateString) => {
    if (!dateString) return "-"
    try {
      const date = new Date(dateString)
      return date.toLocaleDateString("id-ID", {
        day: "2-digit",
        month: "long",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit",
      })
    } catch (error) {
      console.error("Error formatting datetime:", error)
      return "-"
    }
  }

  const markAllAsRead = async () => {
    try {
      setLoading(true)
      setError("")
      const token = localStorage.getItem("token")
      const response = await fetch("http://localhost:8080/api/notifications/mark-all-read", {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
          ...(token && { Authorization: `Bearer ${token}` }),
        },
      })

      if (response.ok) {
        // Update local state to mark all as read
        setNotifications((prev) => prev.map((notif) => ({ ...notif, isRead: true })))
      }
    } catch (error) {
      console.error("Error marking notifications as read:", error)
      alert("Gagal menandai notifikasi sebagai sudah dibaca")
    } finally {
      setLoading(false)
    }
  }

  const filteredNotifications = notifications.filter((notif) => {
    if (filter === "all") return true
    return notif.type.toLowerCase() === filter
  })

  return (
    <div className="notif-container">
      <header>
        <h1 className="logo">EZBID</h1>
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
          <div className="logo">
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

      <main className="notification-page">
        <aside className="sidebar">
          <h2 className="sidebar-title">Notifikasi</h2>
          <div className="filter-buttons">
            <button className={`filter-btn ${filter === "all" ? "active" : ""}`} onClick={() => setFilter("all")}>
              Semua
            </button>
            <button className={`filter-btn ${filter === "info" ? "active" : ""}`} onClick={() => setFilter("info")}>
              Info
            </button>
            <button
              className={`filter-btn ${filter === "transaksi" ? "active" : ""}`}
              onClick={() => setFilter("transaksi")}
            >
              Transaksi
            </button>
          </div>
        </aside>

        <section className="notifications">
          <button className="mark-all" onClick={markAllAsRead}>
            Tandai Semua Sudah Dibaca
          </button>

          {loading ? (
            <div style={{ textAlign: "center", padding: "50px", color: "white" }}>Loading notifications...</div>
          ) : error ? (
            <div style={{ textAlign: "center", padding: "50px", color: "#ff6666" }}>{error}</div>
          ) : filteredNotifications.length === 0 ? (
            <div style={{ textAlign: "center", padding: "50px", color: "#ccc" }}>
              {filter === "all" ? "Tidak ada notifikasi" : `Tidak ada notifikasi ${filter}`}
            </div>
          ) : (
            filteredNotifications.map((notif) => (
              <div key={notif.id} className={`notif-card ${notif.isRead ? "read" : "unread"}`}>
                <span className={`notif-tag ${notif.type.toLowerCase()}`}>{notif.type}</span>
                <p className="notif-message">{notif.message}</p>
                <span className="notif-time">{formatDateTime(notif.createdAt)}</span>
              </div>
            ))
          )}
        </section>
      </main>
    </div>
  )
}

export default Notif
