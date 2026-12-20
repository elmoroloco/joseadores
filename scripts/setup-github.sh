#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

bold(){ printf '\033[1m%s\033[0m\n' "$*"; }
die(){ printf 'Error: %s\n' "$*" >&2; exit 1; }

bold "== BenchRemote: subir a GitHub =="
command -v git >/dev/null || die "git no esta instalado"
command -v curl >/dev/null || die "curl no esta instalado"

read -rsp "Pega tu GitHub token (input oculto): " GH_TOKEN; echo
[ -n "${GH_TOKEN:-}" ] || die "token vacio"
export GH_TOKEN

USER_LOGIN=$(curl -fsSL -H "Authorization: Bearer $GH_TOKEN" -H "Accept: application/vnd.github+json" https://api.github.com/user | sed -n 's/.*"login": *"\([^"]*\)".*/\1/p' | head -1)
[ -n "$USER_LOGIN" ] || die "token invalido o sin permiso user:read"
echo "Usuario: $USER_LOGIN"

read -rp "Nombre del repo [benchremote]: " REPO; REPO="${REPO:-benchremote}"
read -rp "Repo privado? [s/N]: " PRIV; PRIV="${PRIV:-N}"

# Crear repo si no existe
CODE=$(curl -s -o /tmp/br_repo.json -w '%{http_code}' -H "Authorization: Bearer $GH_TOKEN" "https://api.github.com/repos/$USER_LOGIN/$REPO")
if [ "$CODE" = "404" ]; then
  VIS=false; [ "${PRIV,,}" = "s" ] && VIS=true
  CODE=$(curl -s -o /tmp/br_repo.json -w '%{http_code}' -X POST -H "Authorization: Bearer $GH_TOKEN" -H "Accept: application/vnd.github+json" \
    https://api.github.com/user/repos -d "{\"name\":\"$REPO\",\"private\":$VIS,\"description\":\"BenchRemote Android + web + server\"}")
  [ "$CODE" = "201" ] || { cat /tmp/br_repo.json; die "no se pudo crear el repo (HTTP $CODE)"; }
  echo "Repo creado: $USER_LOGIN/$REPO"
elif [ "$CODE" != "200" ]; then
  cat /tmp/br_repo.json; die "error consultando el repo (HTTP $CODE) - revisa permisos repo/admin"
fi

[ -d .git ] || git init -b main

URL="https://github.com/$USER_LOGIN/$REPO.git"
if git remote get-url origin >/dev/null 2>&1; then git remote set-url origin "$URL"; else git remote add origin "$URL"; fi

git config user.name >/dev/null 2>&1 || git config user.name "$USER_LOGIN"
git config user.email >/dev/null 2>&1 || git config user.email "$USER_LOGIN@users.noreply.github.com"
if git status --porcelain | grep -q .; then
  git add -A
  git diff --cached --quiet || git commit -m "BenchRemote: app Android, web, server y GitHub Actions"
fi
git branch -M main 2>/dev/null || true

# Push usando el token solo en esta llamada (no queda guardado en el remote)
PUSH_URL="https://x-access-token:${GH_TOKEN}@github.com/$USER_LOGIN/$REPO.git"
git push "$PUSH_URL" main --tags --force
echo "Push OK: $URL"

# Activar GitHub Pages con Actions (si la API lo permite)
CODE=$(curl -s -o /tmp/br_pages.json -w '%{http_code}' -X POST -H "Authorization: Bearer $GH_TOKEN" -H "Accept: application/vnd.github+json" \
  "https://api.github.com/repos/$USER_LOGIN/$REPO/pages" -d '{"build_type":"workflow"}')
case "$CODE" in
  201|200) echo "GitHub Pages (Actions) activado" ;;
  409) echo "GitHub Pages ya estaba activado" ;;
  *) echo "Aviso: no pude activar Pages solo (HTTP $CODE). Activalo en Settings > Pages > Source: GitHub Actions." ;;
esac

unset GH_TOKEN
bold "Listo. Actions correra al pushear: APK en Actions > Build APK, web/server en Web + Server."
echo "Repo: $URL"
