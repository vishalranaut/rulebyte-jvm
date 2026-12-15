# Compilers

## Goal

Evaluate typed policies within an instruction budget.

## Decision

Compile a small expression language to typed stack instructions. Type-check children before folding constants, validate variable slots at compile time, and bound execution with an instruction counter. Arithmetic uses checked integer operations.

## Constraints

Programs are constructed from trusted expression objects rather than source text. The supported types are long and boolean. Limit input tree depth before compilation.

## Verification

Distinguish compile-time type errors from execution budget failures. Check constant folding and checked arithmetic. Run [the checks](../test/Checks.java) with `bash verify.sh`. The optional `bash benchmark.sh` measures the full verification cycle, including tool startup and compilation where applicable.
