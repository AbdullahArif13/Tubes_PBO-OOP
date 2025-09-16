"use client"

import { useEffect, useState } from "react"
import { useParams, useNavigate } from "react-router-dom"
import "../styles/viewTransaksi.css"

const ViewTransaksi = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [transaction, setTransaction] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState("")
  const [paymentProof, setPaymentProof] = useState("")
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (id) {
      fetchTransaction()
    }
  }, [id])

  const fetchTransaction = async () => {
    try {
      setLoading(true)
      setError("")

      const token = localStorage.getItem("token")
      const response = await fetch(`http://localhost:8080/api/transactions/${id}`, {
        method: "GET",
        headers: {
          "Content-Type": "application/json",
          ...(token && { Authorization: `Bearer ${token}` }),
        },
      })

      if (!response.ok) {
        throw new Error("Failed to fetch transaction")
      }

      const data = await response.json()
      setTransaction(data.data || data)
    } catch (error) {
      console.error("Error fetching transaction:", error)
      setError("Gagal memuat detail transaksi")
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
        hour: "2-digit",
        minute: "2-digit",
      })
    } catch (error) {
      console.error("Error formatting date:", error)
      return "-"
    }
  }

  const handleSubmitPayment = async () => {
    if (!paymentProof.trim()) {
      alert("Mohon masukkan bukti pembayaran")
      return
    }

    try {
      setSubmitting(true)

      const token = localStorage.getItem("token")
      const response = await fetch(`http://localhost:8080/api/transactions/${id}/payment`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          ...(token && { Authorization: `Bearer ${token}` }),
        },
        body: JSON.stringify({ paymentProof: paymentProof.trim() }),
      })

      const data = await response.json()

      if (response.ok && data.success) {
        alert("Bukti pembayaran berhasil dikirim!")
        navigate("/ACCtransaksi")
      } else {
        alert(data.message || "Gagal mengirim bukti pembayaran")
      }
    } catch (error) {
      console.error("Error submitting payment:", error)
      alert(error.message || "Terjadi kesalahan saat mengirim bukti pembayaran")
    } finally {
      setSubmitting(false)
    }
  }

  const handleClose = () => {
    navigate("/ACCtransaksi")
  }

  if (loading) {
    return (
      <div className="transaction-modal-overlay">
        <div className="transaction-modal">
          <div className="loading" style={{ textAlign: "center", padding: "50px" }}>
            Loading transaction details...
          </div>
        </div>
      </div>
    )
  }

  if (error || !transaction) {
    return (
      <div className="transaction-modal-overlay">
        <div className="transaction-modal">
          <button className="close-button" onClick={handleClose}>
            ×
          </button>
          <div className="error" style={{ textAlign: "center", padding: "50px", color: "#ff6666" }}>
            {error || "Transaction not found"}
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="transaction-modal-overlay">
      <div className="transaction-modal">
        <button className="close-button" onClick={handleClose}>
          ×
        </button>
        <div className="transaction-content">
          <div className="product-section">
            <h2 className="product-name">{transaction.productName}</h2>
            <div className="transaction-info">
              <div className="info-item">
                <span className="label">Status Transaksi</span>
                <span className={`value status-badge ${transaction.status?.toLowerCase()}`}>
                  {transaction.status}
                </span>
              </div>
              <div className="info-item">
                <span className="label">Total Pembayaran</span>
                <span className="value">{formatPrice(transaction.finalPrice)}</span>
              </div>
              <div className="info-item">
                <span className="label">Tanggal Transaksi</span>
                <span className="value">{formatDate(transaction.transactionDate)}</span>
              </div>
              <div className="info-item">
                <span className="label">Contact Person</span>
                <span className="value">{transaction.contactPerson || "-"}</span>
              </div>
            </div>

            <div className="seller-info">
              <h3>Informasi Pembayaran</h3>
              <div className="seller-detail">
                <span className="seller-label">Bank</span>
                <span className="seller-value">{transaction.bank || "-"}</span>
              </div>
              <div className="seller-detail">
                <span className="seller-label">Nomor Rekening</span>
                <span className="seller-value">{transaction.accountNumber || "-"}</span>
              </div>
            </div>

            {transaction.status?.toLowerCase() === "pending" && (
              <div className="payment-section">
                <h3>Upload Bukti Pembayaran</h3>
                <input
                  type="text"
                  className="payment-input"
                  placeholder="Masukkan bukti pembayaran (URL atau nomor referensi)"
                  value={paymentProof}
                  onChange={(e) => setPaymentProof(e.target.value)}
                  disabled={submitting}
                />
                <button
                  className="submit-button"
                  onClick={handleSubmitPayment}
                  disabled={submitting || !paymentProof.trim()}
                >
                  {submitting ? "Mengirim..." : "Kirim Bukti Pembayaran"}
                </button>
              </div>
            )}

            {transaction.paymentProof && (
              <div className="payment-proof-section">
                <h3>Bukti Pembayaran</h3>
                <div className="payment-proof">
                  <span className="proof-label">Referensi:</span>
                  <span className="proof-value">{transaction.paymentProof}</span>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}

export default ViewTransaksi
