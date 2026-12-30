# Laundry Service Estimator

A simple Java Swing desktop application that estimates the total cost of a laundry order before drop-off. Built for the **DITP 3113 – Object Oriented Programming** mini project (Semester 1 2026/2027, Section S3G2).

## What You Can Do

- **Choose a Laundry Package:**
  - **Student** — RM 8.00/load (6 kg/load), **10% off** load cost
  - **Weekly Bundle** — RM 10.00/load (8 kg/load), **every 4th load is free**
  - **VIP** — RM 12.00/load (10 kg/load), **free pickup & delivery and no overweight fee**
- **Enter Load Details:** Type the total weight (kg) to auto-fill the recommended number of loads, or edit the number of loads manually.
- **Customize Services:** Pick a wash service (Wash & Fold, Delicate Wash, Heavy Bedding), optional add-ons (Fabric Softener, Stain Treatment, Steam Ironing, Scent Booster), and Standard 24h or Express Same-Day turnaround.
- **Add Pickup & Delivery:** Optionally include pickup & delivery with distance-based pricing (RM 5.00 up to 3 km, +RM 1.00/km after).
- **Apply Discounts:** Tick **Member** for a 5% discount and enter promo codes (`WASH10` for 10% off, `FIRST5` for RM 5 off).
- **View Itemized Estimate:** Click **Calculate Estimate** to see a full receipt with package perks, discounts, and 6% tax — with safe input validation plus **Clear** and **Exit** confirmation popups.

## How to Run on Your Computer

### Requirements
- **Java Development Kit (JDK)** installed (JDK 11 or newer)
- **Git** (optional, if cloning from GitHub)

### Steps
1. **Clone the repository** (or click **Code → Download ZIP** on GitHub and extract it):
   ```bash
   git clone https://github.com/Sleepzzz310/Laundry-Service-Estimator.git
   cd Laundry-Service-Estimator
   ```

2. **Compile all Java files:**
   ```bash
   javac *.java
   ```

3. **Run the application:**
   ```bash
   java LaundryEstimator
   ```

> **Using VS Code?** Open the `Laundry-Service-Estimator` folder in VS Code, open `LaundryEstimator.java`, and click **Run** (or run the `javac` and `java` commands above in the VS Code terminal).

## Team Members (S3G2)

| Member | Name | Part |
| --- | --- | --- |
| Member 1 | Muhammad Za'im Aiman bin Md Zaily (`D032510017`) | Package & Pricing System |
| Member 2 | Tai Wei Xiang (`D032510127`) | Customer & Discount System |
| Member 3 | Mariappan A/L Paramasivam (`D032510412`) | Order & Laundry Services |
| Member 4 | Wong Jia Zhi (`D032510499`) | Main GUI & System Integration |
