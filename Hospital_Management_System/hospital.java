
//  DATA STRUCTURES AND ALGORITHMS USED, AND WHY
//  --------------------------------------------
//   1. Array              -> doctors (small fixed list) and patient records
//   2. Circular Queue     -> waiting patients (first come, first served = FIFO)
//   3. Singly Linked List -> admitted patients (easy removal from the middle)
//   4. Stack              -> undo history (last action undone first = LIFO)
//   5. Linear Search      -> find patients by name (unsorted, partial match)
//   6. Binary Search      -> find a patient by ID (fast, needs sorted data)
//   7. Bubble Sort        -> sort records by name
//   8. Selection Sort     -> sort records by age or by ID
import java.util.Scanner;

public class HospitalManagement {
    // "static class" = a nested class that does not need an object of the outer
    // class. We need static here because main() is static and we never create
    // a HospitalManagement object, so a non-static inner class could not be
    // created from main().
    static class Patient {

        // Unique patient number, e.g. 1001. "int" = whole number.
        int id;

        // Patient's full name. "String" = text.
        String name;

        // Patient's age in years.
        int age;

        // Complaint or diagnosis, e.g. "fever".
        String diagnosis;

        // Current state of the patient: "Waiting", "Admitted" or "Discharged".
        // "= "Waiting"" gives every new patient this value by default.
        String status = "Waiting";

        // Index of the assigned doctor in the doctor arrays.
        // -1 is a "sentinel": it can never be a valid array index, so it
        // clearly means "no doctor assigned yet".
        int doctorIndex = -1;

        // Link to the next admitted patient. This single field is what turns
        // a Patient into a linked-list node. It is null when there is no next.
        Patient next;

        // CONSTRUCTOR: special method (same name as the class, no return type)
        // that runs when we write "new Patient(...)". It fills in the fields.
        Patient(int id, String name, int age, String diagnosis) {
            // "this.id" is the FIELD of the object; plain "id" is the
            // PARAMETER. "this" avoids confusion between the two names.
            this.id = id;
            this.name = name;
            this.age = age;
            this.diagnosis = diagnosis;
        }
    }

    // ========================================================================
    //  CONSTANTS
    //  "static final" = one shared copy that can never change. Naming them in
    //  UPPER_CASE is the Java convention. Using names instead of raw numbers
    //  ("magic numbers") means a limit can be changed in ONE place.
    // ========================================================================

    // Maximum patients allowed in the waiting room (size of the queue array).
    static final int MAX_QUEUE = 10;

    // Maximum number of actions remembered for undo (size of the stack array).
    static final int MAX_STACK = 50;

    // Maximum number of patients that can ever be registered (records array).
    static final int MAX_RECORDS = 100;

    // Maximum patients one doctor can handle at the same time.
    static final int MAX_PER_DOCTOR = 2;

    // Action codes saved on the undo stack so undo knows WHAT to reverse.
    // (An enum would be safer, but plain ints keep the lab simple.)
    static final int ADMIT = 1;
    static final int DISCHARGE = 2;

    // ========================================================================
    //  ARRAY 1: DOCTORS
    //  Why an array? There are only a few doctors, the number never changes,
    //  and we need direct access by index (doctorNames[2]).
    //  These are PARALLEL ARRAYS: the same index in all three arrays refers
    //  to the same doctor.
    // ========================================================================

    // Array of doctor names. "String[]" = array of Strings. The values inside
    // { } create the array directly (its size becomes 4 automatically).
    static String[] doctorNames = {"Dr. Ahmed Khan", "Dr. Sara Ali", "Dr. Bilal Hussain", "Dr. Ayesha Malik"};

    // Specialty of each doctor, in the same order as the names above.
    static String[] doctorSpecialty = {"General Physician", "Cardiologist", "Orthopedic", "Pediatrician"};

    // How many patients each doctor currently has. "new int[n]" creates an
    // array of n ints, all automatically set to 0 by Java.
    static int[] doctorLoad = new int[doctorNames.length];

    // ========================================================================
    //  ARRAY 2: ALL PATIENT RECORDS
    //  Every patient ever registered is stored here (even after discharge).
    //  Searching and sorting are done on THIS array.
    // ========================================================================

    // Array that holds up to 100 Patient references. Slots start as null.
    static Patient[] records = new Patient[MAX_RECORDS];

