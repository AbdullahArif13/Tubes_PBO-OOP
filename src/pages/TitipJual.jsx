"use client"

import { useState, useContext, useEffect } from "react"
import { Link, useNavigate } from "react-router-dom"
import { AuthContext } from "../context/AuthContext"
import Navbar from "../components/Navbar"
import "../styles/titip_jual.css"

const Titipjual = () => {
  const { isLoggedIn, isLoading } = useContext(AuthContext)
  const [imagePreview, setImagePreview] = useState(null)
  const [imageFile, setImageFile] = useState(null)
  const [formData, setFormData] = useState({
    namaBarang: "",
    kategori: "",
    hargaAwal: "",
    kelipatanLelang: "",
    mulaiLelang: "",
    akhirLelang: "",
    deskripsi: "",
    status: "",
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState("")
  const navigate = useNavigate()

  // Check login status on component mount
  useEffect(() => {
    if (!isLoading && !isLoggedIn) {
      alert("Silakan login terlebih dahulu untuk mengakses halaman Titip Jual")
      navigate("/login")
    }
  }, [isLoggedIn, isLoading, navigate])

  // Show loading while AuthContext is checking login status
  if (isLoading) {
    return (
      <div className="titip-jual-page">
        <Navbar />
        <main>
          <div style={{ textAlign: "center", padding: "50px", color: "white" }}>
            Checking authentication...
          </div>
        </main>
      </div>
    )
  }

  // Don't render the form if user is not logged in
  if (!isLoggedIn) {
    return (
      <div className="titip-jual-page">
        <Navbar />
        <main>
          <div style={{ textAlign: "center", padding: "50px", color: "white" }}>
            Redirecting to login...
          </div>
        </main>
      </div>
    )
  }

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData({ ...formData, [name]: value })
  }

  const handleImageChange = (e) => {
    const file = e.target.files[0]
    if (file) {
      // Validate file size (5MB max)
      const maxSize = 5 * 1024 * 1024
      if (file.size > maxSize) {
        setError("Ukuran file terlalu besar. Maksimal 5MB.")
        return
      }

      // Validate file type
      const allowedTypes = ["image/jpeg", "image/png", "image/webp"]
      if (!allowedTypes.includes(file.type)) {
        setError("Format file tidak didukung. Gunakan JPEG, PNG, atau WebP.")
        return
      }

      setImagePreview(URL.createObjectURL(file))
      setImageFile(file)
      setError("")
      console.log("Image Preview URL:", URL.createObjectURL(file));
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()

    // Check if user is logged in
    if (!isLoggedIn) {
      alert("Silakan login terlebih dahulu untuk menitipkan barang")
      navigate("/login")
      return
    }

    const token = localStorage.getItem("token")
    if (!token) {
      alert("Token tidak ditemukan. Silakan login ulang")
      navigate("/login")
      return
    }

    try {
      setLoading(true)
      setError("")

      // Create FormData for file upload
      const data = new FormData()

      // Append form fields
      Object.keys(formData).forEach((key) => {
        if (formData[key] !== "") {
          data.append(key, formData[key])
        }
      })

      // Append image file if exists
      if (imageFile) {
        data.append("image", imageFile)
      }

      const response = await fetch("http://localhost:8080/api/products", {
        method: "POST",
        headers: {
          Authorization: `Bearer ${token}`,
        },
        body: data,
      })

      if (response.status === 403) {
        setError("Sesi login telah berakhir. Silakan login ulang.")
        localStorage.removeItem("token")
        localStorage.removeItem("user")
        navigate("/login")
        return
      }

      if (response.status === 401) {
        setError("Token tidak valid. Silakan login ulang.")
        localStorage.removeItem("token")
        localStorage.removeItem("user")
        navigate("/login")
        return
      }

      const responseData = await response.json()

      if (response.ok && responseData.success) {
        alert("Barang berhasil dititipkan!")
        navigate("/listBarang")
      } else {
        setError(responseData.message || "Gagal mengirim data")
      }
    } catch (error) {
      console.error("Error submitting listing:", error)
      setError("Terjadi kesalahan saat mengirim data. Pastikan server berjalan.")
    } finally {
      setLoading(false)
    }
  }

  const handlePreview = () => {
    // Check if user is logged in
    if (!isLoggedIn) {
      alert("Silakan login terlebih dahulu untuk preview barang")
      navigate("/login")
      return
    }

    const token = localStorage.getItem("token")
    if (!token) {
      alert("Token tidak ditemukan. Silakan login ulang")
      navigate("/login")
      return
    }

    // Pass form data to preview page
    navigate("/preview", {
      state: {
        ...formData,
        imagePreview,
      },
    })
  }

  return (
    <div className="titip-jual-page">
      <Navbar />

      <main>
        <h2 className="form-title">Form Titip Jual Barang</h2>
        <div className="form-container">
          {error && <div style={{ color: "#ff6666", marginBottom: "20px", textAlign: "center" }}>{error}</div>}

          <form className="titip-form" onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Nama Barang *</label>
              <input
                type="text"
                name="namaBarang"
                className="form-input"
                placeholder="Nama barang"
                value={formData.namaBarang}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </div>

            <div className="form-group">
              <label>Kategori Barang *</label>
              <select
                name="kategori"
                className="form-input"
                value={formData.kategori}
                onChange={handleChange}
                required
                disabled={loading}
              >
                <option value="">Pilih Kategori</option>
                <option value="Elektronik">Elektronik</option>
                <option value="Fashion">Fashion</option>
                <option value="Gaming">Gaming</option>
                <option value="Audio">Audio</option>
                <option value="Aksesoris">Aksesoris</option>
              </select>
            </div>

            <div className="form-group">
              <label>Harga Awal *</label>
              <input
                type="number"
                name="hargaAwal"
                className="form-input"
                placeholder="Harga Awal"
                value={formData.hargaAwal}
                onChange={handleChange}
                min="0"
                required
                disabled={loading}
              />
            </div>

            <div className="form-group">
              <label>Kelipatan Lelang *</label>
              <input
                type="number"
                name="kelipatanLelang"
                className="form-input"
                placeholder="Kelipatan Lelang"
                value={formData.kelipatanLelang}
                onChange={handleChange}
                min="0"
                required
                disabled={loading}
              />
            </div>

            <div className="form-group">
              <label>Tanggal & Waktu Mulai Lelang *</label>
              <input
                type="datetime-local"
                name="mulaiLelang"
                className="form-input"
                value={formData.mulaiLelang}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </div>

            <div className="form-group">
              <label>Tanggal & Waktu Akhir Lelang *</label>
              <input
                type="datetime-local"
                name="akhirLelang"
                className="form-input"
                value={formData.akhirLelang}
                onChange={handleChange}
                required
                disabled={loading}
              />
            </div>

            <div className="form-group">
              <label>Deskripsi / Detail Barang</label>
              <textarea
                name="deskripsi"
                className="form-input"
                placeholder="Detail Barang"
                value={formData.deskripsi}
                onChange={handleChange}
                rows="4"
                disabled={loading}
              />
            </div>

            <div className="form-group">
              <label>Foto Barang</label>
              <input
                type="file"
                accept="image/jpeg,image/png,image/webp"
                onChange={handleImageChange}
                className="form-input"
                disabled={loading}
              />
              {imagePreview && (
                <img
                  src={imagePreview || "/placeholder.svg"}
                  alt="Preview"
                  className="preview-image"
                  style={{ maxWidth: "200px", marginTop: "10px" }}
                />
              )}
            </div>

            <div className="form-group">
              <label>Status Barang *</label>
              <select
                name="status"
                className="form-input"
                value={formData.status}
                onChange={handleChange}
                required
                disabled={loading}
              >
                <option value="">Pilih Status</option>
                <option value="Baru">Baru</option>
                <option value="Bekas">Bekas</option>
              </select>
            </div>

            <div className="form-buttons">
              <button type="button" className="preview-btn" onClick={handlePreview} disabled={loading}>
                Preview
              </button>
              <button type="submit" className="submit-button" disabled={loading}>
                {loading ? "Submitting..." : "Submit"}
              </button>
            </div>
          </form>
        </div>
      </main>
    </div>
  )
}

export default Titipjual
