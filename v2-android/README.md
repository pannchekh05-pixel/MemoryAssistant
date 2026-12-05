# Memory Assistant 2.0 — implementation overlay

This folder contains the first typed narrative/coach implementation increment.
It is copied over the v0.5 starter project by the Android CI workflow.

Implemented:
- typed narrative records with chat isolation and evidence references;
- Story Director guidance for continuity, pacing, causality and character agency;
- Response Quality Coach guidance for excessive agreement/praise, repetition,
  generic questions, user-character control and continuity concerns.

Not yet implemented:
- LLM-backed extraction and semantic evaluation;
- reliable chat/speaker resolver;
- cloud backend, authentication and encrypted sync;
- automatic C.AI UI injection.

The new classes are deterministic building blocks, not claims of end-to-end automation.
