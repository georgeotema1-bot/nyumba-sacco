# Nyumba Sacco - Loan Calculator - Native Java - Step 1

First screen, edge-to-edge, native Java + XML.

## What is in Step 1
- MainActivity.java - edge-to-edge + loan logic
- activity_main.xml - header, Loan Type grid, status pill, Amount + Months, Calculate, FAB, wave footer
- Logo cropped from your screenshot -> app/src/main/res/drawable/logo_nyumba.png
- Wave footer vector drawable
- GitHub Actions workflow to build APK

## Edge to Edge - How it works
1. `EdgeToEdge.enable(this)` in MainActivity
2. `WindowCompat.setDecorFitsSystemWindows(getWindow(), false)`
3. Status + Navigation bar = TRANSPARENT
4. `ViewCompat.setOnApplyWindowInsetsListener` adds status bar height to top padding, and nav bar height to bottom wave.
   Background goes under bars, content does NOT get hidden.

## Build
### Option A - Android Studio
Open this folder in Android Studio -> Run

### Option B - Phone only - GitHub
1. Create new GitHub repo `nyumba-sacco`
2. Upload all files in this folder
3. Go to Actions -> Build APK -> Run
4. Download APK from Artifacts

## Next - Step 2
- Settings screen (rates per loan type, limits, max months)
- Calculation with real interest + reducing balance
- History / Share result
