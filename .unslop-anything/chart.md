# Chart

Stack: Kotlin, Jetpack Compose (BOM 2026.09.00), Material 3, minSdk 26, targetSdk 34
Platforms: Android phones, landscape; gamepad optional
Visits: on

## Top tasks
1. Play the game (home screen: player panel, version and account boxes, play button)
2. Manage versions and mods (versions manager)
3. Download mods and modpacks (download screens)
4. Change controls and settings (settings sidebar, also on home)

## Users and context
Players on a phone held in landscape, two thumbs, short sessions before playing. Some use a gamepad.

## Brand
- Color: user-picked theme color (Material color scheme, brightened in Theme.kt); no fixed brand hex
- Type: Monocraft (Minecraft font) as the main face; comfortaa, nunito, poppins and jetbrains mono selectable
- Keep: Monocraft font, Liquid Glass UI style (UiStyle.LIQUID_GLASS), user-chosen theme color
- Style: none

## Accepted
- Liquid Glass tint and rim (glassTint, GlassBorder): brand style chosen by the user, 2026-12-18

## Off limits
- Control editor and in-game screen: not to be restyled, 2026-12-18
