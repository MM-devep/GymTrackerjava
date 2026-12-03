# GymTracker – Gym Membership System

A Java console application for managing gym memberships across multiple branches. Staff can register members, track visits, compare plans, run promotional offers and save branch data to files. Built as a university Object-Oriented Programming project.

## Features
- **Branch management:** create up to 3 branches, view them and switch between them
- **Member registration:** choose a plan (Basic, Standard, Premium), a duration (1–12 months) and optional add-ons
- **Automatic pricing:** calculates add-ons, subtotal, 10% GST and total cost
- **Promotional offers:** randomly applies one of three promotions at registration
- **Visit tracking:** records gym visits for members
- **Plan comparison:** compares the total cost of two plans over a chosen duration
- **Modify / cancel:** edit or undo the last registration, with branch stats updated automatically
- **Branch statistics:** total members, revenue, visits, average registration value, and breakdowns by plan, duration and add-ons
- **Save & load:** stores branch data and members in text files and restores them later
- **Input validation:** handles invalid numbers, empty names, wrong plan names and duplicate IDs (generates a new random ID)

## Membership plans
| Plan | Monthly price | Includes |
|------|---------------|----------|
| Basic | $29.99 | Gym floor access only |
| Standard | $49.99 | Gym floor + group classes |
| Premium | $79.99 | Gym floor + classes + pool + sauna |

**Add-ons:** Personal trainer – $25.00 per session/month (1–4 sessions) · Locker rental – $10.00/month

Plans are loaded from `plans.txt`. If the file is missing or invalid, the app falls back to the default plans.

## Promotions
| Offer | Rule |
|-------|------|
| First Month Free | Removes one month of the plan price (needs 2+ months) |
| 20% Off Total | Takes 20% off the subtotal |
| Free Locker for 3 Months | Waives locker cost for up to 3 months (needs a locker) |

## Project structure
```
GymSystemUI.java   – Menu, user input and validation
GymBranch.java     – Branch data, member array, statistics, save/load
Member.java        – Member details and cost calculation
plans.txt          – Membership plan prices and features
```

## OOP concepts used
- **Encapsulation:** private fields with getters/setters
- **Classes and objects:** each branch and member is its own object
- **Separation of concerns:** UI, branch logic and member data live in separate classes
- **Constants:** fixed prices and GST rate stored as `static final`

## How to run
Requires Java (JDK 8 or later).
```
javac *.java
java GymSystemUI
```

## Example menu
```
--- Gym Systems Menu ---
1. Manage Branches
2. View Membership Plans
3. Register Member
4. Record a Gym Visit
5. View Member Summary
6. Compare Plans
7. Simulate Promotional Offers
8. Modify Last Registration
9. Cancel Last Registration
10. View All Registered Members
11. Save Branch Data
12. Load Branch Data
13. Exit
```

## Author
Developed by **Ryan Lim** – built the core data classes (`Member`, `GymBranch`), cost calculation, and save/load features, with a teammate contributing to the UI.
