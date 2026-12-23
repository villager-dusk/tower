# Towers

Defensive towers attack hostile mobs with projectiles. Separate models represent tower and ammunition types. Start with [ModelVulcanTower](forge-1.19.2/src/main/java/mod/wl114514/tower/client/model/ModelVulcanTower.java) in the Forge 1.19.2 and 1.20.1 source.

[CurseForge downloads](https://www.curseforge.com/minecraft/mc-mods/tower-mod) · [Source terms](LICENSE) · [Third-party notices](THIRD_PARTY.md)

**All Rights Reserved.** This is a public source snapshot. The project does not grant an open-source license.

## Install and build

1. Create a separate Forge profile for the chosen Minecraft version. Check the release file’s dependencies, add the matching JARs to `mods/` and launch the profile. Check the Mods screen before opening an existing save.
2. For source work, select the directory containing the matching build guide. Use JDK 17. Choose forge-1.20.1-1.2.0 for the 1.2.0 snapshot. Keep the two 1.20.1 trees separate.
3. From that directory run `.\gradlew.bat build` in PowerShell or `bash gradlew build` in a Unix shell. Check `build/libs/` after success. A clean build and equivalence to published files remain unverified.

**Build guides** · [forge-1.19.2](forge-1.19.2/BUILDING.md) · [forge-1.20.1-1.2.0](forge-1.20.1-1.2.0/BUILDING.md) · [forge-1.20.1](forge-1.20.1/BUILDING.md)

## Source history and bug reports

Latest Java import · [2026-12-09 · 28d6906](https://github.com/villager-dusk/tower/commit/28d6906e34aa0b3bf201e096cdae3f9c1b83f9e8). The CurseForge counter covers the project’s file history.

[Report a problem](https://github.com/villager-dusk/tower/issues) with exact Forge and mod versions, steps, expected behavior and a redacted log. Specify the tower, ammunition, target and any blocks between them. Discuss proposed changes before sharing patches. Keep third-party JARs out of reports.

## 中文说明

项目源码采用 All Rights Reserved。第三方组件保留原有许可。

- [forge-1.19.2](forge-1.19.2/BUILDING.md)
- [forge-1.20.1](forge-1.20.1/BUILDING.md)
- [Forge 1.20.1-1.2.0](forge-1.20.1-1.2.0/BUILDING.md)
