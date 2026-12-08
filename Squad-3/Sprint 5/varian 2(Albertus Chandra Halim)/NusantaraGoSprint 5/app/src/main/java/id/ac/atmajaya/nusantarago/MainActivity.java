package id.ac.atmajaya.nusantarago;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * NusantaraGo — Wizard Tour Package Builder (versi Android).
 * Port dari prototipe web: 8 langkah, panel SPK live, aturan segmen R1–R4,
 * bundling homestay/glamping, dan Keputusan & Rekomendasi SPK di ringkasan.
 */
public class MainActivity extends AppCompatActivity {

    // ---------- State wizard ----------
    private int step = 1;
    private String tripType = null;
    private String dest = null;
    private int days = 3;
    private int pax = 2;
    private long budget = 5000000;
    private String hotel = null;
    private String homestay = null;
    private String transport = null;
    private final Map<String, Boolean> services = new HashMap<>();
    private boolean servicesTouched = false;
    private String autoAppliedFor = null;

    private static final String[] STEP_TITLES = {
            "Jenis Trip", "Destinasi", "Durasi & Peserta", "Budget",
            "Penginapan", "Transportasi", "Layanan Tambahan", "Ringkasan"
    };
    private static final long[] BUDGET_CHIPS = {2500000, 5000000, 7500000, 12000000};
    private static final String[] BUDGET_CHIP_LABELS = {
            "Rp2,5 jt — Hemat", "Rp5 jt — Menengah", "Rp7,5 jt", "Rp12 jt — Premium*"
    };

    // ---------- View ----------
    private TextView tvSegBadge, tvSegWhy, tvPanelRows, tvEstPer, tvEstPerSub, tvBudgetState;
    private TextView tvPanelToggle;
    private LinearLayout panelDetail;
    private boolean panelExpanded = false;
    private ProgressBar budgetMeter, stepProgress;
    private TextView tvStepLabel, tvStepErr;
    private Button btnBack, btnNext;
    private LinearLayout[] stepViews;
    private LinearLayout tripChoices, destChoices, hotelChoices, hotelAlert, homestayPanel;
    private LinearLayout transportChoices, transportAlert, serviceChoices, bundleAlert, summaryContainer;
    private TextView tvDaysVal, tvPaxVal, tvDaysNote, tvBudgetVal, tvBudgetNote, tvAutoNote;
    private SeekBar seekDays, seekPax, seekBudget;
    private LinearLayout budgetChips;

    // ---------- Model hasil hitung ----------
    static class Segment {
        String name, rule, why;
    }

    static class Line {
        String label;
        long cost;
        Line(String label, long cost) { this.label = label; this.cost = cost; }
    }

    static class Warn {
        String type, title, body, action, actionLabel;
        Warn(String type, String title, String body, String action, String actionLabel) {
            this.type = type; this.title = title; this.body = body;
            this.action = action; this.actionLabel = actionLabel;
        }
    }

    static class Decision {
        String verdict;
        int total, bScore, sScore, cScore;
        List<String> reasons = new ArrayList<>();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bindViews();
        setupControls();
        refresh();
    }

    private void bindViews() {
        tvSegBadge = findViewById(R.id.tvSegBadge);
        tvSegWhy = findViewById(R.id.tvSegWhy);
        tvPanelRows = findViewById(R.id.tvPanelRows);
        tvEstPer = findViewById(R.id.tvEstPer);
        tvEstPerSub = findViewById(R.id.tvEstPerSub);
        tvBudgetState = findViewById(R.id.tvBudgetState);
        tvPanelToggle = findViewById(R.id.tvPanelToggle);
        panelDetail = findViewById(R.id.panelDetail);
        budgetMeter = findViewById(R.id.budgetMeter);
        stepProgress = findViewById(R.id.stepProgress);
        tvStepLabel = findViewById(R.id.tvStepLabel);
        tvStepErr = findViewById(R.id.tvStepErr);
        btnBack = findViewById(R.id.btnBack);
        btnNext = findViewById(R.id.btnNext);
        stepViews = new LinearLayout[]{
                findViewById(R.id.step1), findViewById(R.id.step2), findViewById(R.id.step3),
                findViewById(R.id.step4), findViewById(R.id.step5), findViewById(R.id.step6),
                findViewById(R.id.step7), findViewById(R.id.step8)
        };
        tripChoices = findViewById(R.id.tripChoices);
        destChoices = findViewById(R.id.destChoices);
        hotelChoices = findViewById(R.id.hotelChoices);
        hotelAlert = findViewById(R.id.hotelAlert);
        homestayPanel = findViewById(R.id.homestayPanel);
        transportChoices = findViewById(R.id.transportChoices);
        transportAlert = findViewById(R.id.transportAlert);
        serviceChoices = findViewById(R.id.serviceChoices);
        bundleAlert = findViewById(R.id.bundleAlert);
        summaryContainer = findViewById(R.id.summaryContainer);
        tvDaysVal = findViewById(R.id.tvDaysVal);
        tvPaxVal = findViewById(R.id.tvPaxVal);
        tvDaysNote = findViewById(R.id.tvDaysNote);
        tvBudgetVal = findViewById(R.id.tvBudgetVal);
        tvBudgetNote = findViewById(R.id.tvBudgetNote);
        tvAutoNote = findViewById(R.id.tvAutoNote);
        seekDays = findViewById(R.id.seekDays);
        seekPax = findViewById(R.id.seekPax);
        seekBudget = findViewById(R.id.seekBudget);
        budgetChips = findViewById(R.id.budgetChips);
    }

