#!/usr/bin/env bash
# One job: decide which side may receive a new build. It only READS the traffic split.
#
#   ci/pipeline/pick-target.sh <service>          print canary|stable on stdout and record TARGET for that service
#   ci/pipeline/pick-target.sh --check <target>   exit 0 only if <target> still has 0% traffic (run right before a deploy)
#
#   canary 0%   (stable 100%) -> canary      stable 0% (canary 100%) -> stable
#   anything else (a ramp is under way) or an unreadable split -> exit 1, nothing is guessed
# FORCE_TARGET=canary|stable skips the check (manual use only).
set -euo pipefail
. "$(dirname "$0")/lib.sh"

decide() {   # sets TARGET and WHY, or exits
  if [ -n "${FORCE_TARGET:-}" ]; then TARGET="$FORCE_TARGET"; WHY="forced by FORCE_TARGET"
  else
    local sw cw
    sw=$(weight_of "$STABLE_NS" 2>/dev/null || true); cw=$(weight_of "$CANARY_NS" 2>/dev/null || true)
    [[ "$sw" =~ ^[0-9]+$ && "$cw" =~ ^[0-9]+$ ]] \
      || { echo "cannot read the traffic split (kubectl cannot reach the cluster, or routing is not applied)." >&2
           echo "Refusing to guess. Fix that, or set FORCE_TARGET=canary|stable." >&2; exit 1; }
    if   [ "$cw" -eq 0 ]; then TARGET=canary; WHY="canary has 0% (stable $sw%)"
    elif [ "$sw" -eq 0 ]; then TARGET=stable; WHY="stable has 0% (canary $cw%), so the live side is left alone"
    else
      echo "A release is in progress: stable has $sw% and canary has $cw% of the traffic." >&2
      echo "Both sides serve users, so a new build has no safe place to go." >&2
      echo "Finish it (raise the new side to 100%) or roll it back (canary-0), then run this again." >&2
      exit 1
    fi
  fi
  case "$TARGET" in canary|stable) ;; *) echo "FORCE_TARGET must be canary or stable" >&2; exit 2 ;; esac
}

if [ "${1:-}" = "--check" ]; then
  want="${2:-}"; [ -n "$want" ] || { echo "usage: $0 --check canary|stable" >&2; exit 2; }
  decide
  [ "$TARGET" = "$want" ] || die "the traffic changed since this build started: the idle side is now '$TARGET', not '$want'"
  exit 0
fi

use_service "${1:-}"
decide
say "target for $SERVICE: iwallet-$TARGET  ($WHY)"
state_set TARGET "$TARGET"
echo "$TARGET"
