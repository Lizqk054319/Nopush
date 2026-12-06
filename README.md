# NoPush Optimizer

Mod kliencki **Fabric** dla **Minecraft 1.21.4**.

Rzucasz perłę w bloki, a gra nie wypycha cię do tyłu. Przykład: ktoś ucieka i kopie się do góry, ty kopiesz za nim, rzucasz perłę w bloki i wchodzisz w nie bez oporu.

## Funkcje

| Funkcja | Opis |
|---|---|
| **Wypychanie z bloków** | `Po perle`: po wylądowaniu twojej perły nic cię nie wypycha, dopóki sam nie wyjdziesz z bloków (albo do upływu ustawionego czasu). `Zawsze`: bloki nigdy cię nie wypychają. |
| **Ochrona po perle** | Suwak od 1 do 30 s. `∞` oznacza, że ochrona trwa, dopóki nie wyjdziesz z bloku. |
| **Brak odpychania** | Gracze i moby nie przesuwają cię przy kontakcie. |
| **Brak prądu wody** | Woda i lawa cię nie spychają. |
| **HUD** | Karta w lewym górnym rogu: status, tryb, wskaźnik `PHASE` i pasek cooldownu perły. |
| **GUI** | Własne menu z animowanymi przełącznikami i suwakiem. |

## Klawisze

Wszystkie klawisze zmienisz w **Opcje → Sterowanie → Klawisze → NoPush Optimizer**. W samym menu moda jest też przycisk **Klawisze…**, który od razu tam przenosi.

| Akcja | Domyślnie |
|---|---|
| Otwórz menu NoPush | `Prawy Shift` |
| Włącz/wyłącz NoPush | nieprzypisany |
| Zmień tryb bloków | nieprzypisany |

Jeśli masz zainstalowany Mod Menu, menu otworzysz też przyciskiem „Konfiguruj”.

## Instalacja

1. Zainstaluj [Fabric Loader](https://fabricmc.net/use/) dla 1.21.4 (wersja 0.16.14 lub nowsza).
2. Wrzuć [Fabric API](https://modrinth.com/mod/fabric-api) do folderu `mods`.
3. Pobierz `nopush-optimizer-*.jar` z zakładki **Releases** albo z **Actions → ostatni build → Artifacts** i też wrzuć go do `mods`.

Ustawienia zapisują się w `config/nopush-optimizer.json`.

## Jak to działa

W wersji vanilla klient co tick wywołuje `ClientPlayerEntity#pushOutOfBlocks`, a ta metoda wypycha gracza z bloków, w które wchodzi jego hitbox. To ona cofa cię po perle rzuconej w róg albo krawędź bloków. Mod przechwytuje tę metodę mixinem.

W trybie `Po perle` mod rozpoznaje własną perłę na dwa sposoby: po użyciu przedmiotu oraz po tym, że twoja `EnderPearlEntity` jest w świecie. Następnie czeka na pakiet teleportu z serwera (`PlayerPositionLookS2CPacket`). Ochrona kończy się, gdy przez kilka ticków z rzędu jesteś całkiem poza blokami albo gdy minie ustawiony czas.

## Budowanie

```bash
./gradlew build
```

Gotowy jar znajdziesz w `build/libs/`. Potrzebujesz JDK 21.

> ⚠️ Mod zmienia fizykę ruchu po stronie klienta. Na serwerach z anticheatem albo z regulaminem zakazującym takich modyfikacji możesz dostać bana. Używasz na własną odpowiedzialność.

## Licencja

MIT