    // How many slots of "records" are actually used right now.
    static int recordCount = 0;

    // true when records are currently in ID order. New IDs always increase,
    // so the array starts sorted by ID. Binary search REQUIRES sorted data,
    // so this flag tells us whether we must sort before searching.
    static boolean sortedById = true;

    // Number of steps the last binary search took. Stored in a static
    // variable because a method can return only one value (the index).
    static int lastSteps = 0;

    // ========================================================================
    //  CIRCULAR QUEUE: WAITING PATIENTS
    //  Why a queue? Patients should be treated in the order they arrived
    //  (FIFO: first in, first out).
    //  Why circular? In a normal array queue, removing from the front wastes
    //  space or forces shifting every element (slow). A circular queue wraps
    //  around using the % (remainder) operator, so freed slots are reused and
    //  both enqueue and dequeue take constant time.
    // ========================================================================

    // The array that stores the waiting patients.
    static Patient[] queue = new Patient[MAX_QUEUE];

    // Index of the FIRST patient in the line (the next one to be served).
    static int front = 0;

    // Index of the LAST patient in the line. It starts at MAX_QUEUE - 1 so
    // that the first enqueue computes (rear + 1) % MAX_QUEUE = 0, which is
    // the first slot.
    static int rear = MAX_QUEUE - 1;

    // How many patients are in the queue. We keep this counter because in a
    // circular array "full" and "empty" can both look like front == rear;
    // the counter removes the confusion (0 = empty, MAX_QUEUE = full).
    static int queueSize = 0;

    // ========================================================================
    //  SINGLY LINKED LIST: ADMITTED PATIENTS
    //  Why a linked list? Patients are discharged from ANY position. In an
    //  array, removing from the middle means shifting everything after it.
    //  In a linked list we only change one link. Also the size is not fixed.
    // ========================================================================

    // Reference to the FIRST admitted patient. null means the list is empty.
    static Patient head = null;

    // How many patients are currently admitted.
    static int admittedCount = 0;

    // ========================================================================
    //  STACK: UNDO HISTORY
    //  Why a stack? Undo must reverse the MOST RECENT action first
    //  (LIFO: last in, first out).
    //  Two parallel arrays: same index = one history entry.
    // ========================================================================

    // What happened: ADMIT or DISCHARGE.
    static int[] undoType = new int[MAX_STACK];

    // To whom it happened.
    static Patient[] undoPatient = new Patient[MAX_STACK];

    // Index of the top item. -1 means the stack is empty (no valid index).
    static int top = -1;

    // ========================================================================
    //  OTHER SHARED VARIABLES
    // ========================================================================

    // The ID that the next new patient will receive. Starts at 1001.
    static int nextId = 1001;

    // ONE Scanner for the whole program, reading from the keyboard
    // (System.in). We use only one because several Scanners on the same
    // input can swallow each other's data.
    static Scanner sc = new Scanner(System.in);

    // ========================================================================
    //  MAIN: PROGRAM ENTRY POINT AND MENU LOOP
    // ========================================================================

    // public : the JVM must be able to call it from outside.
    // static : the JVM calls it WITHOUT creating an object.
    // void   : it returns nothing.
    // String[] args : command-line arguments (not used, but required by Java).
    public static void main(String[] args) {

        // Stores the menu option the user picks.
        int choice;

        // Print a title banner. println prints text and then a new line.
        System.out.println("=========================================");
        System.out.println("     HOSPITAL MANAGEMENT SYSTEM");
        System.out.println("=========================================");

        // do-while: the body runs at least once (we must show the menu at
        // least once) and the condition is checked AFTER the body.
        do {
            // Display the list of options.
            showMenu();

            // Ask for a number from 1 to 12. readInt keeps asking until the
            // input is valid, so "choice" is always in range.
            choice = readInt("Enter your choice (1-12): ", 1, 12);

            // Print an empty line for spacing.
            System.out.println();

            // switch: jump to the case that matches the value of "choice".
            // We use switch (not many if-else) because we compare ONE
            // variable with many fixed values; it is cleaner to read.
            switch (choice) {
                // Each case calls one function. "break" stops execution here;
                // without break, Java would "fall through" into the next case.
                case 1:  registerPatient();      break;
                case 2:  admitNextPatient();     break;
                case 3:  viewWaitingQueue();     break;
                case 4:  viewAdmitted();         break;
                case 5:  linearSearchByName();   break;
                case 6:  binarySearchMenu();     break;
                case 7:  dischargePatient();     break;
                case 8:  undoLastAction();       break;
                case 9:  viewDoctors();          break;
                case 10: sortRecordsMenu();      break;
                case 11: viewAllRecords();       break;
                case 12: System.out.println("Thank you. Goodbye!"); break;
            }
            // Keep repeating until the user chooses 12 (Exit).
        } while (choice != 12);
    }

