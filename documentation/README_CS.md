# 📱 Dokumentace Android aplikace: Skenování Figur

---

## 🧾 Obecné informace
- **Název projektu:** Skenování Figur (Figure Scanner)
- **Autor(i):** Zeev Fraiman a studenti středních škol
- **Datum:** Únor 2025
- **Programovací jazyk:** Java
- **Vývojové prostředí:** Android Studio
- **Verze Androidu:** `minSdk = 28` / `targetSdk = 37`

---

## 🎯 Cíl projektu
- Propojuje výuku geometrie s vývojem mobilních aplikací a umělou inteligencí.
- **Podporované jazyky:** angličtina, čeština, polština, ukrajinština, ruština (s 6sekundovým odpočtem při výběru).

---

## 📌 Hlavní komponenty
1. `SplashActivity`: Úvodní obrazovka (4 sekundy).
2. `LanguageActivity`: Výběr jazyka rozhraní (6 sekund).
3. `MainActivity`: Hlavní řídicí centrum.
4. `DrawingView`: Interaktivní plátno s mřížkou 20 linií.
5. `ImageProcessor`: Adaptivní zpracování fotografií.
6. `GeminiService`: Připojení k Gemini AI REST API.
7. `LocaleHelper`: Správa jazyků v aplikaci.
