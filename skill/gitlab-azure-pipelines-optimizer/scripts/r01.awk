# SK084-R01: dependencies installed without a cache. usage: awk -v name=FILE -f r01.awk FILE
{
  line = $0
  if (line ~ /^[ \t]*#/) next
  sub(/[ \t]+#.*$/, "", line)
  if (line ~ /(^|[^A-Za-z_-])cache:/ || line ~ /Cache@[0-9]/) cached = 1
  if (line ~ /(npm[ \t]+(install|ci|i)|yarn[ \t]+install|pnpm[ \t]+(install|i)|pip3?[ \t]+install|bundle[ \t]+install|composer[ \t]+install|poetry[ \t]+install|dotnet[ \t]+restore)([ \t]|$)/) {
    n++
    at[n] = NR
  }
}
END {
  if (!cached) {
    for (i = 1; i <= n; i++) {
      printf "%s:%d: SK084-R01 dependencies installed without a cache; add a cache\n", name, at[i]
      found = 1
    }
  }
  if (found) exit 1
  exit 0
}
