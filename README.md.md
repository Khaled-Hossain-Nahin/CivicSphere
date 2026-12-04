# Smart Community Problem Reporting & Management System

A Java desktop application for reporting, assigning, and tracking local community problems, built as an Object-Oriented Programming (OOP) course project. It stores its data in local files, so no database or server setup is needed.

## Overview

The Smart Community Problem Reporting & Management System is a Java-based application that lets people report problems in their local area and follow what happens to those reports. It is meant to work for cities, towns, villages, and rural areas, not just urban areas.

The system connects three groups of users: citizens who report problems, officers who work on them, and an admin who coordinates everything. The application uses a Java Swing GUI and saves its data to files on the computer, and it is built to show how OOP principles apply in a real-world style project.

## Problem Statement

In many communities, reporting a local problem is harder than it should be. A broken streetlight or a leaking water pipe might be reported by phone, in person, or through a neighbor, and there is often no clear way to know whether anyone has looked at it. Complaints get lost, are handled late, or are never followed up on.

This is especially true in smaller towns and rural areas, where formal reporting channels are limited. This project tries to address that with a simple, structured system: one place to submit a problem, assign it to the right person, and see its progress.

## Project Objectives

- Give citizens an easy way to report local problems and check their status.
- Give administrators a central place to review, organize, and assign complaints.
- Let officers see the complaints assigned to them and record what was done.
- Make the process more transparent by keeping a clear status for every complaint.
- Keep data saved between sessions without needing a database server.
- Apply core OOP concepts (encapsulation, inheritance, polymorphism, abstraction, interfaces, and exception handling) in a practical project.
- Design the system so it is not limited to urban use cases.

## Key Features

- User registration and login
- Complaint submission with category, description, and location
- Complaint status tracking for citizens
- Officer view of assigned complaints, with status updates and resolution notes
- Admin tools for managing users, complaints, and categories
- Assigning complaints to officers
- Desktop GUI built with Java Swing
- File-based storage for users, complaints, and categories (no database required)

## User Roles

| Role | What they can do |
|------|------------------|
| **Citizen** | Register and log in, submit a complaint, choose a category, add a description and location, track the status of their complaints |
| **Officer** | View complaints assigned to them, review the details, update the status, add resolution information, mark complaints as resolved |
| **Admin** | Manage citizen and officer accounts, view all complaints, assign complaints to officers, manage complaint categories, monitor the overall system |

## How the System Works

A typical complaint goes through these steps:

1. **Citizen reports a problem.** They pick a category, describe the issue, and add the location.
2. **Admin reviews the complaint.** The admin checks the details and decides who should handle it.
3. **Complaint is assigned to an officer.** The admin assigns it to a suitable officer.
4. **Officer works on it.** The officer reviews the complaint and updates its status as work progresses.
5. **Complaint is resolved.** The officer adds resolution information and marks it as resolved.
6. **Citizen tracks progress.** At any point, the citizen can log in and see the current status.

```
Citizen  →  Admin  →  Officer  →  Status updated  →  Citizen tracks progress
(report)   (review)   (assigned)    (in progress /     (view status)
                                      resolved)
```

## Problem Categories

The system starts with these categories. The admin can manage categories, so the list is not fixed.

| Category | Examples |
|----------|----------|
| Roads | Potholes, damaged or broken roads |
| Street Lighting | Broken or non-working streetlights |
| Waste Management | Uncollected garbage, illegal dumping |
| Drainage | Blocked drains, waterlogging |
| Water Supply | Pipe leaks, water supply issues |
| Electrical | Loose wires, faulty electrical equipment |
| Other | Any other local or community problem |

## Data Storage

This project does not use a database. Instead, data is kept in memory while the app runs and saved to files in a `data` folder using Java object serialization.

| File | What it stores |
|------|----------------|
| `data/users.dat` | Citizen, officer, and admin accounts (passwords are stored hashed, never as plain text) |
| `data/complaints.dat` | All complaints with their status, assigned officer, and resolution notes |
| `data/categories.dat` | The list of complaint categories |

How it works:

