#!/usr/bin/env bash
# A signing/SDK failure is not evidence that the catalog guard ran.
set -euo pipefail

if [[ $# -eq 0 ]]; then
	echo "Usage: bash tools/verify-catalog-release.sh <build command> [arguments...]" >&2
	exit 2
fi

output_file=$(mktemp)
trap 'rm -f "$output_file"' EXIT
if "$@" >"$output_file" 2>&1; then
	echo "Release unexpectedly succeeded with the sample-only catalog" >&2
	exit 1
fi
if ! grep -Fq 'Production catalog source is not configured; sample catalog cannot be released' "$output_file"; then
	tail -40 "$output_file" >&2
	echo "Release failed without reaching the catalog guard" >&2
	exit 1
fi
echo "Release rejected by the production catalog guard"