    // Prints the menu. It is its own function so main stays short and the
    // display code is separated from the logic.
    static void showMenu() {
        System.out.println();
        System.out.println("------------------ MENU ------------------");
        System.out.println(" 1. Register new patient (join waiting queue)");
        System.out.println(" 2. Admit next patient from queue");
        System.out.println(" 3. View waiting queue");
        System.out.println(" 4. View admitted patients");
        System.out.println(" 5. Search patient by name (Linear Search)");
        System.out.println(" 6. Search patient by ID (Binary Search)");
        System.out.println(" 7. Discharge patient");
        System.out.println(" 8. Undo last action");
        System.out.println(" 9. View doctors");
        System.out.println("10. Sort patient records (Bubble / Selection Sort)");
        System.out.println("11. View all patient records");
        System.out.println("12. Exit");
        System.out.println("------------------------------------------");
    }

    // ========================================================================
    //  INPUT AND VALIDATION
    //  Goal: the program must never crash or accept wrong data.
    // ========================================================================

    // Keeps asking until the user types a whole number between min and max.
    // Parameters: prompt = text to show, min/max = allowed range.
    // Returns: the valid number.
    static int readInt(String prompt, int min, int max) {
        // while (true) loops forever; the ONLY way out is the "return" below,
        // which happens only when the input is valid.
        while (true) {
            // print (not println) keeps the cursor on the same line.
            System.out.print(prompt);

            // nextLine() reads the WHOLE line. We use nextLine + parseInt
            // instead of nextInt() because nextInt() leaves the Enter key in
            // the buffer (breaking the next read) and loops forever on letters.
            // trim() removes spaces at the start and end, so " 5 " works.
            String line = sc.nextLine().trim();

            // try: run risky code. parseInt throws NumberFormatException if
            // the text is not a valid integer (letters, empty, 12.5, too big).
            try {
                // Convert the text into an int.
                int value = Integer.parseInt(line);

                // Check the range. && would mean AND; here both must be true.
                if (value >= min && value <= max) {
                    // Valid: leave the function and give the number back.
                    return value;
                }
                // It was a number, but outside the allowed range.
                System.out.println("  [Error] Enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                // catch: runs only if parseInt failed. We show a friendly
                // message instead of letting the program crash.
                System.out.println("  [Error] Invalid input. Please enter digits only.");
            }
            // The loop now repeats and asks again.
        }
    }

    // Keeps asking until the text is valid.
    // lettersOnly = true  -> only letters and spaces allowed (used for names).
    // lettersOnly = false -> any text allowed (used for complaints).
    static String readText(String prompt, boolean lettersOnly) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();

            // isEmpty() is true when the text has zero characters.
            if (line.isEmpty()) {
                System.out.println("  [Error] This field cannot be empty.");
            // length() gives the number of characters. We limit it to 30 so
            // the table columns stay aligned.
            } else if (line.length() > 30) {
                System.out.println("  [Error] Maximum 30 characters allowed.");
            // matches() uses a regular expression. [A-Za-z ] means "a letter
            // or a space" and + means "one or more". The WHOLE text must
            // match, so one digit or symbol makes it fail. ! means NOT.
            } else if (lettersOnly && !line.matches("[A-Za-z ]+")) {
                System.out.println("  [Error] Use letters and spaces only.");
            } else {
                // All checks passed: return the clean text.
                return line;
            }
        }
    }

    // STRING MANIPULATION: turns "ali raza" into "Ali Raza".
    static String capitalizeWords(String text) {
        // toLowerCase makes everything small; split("\\s+") cuts the text into
        // words wherever there is one or more whitespace characters.
        String[] words = text.toLowerCase().split("\\s+");

        // StringBuilder is a text buffer that can be changed. We use it
        // instead of "+" in a loop because Strings are immutable: every "+"
        // would create a new String in memory (slow and wasteful).
        StringBuilder result = new StringBuilder();

        // for (start; condition; step): i goes 0, 1, 2 ... up to the last word.
        for (int i = 0; i < words.length; i++) {
            // Skip an empty word (safety check).
            if (words[i].length() > 0) {
                // charAt(0) = first letter. toUpperCase makes it a capital.
                result.append(Character.toUpperCase(words[i].charAt(0)));
                // substring(1) = everything after the first letter.
                result.append(words[i].substring(1));
                // Add a space after every word except the last one.
                if (i < words.length - 1) {
                    result.append(" ");
                }
            }
        }
        // Convert the StringBuilder back into a normal String.
        return result.toString();
    }

    // ========================================================================
    //  QUEUE OPERATIONS (circular array)
    // ========================================================================

    // ENQUEUE: add a patient at the REAR (end of the line).
    // Returns true if added, false if the queue is full.
    static boolean enqueue(Patient p) {
        // Full check using the counter.
        if (queueSize == MAX_QUEUE) {
            return false;
        }
        // Move rear one step forward. "% MAX_QUEUE" wraps it back to 0 after
        // the last index. Example: (9 + 1) % 10 = 0.
        rear = (rear + 1) % MAX_QUEUE;
        // Store the patient in that slot.
        queue[rear] = p;
        // One more patient in the line.
        queueSize++;
        return true;
    }

    // DEQUEUE: remove and return the patient at the FRONT.
    // Returns null if the queue is empty.
    static Patient dequeue() {
        if (queueSize == 0) {
            return null;
        }
        // Take the first patient.
        Patient p = queue[front];
        // Clear the slot so it does not keep an old reference alive.
        queue[front] = null;
        // Move front forward, wrapping around at the end.
        front = (front + 1) % MAX_QUEUE;
        // One less patient in the line.
        queueSize--;
        return p;
    }

    // Used only by UNDO: puts a patient back at the FRONT of the line so they
    // return to exactly the place they left.
    static boolean enqueueFront(Patient p) {
        if (queueSize == MAX_QUEUE) {
            return false;
        }
        // Move front one step BACKWARD. In Java, % of a negative number stays
        // negative: (0 - 1) % 10 = -1, which is not a valid index. Adding
        // MAX_QUEUE first fixes it: (0 - 1 + 10) % 10 = 9.
        front = (front - 1 + MAX_QUEUE) % MAX_QUEUE;
        queue[front] = p;
        queueSize++;
        return true;
    }

    // ========================================================================
    //  LINKED LIST OPERATIONS (singly linked)
    // ========================================================================

    // Adds a patient at the END of the admitted list.
    static void addAdmitted(Patient p) {
        // The new last node must not point to anything. This also clears any
        // old link left over from earlier (e.g. after undo).
        p.next = null;

        if (head == null) {
            // List was empty: the new patient becomes the first node.
            head = p;
        } else {
            // Start at the first node and walk forward until the last node
            // (the one whose next is null).
            Patient cur = head;
            while (cur.next != null) {
                cur = cur.next;
            }
            // Attach the new patient after the last node. (This walk makes
            // adding O(n); a "tail" pointer would make it O(1).)
            cur.next = p;
        }
        // One more admitted patient.
        admittedCount++;
    }

    // Removes the admitted patient with the given ID and returns them.
    // Returns null if no admitted patient has that ID.
    static Patient removeAdmitted(int id) {
        // prev = the node BEFORE cur. We need it to reconnect the list.
        Patient prev = null;
        // cur = the node we are looking at now. Start at the first node.
        Patient cur = head;

        // Walk through the list until we fall off the end (cur == null).
        while (cur != null) {
            if (cur.id == id) {
                // Found it. Two cases:
                if (prev == null) {
                    // It is the FIRST node: head must move to the second node.
                    head = cur.next;
                } else {
                    // It is in the middle or end: the previous node now skips
                    // over cur and points to the node after it.
                    prev.next = cur.next;
                }
                // Detach the removed node completely.
                cur.next = null;
                admittedCount--;
                return cur;
            }
            // Not this one: move both pointers one step forward.
            prev = cur;
            cur = cur.next;
        }
        // Reached the end without finding the ID.
        return null;
    }

    // ========================================================================
    //  STACK OPERATIONS (array based)
    // ========================================================================

    // PUSH: save one action (type + patient) on top of the stack.
    static void push(int type, Patient p) {
        // If the stack is full, throw away the OLDEST entry (index 0) by
        // shifting everything one place down, so the history always keeps the
        // most recent 50 actions.
        if (top == MAX_STACK - 1) {
            for (int i = 1; i < MAX_STACK; i++) {
                undoType[i - 1] = undoType[i];
                undoPatient[i - 1] = undoPatient[i];
            }
            top--;
        }
        // Move top up by one, then store the new entry there.
        top++;
        undoType[top] = type;
        undoPatient[top] = p;
    }

    // ========================================================================
    //  FEATURES (one function per menu option, modular programming)
    // ========================================================================

    // MENU 1: Register a new patient. They join the waiting queue and are also
    // saved in the records array.
    static void registerPatient() {
        // FAIL EARLY: check capacity BEFORE asking questions. There is no
        // point collecting data we cannot store.
        if (queueSize == MAX_QUEUE) {
            System.out.println("[Error] Waiting room is full (" + MAX_QUEUE + "). Please try later.");
            // "return" in a void method just ends the function.
            return;
        }
        if (recordCount == MAX_RECORDS) {
            System.out.println("[Error] Hospital records are full (" + MAX_RECORDS + ").");
            return;
        }
        System.out.println("--- Register New Patient ---");

        // Read and clean the name: validated (letters only), then capitalized.
        String name = capitalizeWords(readText("Name: ", true));
        // Read the age; only 0 to 120 is accepted.
        int age = readInt("Age (0-120): ", 0, 120);
        // Read the complaint; any non-empty text up to 30 characters.
        String diagnosis = readText("Complaint/Diagnosis: ", false);

        // Create the patient. "nextId++" USES the current value and THEN adds
        // 1, so the first patient gets 1001, the next 1002, and so on. An ID
        // is only used up when a patient is really created (we checked
        // capacity first).
        Patient p = new Patient(nextId++, name, age, diagnosis);

        // Put the patient at the back of the waiting line.
        enqueue(p);
        // Also store in records. "recordCount++" uses the old count as the
        // index, then increases it. IDs only grow, so records stay sorted by ID.
        records[recordCount++] = p;
        System.out.println("Registered! Patient ID: " + p.id + " | Position in queue: " + queueSize);
    }

    // MENU 2: Admit the patient at the front of the queue and give them a
    // doctor. We CHECK everything first and change data only afterwards, so a
    // failure never loses a patient.
    static void admitNextPatient() {
        // Nobody waiting?
        if (queueSize == 0) {
            System.out.println("[Info] No patients are waiting.");
            return;
        }
        // Find a doctor with a free slot. -1 means none is free.
        int doc = findFreeDoctor();
        if (doc == -1) {
            System.out.println("[Info] All doctors are busy. Discharge someone first.");
            return;
        }
        // Now it is safe: take the first patient out of the queue.
        Patient p = dequeue();
        // Record which doctor and the new status.
        p.doctorIndex = doc;
        p.status = "Admitted";
        // That doctor now has one more patient.
        doctorLoad[doc]++;
        // Add the patient to the admitted linked list.
        addAdmitted(p);
        // Save the action on the undo stack.
        push(ADMIT, p);
        System.out.println("Admitted: " + p.name + " (ID " + p.id + ") -> " + doctorNames[doc]);
    }

    // Returns the index of the first doctor who has fewer than 2 patients,
    // or -1 if every doctor is full. (First-fit: it does not match the
    // specialty to the complaint.)
    static int findFreeDoctor() {
        for (int i = 0; i < doctorNames.length; i++) {
            if (doctorLoad[i] < MAX_PER_DOCTOR) {
                return i;
            }
        }
        return -1;
    }

    // MENU 3: Show the waiting queue from front to rear WITHOUT removing
    // anyone.
    static void viewWaitingQueue() {
        System.out.println("--- Waiting Queue (" + queueSize + "/" + MAX_QUEUE + ") ---");
        if (queueSize == 0) {
            System.out.println("Queue is empty.");
            return;
        }
        printHeader();
        // i counts 0..queueSize-1. The real array index is (front + i) with
        // wrap-around, so we visit patients in line order.
        for (int i = 0; i < queueSize; i++) {
            int index = (front + i) % MAX_QUEUE;
            printRow(queue[index]);
        }
    }

    // MENU 4: Show admitted patients by walking the linked list.
    static void viewAdmitted() {
        System.out.println("--- Admitted Patients (" + admittedCount + ") ---");
        if (head == null) {
            System.out.println("No admitted patients.");
            return;
        }
        printHeader();
        // Start at the first node and move along the links until null.
        Patient cur = head;
        while (cur != null) {
            printRow(cur);
            cur = cur.next;
        }
    }

    // ========================================================================
    //  SEARCHING (Linear + Binary)
    // ========================================================================

    // MENU 5: LINEAR SEARCH by name.
    // Idea: check every record one by one from the start to the end.
    // Why linear? Names are NOT sorted, and we allow PARTIAL names ("al"
    // finds "Ali" and "Bilal"). Binary search cannot do either.
    // Time: O(n) (one check per record).
    static void linearSearchByName() {
        System.out.println("--- Linear Search by Name ---");
        if (recordCount == 0) {
            System.out.println("[Info] No patient records yet.");
            return;
        }
        // Read the search text and make it lower case so the search ignores
        // upper/lower case.
        String key = readText("Enter name (or part of it): ", true).toLowerCase();

        // found = how many matches; comparisons = how many records we checked.
        int found = 0;
        int comparisons = 0;
        printRecordHeader();
        for (int i = 0; i < recordCount; i++) {
            comparisons++;
            // contains() is true if the name has the search text anywhere in it.
            if (records[i].name.toLowerCase().contains(key)) {
                printRecordRow(records[i]);
                found++;
            }
        }
        if (found == 0) {
            System.out.println("No patient found with that name.");
        }
        System.out.println("(Linear search: " + found + " match(es), " + comparisons + " comparisons)");
    }

    // MENU 6: Prepares and runs BINARY SEARCH by ID.
    static void binarySearchMenu() {
        System.out.println("--- Binary Search by ID ---");
        if (recordCount == 0) {
            System.out.println("[Info] No patient records yet.");
            return;
        }
        // Binary search ONLY works on sorted data. If a name/age sort broke
        // the ID order, sort by ID again first and tell the user.
        if (!sortedById) {
            System.out.println("[Note] Records are not sorted by ID right now. Sorting by ID first (selection sort)...");
            selectionSortById();
        }
        int id = readInt("Enter patient ID to find: ", 1, 999999);
        // Run the search; index is the position found, or -1.
        int index = binarySearchById(id);
        if (index == -1) {
            System.out.println("No patient found with ID " + id + ".");
        } else {
            printRecordHeader();
            printRecordRow(records[index]);
        }
        System.out.println("(Binary search took " + lastSteps + " step(s) for " + recordCount + " records)");
    }

    // BINARY SEARCH: each step looks at the MIDDLE item and throws away half
    // of the remaining range. Time: O(log n).
    // Returns the index of the record, or -1 if the ID does not exist.
    static int binarySearchById(int id) {
        // low and high mark the part of the array still being searched.
        int low = 0;
        int high = recordCount - 1;
        // Reset the step counter.
        lastSteps = 0;
        // Keep going while the range is not empty.
        while (low <= high) {
            // Middle position (integer division drops the decimal).
            int mid = (low + high) / 2;
            lastSteps++;
            if (records[mid].id == id) {
                // Found it.
                return mid;
            } else if (records[mid].id < id) {
                // Middle ID is too small: the answer must be in the right half.
                low = mid + 1;
            } else {
                // Middle ID is too big: the answer must be in the left half.
                high = mid - 1;
            }
        }
        // Range became empty: the ID is not in the array.
        return -1;
    }

    // ========================================================================
    //  SORTING (Bubble + Selection)
    //  Both are O(n squared), which is fine for at most 100 records.
    // ========================================================================

    // MENU 10: ask which sort to run, run it, then show the sorted table.
    static void sortRecordsMenu() {
        System.out.println("--- Sort Patient Records ---");
        // Sorting fewer than 2 items is meaningless.
        if (recordCount < 2) {
            System.out.println("[Info] Need at least 2 patient records to sort.");
            return;
        }
        System.out.println("1. Bubble sort by name (A to Z)");
        System.out.println("2. Selection sort by age (youngest first)");
        System.out.println("3. Selection sort by ID (smallest first)");
        int option = readInt("Choose (1-3): ", 1, 3);

        // A second switch, for the sort choice.
        switch (option) {
            case 1: bubbleSortByName();   break;
            case 2: selectionSortByAge(); break;
            case 3: selectionSortById();  break;
        }
        System.out.println("Records sorted successfully.");
        viewAllRecords();
    }

    // BUBBLE SORT by name.
    // Idea: compare neighbours; if they are in the wrong order, swap them.
    // After each full pass, the biggest remaining name has "bubbled" to the
    // end, so the next pass needs one comparison fewer.
    // It is STABLE: equal names keep their order, because we swap only when
    // the left name is strictly greater.
    static void bubbleSortByName() {
        // Outer loop = number of passes (at most n - 1).
        for (int i = 0; i < recordCount - 1; i++) {
            // Did this pass swap anything?
            boolean swapped = false;
            // Inner loop compares neighbours. "- i" skips the end part that is
            // already in its final place.
            for (int j = 0; j < recordCount - 1 - i; j++) {
                // compareToIgnoreCase: > 0 means the left name comes AFTER the
                // right name alphabetically (ignoring upper/lower case).
                if (records[j].name.compareToIgnoreCase(records[j + 1].name) > 0) {
                    swapRecords(j, j + 1);
                    swapped = true;
                }
            }
            // No swaps in a whole pass = already sorted, so stop early.
            if (!swapped) {
                break;
            }
        }
        // The order is now by name, so it is no longer guaranteed to be by ID.
        sortedById = false;
    }

    // SELECTION SORT by age.
    // Idea: find the smallest item in the unsorted part and swap it into the
    // next position. It makes at most n - 1 swaps. It is NOT stable (equal
    // ages may change their relative order).
    static void selectionSortByAge() {
        for (int i = 0; i < recordCount - 1; i++) {
            // Assume the smallest is at position i...
            int minIndex = i;
            // ...then look at all later positions for something smaller.
            for (int j = i + 1; j < recordCount; j++) {
                if (records[j].age < records[minIndex].age) {
                    minIndex = j;
                }
            }
            // Swap only if the smallest is not already in place.
            if (minIndex != i) {
                swapRecords(i, minIndex);
            }
        }
        sortedById = false;
    }

    // Same selection sort, but by ID. This restores the order that binary
    // search needs, so it sets sortedById back to true.
    static void selectionSortById() {
        for (int i = 0; i < recordCount - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < recordCount; j++) {
                if (records[j].id < records[minIndex].id) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {
                swapRecords(i, minIndex);
            }
        }
        sortedById = true;
    }

    // Swaps two positions of the records array. Written once and reused by
    // all three sorts. It swaps REFERENCES (cheap), not the patient data.
    static void swapRecords(int a, int b) {
        // A temporary variable holds one value so it is not overwritten.
        Patient temp = records[a];
        records[a] = records[b];
        records[b] = temp;
    }

    // MENU 11: Show every patient ever registered, in the CURRENT order of
    // the records array (so you can see the effect of sorting).
    static void viewAllRecords() {
        System.out.println("--- All Patient Records (" + recordCount + ") ---");
        if (recordCount == 0) {
            System.out.println("No patient records yet.");
            return;
        }
        printRecordHeader();
        for (int i = 0; i < recordCount; i++) {
            printRecordRow(records[i]);
        }
    }

    // ========================================================================
    //  DISCHARGE, UNDO, DOCTORS
    // ========================================================================

    // MENU 7: Discharge an admitted patient.
    static void dischargePatient() {
        if (head == null) {
            System.out.println("[Info] No admitted patients to discharge.");
            return;
        }
        // Show the admitted patients first so the user can see the IDs.
        viewAdmitted();
        int id = readInt("Enter ID of patient to discharge: ", 1, 999999);
        // Try to remove that patient from the linked list.
        Patient p = removeAdmitted(id);
        // null means no ADMITTED patient has this ID.
        if (p == null) {
            System.out.println("[Error] No admitted patient with ID " + id + ".");
            return;
        }
        // Free one slot of that patient's doctor.
        doctorLoad[p.doctorIndex]--;
        p.status = "Discharged";
        // Remember the action so it can be undone.
        push(DISCHARGE, p);
        System.out.println("Discharged: " + p.name + " (ID " + p.id + ")");
    }

    // MENU 8: Undo the most recent admit or discharge using the stack.
    // Rule used everywhere: CHECK first, change data second, pop the stack
    // only after success.
    static void undoLastAction() {
        // top == -1 means the stack is empty.
        if (top == -1) {
            System.out.println("[Info] Nothing to undo.");
            return;
        }
        // Peek at the top entry (do not remove it yet).
        int type = undoType[top];
        Patient p = undoPatient[top];

        if (type == ADMIT) {
            // UNDO ADMIT: the patient leaves the ward and goes back to the
            // FRONT of the queue. First check there is room.
            if (queueSize == MAX_QUEUE) {
                System.out.println("[Error] Cannot undo: waiting room is full.");
                return;
            }
            // Remove from the linked list, free the doctor, reset the fields.
            removeAdmitted(p.id);
            doctorLoad[p.doctorIndex]--;
            p.doctorIndex = -1;
            p.status = "Waiting";
            enqueueFront(p);
            System.out.println("Undo done: " + p.name + " moved back to the front of the queue.");
        } else {
            // UNDO DISCHARGE: the patient comes back to the ward. Try the
            // same doctor first.
            int doc = p.doctorIndex;
            // If that doctor is full now, look for any other free doctor.
            if (doctorLoad[doc] >= MAX_PER_DOCTOR) {
                doc = findFreeDoctor();
            }
            // Still -1 means every doctor is busy, so undo is impossible.
            if (doc == -1) {
                System.out.println("[Error] Cannot undo: all doctors are busy.");
                return;
            }
            p.doctorIndex = doc;
            p.status = "Admitted";
            doctorLoad[doc]++;
            addAdmitted(p);
            System.out.println("Undo done: " + p.name + " re-admitted under " + doctorNames[doc] + ".");
        }
        // POP: undo succeeded, so remove the entry. Clear the slot first,
        // then move top down by one.
        undoPatient[top] = null;
        top--;
    }

    // MENU 9: Show every doctor with their specialty and current workload.
    static void viewDoctors() {
        System.out.println("--- Doctors ---");
        // printf prints formatted text. %-4s = text, left-aligned, width 4.
        // %n = new line (works on every operating system).
        System.out.printf("%-4s %-20s %-20s %s%n", "No.", "Name", "Specialty", "Patients");
        for (int i = 0; i < doctorNames.length; i++) {
            // %-4d = whole number, left-aligned, width 4. %d = plain number.
            System.out.printf("%-4d %-20s %-20s %d/%d%n",
                    i + 1, doctorNames[i], doctorSpecialty[i], doctorLoad[i], MAX_PER_DOCTOR);
        }
    }

    // ========================================================================
    //  OUTPUT HELPERS (make every table look the same and aligned)
    // ========================================================================

    // Column titles for the queue and admitted tables.
    static void printHeader() {
        System.out.printf("%-6s %-20s %-5s %-22s %s%n", "ID", "Name", "Age", "Complaint", "Doctor");
        System.out.println("--------------------------------------------------------------------------");
    }

    // One patient row for the queue and admitted tables.
    static void printRow(Patient p) {
        // Ternary operator: condition ? valueIfTrue : valueIfFalse.
        // If no doctor is assigned (-1) show "-", otherwise the doctor's name.
        String doctor = (p.doctorIndex == -1) ? "-" : doctorNames[p.doctorIndex];
        System.out.printf("%-6d %-20s %-5d %-22s %s%n", p.id, p.name, p.age, p.diagnosis, doctor);
    }

    // Column titles for the full records table (has an extra Status column).
    static void printRecordHeader() {
        System.out.printf("%-6s %-20s %-5s %-22s %-11s %s%n", "ID", "Name", "Age", "Complaint", "Status", "Doctor");
        System.out.println("----------------------------------------------------------------------------------------");
    }

    // One patient row for the full records table.
    static void printRecordRow(Patient p) {
        String doctor = (p.doctorIndex == -1) ? "-" : doctorNames[p.doctorIndex];
        System.out.printf("%-6d %-20s %-5d %-22s %-11s %s%n", p.id, p.name, p.age, p.diagnosis, p.status, doctor);
    }
}