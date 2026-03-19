#!/bin/bash

DIR="${1:-.}"  # Use provided dir or default to current

for file in "$DIR"/*; do
  if [ -f "$file" ]; then
    echo "Processing $file..."
    java -jar ../../../../Jeducibility/target/Jeducibility.jar "$file"
  fi
done
