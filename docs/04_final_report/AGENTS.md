# Final Report Agent Rules (`docs/04_final_report/`)

Before drafting, editing, or reviewing any file in `docs/04_final_report/`, you **MUST** read and follow `.agents/skills/bluemoon-report-writing/SKILL.md` (resolved from the repository root) together with `docs/04_final_report/README.md` and `docs/04_final_report/00_so_ma_dinh_danh.md`.

Non-negotiable reminders:
- **Edit scope:** Only edit files assigned to the requesting member in `README.md`.
- **Parentheses:** No nested parentheses, no repetitive English translations in parentheses, and no long (> ~12 words) clauses inside `(...)`.
- **Typography:** Never wrap Vietnamese terms/roles/features in backticks (switches PDF font to `Consolas`). Avoid excessive bold/italic styling and em-dashes (`—`); never use emojis.
- **File paths:** Do not cite internal repo file paths in narrative prose outside Ch7.2, Ch9, or evidence table columns.
- **Formatting:** Sync numbers/currency with project UI using comma thousands separators (`2,500 – 16,500 VNĐ`). Never hand-number headings, tables, or figures (use `\ref{tbl:...}` and `\ref{fig:...}`).
- **Verification:** Run `.agents/skills/bluemoon-report-writing/scripts/lint_report.ps1 -Path <edited_file>` and resolve all `ERROR` items (and review all `WARN` items) before finishing.
