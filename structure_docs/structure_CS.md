# Přehled architektury: Skenování Figur

Vítejte v průvodci architektury aplikace **Skenování Figur** (Figure Scanner)!

---

## 1. Obecný popis
Aplikace podporuje 5 jazyků rozhraní (angličtinu, češtinu, polštinu, ukrajinštinu, ruštinu). Umožňuje kreslení tvarů na mřížce, zpracování fotografií z fotoaparátu, animovaný výpočet obsahu a rozpoznávání tvarů pomocí Gemini AI.

---

## 2. Hlavní třídy
- `SplashActivity`: Úvodní obrazovka (4 sekundy).
- `LanguageActivity`: Výběr jazyka rozhraní (6 sekund).
- `MainActivity`: Hlavní řídicí centrum.
- `DrawingView`: Plátno s mřížkou a animací.
- `ImageProcessor`: Zpracování fotografií.
- `GeminiService`: Připojení k Gemini AI.
- `LocaleHelper`: Správa jazyků.
