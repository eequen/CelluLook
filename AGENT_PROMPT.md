# Agent Prompt (copy and paste)

Attach or place these files in the project first: `AGENTS.md`, `UI_SPEC.md`, `WiFind_ui_ux.pdf`, and the logo and icon assets.

---

You are building the Android app **WiFind** (Kotlin, Jetpack Compose) for a university mobile computing project.

**Read these first, in order:**
1. `AGENTS.md`: stack, MVP scope, constraints, permissions, and rules. Do not change the stack or add out-of-scope features.
2. `UI_SPEC.md`: the UI specification. Follow it screen by screen.
3. `WiFind_ui_ux.pdf`: the team's design. It is the source of truth for layout, copy, and look.
4. The uploaded logo and icons: use them instead of Material icons wherever they exist.

**Your task:** implement the UI exactly as designed, following the build order in `UI_SPEC.md` section 10. Start with steps 1 to 4 (theme, shared components, Home, Spots, Compare) using local fake data behind a repository interface, so the screens can be reviewed before the backend is connected. Then continue through the remaining steps.

**Rules:**
- Match the PDF visually. Put every color, size, and font in the theme and every string in `strings.xml`.
- The numbers and names in the mockups (ratings, dBm, Mbps, "Today, 10:42 AM") are placeholders. Use them only in previews and tests, never in a running build. Never show the joke text "ewan" or "ewan din pano ba to idescribe".
- Do not invent features or screens. For the items listed in `UI_SPEC.md` section 9, use the stated defaults and list them in your final report.
- Ask me a question only if you are truly blocked. Otherwise choose the documented default and continue.
- Keep changes small and commit in logical steps. Run `./gradlew test lint` before finishing each step.

**When you finish each step, report:**
1. What you built and which files changed.
2. What you tested, and what you could not test (anything needing a physical device).
3. Which items from `UI_SPEC.md` section 9 you used defaults for.
4. Anything in the design you found unclear or inconsistent.
