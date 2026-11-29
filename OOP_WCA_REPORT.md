# Heritage Bookstore — Bookshop Automation System
### Department of Computer Science and Engineering
**Course**: Object Oriented Programming (PCC-CS-503) | Academic Year: 2026-27 (Odd)  
**WCA Project Report**: Topic 9 — Bookshop Automation Software (BAS)

---

## 1. Problem Understanding (3 Marks)

### Short Description & Objectives
The **Bookshop Automation Software (BAS)** is a computer-based management solution engineered to digitalize and automate the day-to-day operations of an academic and commercial bookstore. Traditional bookshop management suffers from:
* Manual stock counting errors and stock-outs.
* Slow billing queues during peak semester textbook purchase periods.
* Inability to verify book availability in real time across genres and academic departments.
* Fragmented customer demands for unavailable titles and lost supplier tracking records.

**Core Objectives of BAS:**
1. **Centralized Real-Time Catalog**: Manage publications, ISBNs, authors, publishers, pricing, and shelf stock in an embedded SQLite database.
2. **Automated Point-of-Sale (POS) & Dynamic Discounting**: Accelerate checkout with atomic inventory decrements, itemized invoices, and category-based discounting.
3. **Automated Supply Inflow (DFD 0.5.4)**: Automatically increment bookstore inventory upon vendor delivery confirmation without manual data re-entry.
4. **Demand & Quality Feedback Management**: Record customer requests for out-of-stock titles and track customer ratings (1–5 stars) to assist store purchasing decisions.

### Key Stakeholders
* **Shop Owner (Shirshendu Podder)**: Store administrator analyzing period-based sales revenue, approving restock orders, and evaluating feedback.
* **Shopkeeper (Shougata Sikder)**: Counter cashier operating POS billing, updating inventory records, and servicing customer requests.
* **Customer (Shiladitya Saha)**: Book buyers browsing titles, checking real-time stock, managing carts, and submitting reviews.
* **Vendor / Distributor (Shivam Gupta)**: Wholesale supplier fulfilling book purchase orders and generating commercial delivery invoices.

---

## 2. Class Identification (3 Marks)

Below are the primary domain classes designed for the system, each specifying at least three data members (attributes) and three methods (behaviors):

| Class Name | Attributes (Data Members) | Methods (Behaviors) |
| :--- | :--- | :--- |
| **`Publication`** *(Abstract Base)* | `id: int`<br>`title: String`<br>`price: double`<br>`stockQuantity: int` | `getPrice(): double`<br>`setStockQuantity(qty: int): void`<br>`calculateDiscountedPrice(): double`<br>`isInStock(): boolean` |
| **`AcademicBook`** *(extends Book)* | `subjectCourseCode: String`<br>`semester: int`<br>`edition: String` | `calculateDiscountedPrice(): double`<br>`getSubjectCourseCode(): String`<br>`setSemester(sem: int): void` |
| **`FictionBook`** *(extends Book)* | `genre: String`<br>`isBestseller: boolean`<br>`awardName: String` | `calculateDiscountedPrice(): double`<br>`getGenre(): String`<br>`isBestseller(): boolean` |
| **`User`** *(Base Account)* | `username: String`<br>`password: String`<br>`fullName: String`<br>`role: String` | `getUsername(): String`<br>`authenticate(pass: String): boolean`<br>`getRoleDescription(): String` |
| **`CustomerUser`** *(extends User)* | `loyaltyPoints: int`<br>`membershipTier: String`<br>`shoppingCart: List` | `addLoyaltyPoints(pts: int): void`<br>`getMembershipTier(): String`<br>`getRoleDescription(): String` |
| **`Order`** | `orderNumber: String`<br>`totalAmount: double`<br>`paymentStatus: String`<br>`items: List<OrderItem>` | `addItem(item: OrderItem): void`<br>`calculateTotal(): double`<br>`getOrderNumber(): String`<br>`setPaymentStatus(s: String): void` |
| **`PaymentProcessor`** *(Interface)* | *N/A (Interface Contract)* | `processPayment(amt: double, ref: String): boolean`<br>`calculateProcessingFee(amt: double): double`<br>`generatePaymentReceiptSummary(amt: double): String` |

