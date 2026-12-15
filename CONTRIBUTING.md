# Contributing

Run `bash verify.sh` before proposing changes. Include a minimal reproducer for each behavioral fix. Update [test/Checks.java](test/Checks.java) and describe the effect on memory use and running time.

Programs are constructed from trusted expression objects rather than source text. The supported types are long and boolean. Limit input tree depth before compilation.
