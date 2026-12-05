# Memory Assistant 2.0 — Architecture

## Product goal
An Android companion for Character.AI that maintains a durable, per-conversation narrative memory and improves continuity, character fidelity, and natural story progression.

## Non-negotiable behavior
- Every C.AI conversation has an isolated memory namespace. Never infer that two chats belong together.
- Capture only text actually exposed by the Android UI. Mark speaker/chat identity as unknown when it cannot be established.
- Never send an automatic message when the active conversation identity is uncertain.
- Never invent memories. Store provenance: source message IDs when available, otherwise capture timestamp and excerpt/hash.
- Keep user-authored actions and inner thoughts separate from character-authored actions and thoughts.
- Never silently rewrite confirmed history. New evidence creates a correction/revision record.
- Automatic OOC reminders are visible chat messages; they are not hidden model-memory edits.
- Do not collect, upload, or store C.AI passwords or session tokens. Cloud sync must use the app's own authentication and encrypted transport/storage.
- Provide pause, per-chat opt-out, export, and delete controls.

## Components
1. Android capture adapter: Accessibility-based capture of visible chat UI; resilient parsing with explicit confidence scores.
2. Conversation resolver: associates captured messages with a chat session. Unknown/ambiguous identity blocks injection.
3. Local-first store: Room database as durable offline source of truth; encrypted backup/sync queue.
4. Cloud sync API: authenticated, per-user encrypted transport; versioned records and conflict-safe merge.
5. Narrative analyzer: LLM-backed extraction into typed facts, events, relationships, promises, open threads, scene state, and character traits. Every claim carries provenance and confidence.
6. Memory retrieval: select a compact, relevant context pack for the current scene; rank by recency, importance, causal relevance, and character.
7. Response Coach: evaluate voice fidelity, excessive agreement/flattery, repetition, length, question habits, agency violations, and continuity. Produce minimal corrective guidance, not rewritten user content.
8. Story Director: check causal continuity, pacing, character agency, unresolved consequences, scene geography/time, and relationship progression. Suggest guardrails, never force plot events.
9. C.AI UI adapter: inject visible OOC/context text only after verifying active chat identity and UI state. Detect send failure; never blind-send or duplicate.

## Narrative data model
- Chat: stable local ID, app/package identity, optional remote/chat identifier, display label, last-seen timestamp, resolver confidence.
- Message: chat ID, speaker (user/character/unknown), body, capture time, ordering key, provenance, confidence.
- Fact: subject, predicate, object, validity interval, confidence, provenance, status (candidate/confirmed/superseded).
- Event: time/order, participants, action, location, cause, consequences, source messages.
- Relationship state: pair of participants, trust/affection/conflict/respect dimensions, evidence and change history.
- Promise: speaker, recipient, commitment, due condition, status.
- Open thread: unresolved question/conflict/goal, involved participants, last update.
- Scene state: location, time, participants, immediate situation, pending actions.
- Character model: stable traits, current emotional state, goals, boundaries, voice markers; distinguish creator canon from observed evolution.
- Memory revision: before/after, reason, provenance, timestamp.

## Automatic loop
1. Capture newly visible messages.
2. Resolve chat and speaker; quarantine uncertain records.
3. Deduplicate and persist locally.
4. Analyze in batches; create candidate memories with evidence.
5. Merge only when consistent; retain contradictions as competing claims pending resolution.
6. Sync encrypted records when online.
7. Before a user send, retrieve a compact scene-specific context pack.
8. Run Response Coach and Story Director checks.
9. If a reminder is needed, verify active chat and show/inject a concise OOC note; do not send if UI state is uncertain.
10. Capture the resulting character reply and update the narrative state.

## Release milestones
- M1: robust capture, chat/session resolver, speaker attribution, local event log, manual export.
- M2: structured memory extraction with provenance, candidate review, timeline and per-chat dossier.
- M3: cloud sync, encryption, backup/restore, account controls.
- M4: retrieval/context composer and safe UI injection with duplicate prevention.
- M5: Response Coach and Story Director evaluation, per-character style profile, regression tests.
- M6: hands-off automation after real-device reliability tests.

## Acceptance criteria
- Two simultaneous chats never share memories.
- Unknown chat identity results in zero automatic injection.
- Every persisted memory can be traced to captured evidence or explicitly marked user-provided.
- Reopening the app or rebooting the phone does not lose local memory.
- Offline capture queues safely and syncs without duplicate events.
- Coach does not force agreement, romance, apologies, or plot outcomes.
- Story Director preserves character agency and never writes actions/thoughts for the user's role.
- Automatic injection is idempotent and visibly confirmed by the UI adapter.
- User can pause automation instantly and export/delete their data.

## Known external constraint
Character.AI does not provide a supported public API for general chat automation. The integration therefore depends on Android UI automation/accessibility and may break when its UI changes. The app cannot guarantee that C.AI follows reminders or that its model permanently retains them.
