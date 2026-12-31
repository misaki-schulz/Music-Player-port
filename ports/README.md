# Сборка Music Player

Для сборки всех версий нужны Python 3 и JDK 17, 21 и 25. В GitHub Actions выберите [Build all ports](https://github.com/misaki-schulz/Music-Player-port/actions/workflows/build.yml) → **Run workflow**.

## Fabric

Для Minecraft 26.4 и 26.4.1 нужен Fabric Loader 0.20.1 или новее, для остальных версий — 0.19.5 или новее. Установите Fabric API для своей версии игры.

| Minecraft | Java | Fabric API для профиля | Группа JAR |
|---|---|---|---|
| 1.20.1 | 17 | `0.92.12+1.20.1` | `1.20.1` |
| 1.21.1 | 21 | `0.116.17+1.21.1` | `1.21.1` |
| 1.21.11 | 21 | `0.141.6+1.21.11` | `1.21.11` |
| 26.1 | 25 | `0.145.1+26.1` | `26.1-26.1.2` |
| 26.1.1 | 25 | `0.145.4+26.1.1` | `26.1-26.1.2` |
| 26.1.2 | 25 | `0.155.3+26.1.2` | `26.1-26.1.2` |
| 26.2 | 25 | `0.156.0+26.2` | `26.2` |
| 26.3 | 25 | `0.161.0+26.3` | `26.3` |
| 26.4 | 25 | `0.169.4+26.4` | `26.4` |
| 26.4.1 | 25 | `0.170.1+26.4.1` | `26.4.1` |

## Forge и NeoForge

| Minecraft | Forge | NeoForge | Java |
|---|---|---|---|
| 1.20.1 | 47.4.26 | — | 17 |
| 1.21.1 | — | 21.1.256 | 21 |
| 26.1 | — | 26.1.0.19-beta | 25 |
| 26.1.1 | — | 26.1.1.15-beta | 25 |
| 26.1.2 | — | 26.1.2.114 | 25 |
| 26.3 | 66.0.10 | 26.3.0.57-beta | 25 |
| 26.4 | 67.0.6 | 26.4.0.34-beta | 25 |
| 26.4.1 | 68.0.4 | 26.4.1.7-beta | 25 |

Профили сборки для [Fabric](targets.json) и [Forge и NeoForge](loader-targets.json).

## Сборка из корня репозитория

Откройте меню через `build-menu.bat` в Windows или `sh build-menu.sh` в Linux и macOS.

| Команда | Результат |
|---|---|
| `python ports/release_cli.py --list` | Показать группы Fabric |
| `python ports/release_cli.py --group 1.21.11` | Собрать один JAR Fabric для 1.21.11 |
| `python ports/release_cli.py --all` | Собрать все группы Fabric |
| `python ports/loader_cli.py --all` | Собрать Forge и NeoForge |
| `python ports/release_cli.py --everything` | Собрать все три загрузчика |

Готовые JAR находятся в `dist/port.12.2/`. Для Minecraft 26.1–26.1.2 используется один JAR на загрузчик.

## Проверки

Запустите `python ports/verify_release.py` для проверки сборок или [Minecraft client checks](https://github.com/misaki-schulz/Music-Player-port/actions/workflows/client.yml) для проверки в игре. Параметр `youtube` включает воспроизведение публичного плейлиста.

Для локальной проверки интерфейса в Windows используйте отдельный тестовый каталог игры.

```powershell
python ports/client-gui/build_agent.py
python ports/client-gui/run_matrix.py --loader forge --version 1.20.1
```

Результаты сохраняются в `.cache/client-tests/`.