---

## 3. UML Class Diagram (4 Marks)

```mermaid
classDiagram
    class Publication {
        <<abstract>>
        -int id
        -String isbn
        -String title
        -String author
        -String publisher
        -double price
        -int stockQuantity
        +getPrice() double
        +setPrice(double) void
        +setStockQuantity(int) void
        +isInStock() boolean
        +calculateDiscountedPrice()* double
        +getItemType()* String
    }

    class Book {
        +calculateDiscountedPrice() double
        +getItemType() String
    }

    class AcademicBook {
        -String subjectCourseCode
        -int semester
        +calculateDiscountedPrice() double
        +getItemType() String
    }

    class FictionBook {
        -String genre
        -boolean isBestseller
        +calculateDiscountedPrice() double
        +getItemType() String
    }

    Publication <|-- Book : Inheritance
    Book <|-- AcademicBook : Inheritance
    Book <|-- FictionBook : Inheritance

    class User {
        -int id
        -String username
        -String password
        -String fullName
        -String role
        +getUsername() String
        +setPassword(String) void
        +getRoleDescription() String
    }

    class CustomerUser {
        -int loyaltyPoints
        -String membershipTier
        +addLoyaltyPoints(int) void
        +getRoleDescription() String
    }

    class ShopkeeperUser {
        -String posTerminalId
        +getRoleDescription() String
    }

    class ShopOwnerUser {
        -String executiveBranch
        +getRoleDescription() String
    }

    class VendorUser {
        -String distributionCompany
        -String gstin
        +getRoleDescription() String
    }

    User <|-- CustomerUser : Inheritance
    User <|-- ShopkeeperUser : Inheritance
    User <|-- ShopOwnerUser : Inheritance
    User <|-- VendorUser : Inheritance

    class PaymentProcessor {
        <<interface>>
        +processPayment(double, String)* boolean
        +calculateProcessingFee(double)* double
        +getPaymentMethodName()* String
        +generatePaymentReceiptSummary(double)* String
    }

    class CashPayment {
        -double tenderedAmount
        +processPayment(double, String) boolean
        +calculateProcessingFee(double) double
    }

    class CardPayment {
        -String maskedCardNumber
        -String cardNetwork
        +processPayment(double, String) boolean
        +calculateProcessingFee(double) double
    }

    class UpiPayment {
        -String upiVpa
        +processPayment(double, String) boolean
        +calculateProcessingFee(double) double
    }

    PaymentProcessor <|.. CashPayment : Implements
    PaymentProcessor <|.. CardPayment : Implements
    PaymentProcessor <|.. UpiPayment : Implements

    class Order {
        -String orderNumber
        -double totalAmount
        -String paymentMode
        -List items
        +addItem(OrderItem) void
    }

    class OrderItem {
        -int bookId
        -String bookTitle
        -int quantity
        -double unitPrice
        -double subtotal
    }

    Order "1" *-- "1..*" OrderItem : Composition
    CustomerUser "1" --> "0..*" Order : Places
    Order --> PaymentProcessor : Uses Polymorphically
```

---

## 4. Use of OOP Features (5 Marks)

### A. Encapsulation
* **Definition**: Bundling data attributes with their accessor and mutator methods while restricting direct external access using the `private` modifier.
* **Concrete Example in BAS**: In `Publication.java`, attributes like `price` and `stockQuantity` are strictly private. The setter enforces business validation:
  ```java
  public void setPrice(double price) {
      if (price < 0.0) {
          throw new IllegalArgumentException("Price cannot be negative: ₹" + price);
      }
      this.price = price;
  }
  public void setStockQuantity(int stockQuantity) {
      if (stockQuantity < 0) {
          throw new IllegalArgumentException("Stock quantity cannot be negative: " + stockQuantity);
      }
      this.stockQuantity = stockQuantity;
  }
  ```

