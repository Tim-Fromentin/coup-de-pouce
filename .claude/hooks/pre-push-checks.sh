#!/usr/bin/env bash
# Hook PreToolUse : avant un `git push` lancé par Claude, vérifie tout le projet (back + front).
# Si une vérification échoue, le push est bloqué (code de sortie 2) et l'erreur est renvoyée à Claude.

# Ne rien faire si la commande n'est pas un `git push`
input=$(cat)
if ! printf '%s' "$input" | grep -Eq '"command"[[:space:]]*:[[:space:]]*"[^"]*git push'; then
  exit 0
fi

root="${CLAUDE_PROJECT_DIR:-$(pwd)}"
log=$(mktemp)

# Lance une étape, et bloque le push avec la fin du log si elle échoue
run_step() {
  local label="$1" dir="$2"
  shift 2
  if ! (cd "$root/$dir" && "$@") >"$log" 2>&1; then
    {
      echo "Push bloqué : « $label » a échoué (dans $dir/)."
      tail -n 40 "$log"
    } >&2
    rm -f "$log"
    exit 2
  fi
}

run_step "tests back" back ./mvnw test -q
run_step "tests front" front npm test -- --watch=false
run_step "lint front" front npm run lint
run_step "format front" front npm run format:check
run_step "build front" front npm run build

rm -f "$log"
exit 0
