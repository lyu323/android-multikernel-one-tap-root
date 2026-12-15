<div align="center">

![Root My Android](docs/images/logo.svg)

# Root My Android

**Временный root без разблокировки загрузчика** — объединённый клиент в тёмном интерфейсе Obsidian, объединяющий движки **GhostLock**, **Shark-en** и **DirtyFrag LKM** (с разоружением vivo `vr.ko`).

`v2.0` · `Android 12 – 16+` · `arm64-v8a` · `Apache-2.0`

</div>

---

## Скриншоты

| Главная | Каталог ядер | Журнал | Настройки | О приложении |
| :---: | :---: | :---: | :---: | :---: |
| ![Главная](docs/screenshots/home.png) | ![Каталог ядер](docs/screenshots/kernels.png) | ![Журнал](docs/screenshots/logs.png) | ![Настройки](docs/screenshots/settings.png) | ![О приложении](docs/screenshots/about.png) |

---

## Возможности

- **Автовыбор движка под ядро** — приложение само определяет версию ядра (`uname -r`), модель устройства и подбирает рабочий маршрут в порядке приоритета:
  1. **GhostLock** — 77 точных `.conf`-профилей и генератор/таймер-маршруты через Shizuku.
  2. **Shark-en** — 42 прекомпилированных раннера (`6.1` – `6.18`, `CVE-2026-98260` / `CVE-2026-99491`) через Shizuku.
  3. **DirtyFrag LKM** — встроенный эксплойт `CVE-2026-43284` для GKI-веток `android12-5.10` – `android17-6.18` без необходимости точного `.conf`-профиля.
- **Разоружение антирута vivo `vr.ko` (W1c + BTF)** — автоматическое обнуление `__tracepoint_sys_exit->funcs` через BTF на устройствах vivo / iQOO, плюс восстановление `crash_dump64` в `cleanup()`.
- **Единый каталог ядер** — фильтр по веткам ядра с пометками движка (`GhostLock`, `Shark`, `DirtyFrag`).
- **Диагностика и отчёты** — сохранение логов каждого запуска в `RunLogStore` с проверкой `boot_id` и экспортом архива `rootmyandroid-report-*.zip`.
- **Obsidian UI** — тёмная минималистичная тема, полная русская локализация, интеграция с KernelSU / KernelSU Next / SukiSU / BakaSU / APatch.

---

## Сборка из исходников

Требования: **JDK 17+**, **Android SDK (API 37)**, **Android NDK r27+**.

```bash
git clone https://github.com/NettixDev-ctrl/RootMyAndroid.git
cd RootMyAndroid
./gradlew :app:assembleDebug
```

Готовый APK появится в `build/app/outputs/apk/debug/`.

---

## Основа и благодарности

- **[Haoyu-UT/sesame-root](https://github.com/Haoyu-UT/sesame-root)** — движок GhostLock, профили ядер и генератор смещений
- **[mitschud/DirtyFrag](https://github.com/mitschud/DirtyFrag)** — LKM-эксплойт `CVE-2026-43284`
- **[DONGDERS/DirtyFalg-vr](https://github.com/DONGDERS/DirtyFalg-vr)** — разоружение vivo `vr.ko` (W1c + BTF auto-resolve)
- **[kpgc10kai/Shark-en](https://github.com/kpgc10kai/Shark-en)** — раннеры `6.1`–`6.18`
- **[RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku)** — Shizuku API

---

<div align="center">
<sub>RootMyAndroid предоставляется «как есть», без гарантий. Используйте только на собственных устройствах.</sub>
</div>
