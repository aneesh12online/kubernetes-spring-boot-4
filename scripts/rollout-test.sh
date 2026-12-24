#!/usr/bin/env bash
# Counts lost requests while the lab service is being replaced.
# Needs a pod with curl:
#   kubectl -n lab run load --image=curlimages/curl:8.17.0 --command -- sleep infinity
set -euo pipefail
L="kubectl -n lab"

$L rollout status deploy/lab --timeout=2m > /dev/null
# Wait until the pods of an earlier rollout are really gone
until [ "$($L get pods -l app=lab --no-headers | wc -l)" -eq 2 ]; do sleep 1; done

$L exec load -- sh -c 'seq 400 | xargs -P 20 -I{} \
  curl -s -m 10 -o /dev/null -w "HTTP %{http_code}, curl exit %{exitcode}\n" \
  "http://lab/api/work?ms=700" | sort | uniq -c' &
sleep 2
$L rollout restart deploy/lab
wait || true
