# TP1 - Tests Unitaires : Couverture du Code

## Structure du projet
```
TP1/
├── LineCoverageTest/
│   └── LineCoverageTest.java
├── BranchCoverageTest/
│   └── BranchCoverageTest.java
└── ConditionCoverageTest/
    └── ConditionCoverageTest.java
```

## Résultats de couverture

| Classe | Lignes | Branches | Statut |
|---|---|---|---|
| BinarySearch | 100% | 100% | ✅ Pas de bug |
| FizzBuzz | 100% | 100% | ✅ Pas de bug |
| QuadraticEquation | 100% | 100% | ✅ Pas de bug |
| Palindrome | 81% | 83% | ⚠️ Bug détecté |
| RomanNumeral | 70% | 75% | ⚠️ Bug détecté |
| Anagram | 71% | 58% | ⚠️ Bug détecté |

## Bugs détectés

### Exercice 1 — Palindrome.java
- **Erreur :** `j++; i--` sont inversés
- **Correction :** remplacer par `i++; j--`
- **Fichier corrigé :** Exo1Correction.java

### Exercice 2 — Anagram.java
- **Erreur :** `i <= s1.length()` au lieu de `i < s1.length()`
- **Correction :** remplacer `<=` par `<`
- **Fichier corrigé :** Exo2Correction.java

### Exercice 5 — RomanNumeral.java
- **Erreur :** `i <= symbols.length` au lieu de `i < symbols.length`
- **Correction :** remplacer `<=` par `<`
- **Fichier corrigé :** Exo5Correction.java

## Critères équivalents

Pour certains exercices, Branch Coverage = Condition Coverage
car les conditions sont simples (une seule expression atomique) :

- Exercice 4 — QuadraticEquation
- Exercice 6 — FizzBuzz