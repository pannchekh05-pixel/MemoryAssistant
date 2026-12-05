# AI provider contract

The app separates narrative storage from semantic reasoning.

## Required provider behavior
- Accept only the selected chat's messages and memory records.
- Return structured candidate records with source message evidence.
- Never mark a candidate as confirmed automatically without explicit policy and evidence threshold.
- Return uncertainty rather than guessing speaker identity, chronology, or motives.
- Do not receive Character.AI passwords, cookies, or session tokens.
- Provider credentials belong in Android Keystore-backed app secrets and must never be committed to Git.

## Current implementation
NarrativeAnalyzer is a provider-neutral suspend interface.
DisabledNarrativeAnalyzer is the safe default and deliberately creates no memories.
A cloud provider is not configured yet. The app must not pretend semantic analysis is active.

## Next integration step
Choose a provider and implement authenticated HTTPS requests with explicit consent,
per-chat data minimization, timeouts, retries, structured response validation,
redaction controls, and deletion/export support.
