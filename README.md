# Supermarket Management System

A CSE 215 Java Swing desktop project demonstrating object-oriented programming and file handling. Reconstructed from the supplied project archive; original readable model classes credited to Group1.

## Features
- Administrator and seller login with role checks.
- Product and seller CRUD, searchable product table, stock validation.
- Billing, decimal price calculation, checkout and receipt printing.
- Local text-file persistence and salted PBKDF2 password hashing.

## Requirements and running
JDK 17 or 21 recommended; no external libraries or database required. A graphical desktop is needed. Open the repository as an Ant Java project in NetBeans and run `supermarket.Start`, or run from the project root:

```sh
javac -encoding UTF-8 -d build/classes src/supermarket/*.java
java -cp build/classes supermarket.Start
```

On first launch create an administrator password (at least eight characters). The administrator ID is `admin`. Log in as Admin, add products and seller accounts, log out, then log in as Seller using the created credentials. Select a product and quantity, add to bill, checkout to deduct inventory, then optionally print the receipt. Clearing an unpaid bill does not deduct stock.

## Structure
- `Start`, `Login`, `Admin`, `Selling`: application entry point and Swing screens.
- `Supermarket`: common interface; `ProductManager`, `SellerManager`: original encapsulated model classes.
- `Store`: validation, authentication, file persistence and checkout.
- `UI`: shared Swing helpers.
- `test/supermarket/StoreTest.java`: dependency-free regression test.

## Tests
```sh
javac -encoding UTF-8 -d build/classes src/supermarket/*.java test/supermarket/*.java
java -cp build/classes supermarket.StoreTest
```

## Data and limitations
Runtime data is generated in `data/` and excluded from Git. The original duplicate product records and plaintext seller credentials are intentionally not imported. Create fresh records. This is a single-process classroom application, not a production POS: no multi-process file locking, persistent sales history, or administrator password recovery. GUI and printer behavior require manual desktop testing. The original four unreadable Java sources and unreadable Start form were replaced; remaining GUI forms served as a feature reference, not editable NetBeans designer files. The interface is built programmatically.
