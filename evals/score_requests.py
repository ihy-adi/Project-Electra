"""Scores the project search on the requests in build_requests.json.

Use:
    .venv/bin/python score_requests.py

A request passes when the closest project is one of the expected ones. One with no expected project passes when
nothing is close enough. This tests the search only, not Gemini's answer. Ends with an error below PASS_MARK.
"""

import json
import sys
from pathlib import Path

from project_search import find_projects, open_store

PASS_MARK = 0.8


def main() -> None:
    requests = json.loads((Path(__file__).parent / "build_requests.json").read_text())
    store = open_store()
    passed = {True: 0, False: 0}  # keyed by: should it find a project?
    for request in requests:
        wish, expected = request["wish"], request["expected"]
        found = find_projects(store, wish)
        ok = found[0][0] in expected if found and expected else not found and not expected
        passed[bool(expected)] += ok
        best = f"{found[0][0]} ({found[0][1]:.3f})" if found else "nothing close enough"
        print(f"{'pass' if ok else 'FAIL'}  {wish}  ->  {best}")
        if not ok and expected:
            print(f"      wanted {' or '.join(expected)}; sent to Gemini: {[title for title, _ in found]}")

    total = sum(bool(request["expected"]) for request in requests)
    nothing = len(requests) - total
    print(f"\nFound the right project: {passed[True]} of {total}")
    print(f"Said nothing fits: {passed[False]} of {nothing}")
    if passed[True] < PASS_MARK * total or passed[False] < nothing:
        sys.exit(1)


if __name__ == "__main__":
    main()
