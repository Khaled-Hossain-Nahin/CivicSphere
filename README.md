# CivicSphere
A Smart Community Problem Reporting & Management System

## 1. Project Overview
**CivicTrack** is an offline-first Java Swing desktop application built for communities to report, assign, track, and resolve local infrastructure and civic issues. It provides three dedicated role-based experiences (**Citizen**, **Officer**, and **Admin**) backed by local Java Object Serialization.

## 2. Problem Statement
Local communities frequently struggle with fragmented reporting of broken roads, non-functional streetlights, uncollected waste, blocked drains, water leaks, and electrical hazards. Without a structured tracking workflow, citizens lack visibility into progress and administrators cannot effectively dispatch or monitor field officers.

## 3. Project Objectives
- Provide an intuitive, modern Java Swing dashboard tailored to Citizens, Officers, and Administrators.
- Enforce a transparent complaint lifecycle (`PENDING -> ASSIGNED -> IN_PROGRESS -> RESOLVED`) with a full audit timeline.
- Demonstrate core Object-Oriented Programming (OOP) principles cleanly in Java.
- Persist all application data locally using Java Object Serialization without requiring any external database or internet connection.

## 4. Technology Stack
- **Language:** Java (100% compatible with **NetBeans 8.2 / JDK 8** as well as **JDK 17+**)
- **GUI:** Java Swing + Custom Java2D rendering (zero external UI libraries)
- **Persistence:** Java Object Serialization (`data/users.dat`, `data/complaints.dat`, `data/categories.dat`)
- **Collections:** `ArrayList`, `HashMap`, `LinkedHashMap`
- **Security:** `PBKDF2WithHmacSHA256` password hashing with per-user `SecureRandom` salt

## 5. User Roles and Permissions
- **Citizen:** Register account, sign in, submit complaints under active categories, search/filter own complaints, inspect complaint details and timeline. Cannot view other citizens' complaints or change statuses.
- **Officer:** Sign in using Admin-created credentials, view assigned complaints, filter/search, move `ASSIGNED -> IN_PROGRESS`, log progress updates, resolve complaints with mandatory resolution notes, view resolved history. Cannot access unassigned complaints.
- **Admin:** Full overview dashboard with live Java2D charts and KPIs, review all complaints, assign/reassign active officers, create/edit/activate/deactivate user accounts (self-deactivation blocked), manage categories.

## 6. Complaint Workflow
1. **PENDING:** Citizen submits a complaint; unique `CMP-XXXXXXXX` ID is generated.
2. **ASSIGNED:** Admin assigns an active Officer.
3. **IN_PROGRESS:** Assigned Officer starts field work with a required progress note and may append further progress updates.
4. **RESOLVED:** Officer records mandatory resolution notes and marks the complaint resolved (locked from further status edits).

## 7. OOP Concepts Demonstrated
- **Abstraction:** Abstract `User` base class; `DataStore`, `ComplaintManageable`, and `ComplaintHandler` interfaces.
- **Inheritance:** `Citizen`, `Officer`, and `Admin` extend `User`.
- **Encapsulation:** Private fields across all models; controlled status transitions inside `Complaint`; unmodifiable history list.
- **Polymorphism:** Overridden `getRole()`, `getDashboardTitle()`, and `getRoleDescription()` on `User` subclasses; overloaded `ComplaintService.filterComplaints(...)` methods.
- **Exception Handling:** Custom exceptions (`InvalidLoginException`, `EmptyInputException`, `DuplicateUserException`, `DataStorageException`, `InvalidStatusTransitionException`, `UnauthorizedActionException`).

## 8. Initial Admin Login Credentials
Created automatically on first startup:
- **Email:** `admin@community.local`
- **Password:** `Admin@123`
- On first login, CivicTrack requires changing this default password before opening the Admin Control Panel.


