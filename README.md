# PulseHUD (Fabric, Minecraft 1.21.10)

HUD: FPS, ping, koordinata, WASD/Space keystrokes, LMB/RMB CPS, armor durability.
`H` tugmasi — HUD yoqish/o'chirish (Controls -> PulseHUD).

## Build qilish
1. https://fabricmc.net/develop saytida 1.21.10 ni tanlab, `gradle.properties` dagi
   versiyalarni (yarn, loader, loom, fabric api) yangilang.
2. Shu papkada gradle wrapper yarating: `gradle wrapper` (yoki Fabric template'dan
   `gradlew`, `gradle/` fayllarini ko'chiring).
3. `./gradlew build` -> `build/libs/pulsehud-1.0.0.jar` ni `.minecraft/mods` ga tashlang.
   (Fabric Loader va Fabric API o'rnatilgan bo'lishi kerak.)
