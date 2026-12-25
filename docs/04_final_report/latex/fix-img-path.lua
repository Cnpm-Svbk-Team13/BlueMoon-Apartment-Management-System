-- Rewrite relative image paths written for GitHub preview (../figures/... or ../04_final_report/figures/...)
-- into paths rooted at docs/04_final_report/ (figures/...) for XeLaTeX.
function Image(img)
  img.src = img.src:gsub("^%.%./04_final_report/figures/", "figures/")
  img.src = img.src:gsub("^%.%./figures/", "figures/")
  return img
end
