Feature: Demoblaze Adatvezérelt Tesztek

  Background:
    Given Az "https://www.demoblaze.com" oldalon vagyok

  Scenario Outline: Kategória váltás ellenőrzése
    When A kategóriák közül kiválasztom a "<kategoria>" opciót
    Then Csak "<elso_termek>" típusú termékeknek kell megjelenniük

    Examples:
      | kategoria | elso_termek       |
      | Phones    | Samsung galaxy s6 |
      | Laptops   | Sony vaio i5      |
      | Monitors  | Apple monitor 24  |

  Scenario Outline: Bejelentkezési folyamat validációja
    When Rákattintok a "Log in" menüpontra
    And Megadom a felhasználónevet: "<user>" és a jelszót: "<pass>"
    And A "Log in" gombra kattintok
    Then A hibaüzenetnek "<uzenet>" szöveget kell tartalmaznia

    Examples:
      | user          | pass     | uzenet                          |
      | nemletezo     | 12345    | User does not exist.            |
      | valid_user    | rosszpw  | Wrong password.                 |
      |               |          | Please fill out Username and Password. |

  Scenario Outline: Regisztrációs hibaellenőrzés
    When Rákattintok a "Sign up" menüpontra
    And Megadom a regisztrációs nevet: "<user>" és jelszót: "titok123"
    And A "Sign up" gombra kattintok
    Then Megjelenik a hiba: "<hiba>"

    Examples:
      | user          | hiba                    |
      | admin         | This user already exist.|
      |               | Please fill out Username and Password. |

  Scenario Outline: Termék árának ellenőrzése a listában
    When A főoldalon megkeresem a "<termek>" nevű elemet
    Then Az árának "<ar>" értékűnek kell lennie

    Examples:
      | termek            | ar    |
      | Nokia lumia 1520  | $820  |
      | Nexus 6           | $650  |
      | Iphone 6 32gb     | $790  |

  Scenario Outline: Több termék kosárba tétele egymás után
    When Kiválasztom a "<termek>" terméket és a kosárba teszem
    And Visszatérek a főoldalra
    Then A kosár összértékének tartalmaznia kell a "<termek>" árát

    Examples:
      | termek            |
      | HTC One M9        |
      | Sony vaio i7      |
      | ASUS Full HD      |