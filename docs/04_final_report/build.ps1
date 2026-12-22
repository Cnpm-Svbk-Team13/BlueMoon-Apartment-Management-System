$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

# Ensure freshly installed Pandoc is visible in current PATH
$env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path", "User")

if (-not (Get-Command pandoc -ErrorAction SilentlyContinue)) {
    throw "Khong tim thay pandoc. Hay cai dat: winget install --id JohnMacFarlane.Pandoc -e"
}
if (-not (Get-Command xelatex -ErrorAction SilentlyContinue)) {
    throw "Khong tim thay xelatex/MiKTeX."
}

New-Item -ItemType Directory -Force build | Out-Null

$files = @(
    'chapters/00a_thong_tin_cam_ket.md',
    'chapters/00b_loi_noi_dau.md',
    'chapters/_toc.md',
    'chapters/00c_thuat_ngu.md',
    'chapters/01_tong_quan.md',
    'chapters/02a_khai_pha_khanh.md',
    'chapters/02b_quy_trinh_son.md',
    'chapters/02c_chuan_hoa_khanh.md',
    'chapters/03a_to_chuc_ke_hoach_khanh.md',
    'chapters/03b_repo_hoa.md',
    'chapters/03c_rui_ro_khanh.md',
    'chapters/03d_quy_uoc_ai_hoa.md',
    'chapters/03e_dong_gop_ai_khanh.md',
    'chapters/04a_tac_nhan_uc_khanh.md',
    'chapters/04b_dac_ta_uc_huy.md',
    'chapters/04c_dac_ta_uc_qt_nfr_hoa.md',
    'chapters/05a_phan_tich_seq_son.md',
    'chapters/05b_seq_hoa.md',
    'chapters/05c_class_erd_son.md',
    'chapters/06a_kien_truc_lop_hoa.md',
    'chapters/06b_csdl_son.md',
    'chapters/06c_route_hoa.md',
    'chapters/06d_giao_dien_ducanh.md',
    'chapters/06e_trien_khai_ai_hoa.md',
    'chapters/07a_cong_cu_ducanh.md',
    'chapters/07b_anh_xa_son.md',
    'chapters/07c_anh_xa_hoa.md',
    'chapters/07d_chuc_nang_kl_ducanh.md',
    'chapters/08_kiem_thu.md',
    'chapters/09a_cai_dat_hoa.md',
    'chapters/09b_hdsd_demo_ducanh.md',
    'chapters/09c_dong_gop_ai_hoa.md',
    'chapters/10_su_dung_ai.md',
    'chapters/11a_ke_hoach_khanh.md',
    'chapters/11b_hoan_thanh_truy_vet_son.md',
    'chapters/11c_phieu_01_son.md',
    'chapters/11c_phieu_02_khanh.md',
    'chapters/11c_phieu_03_hoa.md',
    'chapters/11c_phieu_04_ducanh.md',
    'chapters/11c_phieu_05_huy.md',
    'chapters/11d_tong_hop_bai_hoc_khanh.md',
    'chapters/12_ket_luan.md',
    'references.md',
    'appendices/_begin.md',
    'appendices/pl_a_00_tong_hop_huy.md',
    'appendices/pl_a_01_son.md',
    'appendices/pl_a_02_khanh.md',
    'appendices/pl_a_03_hoa.md',
    'appendices/pl_a_04_ducanh.md',
    'appendices/pl_a_05_huy.md',
    'appendices/pl_b_01_hoa.md',
    'appendices/pl_b_02_huy.md',
    'appendices/pl_c_test_case_huy.md',
    'appendices/pl_d_commit_pr_hoa.md',
    'appendices/pl_e_bien_ban_hop_khanh.md',
    'appendices/pl_f_checklist_hoa.md'
)

Write-Host "1/2 Dang chuyen Markdown -> LaTeX (pandoc)..."
pandoc @files `
    --from markdown `
    --to latex `
    --standalone `
    --template latex/template.tex `
    --metadata-file latex/metadata.yaml `
    --lua-filter latex/fix-img-path.lua `
    --top-level-division=chapter `
    --resource-path ".;figures" `
    -o build/bao_cao.tex
if ($LASTEXITCODE -ne 0) { throw "pandoc failed with exit code $LASTEXITCODE" }

Write-Host "2/2 Dang bien dich LaTeX -> PDF (xelatex x2 de cap nhat muc luc & tham chieu)..."
for ($pass = 1; $pass -le 2; $pass++) {
    Write-Host "    - Luot bien dich $pass/2..."
    xelatex -interaction=nonstopmode -halt-on-error -output-directory=build build/bao_cao.tex | Out-Null
    if ($LASTEXITCODE -ne 0) {
        throw "xelatex failed on pass $pass (exit code $LASTEXITCODE). Xem build/bao_cao.log"
    }
}

Write-Host "OK: build/bao_cao.pdf"
