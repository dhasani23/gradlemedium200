#!/bin/bash

# Find all Java files with List.of()
grep -r "List\.of(" --include="*.java" /home/hcchavan/workplace/segsynth3/output/gradlemedium200/product-catalog/src/main/java

# Fix Specification type issue
grep -r "Specification<" --include="*.java" /home/hcchavan/workplace/segsynth3/output/gradlemedium200/product-catalog/src/main/java
