# CarDash - Future Development & Enhancement Roadmap

Recommended implementation plan and architectural roadmap for future modifications, additions, reworks, improvements, and removals in the **CarDash** application.

## 1. Features to Add (Nowe funkcjonalności)
- **Logowanie danych (Data Logging / CSV Export)**:
  - Zapisywanie sesji telemetrycznych (RPM, prędkość, temperatury, czasy okrążeń) do pliku CSV lub bazy lokalnej (Room) w celu późniejszej analizy na wykresach.
- **Wykresy w czasie rzeczywistym (Real-time Charts)**:
  - Dodanie interaktywnych wykresów (np. z użyciem biblioteki MPAndroidChart lub Jetpack Compose Canvas) dla temperatury płynu, doładowania i AFR.
- **Wskaźnik biegów (Gear Indicator & Shift Light)**:
  - Algorytm obliczający aktualny bieg na podstawie stosunku RPM do prędkości oraz stroboskopowy Shift Light (wizualne miganie ekranu przy obrotach bliskich odcięcia).
- **Diagnostyka OBD-II / DTC Scanner**:
  - Ekran odczytu i kasowania błędów silnika (DTC - Diagnostic Trouble Codes) bezpośrednio z ECU przez CAN/OBD.

## 2. Reworks & Improvements (Przeróbki i ulepszenia)
- **Architektura MVVM / Clean Architecture**:
  - Wydzielenie logiki biznesowej, parsowania JSON i komunikacji USB do osobnych `ViewModel` oraz `Repository`, aby odciążyć `MainActivity`.
- **Dynamiczny układ pulpitów (Customizable Dashboards)**:
  - Umożliwienie użytkownikowi przeciągania, ukrywania lub zmiany rozmiarów kafelków sensorów (drag-and-drop / edycja layoutu).
- **Wsparcie dla motywów dziennych i nocnych (Day/Night Theme Auto Switch)**:
  - Automatyczne przełączanie jasnego i ciemnego motywu na podstawie czujnika światła lub zmierzchu (headlights status z CAN).

## 3. Removals / Cleanups (Do usunięcia i oczyszczenia)
- **Usunięcie mockowanych danych zastępczych**:
  - Zastąpienie domyślnych wartości testowych (`"--"` lub symulowanych) w pełni asynchronicznym statusem oczekiwania na strumień z bramki USB.
- **Optymalizacja bufora szeregowego**:
  - Usunięcie potencjalnych wycieków pamięci w `StringBuilder` i zastąpienie wydajniejszym buforowaniem ramek CAN.

## 4. Hardware & Performance (Wydajność i optymalizacja sprzętowa)
- **Hardware Acceleration w Compose**:
  - Optymalizacja odświeżania UI dla klatek CAN (50+ Hz) przy użyciu `derivedStateOf`, aby uniknąć zbędnych rekompozycji.
- **Watchdog USB**:
  - Automatyczny mechanizm rekonnektu USB w przypadku chwilowego odłączenia kabla OTG od mikrokontrolera.
