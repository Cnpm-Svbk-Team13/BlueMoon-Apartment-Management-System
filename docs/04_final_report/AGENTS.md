# Final Report Agent Rules (`docs/04_final_report/`)

Before drafting, editing, or reviewing any file in `docs/04_final_report/`, you **MUST** read and follow `.agents/skills/bluemoon-report-writing/SKILL.md` (resolved from the repository root) together with `docs/04_final_report/README.md` and `docs/04_final_report/00_so_ma_dinh_danh.md`.

Non-negotiable reminders:
- **Edit scope:** Only edit files assigned to the requesting member in `README.md`.
- **Parentheses:** No nested parentheses, no repetitive English translations in parentheses, and no long (> ~12 words) clauses inside `(...)`.
- **Typography:** Never wrap Vietnamese terms/roles/features in backticks (switches PDF font to `Consolas`). Avoid excessive bold/italic styling and em-dashes (`—`); never use emojis.
- **File paths:** Do not cite internal repo file paths in narrative prose outside Ch7.2, Ch9, or evidence table columns.
- **Formatting:** Sync numbers/currency with project UI using comma thousands separators (`2,500 – 16,500 VNĐ`). Never hand-number headings, tables, or figures (use `\ref{tbl:...}` and `\ref{fig:...}`).
- **Verification:** Run `.agents/skills/bluemoon-report-writing/scripts/lint_report.ps1 -Path <edited_file>` and resolve all `ERROR` items (and review all `WARN` items) before finishing.

## Local Modular LaTeX & SyncTeX Rules (`build/tex/`)
When asked to polish LaTeX layout directly inside `docs/04_final_report/build/tex/`:
- **Source separation:** Content changes to commit/share with teammates belong in source `.md` files (`chapters/`, `appendices/`); `build/` is gitignored and only holds local LaTeX/PDF edits.
- **Do NOT touch sync metadata or root file:** Never delete or edit `build/.sync_base/`, `build/.sync_manifest.json`, `build/bao_cao.tex` (edit `latex/template.tex`, `latex/cover.tex`, or `latex/metadata.yaml` instead), or the leading `% !TEX root = ...` line in any `build/tex/**/*.tex` subfile.
- **Safe rebuilds only:** Never delete `build/` or run `sync_tex.ps1 -Force` / `build.ps1 -ForceSync` unless explicitly instructed. Verify `.tex` edits with `.\build.ps1 -OnlyTex` (or `-OnlyTex -Quick`).
- **LaTeX style & refs:** Keep image paths as `figures/...` (never `../figures/...`), preserve all `\label{...}`, and never wrap Vietnamese prose terms in `\texttt{...}`.
- **3-Way Merge conflicts:** If `sync_tex.ps1` reports `[CONFLICT]`, preserve Sơn's layout edits while integrating incoming teammate content, then remove the `.tex.bak` file once resolved.
