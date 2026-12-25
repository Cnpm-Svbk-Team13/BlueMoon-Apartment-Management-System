-- Automatic LaTeX table layout optimizer for BlueMoon BFMS final report.
-- 1. Computes proportional column widths from actual UTF-8 cell content
--    instead of Pandoc's uniform 1/N widths for Markdown pipe tables.
-- 2. Inserts soft line-break points (\allowbreak) inside long monospace
--    Code spans inside tables so identifiers/paths never overflow columns.
-- 3. Applies tighter typography for 6-7 col tables (\footnotesize) and
--    rotates populated >=8 col tables into landscape (\scriptsize).

local function utf8_len(str)
  local ok, len = pcall(utf8.len, str)
  if ok and len then
    return len
  end
  return #str
end

local function trim(str)
  return (str:gsub("^%s+", ""):gsub("%s+$", ""))
end

local function escape_latex_code_breakable(text)
  local out = {}
  local i = 1
  local n = #text
  local allow_camel = (n >= 18)
  local prev_lower = false
  while i <= n do
    local b = text:byte(i)
    -- Handle UTF-8 multibyte sequences intact
    if b >= 128 then
      local seq_len = 1
      if b >= 240 then seq_len = 4
      elseif b >= 224 then seq_len = 3
      elseif b >= 192 then seq_len = 2
      end
      out[#out + 1] = text:sub(i, i + seq_len - 1)
      prev_lower = false
      i = i + seq_len
    else
      local ch = text:sub(i, i)
      if allow_camel and prev_lower and b >= 65 and b <= 90 then
        out[#out + 1] = "\\allowbreak{}"
      end
      if ch == "\\" then
        out[#out + 1] = "\\textbackslash{}\\allowbreak{}"
      elseif ch == "{" then
        out[#out + 1] = "\\{"
      elseif ch == "}" then
        out[#out + 1] = "\\}"
      elseif ch == "_" then
        out[#out + 1] = "\\_\\allowbreak{}"
      elseif ch == "%" then
        out[#out + 1] = "\\%"
      elseif ch == "&" then
        out[#out + 1] = "\\&"
      elseif ch == "#" then
        out[#out + 1] = "\\#"
      elseif ch == "$" then
        out[#out + 1] = "\\$"
      elseif ch == "~" then
        out[#out + 1] = "\\textasciitilde{}"
      elseif ch == "^" then
        out[#out + 1] = "\\textasciicircum{}"
      elseif ch == "/" then
        out[#out + 1] = "/\\allowbreak{}"
      elseif ch == "-" then
        out[#out + 1] = "-\\allowbreak{}"
      elseif ch == "." then
        out[#out + 1] = ".\\allowbreak{}"
      else
        out[#out + 1] = ch
      end
      prev_lower = (b >= 97 and b <= 122)
      i = i + 1
    end
  end
  return table.concat(out)
end

local function make_code_breakable(el)
  if el.t == "Code" then
    local txt = el.text or ""
    if #txt >= 8 or txt:find("[_/%.%-]") then
      return pandoc.RawInline("latex", "\\texttt{" .. escape_latex_code_breakable(txt) .. "}")
    end
  end
  return el
end

local function percentile(sorted_vals, p)
  local n = #sorted_vals
  if n == 0 then
    return 0
  end
  local idx = math.ceil(n * p)
  if idx < 1 then idx = 1 end
  if idx > n then idx = n end
  return sorted_vals[idx]
end

local function collect_row_lengths(rows, col_lists, is_header)
  for _, row in ipairs(rows or {}) do
    local col = 1
    for _, cell in ipairs(row.cells or {}) do
      local span = cell.col_span or 1
      if span == 1 and col_lists[col] then
        local txt = trim(pandoc.utils.stringify(cell.contents))
        local len = utf8_len(txt)
        if is_header then
          if len > col_lists[col].header then
            col_lists[col].header = len
          end
        else
          if len > 0 then
            col_lists[col].body[#col_lists[col].body + 1] = len
            col_lists[col].total_body = col_lists[col].total_body + len
          end
        end
      end
      col = col + span
    end
  end
end

local function compute_widths(ncols, stats)
  local min_w, max_w, exponent
  if ncols == 2 then
    min_w, max_w, exponent = 0.20, 0.80, 0.58
  elseif ncols == 3 then
    min_w, max_w, exponent = 0.08, 0.76, 0.60
  elseif ncols == 4 then
    min_w, max_w, exponent = 0.08, 0.52, 0.60
  elseif ncols == 5 then
    min_w, max_w, exponent = 0.07, 0.44, 0.58
  elseif ncols <= 7 then
    min_w, max_w, exponent = 0.06, 0.36, 0.56
  else
    min_w, max_w, exponent = 0.055, 0.26, 0.54
  end

  local raw = {}
  local sum_raw = 0
  for c = 1, ncols do
    local st = stats[c]
    local rep
    if #st.body == 0 then
      rep = math.max(st.header, 6)
    else
      table.sort(st.body)
      local p85 = percentile(st.body, 0.85)
      rep = math.max(p85, st.header * 0.65)
    end
    local w = (rep + 2.5) ^ exponent
    raw[c] = w
    sum_raw = sum_raw + w
  end

  -- Normalize and enforce [min_w, max_w] iteratively while preserving sum = 1.0
  local widths = {}
  for c = 1, ncols do
    widths[c] = raw[c] / sum_raw
  end

  for _ = 1, 8 do
    local fixed = {}
    local fixed_sum = 0
    local free_sum = 0
    for c = 1, ncols do
      if widths[c] < min_w then
        widths[c] = min_w
        fixed[c] = true
        fixed_sum = fixed_sum + widths[c]
      elseif widths[c] > max_w then
        widths[c] = max_w
        fixed[c] = true
        fixed_sum = fixed_sum + widths[c]
      else
        free_sum = free_sum + widths[c]
      end
    end
    local remain = 1.0 - fixed_sum
    if free_sum <= 0 or math.abs(remain - free_sum) < 1e-6 then
      break
    end
    local scale = remain / free_sum
    for c = 1, ncols do
      if not fixed[c] then
        widths[c] = widths[c] * scale
      end
    end
  end

  -- Final exact normalization
  local final_sum = 0
  for c = 1, ncols do final_sum = final_sum + widths[c] end
  for c = 1, ncols do widths[c] = widths[c] / final_sum end
  return widths
end

function Table(tbl)
  if FORMAT ~= "latex" then
    return tbl
  end

  local ncols = #tbl.colspecs
  if ncols < 2 then
    return tbl
  end

  -- Gather column text statistics
  local stats = {}
  for c = 1, ncols do
    stats[c] = { header = 0, body = {}, total_body = 0 }
  end

  collect_row_lengths(tbl.head.rows, stats, true)
  for _, body in ipairs(tbl.bodies or {}) do
    collect_row_lengths(body.head, stats, true)
    collect_row_lengths(body.body, stats, false)
  end
  collect_row_lengths(tbl.foot.rows, stats, false)

  local total_body_chars = 0
  for c = 1, ncols do
    total_body_chars = total_body_chars + stats[c].total_body
  end

  -- Apply proportional widths
  local widths = compute_widths(ncols, stats)
  for c = 1, ncols do
    tbl.colspecs[c][2] = widths[c]
  end

  -- Make long inline Code inside table cells break cleanly across lines
  tbl = pandoc.walk_block(tbl, { Code = make_code_breakable })

  -- Apply table typography wrapper based on column count
  local input_file = (PANDOC_STATE and PANDOC_STATE.input_files and PANDOC_STATE.input_files[1]) or ""
  local is_pl_a_member = (input_file:match("pl_a_0[1-5]_") ~= nil)
    or (tbl.identifier and tbl.identifier:match("^tbl:pl%-a%-nhat%-ky%-") ~= nil)

  if ncols >= 8 then
    if is_pl_a_member then
      -- PL A member logs (pl_a_01..05) share one continuous landscape block across files
      return {
        pandoc.RawBlock("latex", "{\\renewcommand{\\tablefontsize}{\\scriptsize}\\setlength{\\tabcolsep}{3pt}\\renewcommand{\\arraystretch}{1.04}"),
        tbl,
        pandoc.RawBlock("latex", "}")
      }
    elseif total_body_chars > 30 then
      return {
        pandoc.RawBlock("latex", "\\begin{landscape}\n{\\renewcommand{\\tablefontsize}{\\scriptsize}\\setlength{\\tabcolsep}{3pt}\\renewcommand{\\arraystretch}{1.04}"),
        tbl,
        pandoc.RawBlock("latex", "}\n\\end{landscape}")
      }
    else
      -- Keep empty wide template tables compact in portrait until populated
      return {
        pandoc.RawBlock("latex", "{\\renewcommand{\\tablefontsize}{\\scriptsize}\\setlength{\\tabcolsep}{2.5pt}"),
        tbl,
        pandoc.RawBlock("latex", "}")
      }
    end
  elseif ncols >= 6 then
    return {
      pandoc.RawBlock("latex", "{\\renewcommand{\\tablefontsize}{\\footnotesize}\\setlength{\\tabcolsep}{3.5pt}\\renewcommand{\\arraystretch}{1.05}"),
      tbl,
      pandoc.RawBlock("latex", "}")
    }
  end

  return tbl
end
