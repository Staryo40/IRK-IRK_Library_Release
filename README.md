# IRK Library: Android App for all IRK Laboratory needs

<p align="center">
  <a href="https://kotlinlang.org/">
    <img src="https://img.shields.io/badge/Kotlin-1.9.10-blue.svg" alt="Kotlin Version" />
  </a>
  <a href="https://gradle.org/">
    <img src="https://img.shields.io/badge/Gradle-8.3-green.svg" alt="Gradle Version" />
  </a>
  <a href="https://developer.android.com/studio">
    <img src="https://img.shields.io/badge/Android_Studio-2023.1.1-brightgreen.svg" alt="Android Studio Version" />
  </a>
  <a href="https://opensource.org/licenses/MIT">
    <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License" />
  </a>
</p>

<p align="center">
    <img src="public/images/IRKLibraryLogoRectangle.png" alt="Application Logo" width="500"/>
</p>

This application is my first fully built Android app. The app's purpose is to be a toolkit that would help people go through IRK (Ilmu dan Rekayasa Komputer) Laboratory subjects like discrete math and linear algebra by providing tools that could solve certain Computer Scince problems. Most prominently in this app are Matrix operations such as inverse, determinant, Gauss-Jordan elimination, and Cramer's rule. There are also tools for discrete math like RSA Algorithm encrption, Caesar cipher encryption, and also Huffman encoding. Do keep in mind that this app is mostly for educational purposes and some features are not how they are supposed to be in real life, for example the RSA uses relatively small number. This is all to make learning easier and make comprehension of the subject as priority over utility.

<p align="center">
    <img src="public/App.gif" alt="Application interface" width="400"/>
</p>

---

## Table of Contents

