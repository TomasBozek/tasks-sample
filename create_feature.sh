#!/bin/sh
# Creates feature/<feature>/api and feature/<feature>/impl as a copy of feature/example.
# Usage: ./create_feature.sh <feature>    (lowercase letters and digits, for example: notes)
set -eu
cd "$(dirname "$0")"

feature="${1:?Usage: ./create_feature.sh <feature>}"
printf '%s' "$feature" | grep -Eq '^[a-z][a-z0-9]*$' || { echo "Feature must be lowercase letters and digits"; exit 1; }
Feature="$(printf '%s' "$feature" | cut -c1 | tr '[:lower:]' '[:upper:]')$(printf '%s' "$feature" | cut -c2-)"
target="feature/$feature"

[ -e "$target" ] && { echo "$target already exists"; exit 1; }
grep -q "\":feature:$feature:" settings.gradle.kts && { echo "settings.gradle.kts already includes :feature:$feature"; exit 1; }

cp -R feature/example "$target"
find "$target" -type d -name build -prune -exec rm -rf {} +

find "$target" -depth -name '*xample*' | while read -r path; do
    dir="$(dirname "$path")"
    base="$(basename "$path" | sed "s/Example/$Feature/g; s/example/$feature/g")"
    mv "$path" "$dir/$base"
done

# perl, because the in-place flag of sed differs between macOS and Linux.
find "$target" -type f -exec perl -pi -e "s/Example/$Feature/g; s/example/$feature/g" {} +

printf 'include(":feature:%s:api")\ninclude(":feature:%s:impl")\n' "$feature" "$feature" >> settings.gradle.kts

echo "Created $target. Add projects.feature.$feature.impl to app/build.gradle.kts and ${feature}Module to AppModule.kt, then run ./gradlew ktlintFormat."
