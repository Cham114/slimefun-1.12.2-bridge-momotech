#!/usr/bin/env bash
set -e
cd "/f/slimeplugin/github-repos/slimefun-1.12.2-bridge-momotech"
git add README.md README.en.md
git commit -m "Add bilingual README"
git rev-parse HEAD
