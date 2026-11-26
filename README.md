# Winery Tasting Manager

Konzolos Java 21 alkalmazás pincészeti borkészlet és borkóstoló események kezelésére, rugalmas díjszabási stratégiákkal és JSON alapú adatperzisztenciával.

## Problémafelvetés és cél
Egy kisebb vagy közepes pincészetben a borkóstolók szervezése során egyszerre kell nyilvántartani a különböző típusú tételek (vörösborok, fehérborok, pezsgők) készletét, felszolgálási ajánlásait, valamint a vendégkör típusától függő (egyéni, csoportos, VIP) díjszabást. Az alkalmazás ezt a folyamatot automatizálja konzolos felületen, miközben az állapotot JSON fájlokban megőrzi a futtatások között.

## Előfeltételek
* **Java Development Kit (JDK):** 21 vagy újabb
* **Apache Maven:** 3.8+

## Fordítás, tesztelés és futtatás

```bash
# Projekt fordítása és JUnit 5 tesztek futtatása
mvn clean test

# Csomagolás
mvn clean package

# Alkalmazás indítása
mvn exec:java -Dexec.mainClass="hu.winery.Main"
```

## Megvalósított technikai követelmények
* **Egységbezárás (Encapsulation):** Minden domain osztály (`Wine`, `TastingSession`) `private` mezőkkel, konstruktorbeli validációval és ellenőrzött getter/üzleti metódusokkal rendelkezik.
* **Absztrakció és polimorfizmus:** A `Wine` absztrakt ősosztály egységes szerződést (`getWineType()`, `getServingRecommendation()`, `getTastingPriceMultiplier()`) definiál, amelyet a `RedWine`, `WhiteWine` és `SparklingWine` alosztályok futásidőben eltérő viselkedéssel valósítanak meg.
* **Kapcsolatok és kollekciók:** A `WineryService` aggregációval kezeli a `Wine` és `TastingSession` objektumok `List` kollekcióit; a rendezéshez a `Comparable<Wine>` interfészt és `Comparator` lambda kifejezéseket alkalmaz.
* **Kivételkezelés:** Saját ellenőrzött kivétel (`WineryException`) kezeli az üzleti szabályok megsértését (pl. duplikált azonosító, készlethiány) és a fájlkezelési hibákat.
* **Perzisztencia:** A `JsonStorageService` Google Gson könyvtárral és egyedi polimorf `TypeAdapter`-rel menti és tölti vissza a heterogén `Wine` listát (`data/wines.json`) és a kóstolási naplót (`data/sessions.json`) `try-with-resources` blokkok használatával.

## Alkalmazott tervezési minta: Strategy Pattern
* **Megoldott probléma:** A borkóstolók díjszámítása az ügyfél típusától függően változik (normál egyéni díj, csoportos kedvezmény, VIP sommelier felár), és a jövőben új akciókkal bővülhet anélkül, hogy a `WineryService` kódját módosítani kellene.
* **Résztvevő osztályok:**
  * `PricingStrategy` (interfész – a közös díjszámítási szerződés)
  * `StandardPricingStrategy`, `GroupDiscountPricingStrategy`, `VipSommelierPricingStrategy` (konkrét stratégiák)
  * `WineryService` (kontextus osztály, amely futásidőben cserélhető `PricingStrategy` példányra delegálja az árkalkulációt)
* **Előny:** A díjszabási algoritmusok elkülönülnek a készletkezeléstől, futásidőben dinamikusan válthatók, és új kedvezménytípus felvétele nem sérti a Nyílt-Zárt elvet (OCP).

## Osztálydiagram (UML)
A szerkeszthető PlantUML forrás elérhető a `docs/uml-class-diagram.puml` fájlban.

```mermaid
classDiagram
    class Wine {
        <<abstract>>
        -String id
        -String name
        -String wineryName
        -int vintage
        -double baseTastingPriceFt
        -int stockBottles
        +getWineType()* String
        +getServingRecommendation()* String
        +getTastingPriceMultiplier()* double
        +calculateEffectiveBasePrice() double
        +consumeBottle() void
        +restock(int amount) void
    }
    class RedWine {
        -int oakAgedMonths
        +getWineType() String
        +getServingRecommendation() String
        +getTastingPriceMultiplier() double
    }
    class WhiteWine {
        -String sweetnessLevel
        +getWineType() String
        +getServingRecommendation() String
        +getTastingPriceMultiplier() double
    }
    class SparklingWine {
        -boolean traditionalMethod
        +getWineType() String
        +getServingRecommendation() String
        +getTastingPriceMultiplier() double
    }
    class TastingSession {
        -String sessionId
        -String guestName
        -int participantCount
        -String pricingStrategyName
        -double totalPriceFt
        -String timestamp
        -List~String~ tastedWineNames
    }
    class PricingStrategy {
        <<interface>>
        +getStrategyName() String
        +calculateTotalPrice(List~Wine~, int) double
    }
    class StandardPricingStrategy
    class GroupDiscountPricingStrategy
    class VipSommelierPricingStrategy
    class WineryService {
        -List~Wine~ wines
        -List~TastingSession~ sessions
        -JsonStorageService storageService
        -PricingStrategy pricingStrategy
        +initializeData() void
        +addWine(Wine) void
        +registerTastingSession(...) TastingSession
        +setPricingStrategy(PricingStrategy) void
        +saveAll() void
    }
    class JsonStorageService {
        +saveWines(List~Wine~, Path) void
        +loadWines(Path) List~Wine~
        +saveSessions(List~TastingSession~, Path) void
        +loadSessions(Path) List~TastingSession~
    }
    class WineryException

    Wine <|-- RedWine
    Wine <|-- WhiteWine
    Wine <|-- SparklingWine
    PricingStrategy <|.. StandardPricingStrategy
    PricingStrategy <|.. GroupDiscountPricingStrategy
    PricingStrategy <|.. VipSommelierPricingStrategy
    WineryService "1" o-- "*" Wine
    WineryService "1" o-- "*" TastingSession
    WineryService "1" *-- "1" JsonStorageService
    WineryService "1" --> "1" PricingStrategy
    WineryService ..> WineryException
```

## Tervezési döntések és ismert korlátok
* **Tervezési döntés:** A JSON szerializációnál egyedi `JsonSerializer`/`JsonDeserializer` (`WinePolymorphicAdapter`) került alkalmazásra, hogy a `List<Wine>` visszatöltésekor megmaradjon a konkrét alosztály típusa (`RedWine`, `WhiteWine`, `SparklingWine`).
* **Ismert korlátok:** A program jelenleg egyfelhasználós konzolos alkalmazásként működik, párhuzamos fájlhozzáférés-zárolás (file locking) nélkül, illetve a kóstoló események utólagos törlésére/módosítására még nincs menüpont.

## Készítette
* **Busi Gergő**