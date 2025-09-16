import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import "../styles/transaksi.css";

const Transaksi = () => {
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    fetchTransactions();
  }, []);

  const fetchTransactions = async () => {
    try {
      setLoading(true);
      setError("");

      const token = localStorage.getItem("token");
      const response = await fetch("http://localhost:8080/api/transactions/user", {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (!response.ok) {
        throw new Error("Failed to fetch transactions");
      }

      const data = await response.json();
      setTransactions(data.data || []);
    } catch (error) {
      console.error("Error fetching transactions:", error);
      setError(error.message || "Gagal memuat data transaksi");
    } finally {
      setLoading(false);
    }
  };

  const formatPrice = (price) => {
    if (!price && price !== 0) return "Rp 0,-";
    return `Rp ${Number(price).toLocaleString("id-ID")},-`;
  };

  const formatDateTime = (dateString) => {
    if (!dateString) return "-";
    try {
      const date = new Date(dateString);
      return date.toLocaleDateString("id-ID", {
        day: "2-digit",
        month: "long",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
      });
    } catch (error) {
      console.error("Error formatting datetime:", error);
      return "-";
    }
  };

  const getStatusBadgeClass = (status) => {
    switch (status.toLowerCase()) {
      case "pending":
        return "status-badge pending";
      case "paid":
        return "status-badge paid";
      case "completed":
        return "status-badge completed";
      case "cancelled":
        return "status-badge cancelled";
      default:
        return "status-badge";
    }
  };

  if (loading) {
    return <div className="loading">Memuat data transaksi...</div>;
  }

  if (error) {
    return <div className="error">{error}</div>;
  }

  return (
    <div className="transactions-container">
      <h1 className="page-title">Daftar Transaksi</h1>

      {transactions.length === 0 ? (
        <div className="no-transactions">
          <p>Belum ada transaksi</p>
        </div>
      ) : (
        <div className="transactions-list">
          {transactions.map((transaction) => (
            <div key={transaction.id} className="transaction-card">
              <div className="transaction-header">
                <h3 className="transaction-title">
                  {transaction.product?.name || "Produk tidak tersedia"}
                </h3>
                <span className={getStatusBadgeClass(transaction.status)}>
                  {transaction.status}
                </span>
              </div>

              <div className="transaction-details">
                <div className="detail-item">
                  <span className="detail-label">Total Pembayaran</span>
                  <span className="detail-value">{formatPrice(transaction.totalAmount)}</span>
                </div>

                <div className="detail-item">
                  <span className="detail-label">Tanggal Transaksi</span>
                  <span className="detail-value">{formatDateTime(transaction.createdAt)}</span>
                </div>

                {transaction.paymentProof && (
                  <div className="detail-item">
                    <span className="detail-label">Bukti Pembayaran</span>
                    <img
                      src={transaction.paymentProof}
                      alt="Bukti Pembayaran"
                      className="payment-proof"
                    />
                  </div>
                )}
              </div>

              <div className="transaction-actions">
                {transaction.status === "Pending" && (
                  <Link
                    to={`/upload-payment/${transaction.id}`}
                    className="action-button upload-payment"
                  >
                    Upload Bukti Pembayaran
                  </Link>
                )}
                <Link
                  to={`/transaction-detail/${transaction.id}`}
                  className="action-button view-detail"
                >
                  Lihat Detail
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default Transaksi; 