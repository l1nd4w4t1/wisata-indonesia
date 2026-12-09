<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Laporan Komisi Platform - NusantaraGo</title>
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
    table { width: 100%; border-collapse: collapse; margin-top: 12px; }
    th, td { text-align: left; padding: 10px; border-bottom: 1px solid #e5e5e5; font-size: 14px; }
    th { background: #f9f9f9; font-weight: 600; color: #333; }
    tr:hover { background: #fafafa; }
    .status-badge { display: inline-block; padding: 4px 8px; border-radius: 4px; font-size: 12px; font-weight: 600; }
    .status-pending { background: #fff3cd; color: #856404; }
    .status-paid { background: #d4edda; color: #155724; }
    .status-failed { background: #f8d7da; color: #721c24; }
    .filter-row { display: flex; gap: 12px; flex-wrap: wrap; align-items: end; margin-bottom: 16px; }
    .filter-group { display: flex; flex-direction: column; gap: 6px; min-width: 160px; }
    label { font-size: 12px; font-weight: 600; color: #555; }
    select, input { padding: 8px; border: 1px solid #ccc; border-radius: 4px; font-size: 14px; }
    .actions { display: flex; gap: 10px; justify-content: flex-end; margin-top: 16px; }
    .empty { text-align: center; color: #888; padding: 24px; }
    .summary { display: flex; gap: 24px; margin-bottom: 16px; }
    .summary-box { background: #fff; padding: 16px; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); flex: 1; }
    .summary-value { font-size: 20px; font-weight: 700; color: #1a1a1a; }
    .summary-label { font-size: 12px; color: #666; text-transform: uppercase; }
  </style>
</head>
<body>
  <div id="root"></div>
  <script type="text/babel">
    const { useState, useEffect } = React;

    const API_BASE = "http://localhost:3001/api/v1/commissions";

    function formatCurrency(n) {
      return new Intl.NumberFormat("id-ID", { style: "currency", currency: "IDR", minimumFractionDigits: 0 }).format(n);
    }

    function formatDate(iso) {
      if (!iso) return "-";
      return new Date(iso).toLocaleDateString("id-ID");
    }

    function CommissionTable({ data }) {
      if (!data || data.length === 0) {
        return <div className="empty">Belum ada data komisi.</div>;
      }
      return (
        <table>
          <thead>
            <tr>
              <th>Transaksi ID</th>
              <th>Mitra</th>
              <th>Nominal Transaksi</th>
              <th>Komisi Platform (%)</th>
              <th>Jumlah Komisi</th>
              <th>Status</th>
              <th>Tanggal</th>
            </tr>
          </thead>
          <tbody>
            {data.map((c) => (
              <tr key={c.id}>
                <td>{c.transaction_id}</td>
                <td>{c.partner_id}</td>
                <td>{formatCurrency(c.amount)}</td>
                <td>{c.commission_pct}</td>
                <td>{formatCurrency(c.commission_amount)}</td>
                <td>
                  <span className={`status-badge status-${c.status}`}>{c.status}</span>
                </td>
                <td>{formatDate(c.created_at)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      );
    }

    function CommissionFilter({ onFilterChange }) {
      const [filter, setFilter] = useState({
        partner_id: "",
        status: "",
        start_date: "",
        end_date: "",
      });

      const handleChange = (key) => (e) => {
        setFilter({ ...filter, [key]: e.target.value });
      };

      useEffect(() => {
        onFilterChange(filter);
      }, [filter, onFilterChange]);

      return (
        <div className="filter-row">
          <div className="filter-group">
            <label>Mitra</label>
            <input value={filter.partner_id} onChange={handleChange("partner_id")} placeholder="partner_id" />
          </div>
          <div className="filter-group">
            <label>Status</label>
            <select value={filter.status} onChange={handleChange("status")}>
              <option value="">Semua</option>
              <option value="pending">Pending</option>
              <option value="paid">Paid</option>
              <option value="failed">Failed</option>
            </select>
          </div>
          <div className="filter-group">
            <label>Dari Tanggal</label>
            <input type="date" value={filter.start_date} onChange={handleChange("start_date")} />
          </div>
          <div className="filter-group">
            <label>Sampai Tanggal</label>
            <input type="date" value={filter.end_date} onChange={handleChange("end_date")} />
          </div>
        </div>
      );
    }

    function ExportCsvButton({ data }) {
      const handleExport = () => {
        if (!data || data.length === 0) {
          alert("Tidak ada data untuk diekspor.");
          return;
        }
        const headers = ["Transaksi ID", "Mitra", "Nominal Transaksi", "Komisi Platform (%)", "Jumlah Komisi", "Status", "Tanggal"];
        const rows = data.map((c) => [
          c.transaction_id,
          c.partner_id,
          c.amount,
          c.commission_pct,
          c.commission_amount,
          c.status,
          c.created_at,
        ]);
        const csvContent = [
          headers.join(","),
          ...rows.map((r) => r.join(",")),
        ].join("\n");

        const blob = new Blob([csvContent], { type: "text/csv;charset=utf-8;" });
        const url = URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.setAttribute("href", url);
        link.setAttribute("download", "commissions_report.csv");
        link.style.visibility = "hidden";
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
      };

      return (
        <button className="btn btn-secondary" onClick={handleExport}>
          Export CSV
        </button>
      );
    }

    function App() {
      const [commissions, setCommissions] = useState([]);
      const [loading, setLoading] = useState(false);
      const [total, setTotal] = useState(0);
      const [filters, setFilters] = useState({});

      useEffect(() => {
        loadCommissions();
      }, []);

      const loadCommissions = async () => {
        setLoading(true);
        try {
          const params = new URLSearchParams(filters);
          const res = await fetch(`${API_BASE}?${params}`);
          const json = await res.json();
          setCommissions(json.data || []);
          setTotal(json.total || 0);
        } catch (err) {
          console.error("Gagal memuat data:", err);
        } finally {
          setLoading(false);
        }
      };

      const handleFilterChange = (filter) => {
        setFilters(filter);
        loadCommissions();
      };

      const totalKomisi = commissions.reduce((sum, c) => sum + c.commission_amount, 0);

      return (
        <div className="container">
          <h1>Laporan Komisi Platform</h1>
          <p className="subtitle">Pencatatan bagi hasil komisi platform dari transaksi pembayaran escrow (Issue #25 - Sprint 5)</p>

          <div className="card">
            <div className="summary">
              <div className="summary-box">
                <div className="summary-value">{commissions.length}</div>
                <div className="summary-label">Total Entri Komisi</div>
              </div>
              <div className="summary-box">
                <div className="summary-value">{formatCurrency(totalKomisi)}</div>
                <div className="summary-label">Jumlah Komisi Terkumpul</div>
              </div>
              <div className="summary-box">
                <div className="summary-value">{total}</div>
                <div className="summary-label">Total Data (Server)</div>
              </div>
            </div>

            <CommissionFilter onFilterChange={handleFilterChange} />

            <div className="actions">
              <ExportCsvButton data={commissions} />
            </div>

            <CommissionTable data={commissions} />
          </div>

          {loading && <p>Memuat data...</p>}
        </div>
      );
    }

    const root = ReactDOM.createRoot(document.getElementById("root"));
    root.render(<App />);
  </script>
</body>
</html>
