#!/bin/sh
# Copies the Example screen with its model, repository, data source, key and tests into a feature under a new name.
# Usage: ./create_screen.sh <feature> <ScreenName>    (for example: tasks TaskHistory)
set -eu
cd "$(dirname "$0")"

usage="Usage: ./create_screen.sh <feature> <ScreenName>"
feature="${1:?$usage}"
Screen="${2:?$usage}"

[ "$feature" != example ] || { echo "feature/example is the template, choose another feature"; exit 1; }
[ -d "feature/$feature/impl" ] || { echo "No feature/$feature/impl"; exit 1; }
printf '%s' "$Screen" | grep -Eq '^[A-Z][A-Za-z0-9]*$' || { echo "ScreenName must be UpperCamelCase"; exit 1; }

screen="$(printf '%s' "$Screen" | cut -c1 | tr '[:upper:]' '[:lower:]')$(printf '%s' "$Screen" | cut -c2-)"
package="$(printf '%s' "$Screen" | tr '[:upper:]' '[:lower:]')"
from="feature/example"
to="feature/$feature"
kotlin="kotlin/com/sample/tasks/feature"

# source:target directory pairs
dirs="
$from/api/src/main/$kotlin/example/api:$to/api/src/main/$kotlin/$feature/api
$from/impl/src/main/$kotlin/example/domain:$to/impl/src/main/$kotlin/$feature/domain
$from/impl/src/main/$kotlin/example/domain/model:$to/impl/src/main/$kotlin/$feature/domain/model
$from/impl/src/main/$kotlin/example/data:$to/impl/src/main/$kotlin/$feature/data
$from/impl/src/main/$kotlin/example/data/local:$to/impl/src/main/$kotlin/$feature/data/local
$from/impl/src/main/$kotlin/example/presentation/example:$to/impl/src/main/$kotlin/$feature/presentation/$package
$from/impl/src/test/$kotlin/example:$to/impl/src/test/$kotlin/$feature
$from/impl/src/test/$kotlin/example/presentation/example:$to/impl/src/test/$kotlin/$feature/presentation/$package
"

rename() {
    sed "s/presentation\.example/presentation.$package/g; s/feature\.example/feature.$feature/g; \
s/R\.string\.example_\([a-z]*\)_/R.string.${feature}_\1_${package}_/g; s/Example/$Screen/g; s/example/$screen/g"
}

for pair in $dirs; do
    for file in "${pair%%:*}"/*Example*.kt; do
        target="${pair#*:}/$(basename "$file" | sed "s/Example/$Screen/")"
        [ -e "$target" ] && { echo "$target already exists"; exit 1; }
    done
done

for pair in $dirs; do
    mkdir -p "${pair#*:}"
    for file in "${pair%%:*}"/*Example*.kt; do
        rename < "$file" > "${pair#*:}/$(basename "$file" | sed "s/Example/$Screen/")"
    done
done

for values in values values-cs; do
    strings="$to/impl/src/main/res/$values/strings.xml"
    [ -e "$strings" ] || { mkdir -p "$(dirname "$strings")"; printf '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n</resources>\n' > "$strings"; }
    sed "/<\/resources>/d" "$strings" > "$strings.tmp"
    grep '<string name="example_' "$from/impl/src/main/res/$values/strings.xml" |
        sed "s/name=\"example_\([a-z]*\)_/name=\"${feature}_\1_${package}_/" >> "$strings.tmp"
    echo '</resources>' >> "$strings.tmp"
    mv "$strings.tmp" "$strings"
done

echo "Created $Screen in $to. Add its Koin definitions and entry, adjust its strings, then run ./gradlew ktlintFormat."