- [Technology](#technology)
- [Features](#features)
- [Archtecture](#architecture)
- [Running the Program](#running-the-program)
- [Creator](#creator)

---

## Technology

Language: Kotlin (JVM target 11)

Android SDK:

    Compile SDK: 35

    Min SDK: 26

    Target SDK: 35

Build System: Gradle (with Kotlin DSL)

Java Compatibility: Java 11 (source & target compatibility)

Android Features:

    View Binding enabled

    Jetpack Compose enabled

Testing: AndroidX Test Runner (androidx.test.runner.AndroidJUnitRunner)

---

## Features

1. Reference Searching

<p align="center">
    <img src="screenshots/reference_search0.png" alt="reference_search0" width="300"/>
    <img src="screenshots/reference_search1.png" alt="reference_search1" width="300"/>
    <img src="screenshots/reference_search2.png" alt="reference_search2" width="300"/>
</p>

This feature aims to help students search for materials from Dr. Rinaldi Munir's free online resources. The searching for this uses Boyer Moore that is not case sensitive. The references on the app are the latest two years. This is to prevent missing content like the ones in the image above.

2. Matrix Determinant

<p align="center">
    <img src="screenshots/determinant_bruteforce.png" alt="determinant_bruteforce" width="300"/>
    <img src="screenshots/determinant_bruteforce.png" alt="determinant_bruteforce" width="300"/>
</p>

Find the determinant of square matrices of size 2-6. The bruteforce method uses simple cofactor expansion, while the divide and conquer approach uses Schur's complement.

3. Matrix Inverse

<p align="center">
    <img src="screenshots/matrix_inverse.png" alt="determinant_bruteforce" width="300"/>
</p>

Find the inverse of a square matrix of size 2-6 while also showing the steps to get that inverse using augmented identity matrix with Gauss-Jordan elimination

4. Matrix Gauss Jordan Elimination
<p align="center">
    <img src="screenshots/matrix_gauss_jordan.png" alt="matrix_gauss_jordan" width="300"/>
</p>

Find the gauss jordan elimination of a matrix while also giving the result of the system of linear equation. As a bonus also gives the steps of the Gauss-Jordan elimination process

5. Matrix Cramer's Rule
<p align="center">
    <img src="screenshots/cramer_bruteforce.png" alt="matrix_gauss_jordan" width="300"/>
    <img src="screenshots/cramer_dnc.png" alt="matrix_gauss_jordan" width="300"/>
    <img src="screenshots/cramer_result.png" alt="matrix_gauss_jordan" width="300"/>
</p>

Find the value of the system of linear equation using Cramer's rule.

6. Caesar Cipher encryption
<p align="center">
    <img src="screenshots/caesar_encrypt.png" alt="matrix_gauss_jordan" width="300"/>
    <img src="screenshots/caesar_decrypt.png" alt="matrix_gauss_jordan" width="300"/>
</p>

Encrypt and decrypt using Caesar cipher with an "only alphabet" switch

7. RSA Algorithm encryption
<p align="center">
    <img src="screenshots/rsa_encrypt_prime0.png" alt="rsa_encrypt_prime0" width="300"/>
    <img src="screenshots/rsa_encrypt_prime1.png" alt="rsa_encrypt_prime1" width="300"/>
</p>

<p align="center">
    <img src="screenshots/rsa_encrypt_public.png" alt="rsa_encrypt_public" width="300"/>
    <img src="screenshots/rsa_decrypt.png" alt="rsa_decrypt" width="300"/>
</p>

Encrypt and decrypt using RSA with auto generated prime if not inputted and is limited to around below 15 bits for the prime number.

7. Huffman Encoding
<p align="center">
    <img src="screenshots/huffman_main.png" alt="huffman_main" width="300"/>
    <img src="screenshots/huffman_code_table.png" alt="huffman_code_table" width="300"/>
    <img src="screenshots/huffman_freq_table.png" alt="huffman_freq_table" width="300"/>
</p>
<p align="center">
    <img src="screenshots/huffman_construction0.png" alt="huffman_construction0" width="300"/>
    <img src="screenshots/huffman_construction1.png" alt="huffman_construction1" width="300"/>
    <img src="screenshots/huffman_construction2.png" alt="huffman_construction2" width="300"/>
</p>
<p align="center">
    <img src="screenshots/huffman_encode.png" alt="huffman_encode" width="300"/>
    <img src="screenshots/huffman_decode.png" alt="huffman_decode" width="300"/>
</p>

Huffman encoding that is implemented using tree and priority queue

8. Extendable Utility Features
<p align="center">
    <img src="screenshots/utility_tab_edit0.png" alt="utility_tab_edit0" width="300"/>
    <img src="screenshots/utility_tab_edit1.png" alt="utility_tab_edit1" width="300"/>
    <img src="screenshots/utility_tab_edit2.png" alt="utility_tab_edit2" width="300"/>
</p>

Using tab layout in combination with chip group, the application is extendable for future tools

---

## Architecture

This application runs on two major directories: java.irk.staryo.irkl_repository and res.

java.irk.staryo.irkl_repository is the main logic repository, while res is filled with images and XML files that serve to be the skeleton of the application design.

in java.irk.staryo.irkl_repository, the files are separated broadly into:
1. cs: stands for Computer Science and is the algorithm that supports CS operations in the application
2. enums: enumerators used in the app
3. models: classes that serve to contain data
4. ui: view and viewmodel classes to connect backend logic with frontend view
5. utils: singleton objects that serve to package functions

```bash 
├───main
│   ├───java
│   │   └───irk
│   │       └───staryo
│   │           └───irkl_repository
│   │               ├───cs
│   │               │   ├───crypto
│   │               │   ├───huffman
│   │               │   └───matrix
│   │               ├───enums
│   │               ├───models
│   │               │   ├───crypto
│   │               │   ├───huffman
│   │               │   ├───mata_kuliah
│   │               │   └───matrix
│   │               ├───ui
│   │               │   ├───about
│   │               │   ├───common
│   │               │   ├───search
│   │               │   ├───theme
│   │               │   └───utilities
│   │               │       └───fragments
│   │               │           ├───crypto
│   │               │           │   └───variations
│   │               │           ├───huffman
│   │               │           │   └───results
│   │               │           ├───matrix
│   │               │           │   └───pages
│   │               │           └───test
│   │               └───utils
│   └───res
│       ├───color
│       ├───drawable
│       ├───layout
│       ├───menu
│       ├───raw
│       ├───values
```

---

## Running the Program

You could use the APK "app-release" in the "apk" directory and use in an android device or emulator

Should you want to build the project yourself, run the following command in root of this project:
```bash
./gradlew assembleDebug
```

---
## Creator
| **Name**   | Aryo Wisanggeni |
|------------|-----------------|
| **NIM**    | 13523100        |
| **Github** |[![GitHub](https://img.shields.io/badge/GitHub-@Staryo40-181717?style=flat&logo=github)](https://github.com/Staryo40)|