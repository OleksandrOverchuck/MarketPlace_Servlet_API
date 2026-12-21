# Testy jednostkowe dla MarketPlace — Servlet API + JDBC

Archiwum zawiera wyłącznie pliki potrzebne do uruchamiania testów — nie zawiera kodu produkcyjnego aplikacji:

- `src/test/java` — testy JUnit 5 dla logiki aplikacji Servlet API, DAO/serwisów, walidacji DTO, routingu i filtrów;
- `pom.xml` — konfiguracja Maven z zależnością Mockito wymaganą przez testy;
- ten plik — instrukcja uruchomienia.

## Liczba testów

Zestaw zawiera **307 uruchomień testowych**, taką samą liczbę jak wynik testów wersji Spring Boot przekazany dla projektu MarketPlace. Obejmuje dotychczasowe 103 testy oraz 204 dodatkowe przypadki:

- 75 przypadków sprawdzających rejestrację endpointów przez handlery Servlet API;
- 45 przypadków walidacji DTO;
- 25 przypadków parsowania parametrów zapytania;
- 18 przypadków nagłówka `Content-Disposition`;
- 20 przypadków polityki `Origin` / `Referer`;
- 21 przypadków składania ścieżek serwletu.

Przypadki parametryzowane są liczone przez JUnit jako osobne uruchomienia testowe.

## Uruchomienie

Rozpakuj archiwum w katalogu `backend` projektu `MarketPlace_Servlet_API`, scalając katalog `src/test` i zastępując `pom.xml` plikiem z archiwum. Następnie uruchom:

```bash
mvn test
```

Testy nie wymagają połączenia z produkcyjną bazą danych. W testach serwisów wywołania transakcji JDBC są izolowane, a DAO są zastępowane mockami.

## Zakres i ograniczenia

Zestaw obejmuje uwierzytelnianie i rejestrację, użytkowników i hasła, kategorie, oferty i zdjęcia ofert, aplikacje o pracę, spory, administrację i moderację, wiadomości i rozmowy, powiadomienia, płatności i kalkulacje cen, walidację plików i żądań, typy domenowe, routing oraz filtry bezpieczeństwa.

Równa liczba uruchomień nie oznacza identycznego pokrycia kodu ani identycznych testów integracyjnych. Testy Spring Boot oparte na kontekście Spring, MockMvc i repozytoriach JPA nie mają bezpośredniego odpowiednika w Servlet API/JDBC; są zastępowane testami właściwymi dla tej architektury.
