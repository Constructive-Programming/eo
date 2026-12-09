# Fixed

[Fixed](https://fixed.constructive.dev/) is a sister project: a purely
functional programming language that works at the capability (typeclass)
level. It has no concrete data types — the compiler picks each
representation — and it has algebraic effects and Perceus reference
counting, compiled to LLVM IR.

Fixed takes eo's capability doctrine to a whole language. Where an eo
signature asks for `CanGet[S, A]` instead of a `Lens`, a Fixed function asks
for `P is HasX + HasY` instead of a struct.

Fixed shares eo's site pipeline: Laika with the Helium theme, the same
Cloudflare Pages deployment, and the same brand overlay.

- [Documentation](https://fixed.constructive.dev/)
- [Source](https://github.com/Constructive-Programming/fixed)
