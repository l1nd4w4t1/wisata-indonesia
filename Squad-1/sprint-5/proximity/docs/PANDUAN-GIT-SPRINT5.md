# Panduan Git Sprint 5 (PowerShell)

Aturan emas: jalankan perintah git dari **akar repo** (folder `wisata-indonesia`, yang berisi folder `.git`), bukan dari dalam `proximity`. Selalu `git add` nama file, **jangan** `git add .`.

Variabel bantu (isi sekali per jendela PowerShell):

```powershell
cd "C:\path\ke\wisata-indonesia"
$G = "Squad-1/sprint-5/proximity"
```

## A. Anastasya

### 1. Siapkan

```powershell
git checkout main
git pull origin main
git checkout -b sprint-5/squad-1-fondasi-penginapan
```

Salin isi zip ke folder repo, sehingga `Squad-1/sprint-5/proximity/` terbentuk. Hanya salin file milikmu (lihat `README-anastasya.md`).

### 2. Lima commit

```powershell
git add "$G/package.json" "$G/.env.example" "$G/src/db.js" "$G/src/http-utils.js" "$G/src/proximity/geo-sql.js"
git commit -m "feat(sprint-5): kerangka proyek proximity dan rumus geo bersama"

git add "$G/src/proximity/validate.js" "$G/src/proximity/destination.js" "$G/test/validate.test.js"
git commit -m "feat(sprint-5): validasi parameter dan pencarian destinasi"

git add "$G/sql/01_index_penginapan.sql" "$G/sql/03_seed_penginapan_demo.sql"
git commit -m "feat(sprint-5): indeks GIST dan data demo penginapan"

git add "$G/src/proximity/accommodations.js" "$G/test/accommodations.test.js"
git commit -m "feat(sprint-5): query penginapan terdekat"

git add "$G/README.md" "$G/README-anastasya.md" "$G/docs" "Squad-1/README.md"
git commit -m "docs(sprint-5): README, panduan Git, contoh respons"
```

Catatan: `docs` ikut membawa `komentar_issue_21.md` dan contoh respons. Jika `README-dicho.md` ikut terbawa, jangan di-add; itu milik Dicho.

### 3. Cek dan push

```powershell
cd $G
npm install
npm test          # 21 lulus (file milik Dicho belum ada, itu normal)
cd ../../..
git status        # harus bersih, tidak ada node_modules
git push -u origin sprint-5/squad-1-fondasi-penginapan
```

Pastikan `node_modules` tidak ikut commit (cek `.gitignore` repo). Jika `git status` menunjukkan `node_modules`, jangan di-add.

### 4. Pull Request

Di GitHub: Compare & pull request, base `main`. Judul: `[Sprint 5][Squad 1] Fondasi dan sisi penginapan`. Isi: ringkasan + screenshot + `Refs #21`. Minta review Oda dan Dicho. Setelah 2 approval, **Merge**. Kabari Dicho.

## B. Dicho

### 1. Siapkan (setelah PR Anastasya masuk)

```powershell
git checkout main
git pull origin main
git checkout -b sprint-5/squad-1-transport-endpoint
```

Salin file milikmu ke `Squad-1/sprint-5/proximity/` tanpa menimpa file Anastasya.

### 2. Lima commit

```powershell
git add "$G/sql/02_index_transport.sql" "$G/sql/04_seed_transport_demo.sql"
git commit -m "feat(sprint-5): indeks GIST dan data demo transportasi"

git add "$G/src/proximity/transports.js" "$G/test/transports.test.js"
git commit -m "feat(sprint-5): query transportasi terdekat"

git add "$G/src/proximity/handler.js" "$G/src/server.js"
git commit -m "feat(sprint-5): endpoint GET /destinations/:id/proximity"

git add "$G/test/proximity-api.test.js" "$G/test/proximity.integration.test.js"
git commit -m "test(sprint-5): test API dan integrasi database"

git add "$G/sql/05_cek_proximity.sql" "$G/README-dicho.md"
git commit -m "docs(sprint-5): skrip pengecekan database dan README Dicho"
```

### 3. Cek dan push

```powershell
cd $G
npm install
npm test          # tanpa DATABASE_URL: 37 lulus, 6 dilewati (total gabungan)
$env:DATABASE_URL = "postgresql://USER:PASSWORD@localhost:5432/nusantarago"
npm test          # dengan database: 43 lulus
cd ../../..
git push -u origin sprint-5/squad-1-transport-endpoint
```

### 4. Pull Request

Judul: `[Sprint 5][Squad 1] Transportasi dan endpoint proximity`. Isi: ringkasan + screenshot + `Closes #21`. Review oleh Oda dan Anastasya.

## C. Pull setelah merge (semua orang)

```powershell
git checkout main
git pull origin main
```

## Jika bermasalah

- `error: pathspec ... did not match`: kamu tidak di akar repo, atau file belum disalin. Jalankan `git status`.
- Branch sudah ada: `git checkout nama-branch`, bukan `-b`.
- Lupa file: `git add <file>` lalu `git commit --amend --no-edit` (sebelum push).
- Pull menolak karena konflik: jangan panik, kirim output `git status` ke Oda atau chat ini.
