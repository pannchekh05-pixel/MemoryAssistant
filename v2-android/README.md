# Memory Assistant 2.0 — implementation overlay

This folder contains the first typed narrative/coach implementation increment.
It is copied over the v0.5 starter project by the Android CI workflow.

Implemented:
- typed narrative records with chat isolation and evidence references;
- Story Director guidance for continuity, pacing, causality and character agency;
- Response Quality Coach guidance for excessive agreement/praise, repetition,
  generic questions, user-character control and continuity concerns;
- provider-neutral analyzer boundary with a safe no-op default;
- conservative offline analyzer for explicit promise markers, with source evidence,
  deduplication and candidate-only status;
- bounded context composer using confirmed memories only.

Not yet implemented:
- on-device LLM runtime, model download, or broad semantic extraction;
- reliable chat/speaker resolver;
- cloud backend, authentication and encrypted sync;
- automatic C.AI UI injection.

The offline analyzer is intentionally narrow. It is not a general language model and
must not auto-confirm extracted memories.

See [FREE_AI_STRATEGY.md](docs/FREE_AI_STRATEGY.md) for the no-paid-API product decision,
privacy rules, and local-model integration plan.
