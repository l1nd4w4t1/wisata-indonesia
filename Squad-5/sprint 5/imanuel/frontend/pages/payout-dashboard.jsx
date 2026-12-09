<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Dasbor Payout Komisi - NusantaraGo</title>
  <script src="https://unpkg.com/react@18/umd/react.production.min.js"></script>
  <script src="https://unpkg.com/react-dom@18/umd/react-dom.production.min.js"></script>
  <script src="https://unpkg.com/@babel/standalone/babel.min.js"></script>
  <style>
    body { font-family: system-ui, -apple-system, sans-serif; margin: 0; background: #f5f5f5; color: #1a1a1a; }
    .container { max-width: 1000px; margin: 0 auto; padding: 24px; }
    h1 { font-size: 24px; margin-bottom: 8px; }
    .subtitle { color: #666; margin-bottom: 24px; font-size: 14px; }
    .card { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); margin-bottom: 20px; }
    .btn { background: #1a1a1a; color: #fff; border: none; padding: 8px 16px; border-radius: 4px; cursor: pointer; font-size: 14px; }
    .btn:hover { background: #333; }
    .btn-secondary { background: #e5e5e5; color: #1a1a1a; }
    .btn-secondary:hover { background: #d4d4d4; }
    .btn:disabled { opacity: 0.5; cursor: not-allowed; }
    table { width: 100%; border-collapse: collapse; margin-top: 12px; }
    th, td { text-align: left; padding: 10px; border-bottom: 1px solid #e5e5e5; font-size: 14px; }
    th { background: #f9f9f9; font-weight: 600; color: #333; }
    tr:hover { background: #fafafa; }
    .status-badge { display: inline-block; padding: 4px 8px; border-radius: 4px; font-size: 12px; font-weight: 600; }
    .status-pending { background: #fff3cd; color: #856404; }
    .status-paid { background: #d4edda; color: #155724; }
    .status-failed { background: #f8d7da; color: #721c24; }
    .summary { display: flex; gap: 24px; margin-bottom: 16px; }
    .summary-box { background: #fff; padding: 16px; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); flex: 1; }
    .summary-value { font-size: 20px; font-weight: 700; color: #1a1a1a; }
    .summary-label { font-size: 12px; color: #666; text-transform: uppercase; }
    .empty { text-align: center; color: #888; padding: 24px; }
    .actions { display: flex; gap: 10px; justify-content: flex-end; margin-top: 16px; }
    h3 { font-size: 16px; margin: 24px 0 12px; }
  </style>
</head>
<body>
  <div id="root"></div>
  <script type="text/babel">
    const { useState, useEffect } = React;

    const API_BACKEND = "http://localhost:3002";
    const API_COMMISSIONS = "http://localhost:3001/api/v1/commissions";

    function formatCurrency(n) {
      return new Intl.NumberFormat("id-ID", { style: "currency", currency: "IDR", minimumFractionDigits: 0 }).format(n || 0);
    }

    function formatDate(iso) {
      if (!iso) return "-";
      return new Date(iso).toLocaleDateString("id-ID");
    }

    function PayoutTable({ data, onProcess }) {
      if (!data || data.length === 0) {
        return <div className="empty">Tidak ada komisi dalam antre payout.</div>;
      }
      return (
        <table>
          <thead>
            <tr>
              <th>Komisi ID</th>
              <th>Transaksi ID</th>
              <th>Mitra</th>
              <th>Jumlah Komisi</th>
              <th>Status</th>
              <th>Tanggal</th>
              <th>Aksi</th>
            </tr>
          </thead>
          <tbody>
            {data.map((c) => (
              <tr key={c.id}>
                <td>{c.id}</td>
                <td>{c.transaction_id || "-"}</td>
                <td>{c.partner_id}</td>
                <td>{formatCurrency(c.commission_amount)}</td>
                <td>
                  <span className={`status-badge status-${c.status}`}>{c.status}</span>
                </td>
                <td>{formatDate(c.created_at)}</td>
                <td>
                  {c.status === "pending" ? (
                    <button className="btn" onClick={() => onProcess(c.id, c.partner_id)}>
                      Proses Payout
                    </button>
                  ) : (
                    <button className="btn btn-secondary" disabled>Selesai</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      );
    }

    function App() {
      const [summary, setSummary] = useState({
        total_komisi_terkumpul: 0,
        pending_payout: 0,
        sudah_dibayar: 0,
        total_payout: 0,
      });
      const [commissions, setCommissions] = useState([]);
      const [loading, setLoading] = useState(false);

      const loadSummary = async () => {
        try {
          const res = await fetch(`${API_BACKEND}/api/v1/commissions/summary`);
          const json = await res.json();
          setSummary(json);
        } catch (err) {
          console.error("Gagal memuat ringkasan:", err);
        }
      };

      const loadCommissions = async () => {
        try {
          const res = await fetch(`${API_COMMISSIONS}?status=pending`);
          const json = await res.json();
          setCommissions(json.data || []);
        } catch (err) {
          console.error("Gagal memuat komisi:", err);
        }
      };

      useEffect(() => {
        loadSummary();
        loadCommissions();
      }, []);

      const handleProcessPayout = async (commissionId, partnerId) => {
        setLoading(true);
        try {
          const res = await fetch(`${API_BACKEND}/api/v1/payouts/process`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ commission_id: commissionId, partner_id: partnerId }),
          });
          if (res.ok) {
            loadSummary();
            loadCommissions();
          } else {
            const err = await res.json();
            alert("Gagal memproses payout: " + (err.error || "terjadi kesalahan"));
          }
        } catch (err) {
          alert("Gagal terhubung ke server payout.");
        } finally {
          setLoading(false);
        }
      };

      return (
        <div className="container">
          <h1>Dasbor Payout Komisi Platform</h1>
          <p className="subtitle">Antre pencairan komisi platform kepada mitra (Issue #25 - Sprint 5)</p>

          <div className="card">
            <div className="summary">
              <div className="summary-box">
                <div className="summary-value">{formatCurrency(summary.total_komisi_terkumpul)}</div>
                <div className="summary-label">Total Komisi Terkumpul</div>
              </div>
              <div className="summary-box">
                <div className="summary-value">{formatCurrency(summary.pending_payout)}</div>
                <div className="summary-label">Pending Payout</div>
              </div>
              <div className="summary-box">
                <div className="summary-value">{formatCurrency(summary.sudah_dibayar)}</div>
                <div className="summary-label">Sudah Dibayar</div>
              </div>
              <div className="summary-box">
                <div className="summary-value">{summary.total_payout}</div>
                <div className="summary-label">Total Payout Diproses</div>
              </div>
            </div>

            <div className="actions">
              <button className="btn btn-secondary" onClick={() => { loadSummary(); loadCommissions(); }}>
                Segarkan
              </button>
            </div>

            <h3>Antre Komisi Pending</h3>
            <PayoutTable data={commissions} onProcess={handleProcessPayout} />

            {loading && <p>Memproses...</p>}
          </div>
        </div>
      );
    }

    const root = ReactDOM.createRoot(document.getElementById("root"));
    root.render(<App />);
  </script>
</body>
</html>