- **On startup**, the app loads the files into `ArrayList` collections. If the files do not exist, they are created and filled with a default admin account and the default categories.
- **During use**, all changes happen on the in-memory lists.
- **After every change** (a new complaint, a status update, an account change), the data is saved back to the files.
- **File errors** (missing or corrupted files) are handled with a custom `DataStorageException`.

The storage code is kept in its own `storage` package behind a `DataStore` interface, so the rest of the application does not depend on how data is saved.

> The `data` folder is created automatically on first run and is listed in `.gitignore`, so personal data is not pushed to GitHub. Deleting the folder resets the app to its default state.

## OOP Concepts Used

This project is designed around the main OOP concepts. The class names below show how each concept is meant to be applied and may change as development continues.

| Concept | How it is applied |
|---------|-------------------|
| **Classes and Objects** | Core entities such as `User`, `Complaint`, and `Category` are modeled as classes, and each real user or complaint is an object. |
| **Encapsulation** | Fields are kept `private` and accessed through getters and setters, so data such as complaint status is only changed through controlled methods. |
| **Inheritance** | `Citizen`, `Officer`, and `Admin` extend a common `User` class and share fields like name, email, and password. |
| **Polymorphism** | Overridden methods (for example, a role-specific menu or dashboard method) behave differently depending on the type of user. Method overloading is used where a method needs multiple input forms. |
| **Abstraction** | `User` is an abstract class that defines what every user has and does, without being created directly. |
| **Interfaces** | Interfaces define shared behavior, for example, actions that only certain roles can perform (`ComplaintManageable`, `ComplaintHandler`) and a `DataStore` interface for saving and loading data. |
| **Constructors** | Constructors initialize objects with valid starting data, such as a new complaint starting with a "Pending" status. |
| **Collections** | `ArrayList` and `HashMap` are used to hold groups of objects like complaints, users, and categories in memory. |
| **Enums** | `ComplaintStatus` and `Role` define fixed sets of values. |
| **Serialization** | Model classes implement `Serializable` so objects can be saved to and loaded from files. |
| **Exception Handling** | `try-catch` blocks and custom exceptions handle problems such as invalid login, empty input, invalid status changes, and file read/write errors. |

## Technologies Used

| Technology | Purpose |
|------------|---------|
| Java | Main programming language |
| Java Swing | Graphical user interface |
| Java I/O and Serialization | Saving and loading data from local files |
| NetBeans IDE | Development environment |
| Git & GitHub | Version control and code hosting |

No database and no external libraries are required.

## Project Structure

```
src/
├── model/        User (abstract), Citizen, Officer, Admin, Complaint, Category, ComplaintStatus, Role
├── interfaces/   ComplaintManageable, ComplaintHandler, DataStore
├── exceptions/   InvalidLoginException, EmptyInputException, DuplicateUserException,
│                 DataStorageException, InvalidStatusTransitionException
├── storage/      FileDataStore
├── service/      AuthService, ComplaintService, CategoryService
├── gui/          LoginFrame, RegisterFrame, CitizenDashboard, OfficerDashboard, AdminDashboard
├── util/         Session, Validator, PasswordUtil
└── Main.java
data/             Created automatically on first run
```

## How to Run

1. Install JDK 17 or later and NetBeans IDE.
2. Clone the repository:
   ```
   git clone <repository-url>
   ```
3. Open the project in NetBeans (**File → Open Project**).
4. Run `Main.java` (or press **F6**).
5. Log in with the default admin account, then create officer accounts and start using the system.

The `data` folder is created automatically the first time the app runs.

## Project Scope

**Included in this project:**

- Three user roles: citizen, officer, and admin
- Submitting, assigning, and tracking complaints
- Category management by the admin
- A desktop application with a Swing interface
- Local file storage that keeps data between sessions

**Not included (for now):**

- A database or any server
- Web or mobile versions
- Live map integration or GPS location
- Automatic notifications (email or SMS)

## Contributors
| Contributor Name | Student ID |
|----------|----------|
| Khaled Hossain | 252-15-026 |
| Elora Akcha | 252-15-558 |
| Soyaiba Rahman | 252-15-678 |
| Jaoyata Afnan | 252-15-529 |
| Rubayet Islam Fahim | 252-15-139 |
