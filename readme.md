A touhoulittlemaid and minecolonies addon mod,can make minecolonies's citizen can use touhoulittlemaid's maid model renderer.

## Citizen appearances

Set `randomModelBlacklist` in the world's `serverconfig/colonies_maidcitizen-server.toml` to exclude model IDs from random assignment. For example:

```toml
randomModelBlacklist = ["touhou_little_maid:hakurei_reimu", "my_pack:*"]
```

`my_pack:*` matches every model with that namespace. Citizens keep their saved appearance, and excluded models are still available in the NPC Tool. If every model is excluded, newly assigned citizens use their MineColonies appearance until you enable maid rendering for them.

With Touhou Little Maid 1.2.0+ and Yes Steve Model 2.4.0+ installed on the client and server, right-click a citizen with the NPC Tool and choose **YSM Model**. Enter the server's YSM model ID and texture name. Choosing a regular model from the NPC Tool switches the citizen back to that model format.

## Publishing

In GitHub Actions, open **Publish Release**, select the `1.20.1` or `1.21.1` branch, and enter the mod version, for example `0.1.2`. Keep **Mark as a prerelease** checked for a beta. The workflow builds the selected branch and attaches its installable JAR to a release tagged with the Minecraft and mod versions, for example `1.20.1-v0.1.2`.
