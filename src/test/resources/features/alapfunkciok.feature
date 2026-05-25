Feature: Demoblaze Alapfunkciók
  Az oldal alapvető működésének ellenőrzése (Navigáció, Kapcsolat, Kosár ürítése)

  Background:
    Given Az "https://www.demoblaze.com" oldalon vagyok

  Scenario: Kapcsolati űrlap kitöltése
    When Rákattintok a "Contact" menüpontra
    And Kitöltöm az emailt: "test@example.com", a nevet: "Teszt Elek" és az üzenetet: "Hello!"
    And Rákattintok a "Send message" gombra
    Then Megjelenik egy visszaigazoló felugró ablak "Thanks for the message!!" üzenettel

  Scenario: Videó lejátszó ellenőrzése
    When Rákattintok az "About us" menüpontra
    Then Egy modális ablaknak kell megjelennie egy videó lejátszóval
    And Bezárom a modális ablakot

  Scenario: Termék kosárba helyezése vendégként
    When Kiválasztom a "Samsung galaxy s6" terméket
    And Rákattintok a "Add to cart" gombra
    Then Elfogadom a "Product added" visszaigazoló üzenetet
    And A "Cart" oldalon látnom kell a "Samsung galaxy s6" terméket

  Scenario: Termék eltávolítása a kosárból
    Given Van egy termék a kosaramban
    When A "Cart" oldalon rákattintok a "Delete" gombra
    Then A terméknek el kell tűnnie a listából

  Scenario: Sikeres vásárlás folyamata (E2E)
    Given Van egy termék a kosaramban
    And A "Cart" oldalon vagyok
    When Rákattintok a "Place Order" gombra
    And Kitöltöm a rendelési adatokat (Név: "Teszt", Kártya: "1234", Hónap: "12", Év: "2025")
    And Rákattintok a "Purchase" gombra
    Then Megjelenik a "Thank you for your purchase!" üzenet