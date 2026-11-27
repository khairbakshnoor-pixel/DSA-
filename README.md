<div align="center">

# ☕ Java DSA Practice Lab

**A hands-on collection of Java exercises for learning data structures and algorithms.**

![Language: Java](https://img.shields.io/badge/language-Java-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![Focus: DSA](https://img.shields.io/badge/focus-Data%20Structures%20%26%20Algorithms-6C5CE7?style=for-the-badge)
![Status: Learning](https://img.shields.io/badge/status-learning-168AAD?style=for-the-badge)

</div>

This repository brings together small, runnable examples and works in progress covering arrays, searching, sorting, linked lists, queues, stacks, and a menu-driven Hospital Management System. Each folder is a separate practice area; the code uses Java's default package and is not designed to compile as one project.

## Contents

- [What's inside](#whats-inside)
- [Run a program](#run-a-program)
- [Hospital system: DSA in action](#hospital-system-dsa-in-action)
- [Repository map](#repository-map)
- [File guide](#file-guide)
- [Workspace notes](#workspace-notes)

## What's inside

| Area | Practice topics |
| --- | --- |
| Arrays | Fixed-capacity array operations and binary search |
| Sorting | Merge sort, bubble sort, and selection sort exercises |
| Linked lists | Singly, doubly, and circular linked-list basics |
| Queues | Linear and circular array queues |
| Stacks | Array-backed push, pop, peek, and display operations |
| Hospital system | Patient records, waiting queue, admissions, undo, search, and sorting |

## Run a program

Install a JDK, open a terminal in the repository, then compile and run one example at a time.

### Hospital Management System

Requires **Java 14 or newer** because the menu uses switch rules.

```powershell
cd Hospital_Management_System
javac Main.java
java Main
```

The console menu lets you register patients, admit the next person in the waiting queue, view patients and doctors, search and sort records, discharge a patient, and undo the most recent admission or discharge.

### Array demonstration

```powershell
cd Arrays
javac Array.java MyArray.java
java Array
```

### Stack demonstration

```powershell
cd Stack_practice
javac stack.java mainofstack.java
java mainofstack
```

## Hospital system: DSA in action

The Hospital Management System combines several course concepts in one console application:

| Feature | Structure or algorithm | Typical cost |
| --- | --- | --- |
| Store patient records | Fixed-size array | Append: O(1) |
| Keep waiting patients in order | Circular queue | Enqueue/dequeue: O(1) |
| Track admitted patients | Singly linked list | Append/remove: O(n) |
| Undo admissions and discharges | Array-backed stack | Push/pop: O(1) |
| Search by name | Linear search | O(n) |
| Search by patient ID | Binary search after sorting by ID | O(log n) search; selection-sort preparation: O(n²) |
| Order records | Bubble sort and selection sort | O(n²) |

The sample keeps records in memory while the program runs; it does not use a database or save patient data to disk.

## Repository map

```text
DSA-/
├── Arrays/
│   ├── Array.java
│   ├── MyArray.java
│   └── search.java
├── Hospital_Management_System/
│   ├── Hospital Management System Lab Report.docx
│   └── Main.java
├── LINK LISTS/
│   ├── CLL.java
│   ├── DLL.java
│   ├── Linkedlistmain.java
│   ├── Linkedlists.java
│   ├── LL.java
│   └── SingleLL.java
├── Queue/
│   ├── CircularQueue.java
│   ├── CircularQueue1.java
│   ├── LinearQueue.java
│   ├── Queuemain.java
│   ├── Queuemain1.java
│   └── SimpleQueue.java
├── Sorting/
│   └── sorting.java
├── Stack_practice/
│   ├── mainofstack.java
│   ├── MyStack.java
│   ├── stack.java
│   └── stack1.java
└── README.md
```

## File guide

### Arrays

| File | What it covers |
| --- | --- |
| [`Array.java`](Arrays/Array.java) | Small driver program demonstrating the custom array. |
| [`MyArray.java`](Arrays/MyArray.java) | Fixed-capacity integer array with insertion, deletion, indexed access, update, display, and linear search. |
| [`search.java`](Arrays/search.java) | Iterative and recursive binary-search implementations; the input array must be sorted. |

### Hospital Management System

| File | What it covers |
| --- | --- |
| [`Main.java`](Hospital_Management_System/Main.java) | Complete menu-driven example combining patient records, queues, a linked list, a stack, searching, and sorting. |
| [`Hospital Management System Lab Report.docx`](<Hospital_Management_System/Hospital Management System Lab Report.docx>) | Supporting project lab report. |

### Linked lists

| File | What it covers |
| --- | --- |
| [`CLL.java`](<LINK LISTS/CLL.java>) | Circular singly linked-list insertion at the head and node counting. |
| [`DLL.java`](<LINK LISTS/DLL.java>) | Doubly linked-list insertion and forward/backward traversal practice. |
| [`Linkedlistmain.java`](<LINK LISTS/Linkedlistmain.java>) | Driver for `SingleLL`, including insertion and reversal. |
| [`Linkedlists.java`](<LINK LISTS/Linkedlists.java>) | Driver that exercises the `LL`, `DLL`, and `CLL` examples. |
| [`LL.java`](<LINK LISTS/LL.java>) | In-progress singly linked-list implementation. |
| [`SingleLL.java`](<LINK LISTS/SingleLL.java>) | Singly linked list with insertion, deletion, search, display, and reversal operations. |

### Queues

| File | What it covers |
| --- | --- |
| [`CircularQueue.java`](Queue/CircularQueue.java) | Circular array-queue implementation draft. |
| [`CircularQueue1.java`](Queue/CircularQueue1.java) | Second circular queue implementation draft. |
| [`LinearQueue.java`](Queue/LinearQueue.java) | Fixed-size linear array queue with enqueue, dequeue, peek, and display. |
| [`Queuemain.java`](Queue/Queuemain.java) | Driver for the linear and circular queue examples. |
| [`Queuemain1.java`](Queue/Queuemain1.java) | Additional queue driver draft. |
| [`SimpleQueue.java`](Queue/SimpleQueue.java) | Fixed-size array queue with enqueue, dequeue, peek, and display. |

### Sorting

| File | What it covers |
| --- | --- |
| [`sorting.java`](Sorting/sorting.java) | Merge-sort implementation plus bubble-sort and selection-sort exercises. |

### Stacks

| File | What it covers |
| --- | --- |
| [`mainofstack.java`](Stack_practice/mainofstack.java) | Driver for `stack`. |
| [`MyStack.java`](Stack_practice/MyStack.java) | Driver for `stack1`. |
| [`stack.java`](Stack_practice/stack.java) | Array-backed integer stack with push, pop, peek, size, and display. |
| [`stack1.java`](Stack_practice/stack1.java) | Second array-backed stack implementation. |

## Workspace notes

- These are independent learning exercises, not a single buildable Java application. Compile only the source files needed for one example at a time.
- Some older drafts still need cleanup: the queue folder has duplicate `Queuemain` class names, mismatched circular-queue constructor names, and a driver that references `SimpleQueue1` although the implementation is named `SimpleQueue`.
- `LINK LISTS/LL.java` is incomplete. `Sorting/sorting.java` declares public `Main` under a different filename, and its demo calls merge sort with reversed bounds.
- The Hospital Management System can be compiled by itself using the command above.

---

<div align="center">

**Learn it · Build it · Improve it**

</div>