### B. Inheritance
* **Definition**: Mechanism where specialized subclasses acquire properties and behaviors of a generalized superclass, promoting code reuse.
* **Concrete Example in BAS**:
  1. `Publication` is the base class. `Book` inherits from `Publication`. `AcademicBook` and `FictionBook` inherit from `Book`.
  2. `User` is the base class for `CustomerUser`, `ShopkeeperUser`, `ShopOwnerUser`, and `VendorUser`.

### C. Polymorphism
* **Definition**: Ability of an object to take many forms and execute subclass-specific implementations via a common interface or superclass reference.
* **Concrete Example 1 (Method Overriding in Pricing)**:
  ```java
  // In AcademicBook (15% student discount)
  @Override
  public double calculateDiscountedPrice() {
      return getPrice() * 0.85;
  }

  // In FictionBook (5% book club promo discount)
  @Override
  public double calculateDiscountedPrice() {
      return getPrice() * 0.95;
  }
  ```
* **Concrete Example 2 (Polymorphic Payment Processing)**:
  `PaymentProcessor` interface allows `CashPayment`, `CardPayment`, and `UpiPayment` to be called interchangeably:
  ```java
  PaymentProcessor payment = PaymentFactory.getProcessor("UPI", total, "user@upi");
  payment.processPayment(total, "REF-12345"); // Executes UPI validation at runtime
  ```

### D. Abstraction
* **Definition**: Hiding internal implementation complexities and exposing only essential functional contracts through interfaces and abstract classes.
* **Concrete Example in BAS**: `PaymentProcessor` hides the technical details of card verification, UPI protocol checks, and cash tender arithmetic behind clean method signatures:
  ```java
  public interface PaymentProcessor {
      boolean processPayment(double amount, String paymentRef);
      double calculateProcessingFee(double amount);
      String generatePaymentReceiptSummary(double amount);
  }
  ```

---

## 5. Prototype Implementation (5 Marks)

### Code Execution
The standalone prototype driver is located in:  
📁 **`src/com/bas/demo/BASPrototypeDemo.java`**

To execute the prototype demonstration:
```powershell
cd C:\Users\user\.gemini\antigravity\scratch\BookshopAutomationSystem
java -cp "build/classes;lib/*" com.bas.demo.BASPrototypeDemo
```

