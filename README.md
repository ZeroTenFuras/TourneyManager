# TourneyManager
Konsolowa aplikacja do zarządzania turniejami napisana w języku Kotlin obsługujący różne formaty rozgrywek.

## Funkcjonalności
- **Dwa formaty turniejowe**
  - **Single Elimination** - automatycznie paruje graczy w rundach pucharowych, przeprowadza rundy aż do finału i ogłasza wygranego turnieju
  - **League (każdy z każdym)** - generuje komplet unikalnych pojedynków do rozegrania w lidze i oblicza pełną tabelę punktową
- **Konfiguracja graczy**
  - Szybki start na domyślnej liście 8 graczy albo możliwość dodania własnych zawodników z walidacją danych (parzysta, dodatnia liczba graczy, niepuste nazwy, ranking ELO ≥ 0).
- **Walidacja po stronie domeny**
  - Blokuje remisy w `Single Elimination`, ale dopuszcza je w `League`
  - Odrzuca ujemne wyniki, uniemożliwia nadpisanie zakończonego meczu i pozwala zapisywać wyniki wyłącznie dla meczów z aktualnej rundy.
- **System rankingowy ELO**
  - Przelicza rankingi obu graczy automatycznie po każdym zapisanym meczu.
- **Tabela ligowa**
  - Zlicza rozegrane mecze (`P`), wygrane (`W`), remisy (`D`), porażki (`L`), bilans punktowy (`Score`), różnicę (`Diff`) oraz punkty (`Pts`: 3 za wygraną, 1 za remis, 0 za porażkę).
  - Kolejność przy równej liczbie punktów: **Punkty -> Różnica Punktów -> Zdobyte Punkty -> ELO -> Nazwa(A-Z)**
  - Dynamicznie dopasowuje szerokość kolumn `Player` i `Score`, żeby ramka tabeli była równa także przy długich nickach i wysokich wynikach.
- **Czytelny interfejs konsolowy**
  - Odróżnia mecze nierozgrane (`- : -`) od zakończonych remisów bezbramkowych (`0 : 0`)
  - Kontekstowe menu turnieju: w `Single Elimination` opcja `4` odpowiada za przejście do kolejnej rundy, a w `League` za wyświetlenie tabeli (ponieważ w lidze jest tylko jedna runda)
  - Po finale pucharu wypisuje zwycięzcę wraz z jego końcowym rankingiem ELO.
## Architektura i decyzje projektowe
- **Polimorficzne reguły formatów (`TournamentFormat`):**
  - Właściwość `allowDraws` jest zadeklarowana jako abstrakcyjna w interfejsie, dzięki czemu każdy format (`SingleElimination`, `League`) jawnie określa swoje zasady bez sprawdzania typów wewnątrz `Tournament`.
- **Enkapsulacja stanu domenowego:**
  - `Tournament` ma prywatny konstruktor i metodę fabrykującą `createTournament(...)`; działa jako punkt wejścia (`recordMatchResult(...)`) pilnujący zasad rundy i formatu, podczas gdy `Match` chroni własną spójność przez właściwości z `private set`.
- **Oddzielenie obliczeń od wyświetlania:**
  - `LeagueStanding` to niemutowalna `data class` z wyliczanymi właściwościami `points` i `scoreDiff`. Metoda `League.calculateStandings(...)` zwraca czystą, posortowną listę bez operacji wejścia/wyjścia, a za formatowanie tabeli odpowiada `ConsoleMenu`. 
## Technologie
- **Kotlin** `2.3.10`
- **JDK** `21`
- **IntelliJ IDEA**
## Uruchomienie projektu
1. Sklonuj repozytorium:
   ```bash
   git clone [https://github.com/](https://github.com/)ZeroTenFuras/TourneyManager.git
   ```
2. Otwórz katalog `TourneyManager` w **IntelliJ IDEA**.
3. Upewnij się, że jako SDK projektu ustawione jest **JDK 21** (oraz skonfigurowany jest Kotlin `2.3.10` / `kotlin-stdlib`).
4. Uruchom funkcję `main()` w pliku `src/main/kotlin/Main.kt`.
## Struktura projektu

```text
src/
└── main/
    └── kotlin/
        ├── formats/
        │   ├── League.kt            # Harmonogram ligowy, LeagueStanding, calculateStandings
        │   ├── SingleElimination.kt # Drabinka pucharowa i awans zwycięzców
        │   └── TournamentFormat.kt  # Interfejs formatu (drabinka, kolejna runda, allowDraws)
        ├── rating/
        │   └── EloCalculator.kt     # Przeliczanie rankingu ELO
        ├── tournament/
        │   ├── Match.kt             # Stan meczu, walidacja wyniku i remisów
        │   └── Tournament.kt        # Zarządzanie rundami, fabryka i recordMatchResult
        ├── ui/
        │   └── ConsoleMenu.kt       # Menu CLI, walidacja wejścia, formatowanie tabeli
        ├── users/
        │   ├── Organizer.kt
        │   ├── Player.kt
        │   ├── Referee.kt
        │   ├── Spectator.kt
        │   └── User.kt
        └── Main.kt                  # Punkt startowy aplikacji
```

## Przykładowe użycie

### Single Elimination (8 domyślnych graczy)

```text
=== TourneyManager ===
1. New tournament (default players)
2. New tournament (custom players)
0. Exit
Enter your choice: 1

1. Single Elimination
2. League
Select Format: 1
Tournament name [Winter Cup]:
Format: Single Elimination, Number of players: 8
--- Round 1 ---
Thomas vs Molly || - : -
Andrew vs Jessie || - : -
Morgan vs Gabriela || - : -
Logan vs Kristina || - : -
...
Enter score for Logan: 0
Enter score for Morgan: 1
Winner: Morgan
Logan: 1074 ELO | Morgan: 1107 ELO

1. Show matches
2. Record match result
3. Show ELO ranking
4. Advance to next round
0. Back to main menu
Enter your choice: 4
Tournament finished! Champion: Morgan (1107 ELO)
```

### Tabela ligowa

```text
Pos | Player    |  P |  W |  D |  L | Score | Diff | Pts
----+-----------+----+----+----+----+-------+------+----
  1 | John      |  1 |  0 |  1 |  0 |   1:1 |    0 |   1
  2 | Jonny     |  1 |  0 |  1 |  0 |   1:1 |    0 |   1
  3 | Johnattan |  0 |  0 |  0 |  0 |   0:0 |    0 |   0
  4 | Johnson   |  0 |  0 |  0 |  0 |   0:0 |    0 |   0
```

## Obecne ograniczenia i pomysły na rozbudowę projektu

- **Rejestr sędziów:** parametr `Referee` jest już przekazywany przez `recordMatchResult` i `recordResult` jako przygotowanie pod przyszłą rozbudowę (np. pole `recordedBy: Referee?` w `Match` lub system uprawnień), ale obecnie nie jest wykorzystywany.
- **Elastyczna liczba graczy:** `Tournament.start(...)` wymaga obecnie liczby graczy równej `maxPlayers`
- Kolejne formaty (np. Double Elimination, system szwajcarski)
- Zapisywanie historii meczów do pliku
- Rozszerzenie projektu poza wersję tylko konsolową
- Prezentacja odnośnie projektu
