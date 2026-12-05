# 📱 Dokumentacja aplikacji Android: Skaner Figur

---

## 🧾 Informacje ogólne
- **Nazwa projektu:** Skaner Figur (Figure Scanner)
- **Autor(zy):** Zeev Fraiman i uczniowie szkół średnich
- **Data:** Luty 2025
- **Język programowania:** Java
- **Środowisko programistyczne:** Android Studio
- **Wersja Androida:** `minSdk = 28` / `targetSdk = 37`

---

## 🎯 Cel projektu
- Łączy naukę geometrii z programowaniem urządzeń mobilnych i sztuczną inteligencją.
- **Obsługiwane języki:** angielski, polski, ukraiński, czeski, rosyjski (z 6-sekundowym odliczaniem na ekranie wyboru).

---

## 📌 Główne komponenty
1. `SplashActivity`: Ekran powitalny (4 sekundy).
2. `LanguageActivity`: Wybór języka interfejsu (6 sekund).
3. `MainActivity`: Główny kontroler aplikacji.
4. `DrawingView`: Interaktywne płótno z siatką 20 linii.
5. `ImageProcessor`: Adaptacyjna obróbka zdjęć.
6. `GeminiService`: Łączność z Gemini AI REST API.
7. `LocaleHelper`: Zarządzanie językami w aplikacji.