### Sample Program Output
```text
================================================================================
   DEPARTMENT OF COMPUTER SCIENCE & ENGINEERING            
   OBJECT ORIENTED PROGRAMMING (PCC-CS-503) — PROTOTYPE IMPLEMENTATION          
   Topic: Bookshop Automation Software (BAS)                                   
================================================================================

>>> STEP 1: OBJECT CREATION & CLASS INITIALIZATION
 • Created AcademicBook: [Academic Textbook (Course: CS-501, Sem 5)] Introduction to Algorithms
 • Created FictionBook:  [Fiction (Classic Literature ★ Bestseller)] The Great Gatsby
 • Created Customer:     Shiladitya Saha [Tier: Silver Reader, Points: 250]
 • Created Shopkeeper:   Shougata Sikder [Terminal: POS-COUNTER-01]

>>> STEP 2: POLYMORPHISM IN ACTION — DYNAMIC DISCOUNTING
 • Item: Introduction to Algorithms (CLRS 4th Ed)   | Type: Academic Textbook
   Original Price: ₹1250.00 | After Dynamic Discount: ₹1062.50 (Saved ₹187.50)
 • Item: The Great Gatsby                           | Type: Fiction
   Original Price: ₹ 350.00 | After Dynamic Discount: ₹ 332.50 (Saved ₹17.50)
 Total Original Price : ₹1600.00
 Total Payable Amount  : ₹1395.00 (Total Savings: ₹205.00)

>>> STEP 3: OBJECT INTERACTION — TRANSACTION & STOCK UPDATE
 Shopkeeper [Shougata Sikder] is processing the counter sale for Customer [Shiladitya Saha]...
 Stock before sale: Introduction to Algorithms = 15 units
 Stock before sale: The Great Gatsby = 20 units
 [STOCK UPDATED] -> Introduction to Algorithms remaining: 13 units
 [STOCK UPDATED] -> The Great Gatsby remaining: 19 units

>>> STEP 4: POLYMORPHIC PAYMENT PROCESSING VIA INTERFACE
 Selected Payment Strategy: UPI
 Payment Status          : SUCCESSFUL [APPROVED]
 Gateway Processing Fee  : ₹0.00
 Transaction Verification: Paid via UPI: VPA shiladitya@oksbi | NPCI Ref: UPI-7FA2019C

>>> STEP 5: PROTOTYPE GENERATED CUSTOMER BILL / INVOICE
================================================================================
                     HERITAGE BOOKSTORE                             
                  Bookshop Automation Software (BAS v2.0)                       
                   137, V.I.P. Road, Kolkata - 700052                           
================================================================================
 Invoice No : INV-PROTO-202611-001               Date: 2026-11-24 20:30:00      
 Customer   : Shiladitya Saha (Silver Reader)
 Cashier    : Shougata Sikder (POS-COUNTER-01)
--------------------------------------------------------------------------------
SL   ITEM DESCRIPTION                       QTY    RATE (₹)     TOTAL (₹)   
--------------------------------------------------------------------------------
1    Introduction to Algorithms (CLRS 4th)  2      1062.50      2125.00     
     [Academic Disc 15% Applied | Course: CS-501 Design & Analysis of Algorithms]
2    The Great Gatsby                       1      332.50       332.50      
     [Literary Fiction Disc 5% Applied]
--------------------------------------------------------------------------------
SUBTOTAL (After Polymorphic Discounts):            ₹     2457.50
TAX / GST (0% Books Exempt):                       ₹        0.00
PAYMENT SURCHARGE:                                 ₹        0.00
================================================================================
NET AMOUNT PAID:                                   ₹     2457.50
================================================================================
 PAYMENT MODE : Paid via UPI: VPA shiladitya@oksbi | NPCI Ref: UPI-7FA2019C
 LOYALTY PTS  : Earned 245 Points | Balance: 495
 STATUS       : TRANSACTION COMPLETED & STOCK DEDUCTED AUTOMATICALLY
================================================================================
```

---

## 6. Discussion and Advantages (5 Marks)

### Modularity, Reusability, and Maintainability
* **Modularity**: By decoupling user interface, domain models (`Publication`, `Book`, `User`), database access (`DAO`), and payment processors (`PaymentProcessor`), each package can be modified or debugged in isolation without side effects.
* **Reusability**: Core components such as `PaymentProcessor` and `DatabaseConfig` are shared seamlessly across desktop Swing frames and the embedded cloud web server.
* **Maintainability & Extensibility**: Adding a new publication type (e.g., `AudioBook` or `Magazine`) requires only extending `Publication` and overriding `calculateDiscountedPrice()`. The rest of the billing engine continues to work without modification (Open-Closed Principle).

### Advantages of OOP vs. Procedural Programming
1. **Data Security**: Procedural systems use global variables or unrestricted structures prone to accidental corruption. OOP encapsulation protects critical inventory and price variables via validated mutators.
2. **Elimination of Giant Conditional Chains**: In procedural code, calculating discounts or handling payments requires complex `switch-case` statements spread across dozens of functions. In OOP, polymorphism delegates the behavior to the concrete class (`UpiPayment`, `AcademicBook`), eliminating fragile conditional logic.
3. **Real-World Modeling**: Objects (`Book`, `Order`, `ShopkeeperUser`) mirror tangible entities, making system design intuitive and aligned with business workflows.
