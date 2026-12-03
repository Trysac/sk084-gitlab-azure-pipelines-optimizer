# SK084-R03: no rules or path filters. usage: awk -v name=FILE -f r03.awk FILE
BEGIN { azure = (name ~ /azure-pipelines/) }
{
  line = $0
  if (line ~ /^[ \t]*#/ || line ~ /^[ \t]*$/) next
  seen = 1
  if (line ~ /^[ \t]*(-[ \t]+)?(rules|only|except|workflow):/) filtered = 1
  if (line ~ /^[ \t]*paths:/) paths = 1
  if (line ~ /^trigger:[ \t]*["']?none/) off = 1
}
END {
  if (seen) {
    if (azure) bad = (!paths && !off)
    else bad = !filtered
    if (bad) {
      printf "%s:1: SK084-R03 no rules or path filters; the pipeline runs on every change\n", name
      exit 1
    }
  }
  exit 0
}
