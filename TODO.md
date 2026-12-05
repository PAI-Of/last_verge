## Todo List

- [x] Show "Welcome to mod" in chat when joining a world — proves the mod reacts to player events and can talk to a player in-game.
- [ ] Log the player's current health when they take damage — shows how health values work in-game (3 hearts = 6 health) before adding buffs.
- [ ] Run a periodic check while playing and log a test message — proves a steady repeating loop runs on the server without spamming or doubling up.
- [ ] Detect when health drops below 3 hearts and give Speed, Strength, and Haste — combines the repeating check and health check to trigger the buffs once when low.
- [ ] Log where the player dies — proves you catch death and get the right spot before placing anything.
- [ ] Place a chest at the spot where the player dies — proves you can put a chest into the world cleanly before moving items into it.
- [ ] Move the player's items into that chest instead of dropping them on the ground — completes the death-chest mechanic without duplicating items.
- [ ] Test weird cases (tight spots, lots of items, healing back up, rejoining) — catches edge-case bugs before gameplay is done.
- [ ] Remove noisy debug logs, do a clean test run, and package for Hack Club — confirms the full mod works end-to-end for submission.