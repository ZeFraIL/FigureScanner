# Przegląd architektury: Skaner Figur

Witamy w przewodniku po architekturze aplikacji **Skaner Figur** (Figure Scanner)!

---

## 1. Ogólny opis
Aplikacja wspiera 5 języków interfejsu (angielski, polski, ukraiński, czeski, rosyjski). Umożliwia rysowanie figur na siatce, obróbkę zdjęć z aparatu, animowane obliczanie pola powierzchni oraz rozpoznawanie kształtów przez Gemini AI.

---

## 2. Główne klasy
- `SplashActivity`: Ekran powitalny (4 sekundy).
- `LanguageActivity`: Wybór języka interfejsu (6 sekund).
- `MainActivity`: Główny kontroler aplikacji.
- `DrawingView`: Płótno z siatką i animacją.
- `ImageProcessor`: Obróbka zdjęć i usuwanie cieni.
- `GeminiService`: Łączność z Gemini AI.
- `LocaleHelper`: Obsługa języków i SharedPreferences.
