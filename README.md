# POS-Merch

POS-Merch is a Java-based Point of Sale (POS) desktop application designed for managing merchandise sales. Built using Maven and structured around Object-Oriented Programming (OOP) principles, the system handles product catalogs, shopping cart management, payment processing, and transaction history tracking.

## Project Structure

```text
POS-Merch/
├── .github/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── merchpos/
│                   ├── model/
│                   │   ├── cart/
│                   │   │   ├── Cart.java
│                   │   │   └── CartItem.java
│                   │   ├── product/
│                   │   │   ├── DollKeychain.java
│                   │   │   ├── Product.java
│                   │   │   ├── ProductCatalog.java
│                   │   │   ├── StickersPack.java
│                   │   │   ├── ToteBag.java
│                   │   │   ├── TShirt.java
│                   │   │   └── Tumbler.java
│                   │   └── transaction/
│                   │       ├── Transaction.java
│                   │       ├── TransactionHistory.java
│                   │       └── TransactionService.java
│                   └── ui/
│                       ├── CartPanel.java
│                       ├── PaymentPanel.java
│                       ├── ProductPanel.java
│                       └── TransactionPanel.java
│                   └── Main.java
│   └── test/
│       └── java/
│           └── com/
│               └── merchpos/
│                   └── model/
│                       ├── cart/
│                       │   └── CartTest.java
│                       └── product/
│                           └── ProductTest.java
├── target/
├── .gitignore
├── pom.xml
└── README.md


Team Contributions and Division of Work

The development of this project is divided into modular components, where each team member is responsible for both the core logic (models/services/tests) and the corresponding User Interface (UI) panel for their assigned feature.

1. Product Module - Fitri

Core Logic (model/product): Developed the base Product class, the ProductCatalog management system, and specific merchandise subclasses (DollKeychain, StickersPack, ToteBag, TShirt, and Tumbler).

User Interface (ui/ProductPanel.java): Built the product display panel to showcase available merchandise items and allow users to select products.

Testing (test/.../product/ProductTest.java): Implemented unit tests to verify product attributes and catalog behavior.

2. Cart Module - Levi

Core Logic (model/cart): Developed Cart and CartItem to manage item additions, quantity updates, item removals, and subtotal calculations.

User Interface (ui/CartPanel.java): Built the shopping cart panel to display selected items, quantities, and real-time pricing updates.

Testing (test/.../cart/CartTest.java): Implemented unit tests to ensure accurate cart operations and total calculations.

3. Payment Module - Selvy

Core Logic & Integration: Handled payment validation, calculation of totals/change, and checkout flow integration between the cart and transaction modules.

User Interface (ui/PaymentPanel.java): Built the payment interface panel to process customer payments and finalize orders.

4. Transaction Module - Clevy

Core Logic (model/transaction): Developed Transaction, TransactionHistory, and TransactionService to record completed sales, generate transaction records, and manage historical sales data.

User Interface (ui/TransactionPanel.java): Built the transaction history panel to view and track past purchases.

Getting Started

Prerequisites

Java Development Kit (JDK) 17 or higher

Apache Maven

Running the Application

Clone the repository to your local machine.

Navigate to the project root directory where pom.xml is located.

Compile and run the application using Maven:

mvn clean compile exec:java -Dexec.mainClass="com.merchpos.Main"


To run the unit tests:

mvn test
