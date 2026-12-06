# Contacts sorting concept · Issue #37

The current directory puts search below the title, then address-book and tag chips when available. Contact cards are grouped under A–Z headers (with `#` last) by display name, not by a structured first-name field. On wider layouts the directory sits alongside the selected contact.

```text
Contacts                        [Sort ▾]
[ Search contacts                       ]
Books  [All] [Personal] [Work]
       [Family] [Clients]
─────────────────────────────────────────
L
  Morgan Lee
R
  Alex Rivera
```

Shown here sorted by **Last name**. Tapping **Sort** opens a single-select menu with a checkmark on the active choice:

| Sort by | Section and ordering |
| --- | --- |
| Display name (default) | Keep the current behavior. |
| First name | Use the structured given name, then family name. |
| Last name | Use the structured family name, then given name. |
| Organization | Group by organization, alphabetize contacts by display name within it, put “No organization” last. |

Keep card display names unchanged. For first/last-name modes, use the other structured name if the primary field is empty, then the display name for groups, organizations and display-name-only contacts. Never infer name parts by splitting display names. Use locale-aware comparison for new modes and contact ID as a final tie-breaker. Reset the directory scroll on sort change, but keep the current search, filters and selected detail. Remember the choice locally across launches. Use a labeled 44dp touch target and announce the active order to TalkBack.

The Android implementation uses the shared animated dropdown with a checkmark for the active sort. The [interactive HTML mockup](issue-37-contacts-sorting.html) is available for browser preview. Task grouping is outside this change.
