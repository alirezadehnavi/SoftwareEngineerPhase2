# Online Shop

A terminal online shop written in Java for the course *Software Design Principles*
(Amirkabir University of Technology, Fall 1405, Dr. Hanieh Fallah).

Customers can browse and search products, use a shopping cart, place orders, pay
them and write reviews. The admin manages categories, products, stock and order
statuses. Data is kept in memory, so it is lost when the program closes.

## Team

| Name            | Student ID |
|-----------------|------------|
| Kiana Ershadi   | 40113404   |
| Alireza Dehnavi | 40113412   |

## Project structure

```
online-shop/
├── pom.xml
└── src/main/java/org/example/
    ├── Main.java      creates all objects and starts the program
    ├── cli/           menus and console input and output
    ├── service/       use cases: users, login, products, cart, orders, payment, reviews
    ├── repository/    Repository<T> interface and its in-memory implementation
    └── model/         entities, value objects and enums
diagrams/              UML diagrams
```

Each layer only calls the layer below it: `cli` → `service` → `repository` and `model`.

## Design notes (SOLID)

- **S:** each class has one job. For example `SessionService` keeps the logged in user,
  `PasswordResetService` handles reset codes and `ProductCatalogService` only lists,
  searches, filters and sorts products.
- **O:** sort rules are kept in `SortOption` and allowed status changes in `OrderStatus`,
  so a new option or status does not change the services. A new payment gateway or a
  new kind of storage only needs a new class.
- **L:** `InMemoryRepository`, `FakePaymentGateway`, `Sha256PasswordEncoder` and
  `SessionService` follow the contracts of the interfaces they implement.
- **I:** interfaces are small. Menus use `CurrentUserProvider` (two methods) instead of
  the whole session.
- **D:** services depend on `Repository<T>`, `PaymentGateway` and `PasswordEncoder`.
  The real classes are chosen in `Main` and passed in through constructors.

## How to run

Requirements: JDK 17 or newer.

**IntelliJ IDEA:** open the `online-shop` folder and run `org.example.Main`.

**Maven** (inside `online-shop`):

```
mvn compile exec:java
```

**Without Maven** (inside `online-shop`):

```
# Windows PowerShell
javac -d out (Get-ChildItem -Recurse -Filter *.java src\main\java).FullName
java -cp out org.example.Main

# Linux / macOS
javac -d out $(find src/main/java -name "*.java")
java -cp out org.example.Main
```

## Sample data

| Role     | Login                             | Password   |
|----------|-----------------------------------|------------|
| Admin    | `admin@shop.com`                  | `admin123` |
| Customer | `sara@gmail.com` or `09121112233` | `sara1234` |

Any 16-digit card number can be used for payment. Cards that start with `0000` are
declined, so a failed payment can be tried too. Product `P4` has no stock on purpose.