    private void setupControls() {
        tvPanelToggle.setOnClickListener(v -> togglePanel());
        tvSegWhy.setOnClickListener(v -> togglePanel());
        btnBack.setOnClickListener(v -> { if (step > 1) goTo(step - 1); });
        btnNext.setOnClickListener(v -> {
            if (step < 8) {
                String err = validateStep(step);
                if (err != null) { tvStepErr.setText(err); return; }
                goTo(step + 1);
            }
        });

        seekDays.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                days = progress + 1; refresh();
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        seekPax.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                pax = progress + 1; refresh();
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        seekBudget.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                budget = 1000000L + (long) progress * 250000L; refresh();
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        findViewById(R.id.btnDaysMinus).setOnClickListener(v -> setDays(days - 1));
        findViewById(R.id.btnDaysPlus).setOnClickListener(v -> setDays(days + 1));
        findViewById(R.id.btnPaxMinus).setOnClickListener(v -> setPax(pax - 1));
        findViewById(R.id.btnPaxPlus).setOnClickListener(v -> setPax(pax + 1));

        budgetChips.removeAllViews();
        for (int i = 0; i < BUDGET_CHIPS.length; i++) {
            final long val = BUDGET_CHIPS[i];
            Button b = new Button(this);
            b.setText(BUDGET_CHIP_LABELS[i]);
            b.setTextSize(12);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.setMarginStart(dp(6));
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> { budget = val; refresh(); });
            budgetChips.addView(b);
        }
    }

    private void togglePanel() {
        panelExpanded = !panelExpanded;
        panelDetail.setVisibility(panelExpanded ? View.VISIBLE : View.GONE);
        tvPanelToggle.setText(panelExpanded ? "Tutup detail ▲" : "Lihat detail ▼");
    }

    private void setDays(int d) {
        days = Math.max(1, Math.min(14, d));
        seekDays.setProgress(days - 1);
        refresh();
    }

    private void setPax(int p) {
        pax = Math.max(1, Math.min(30, p));
        seekPax.setProgress(pax - 1);
        refresh();
    }

    @Override
    public void onBackPressed() {
        if (step > 1) { goTo(step - 1); } else { super.onBackPressed(); }
    }

    // ---------- Format ----------
    static String fmt(long v) {
        String s = String.valueOf(v);
        StringBuilder b = new StringBuilder("Rp");
        int n = s.length();
        for (int i = 0; i < n; i++) {
            b.append(s.charAt(i));
            int rem = n - i - 1;
            if (rem > 0 && rem % 3 == 0) b.append('.');
        }
        return b.toString();
    }

    static String fmtShort(long v) {
        if (v >= 1000000) {
            double jt = v / 1000000.0;
            String t;
            if (jt == Math.floor(jt)) t = String.valueOf((long) jt);
            else t = String.valueOf(jt).replace('.', ',');
            return "Rp" + t + " jt";
        }
        return "Rp" + (v / 1000) + " rb";
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    // ---------- Logika SPK ----------
    private int nights() { return days - 1; }

    private Segment detectSegment() {
        Segment s = new Segment();
        if (pax >= 8) {
            s.name = "Rombongan"; s.rule = "R1";
            s.why = "Pax " + pax + " orang (≥ 8) → aturan R1.";
        } else if (budget >= 10000000 && days >= 5) {
            s.name = "Premium"; s.rule = "R2";
            s.why = "Budget " + fmt(budget) + " (≥ Rp10 jt) dan durasi " + days + " hari (≥ 5) → aturan R2.";
        } else if (budget < 3500000) {
            s.name = "Hemat"; s.rule = "R3";
            s.why = "Budget " + fmt(budget) + " (< Rp3,5 jt) → aturan R3.";
        } else {
            s.name = "Menengah"; s.rule = "R4";
            s.why = "Tidak ada aturan khusus yang terpicu → aturan bawaan R4.";
        }
        return s;
    }

    private long homestayUnits(WizardData.Stay hs) {
        return (long) Math.ceil((double) pax / hs.cap);
    }

    private long homestayPerNight(WizardData.Stay hs) {
        long raw = homestayUnits(hs) * hs.price / Math.max(pax, 1);
        return Math.round(raw / 1000.0) * 1000;
    }

    private WizardData.Stay bestStayForDest() {
        WizardData.Stay best = null;
        long bestVal = Long.MAX_VALUE;
        for (WizardData.Stay hs : WizardData.staysFor(dest)) {
            long v = homestayPerNight(hs);
            if (v < bestVal) { bestVal = v; best = hs; }
        }
        return best;
    }

    private String stayName(WizardData.Stay hs) {
        return hs.type.equals("glamping") ? "Glamping · " + hs.name : hs.name;
    }

    private List<Line> estimateLines() {
        List<Line> lines = new ArrayList<>();
        WizardData.Destination d = WizardData.findDest(dest);
        if (d == null) return lines;
        lines.add(new Line("Paket dasar destinasi — " + d.name + " (" + fmtShort(d.base) + " × " + days + " hari)",
                d.base * days));
        WizardData.Stay hs = WizardData.findStay(homestay);
        if ("homestay".equals(hotel) && hs != null) {
            long per = homestayPerNight(hs);
            String nm = hs.type.equals("glamping") ? "Upgrade glamping · " + hs.name : hs.name;
            lines.add(new Line("Penginapan — " + nm + " (" + fmtShort(hs.price) + " / unit ÷ " + pax
                    + " orang = " + fmtShort(per) + " × " + nights() + " malam)", per * nights()));
        } else {
            WizardData.Option h = WizardData.findHotel(hotel);
            if (h != null) lines.add(new Line("Penginapan — " + h.name + " (" + fmtShort(h.price) + " × " + nights() + " malam)",
                    h.price * nights()));
        }
        WizardData.Option t = WizardData.findTransport(transport);
        if (t != null) {
            long cost = t.price * days;
            String label = "Transportasi — " + t.name + " (" + fmtShort(t.price) + " × " + days + " hari)";
            if ("open".equals(tripType)) {
                cost = Math.round(cost * 0.8);
                label += " · potongan berbagi Open Trip −20%";
            }
            lines.add(new Line(label, cost));
        }
        for (WizardData.Service sv : WizardData.SERVICES) {
            if (Boolean.TRUE.equals(services.get(sv.id))) {
                if (sv.per.equals("hari")) {
                    lines.add(new Line("Layanan — " + sv.name + " (" + fmtShort(sv.price) + " × " + days + " hari)",
                            sv.price * days));
                } else {
                    lines.add(new Line("Layanan — " + sv.name + " (" + fmtShort(sv.price) + " / trip)", sv.price));
                }
            }
        }
        return lines;
    }

    private long estimatePer() {
        long total = 0;
        for (Line l : estimateLines()) total += l.cost;
        return total;
    }

    private boolean openMismatch() {
        if (!"open".equals(tripType)) return false;
        WizardData.Option h = WizardData.findHotel(hotel);
        WizardData.Option t = WizardData.findTransport(transport);
        return (h != null && h.priv) || (t != null && t.priv);
    }

    private List<Warn> warnings() {
        List<Warn> out = new ArrayList<>();
        Segment seg = detectSegment();
        long est = estimatePer();
        WizardData.Option h = WizardData.findHotel(hotel);
        WizardData.Option t = WizardData.findTransport(transport);
        if (openMismatch()) {
            List<String> names = new ArrayList<>();
            if (h != null && h.priv) names.add("penginapan " + h.name);
            if (t != null && t.priv) names.add("transportasi " + t.name);
            StringBuilder joined = new StringBuilder();
            for (int i = 0; i < names.size(); i++) {
                if (i > 0) joined.append(" dan ");
                joined.append(names.get(i));
            }
            out.add(new Warn("warn", "Kombinasi ini cenderung Private Trip",
                    "Di data Sprint 3, " + joined + " hampir selalu dipesan sebagai Private Trip. "
                            + "Open Trip umumnya memakai penginapan & transportasi yang dibagi banyak peserta. "
                            + "Kamu tetap bisa lanjut — tapi pertimbangkan ganti jenis trip.",
                    "private", "Ubah ke Private Trip"));
        }
        if (WizardData.findDest(dest) != null && est > budget) {
            out.add(new Warn("bad", "Estimasi melebihi budget",
                    "Estimasi paketmu " + fmt(est) + "/orang, melebihi budget " + fmt(budget) + "/orang sebesar "
                            + fmt(est - budget) + ". Turunkan kelas penginapan/transportasi atau kurangi layanan agar kembali ke dalam budget.",
                    null, null));
        }
        WizardData.Stay best = bestStayForDest();
        if (best != null && !"homestay".equals(hotel) && h != null) {
            long hsLine = homestayPerNight(best);
            if (hsLine < h.price && (seg.name.equals("Hemat") || seg.name.equals("Menengah") || est > budget)) {
                out.add(new Warn("good", "Saran bundling: homestay lebih hemat",
                        "Bundling paketmu dengan " + stayName(best) + " di " + WizardData.findDest(dest).name
                                + " cuma " + fmt(hsLine) + "/orang/malam — hemat " + fmt(h.price - hsLine)
                                + "/orang/malam dibanding " + h.name + ", plus pengalaman tinggal bareng warga lokal.",
                        "bundle-hs", "Pakai Bundling Homestay Ini"));
            }
        }
        if (Boolean.TRUE.equals(services.get("guide")) && !Boolean.TRUE.equals(services.get("meal"))) {
            out.add(new Warn("warn", "Saran bundling: tambahkan Paket Makan?",
                    "76% wisatawan yang memesan pemandu wisata di data juga memesan paket makan — pemandu biasanya "
                            + "mengatur ritme makan di tengah itinerary, jadi keduanya memang sering jalan bareng.",
                    "meal", "Tambah Paket Makan"));
        }
        if (pax >= 8 && ("motor".equals(transport) || "mobil".equals(transport))) {
            out.add(new Warn("warn", "Kendaraan kurang realistis untuk rombongan",
                    "Dengan " + pax + " peserta, Elf/Minibus atau Bus Pariwisata lebih realistis dan biasanya "
                            + "lebih murah per orang daripada menyewa banyak kendaraan kecil.",
                    "elf", "Ganti ke Elf / Minibus"));
        }
        if (days >= 4 && !Boolean.TRUE.equals(services.get("insurance")) && step >= 7) {
            out.add(new Warn("warn", "Pertimbangkan asuransi perjalanan",
                    "Untuk perjalanan " + days + " hari, asuransi perjalanan adalah layanan yang paling sering "
                            + "direkomendasikan — melindungi dari biaya medis & keterlambatan yang tidak terduga.",
                    "insurance", "Tambah Asuransi"));
        }
        return out;
    }

    private Decision spkDecision() {
        Segment seg = detectSegment();
        long est = estimatePer();
        Decision d = new Decision();
        d.bScore = est <= budget ? 100 : Math.max(0, (int) Math.round(100 - (est - budget) * 100.0 / budget));
        List<String> bundle = WizardData.AUTO_BUNDLE.get(seg.name);
        if (bundle == null) bundle = new ArrayList<>();
        if (seg.name.equals("Hemat")) {
            int cnt = 0;
            for (WizardData.Service sv : WizardData.SERVICES) if (Boolean.TRUE.equals(services.get(sv.id))) cnt++;
            d.sScore = cnt <= 1 ? 100 : Math.max(0, 100 - (cnt - 1) * 25);
        } else if (bundle.isEmpty()) {
            d.sScore = 100;
        } else {
            int hit = 0;
            for (String id : bundle) if (Boolean.TRUE.equals(services.get(id))) hit++;
            d.sScore = (int) Math.round(hit * 100.0 / bundle.size());
        }
        d.cScore = openMismatch() ? 40 : 100;
        d.total = (int) Math.round(0.4 * d.bScore + 0.3 * d.sScore + 0.3 * d.cScore);
        d.verdict = d.total >= 80 ? "Direkomendasikan" : (d.total >= 60 ? "Layak, dengan catatan" : "Perlu penyesuaian");
        d.reasons.add("Segmen terdeteksi: " + seg.name + " (" + seg.rule + ") — " + seg.why);
        if (est <= budget) {
            d.reasons.add("Estimasi " + fmt(est) + "/orang masih di dalam budget " + fmt(budget)
                    + "/orang (sisa " + fmt(budget - est) + ").");
        } else {
            d.reasons.add("Estimasi " + fmt(est) + "/orang MELEBIHI budget " + fmt(budget)
                    + "/orang sebesar " + fmt(est - budget) + " — turunkan kelas penginapan/transportasi atau kurangi layanan.");
        }
        if (openMismatch()) {
            d.reasons.add("Ada ketidaksesuaian jenis trip: Open Trip dipadukan dengan penginapan/transportasi yang cenderung Private Trip.");
        } else {
            d.reasons.add("Kombinasi jenis trip, penginapan, dan transportasi konsisten (tidak ada pola menyimpang dari data).");
        }
        WizardData.Stay hs = WizardData.findStay(homestay);
        if ("homestay".equals(hotel) && hs != null) {
            d.reasons.add("Bundling homestay/glamping aktif: " + stayName(hs) + " — " + fmt(homestayPerNight(hs))
                    + "/orang/malam, tipe kenyamanan fleksibel sesuai user story Issue #23.");
        }
        if (seg.name.equals("Hemat")) {
            d.reasons.add("Layanan tambahan dijaga minimal sesuai karakter segmen Hemat.");
        } else if (d.sScore >= 100) {
            d.reasons.add("Layanan yang dipilih sudah lengkap mengikuti bundel segmen " + seg.name + ".");
        } else if (d.sScore > 0) {
            d.reasons.add("Layanan baru sebagian mengikuti bundel segmen " + seg.name + " (" + d.sScore + "%).");
        } else {
            d.reasons.add("Belum ada layanan dari bundel segmen " + seg.name + " yang dipilih.");
        }
        return d;
    }

    // ---------- Helper tampilan ----------
    private TextView tv(String text, float sp, int colorRes, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(ContextCompat.getColor(this, colorRes));
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private LinearLayout.LayoutParams wrapLp(int bottomMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(bottomMarginDp);
        return lp;
    }

    private TextView tagView(String text, boolean green) {
        TextView t = tv(text, 11, green ? R.color.ng_primary : R.color.ng_ink2, true);
        t.setBackgroundResource(green ? R.drawable.bg_tag_green : R.drawable.bg_tag);
        t.setPadding(dp(8), dp(3), dp(8), dp(3));
        return t;
    }

    private LinearLayout choiceCard(String title, String tag, boolean tagGreen, String desc,
                                    String priceLine, boolean selected, View.OnClickListener listener) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(selected ? R.drawable.bg_choice_selected : R.drawable.bg_choice);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setLayoutParams(wrapLp(10));
        card.setClickable(true);
        card.setOnClickListener(listener);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView titleTv = tv(title, 15, R.color.ng_ink, true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleTv.setLayoutParams(tlp);
        row.addView(titleTv);
        if (tag != null) row.addView(tagView(tag, tagGreen));
        card.addView(row);

        if (desc != null) {
            TextView d = tv(desc, 13, R.color.ng_ink2, false);
            LinearLayout.LayoutParams dlp = wrapLp(0);
            dlp.topMargin = dp(4);
            d.setLayoutParams(dlp);
            card.addView(d);
        }
        if (priceLine != null) {
            TextView p = tv(priceLine, 13, R.color.ng_primary, true);
            LinearLayout.LayoutParams plp = wrapLp(0);
            plp.topMargin = dp(6);
            p.setLayoutParams(plp);
            card.addView(p);
        }
        return card;
    }

    private View alertView(final Warn w) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int bg, ink;
        if (w.type.equals("bad")) { bg = R.drawable.bg_alert_bad; ink = R.color.ng_bad_ink; }
        else if (w.type.equals("good")) { bg = R.drawable.bg_alert_good; ink = R.color.ng_good_ink; }
        else { bg = R.drawable.bg_alert_warn; ink = R.color.ng_warn_ink; }
        box.setBackgroundResource(bg);
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.setLayoutParams(wrapLp(10));
        box.addView(tv(w.title, 14, ink, true));
        TextView body = tv(w.body, 13, ink, false);
        LinearLayout.LayoutParams blp = wrapLp(0);
        blp.topMargin = dp(3);
        body.setLayoutParams(blp);
        box.addView(body);
        if (w.action != null) {
            Button b = new Button(this);
            b.setText(w.actionLabel);
            b.setTextSize(13);
            b.setTextColor(ContextCompat.getColor(this, R.color.white));
            b.setBackgroundResource(R.drawable.bg_btn_primary);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.topMargin = dp(8);
            b.setLayoutParams(alp);
            b.setOnClickListener(v -> applyAction(w.action));
            box.addView(b);
        }
        return box;
    }

    private void applyAction(String action) {
        switch (action) {
            case "private":
                tripType = "private";
                toast("Jenis trip diubah ke Private Trip.");
                break;
            case "meal":
                services.put("meal", true); servicesTouched = true;
                toast("Paket Makan ditambahkan.");
                break;
            case "elf":
                transport = "elf";
                toast("Transportasi diganti ke Elf / Minibus.");
                break;
            case "insurance":
                services.put("insurance", true); servicesTouched = true;
                toast("Asuransi Perjalanan ditambahkan.");
                break;
            case "bundle-hs": {
                WizardData.Stay best = bestStayForDest();
                if (best != null) {
                    hotel = "homestay"; homestay = best.id;
                    toast("Bundling diterapkan: " + stayName(best) + ".");
                }
                break;
            }
        }
        refresh();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    // ---------- Render ----------
    private void refresh() {
        renderPanel();
        renderTripChoices();
        renderDestChoices();
        renderDaysPax();
        renderBudget();
        renderHotels();
        renderTransports();
        renderServices();
        if (step == 8) renderSummary();
        updateNav();
    }

    private void renderPanel() {
        Segment seg = detectSegment();
        tvSegBadge.setText(seg.name + " · " + seg.rule);
        tvSegWhy.setText(WizardData.SEGMENT_DESC.get(seg.name) + " " + seg.why);

        WizardData.Destination d = WizardData.findDest(dest);
        WizardData.Option h = WizardData.findHotel(hotel);
        WizardData.Option t = WizardData.findTransport(transport);
        int svcCount = 0;
        for (Boolean b : services.values()) if (Boolean.TRUE.equals(b)) svcCount++;
        String rows = "Jenis trip: " + (tripType == null ? "—" : (tripType.equals("open") ? "Open Trip" : "Private Trip"))
                + "\nDestinasi: " + (d == null ? "—" : d.name + " (" + d.area + ")")
                + "\nDurasi: " + days + " hari (" + nights() + " malam)"
                + "\nPeserta: " + pax + " orang"
                + "\nBudget acuan: " + fmt(budget) + "/orang"
                + "\nPenginapan: " + panelHotelText(h)
                + "\nTransportasi: " + (t == null ? "—" : t.name)
                + "\nLayanan aktif: " + svcCount + " dipilih";
        tvPanelRows.setText(rows);

        long est = estimatePer();
        tvEstPer.setText(fmt(est));
        tvEstPerSub.setText("per orang · total grup " + fmt(est * pax) + " untuk " + pax + " orang");
        int pct = budget > 0 ? (int) Math.round(est * 100.0 / budget) : 0;
        budgetMeter.setProgress(Math.min(pct, 100));
        if (d == null) {
            tvBudgetState.setText("Pilih destinasi untuk mulai estimasi.");
            tvBudgetState.setTextColor(ContextCompat.getColor(this, R.color.ng_ink));
        } else if (est <= budget) {
            tvBudgetState.setText("Di dalam budget — sisa " + fmt(budget - est) + "/orang (" + pct + "% terpakai).");
            tvBudgetState.setTextColor(ContextCompat.getColor(this, R.color.ng_primary));
        } else {
            tvBudgetState.setText("Melebihi budget " + fmt(est - budget) + "/orang (" + pct + "%).");
            tvBudgetState.setTextColor(ContextCompat.getColor(this, R.color.ng_bad_ink));
        }
    }

    private String panelHotelText(WizardData.Option h) {
        if (h == null) return "—";
        if (h.id.equals("homestay")) {
            WizardData.Stay hs = WizardData.findStay(homestay);
            if (hs != null) return stayName(hs) + " — " + fmt(homestayPerNight(hs)) + "/orang/malam";
        }
        return h.name;
    }

    private void renderTripChoices() {
        tripChoices.removeAllViews();
        for (final WizardData.TripType tt : WizardData.TRIP_TYPES) {
            tripChoices.addView(choiceCard(tt.name, null, false, tt.desc, tt.points,
                    tt.id.equals(tripType), v -> { tripType = tt.id; tvStepErr.setText(""); refresh(); }));
        }
    }

    private void renderDestChoices() {
        destChoices.removeAllViews();
        for (final WizardData.Destination d : WizardData.DESTINATIONS) {
            boolean selected = d.id.equals(dest);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setBackgroundResource(selected ? R.drawable.bg_choice_selected : R.drawable.bg_choice);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            card.setLayoutParams(wrapLp(10));
            card.setClickable(true);
            card.setOnClickListener(v -> {
                dest = d.id;
                WizardData.Stay hs = WizardData.findStay(homestay);
                if (hs != null && !hs.dest.equals(dest)) homestay = null;
                tvStepErr.setText("");
                refresh();
            });
            TextView photo = tv(d.name.substring(0, 1), 22, R.color.white, true);
            photo.setBackgroundResource(R.drawable.bg_photo);
            photo.setGravity(Gravity.CENTER);
            photo.setLayoutParams(new LinearLayout.LayoutParams(dp(56), dp(56)));
            card.addView(photo);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.setMarginStart(dp(12));
            col.setLayoutParams(clp);
            col.addView(tv(d.name, 15, R.color.ng_ink, true));
            col.addView(tv(d.area, 12, R.color.ng_ink2, false));
            TextView desc = tv(d.desc, 13, R.color.ng_ink2, false);
            LinearLayout.LayoutParams dlp = wrapLp(0);
            dlp.topMargin = dp(3);
            desc.setLayoutParams(dlp);
            col.addView(desc);
            TextView price = tv(fmtShort(d.base) + "/hari", 13, R.color.ng_primary, true);
            LinearLayout.LayoutParams plp = wrapLp(0);
            plp.topMargin = dp(5);
            price.setLayoutParams(plp);
            col.addView(price);
            card.addView(col);
            destChoices.addView(card);
        }
    }

    private void renderDaysPax() {
        tvDaysVal.setText("Durasi: " + days + " hari");
        tvPaxVal.setText("Peserta: " + pax + " orang");
        Segment seg = detectSegment();
        tvDaysNote.setText("Durasi " + days + " hari = " + nights() + " malam penginapan. Dengan pax & budget saat ini, "
                + "sistem mendeteksi segmen " + seg.name + " (" + seg.rule + "). Ubah pax/budget dan lihat panel SPK berubah.");
    }

    private void renderBudget() {
        tvBudgetVal.setText(fmt(budget));
        if (seekBudget.getProgress() != (int) ((budget - 1000000) / 250000)) {
            seekBudget.setProgress((int) ((budget - 1000000) / 250000));
        }
        Segment seg = detectSegment();
        tvBudgetNote.setText("Acuan segmen dari data mining Sprint 3: < Rp3,5 jt = Hemat · Rp3,5–10 jt = Menengah · "
                + "≥ Rp10 jt & ≥ 5 hari = Premium. Saat ini budgetmu masuk segmen " + seg.name + " (" + seg.rule + "). "
                + "*Chip Premium memenuhi syarat budget R2 — tetap butuh durasi ≥ 5 hari.");
    }

    private void renderHotels() {
        hotelChoices.removeAllViews();
        for (final WizardData.Option o : WizardData.HOTELS) {
            hotelChoices.addView(choiceCard(o.name, o.priv ? "Cenderung Private" : null, false, o.desc,
                    fmtShort(o.price) + "/malam", o.id.equals(hotel),
                    v -> { hotel = o.id; if (!o.id.equals("homestay")) homestay = null; tvStepErr.setText(""); refresh(); }));
        }
        hotelAlert.removeAllViews();
        for (Warn w : warnings()) {
            if ("private".equals(w.action)) hotelAlert.addView(alertView(w));
        }
        renderHomestayPanel();
    }

    private void renderHomestayPanel() {
        homestayPanel.removeAllViews();
        if (WizardData.findDest(dest) == null) return;
        WizardData.Stay best = bestStayForDest();
        if ("homestay".equals(hotel)) {
            TextView info = tv("Upgrade Homestay / Glamping — menginap di homestay/glamping mitra di "
                    + WizardData.findDest(dest).name + ". Harga per unit per malam, dibagi rata ke peserta; "
                    + "jumlah unit menyesuaikan kapasitas (dibulatkan ke atas). Pilih salah satu untuk melanjutkan.",
                    13, R.color.ng_ink2, false);
            info.setBackgroundResource(R.drawable.bg_card);
            info.setPadding(dp(12), dp(10), dp(12), dp(10));
            info.setLayoutParams(wrapLp(10));
            homestayPanel.addView(info);
            for (final WizardData.Stay hs : WizardData.staysFor(dest)) {
                long per = homestayPerNight(hs);
                long units = homestayUnits(hs);
                String priceLine = fmt(hs.price) + "/unit/malam → " + fmtShort(per) + "/orang/malam"
                        + (units > 1 ? " · butuh " + units + " unit untuk " + pax + " orang" : "");
                String tag = best != null && best.id.equals(hs.id) ? "Rekomendasi SPK" : null;
                homestayPanel.addView(choiceCard(stayName(hs), tag, true,
                        hs.host + " · ★ " + hs.rating + " · maks " + hs.cap + " orang/unit — " + hs.desc,
                        priceLine, hs.id.equals(homestay),
                        v -> { homestay = hs.id; tvStepErr.setText(""); refresh(); }));
            }
        } else {
            for (Warn w : warnings()) {
                if ("bundle-hs".equals(w.action)) homestayPanel.addView(alertView(w));
            }
        }
    }

    private void renderTransports() {
        transportChoices.removeAllViews();
        for (final WizardData.Option o : WizardData.TRANSPORTS) {
            transportChoices.addView(choiceCard(o.name, o.priv ? "Cenderung Private" : null, false, o.desc,
                    fmtShort(o.price) + "/hari", o.id.equals(transport),
                    v -> { transport = o.id; tvStepErr.setText(""); refresh(); }));
        }
        transportAlert.removeAllViews();
        for (Warn w : warnings()) {
            if ("private".equals(w.action)) transportAlert.addView(alertView(w));
        }
    }

    private void renderServices() {
        Segment seg = detectSegment();
        if (!servicesTouched && !seg.name.equals(autoAppliedFor)) {
            List<String> bundle = WizardData.AUTO_BUNDLE.get(seg.name);
            services.clear();
            if (bundle != null) for (String id : bundle) services.put(id, true);
            autoAppliedFor = seg.name;
        }
        if (servicesTouched) {
            tvAutoNote.setText("Kamu sudah menyesuaikan layanan sendiri — saran bundel otomatis tidak lagi menimpa pilihanmu.");
        } else {
            List<String> bundle = WizardData.AUTO_BUNDLE.get(seg.name);
            if (bundle == null || bundle.isEmpty()) {
                tvAutoNote.setText("Bundel otomatis segmen " + seg.name + ": tidak ada layanan wajib — Hemat memang minim layanan.");
            } else {
                List<String> names = new ArrayList<>();
                for (String id : bundle) {
                    WizardData.Service sv = WizardData.findService(id);
                    if (sv != null) names.add(sv.name);
                }
                tvAutoNote.setText("Bundel otomatis segmen " + seg.name + ": " + joinNames(names)
                        + " sudah dicentang untukmu. Kamu tetap bebas mengubahnya.");
            }
        }
        serviceChoices.removeAllViews();
        for (final WizardData.Service sv : WizardData.SERVICES) {
            boolean on = Boolean.TRUE.equals(services.get(sv.id));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(on ? R.drawable.bg_choice_selected : R.drawable.bg_choice);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            row.setLayoutParams(wrapLp(8));
            row.setClickable(true);
            row.setOnClickListener(v -> {
                services.put(sv.id, !Boolean.TRUE.equals(services.get(sv.id)));
                servicesTouched = true;
                refresh();
            });
            TextView box = tv(on ? "✓" : "", 15, R.color.ng_primary, true);
            box.setGravity(Gravity.CENTER);
            box.setBackgroundResource(R.drawable.bg_card);
            box.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
            row.addView(box);
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.setMarginStart(dp(10));
            col.setLayoutParams(clp);
            col.addView(tv(sv.name, 14, R.color.ng_ink, true));
            col.addView(tv(sv.desc, 12, R.color.ng_ink2, false));
            row.addView(col);
            row.addView(tv(fmtShort(sv.price) + (sv.per.equals("hari") ? "/hari" : "/trip"), 13, R.color.ng_primary, true));
            serviceChoices.addView(row);
        }
        bundleAlert.removeAllViews();
        for (Warn w : warnings()) {
            if ("meal".equals(w.action) || "insurance".equals(w.action)) bundleAlert.addView(alertView(w));
        }
    }

    private String joinNames(List<String> names) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) b.append(i == names.size() - 1 ? " dan " : ", ");
            b.append(names.get(i));
        }
        return b.toString();
    }

    // ---------- Navigasi ----------
    private void goTo(int n) {
        step = n;
        for (int i = 0; i < stepViews.length; i++) {
            stepViews[i].setVisibility(i == n - 1 ? View.VISIBLE : View.GONE);
        }
        tvStepLabel.setText("Langkah " + n + " dari 8 — " + STEP_TITLES[n - 1]);
        stepProgress.setProgress(n);
        tvStepErr.setText("");
        View parent = (View) stepViews[0].getParent();
        if (parent != null && parent.getParent() instanceof ScrollView) {
            ((ScrollView) parent.getParent()).scrollTo(0, 0);
        }
        if (n == 8) renderSummary();
        updateNav();
        refresh();
    }

    private void updateNav() {
        btnBack.setVisibility(step > 1 ? View.VISIBLE : View.INVISIBLE);
        btnBack.setText(step == 8 ? "← Ubah Pilihan" : "← Kembali");
        btnNext.setVisibility(step == 8 ? View.GONE : View.VISIBLE);
        btnNext.setText(step == 7 ? "Lihat Ringkasan →" : "Lanjut →");
    }

    private String validateStep(int n) {
        switch (n) {
            case 1:
                if (tripType == null) return "Pilih jenis trip dulu ya — Open Trip atau Private Trip.";
                break;
            case 2:
                if (dest == null) return "Pilih salah satu destinasi dulu.";
                break;
            case 5:
                if (hotel == null) return "Pilih kelas penginapan dulu.";
                if ("homestay".equals(hotel) && homestay == null)
                    return "Kamu memilih Homestay / Guesthouse — pilih dulu homestay/glamping-nya dari daftar upgrade.";
                break;
            case 6:
                if (transport == null) return "Pilih transportasi dulu.";
                break;
        }
        return null;
    }

    // ---------- Ringkasan ----------
    private TextView sectionTitle(String text) {
        TextView t = tv(text, 15, R.color.ng_ink, true);
        LinearLayout.LayoutParams lp = wrapLp(8);
        lp.topMargin = dp(14);
        t.setLayoutParams(lp);
        return t;
    }

    private void kvRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(wrapLp(4));
        TextView l = tv(label, 13, R.color.ng_ink2, false);
        l.setLayoutParams(new LinearLayout.LayoutParams(dp(120), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(l);
        TextView v = tv(value, 13, R.color.ng_ink, true);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(v);
        parent.addView(row);
    }

    private String hotelSummaryText() {
        WizardData.Option h = WizardData.findHotel(hotel);
        if (h == null) return "—";
        if (h.id.equals("homestay")) {
            WizardData.Stay hs = WizardData.findStay(homestay);
            if (hs != null) return stayName(hs) + " — " + fmt(homestayPerNight(hs)) + "/orang/malam";
        }
        return h.name;
    }

    private String serviceNamesText() {
        List<String> names = new ArrayList<>();
        for (WizardData.Service sv : WizardData.SERVICES) {
            if (Boolean.TRUE.equals(services.get(sv.id))) names.add(sv.name);
        }
        return names.isEmpty() ? "Tidak ada" : joinNames(names);
    }

    private void renderSummary() {
        summaryContainer.removeAllViews();
        Segment seg = detectSegment();
        WizardData.Destination d = WizardData.findDest(dest);
        WizardData.Option t = WizardData.findTransport(transport);
        long est = estimatePer();

        // Hero
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackgroundResource(R.drawable.bg_panel_dark);
        hero.setPadding(dp(16), dp(14), dp(16), dp(14));
        hero.setLayoutParams(wrapLp(0));
        TextView heroTitle = tv(d != null ? d.name : "—", 20, R.color.white, true);
        hero.addView(heroTitle);
        TextView heroSub = tv((tripType != null && tripType.equals("open") ? "Open Trip" : "Private Trip")
                + " · " + days + " hari · " + pax + " orang · Segmen " + seg.name,
                13, R.color.ng_on_dark2, false);
        LinearLayout.LayoutParams hlp = wrapLp(0);
        hlp.topMargin = dp(3);
        heroSub.setLayoutParams(hlp);
        hero.addView(heroSub);
        summaryContainer.addView(hero);

        // Detail paket
        LinearLayout kv = new LinearLayout(this);
        kv.setOrientation(LinearLayout.VERTICAL);
        kv.setBackgroundResource(R.drawable.bg_card);
        kv.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams kvlp = wrapLp(0);
        kvlp.topMargin = dp(10);
        kv.setLayoutParams(kvlp);
        kvRow(kv, "Jenis trip", tripType != null && tripType.equals("open") ? "Open Trip" : "Private Trip");
        kvRow(kv, "Destinasi", d != null ? d.name + " (" + d.area + ")" : "—");
        kvRow(kv, "Durasi", days + " hari (" + nights() + " malam)");
        kvRow(kv, "Peserta", pax + " orang");
        kvRow(kv, "Segmen SPK", seg.name + " (" + seg.rule + ")");
        kvRow(kv, "Budget acuan", fmt(budget) + "/orang");
        kvRow(kv, "Penginapan", hotelSummaryText());
        kvRow(kv, "Transportasi", t != null ? t.name : "—");
        kvRow(kv, "Layanan", serviceNamesText());
        summaryContainer.addView(kv);

        // Rincian biaya
        summaryContainer.addView(sectionTitle("Rincian estimasi biaya per orang"));
        LinearLayout cost = new LinearLayout(this);
        cost.setOrientation(LinearLayout.VERTICAL);
        cost.setBackgroundResource(R.drawable.bg_card);
        cost.setPadding(dp(14), dp(12), dp(14), dp(12));
        cost.setLayoutParams(wrapLp(0));
        for (Line l : estimateLines()) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(wrapLp(5));
            TextView lt = tv(l.label, 12, R.color.ng_ink2, false);
            lt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(lt);
            row.addView(tv(fmt(l.cost), 13, R.color.ng_ink, true));
            cost.addView(row);
        }
        LinearLayout totRow = new LinearLayout(this);
        totRow.setOrientation(LinearLayout.HORIZONTAL);
        totRow.setLayoutParams(wrapLp(3));
        TextView tt = tv("Estimasi per orang", 14, R.color.ng_ink, true);
        tt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        totRow.addView(tt);
        totRow.addView(tv(fmt(est), 14, R.color.ng_primary, true));
        cost.addView(totRow);
        LinearLayout grpRow = new LinearLayout(this);
        grpRow.setOrientation(LinearLayout.HORIZONTAL);
        grpRow.setLayoutParams(wrapLp(0));
        TextView gt = tv("Total grup (" + pax + " orang)", 13, R.color.ng_ink2, false);
        gt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        grpRow.addView(gt);
        grpRow.addView(tv(fmt(est * pax), 13, R.color.ng_ink, true));
        cost.addView(grpRow);
        summaryContainer.addView(cost);

        // Catatan sistem
        List<Warn> ws = warnings();
        if (!ws.isEmpty()) {
            summaryContainer.addView(sectionTitle("Catatan sistem"));
            for (Warn w : ws) summaryContainer.addView(alertView(w));
        }

        // Jejak aturan
        summaryContainer.addView(sectionTitle("Jejak keputusan sistem (rule trace)"));
        LinearLayout trace = new LinearLayout(this);
        trace.setOrientation(LinearLayout.VERTICAL);
        trace.setBackgroundResource(R.drawable.bg_card);
        trace.setPadding(dp(14), dp(12), dp(14), dp(12));
        trace.setLayoutParams(wrapLp(0));
        String[][] rules = {
                {"R1", "Pax ≥ 8", "peserta = " + pax},
                {"R2", "Budget ≥ Rp10 jt & durasi ≥ 5 hari", "budget = " + fmt(budget) + ", durasi = " + days + " hari"},
                {"R3", "Budget < Rp3,5 jt", "budget = " + fmt(budget)},
                {"R4", "Bawaan (Menengah)", "dipakai bila R1–R3 tidak terpicu"}
        };
        for (String[] r : rules) {
            boolean hit = seg.rule.equals(r[0]);
            trace.addView(tv((hit ? "✓ " : "· ") + r[0] + " — " + r[1] + " (" + r[2] + ")"
                    + (hit ? " → aturan ini yang menentukan segmenmu" : ""), 13,
                    hit ? R.color.ng_primary : R.color.ng_ink2, hit));
        }
        summaryContainer.addView(trace);

        // Keputusan SPK
        Decision dec = spkDecision();
        LinearLayout spk = new LinearLayout(this);
        spk.setOrientation(LinearLayout.VERTICAL);
        spk.setBackgroundResource(R.drawable.bg_spk);
        spk.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams slp = wrapLp(0);
        slp.topMargin = dp(14);
        spk.setLayoutParams(slp);
        spk.addView(tv("KEPUTUSAN & REKOMENDASI SPK", 12, R.color.ng_accent, true));
        TextView verdict = tv(dec.verdict, 19, R.color.ng_primary, true);
        LinearLayout.LayoutParams vlp = wrapLp(0);
        vlp.topMargin = dp(4);
        verdict.setLayoutParams(vlp);
        spk.addView(verdict);
        spk.addView(tv("Skor kesesuaian paket: " + dec.total + "/100", 14, R.color.ng_ink, true));
        spk.addView(tv("Kesesuaian budget (40%): " + dec.bScore
                + " · Layanan–segmen (30%): " + dec.sScore
                + " · Konsistensi jenis trip (30%): " + dec.cScore, 13, R.color.ng_ink, false));
        for (String r : dec.reasons) {
            TextView rt = tv("• " + r, 13, R.color.ng_ink, false);
            LinearLayout.LayoutParams rlp = wrapLp(0);
            rlp.topMargin = dp(4);
            rt.setLayoutParams(rlp);
            spk.addView(rt);
        }
        TextView note = tv("Skor dihitung transparan dari tiga komponen berbobot di atas — bukan angka karangan. "
                + "Ubah pilihanmu dan skor ikut berubah.", 12, R.color.ng_ink2, false);
        LinearLayout.LayoutParams nlp = wrapLp(0);
        nlp.topMargin = dp(8);
        note.setLayoutParams(nlp);
        spk.addView(note);
        summaryContainer.addView(spk);

        // Tombol aksi
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brlp = wrapLp(0);
        brlp.topMargin = dp(14);
        btnRow.setLayoutParams(brlp);
        Button btnCopy = new Button(this);
        btnCopy.setText("Salin Ringkasan");
        btnCopy.setTextColor(ContextCompat.getColor(this, R.color.white));
        btnCopy.setBackgroundResource(R.drawable.bg_btn_primary);
        btnCopy.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        btnCopy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Ringkasan NusantaraGo", summaryText()));
            toast("Ringkasan tersalin — tinggal tempel.");
        });
        btnRow.addView(btnCopy);
        Button btnShare = new Button(this);
        btnShare.setText("Bagikan");
        btnShare.setTextColor(ContextCompat.getColor(this, R.color.ng_ink));
        btnShare.setBackgroundResource(R.drawable.bg_btn_ghost);
        LinearLayout.LayoutParams shlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        shlp.setMarginStart(dp(10));
        btnShare.setLayoutParams(shlp);
        btnShare.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, summaryText());
            startActivity(Intent.createChooser(send, "Bagikan ringkasan"));
        });
        btnRow.addView(btnShare);
        summaryContainer.addView(btnRow);

        Button btnRestart = new Button(this);
        btnRestart.setText("Mulai Ulang");
        btnRestart.setTextColor(ContextCompat.getColor(this, R.color.ng_ink));
        btnRestart.setBackgroundResource(R.drawable.bg_btn_ghost);
        LinearLayout.LayoutParams rslp = wrapLp(0);
        rslp.topMargin = dp(10);
        btnRestart.setLayoutParams(rslp);
        btnRestart.setOnClickListener(v -> restart());
        summaryContainer.addView(btnRestart);
    }

    private void restart() {
        step = 1;
        tripType = null; dest = null; days = 3; pax = 2; budget = 5000000;
        hotel = null; homestay = null; transport = null;
        services.clear(); servicesTouched = false; autoAppliedFor = null;
        seekDays.setProgress(2);
        seekPax.setProgress(1);
        seekBudget.setProgress(16);
        goTo(1);
        toast("Wizard dimulai ulang.");
    }

    private String summaryText() {
        Segment seg = detectSegment();
        WizardData.Destination d = WizardData.findDest(dest);
        WizardData.Option t = WizardData.findTransport(transport);
        long est = estimatePer();
        Decision dec = spkDecision();
        StringBuilder b = new StringBuilder();
        b.append("RINGKASAN PAKET NUSANTARAGO\n");
        b.append("Jenis trip: ").append(tripType != null && tripType.equals("open") ? "Open Trip" : "Private Trip").append("\n");
        b.append("Destinasi: ").append(d != null ? d.name + " (" + d.area + ")" : "—").append("\n");
        b.append("Durasi: ").append(days).append(" hari (").append(nights()).append(" malam)\n");
        b.append("Peserta: ").append(pax).append(" orang\n");
        b.append("Segmen SPK: ").append(seg.name).append(" (").append(seg.rule).append(") — ").append(seg.why).append("\n");
        b.append("Budget acuan: ").append(fmt(budget)).append("/orang\n");
        b.append("Penginapan: ").append(hotelSummaryText()).append("\n");
        b.append("Transportasi: ").append(t != null ? t.name : "—").append("\n");
        b.append("Layanan: ").append(serviceNamesText()).append("\n\n");
        b.append("Rincian estimasi per orang:\n");
        for (Line l : estimateLines()) b.append("- ").append(l.label).append(": ").append(fmt(l.cost)).append("\n");
        b.append("Estimasi per orang: ").append(fmt(est)).append("\n");
        b.append("Total grup (").append(pax).append(" orang): ").append(fmt(est * pax)).append("\n");
        if (est <= budget) b.append("Status budget: Di dalam budget (sisa ").append(fmt(budget - est)).append("/orang)\n");
        else b.append("Status budget: Melebihi budget ").append(fmt(est - budget)).append("/orang\n");
        b.append("\nKEPUTUSAN SPK: ").append(dec.verdict).append(" (skor ").append(dec.total).append("/100)\n");
        b.append("- Kesesuaian budget (40%): ").append(dec.bScore).append("\n");
        b.append("- Kesesuaian layanan–segmen (30%): ").append(dec.sScore).append("\n");
        b.append("- Konsistensi jenis trip (30%): ").append(dec.cScore).append("\n");
        b.append("Alasan:\n");
        for (String r : dec.reasons) b.append("- ").append(r).append("\n");
        return b.toString();
    }
}
