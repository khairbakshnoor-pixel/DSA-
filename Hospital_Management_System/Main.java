
import java.util.Scanner;

public class Main {
      static class Patient {
      int id;
      String name;
      int age;
      String diagnosis;
      String status = "Waiting";
      int doctorIndex = -1;
      Patient next;

      Patient(int id, String name, int age, String diagnosis) {
         this.id = id;
         this.name = name;
         this.age = age;
         this.diagnosis = diagnosis;
      }
   }
   static final int MAX_QUEUE = 10;
   static final int MAX_STACK = 50;
   static final int MAX_RECORDS = 100;
   static final int MAX_PER_DOCTOR = 2;
   static final int ADMIT = 1;
   static final int DISCHARGE = 2;
   static String[] doctorNames = new String[]{"Dr. Ahmed Khan", "Dr. Sara Ali", "Dr. Bilal Hussain", "Dr. Ayesha Malik"};
   static String[] doctorSpecialty = new String[]{"General Physician", "Cardiologist", "Orthopedic", "Pediatrician"};
   static int[] doctorLoad;
   static Patient[] records;
   static int recordCount;
   static boolean sortedById;
   static int lastSteps;
   static Patient[] queue;
   static int front;
   static int rear;
   static int queueSize;
   static Patient head;
   static int admittedCount;
   static int[] undoType;
   static Patient[] undoPatient;
   static int top;
   static int nextId;
   static Scanner sc;

   public Main() {
   }

   public static void main(String[] args) {
      System.out.println("=========================================");
      System.out.println("     HOSPITAL MANAGEMENT SYSTEM");
      System.out.println("=========================================");

      int choice;
      do {
         showMenu();
         choice = readInt("Enter your choice (1-12): ", 1, 12);
         System.out.println();
         switch (choice) {
            case 1:
               registerPatient();
               break;
            case 2:
               admitNextPatient();
               break;
            case 3:
               viewWaitingQueue();
               break;
            case 4:
               viewAdmitted();
               break;
            case 5:
               linearSearchByName();
               break;
            case 6:
               binarySearchMenu();
               break;
            case 7:
               dischargePatient();
               break;
            case 8:
               undoLastAction();
               break;
            case 9:
               viewDoctors();
               break;
            case 10:
               sortRecordsMenu();
               break;
            case 11:
               viewAllRecords();
               break;
            case 12:
               System.out.println("Thank you. Goodbye!");
         }
      } while(choice != 12);

   }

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

   static int readInt(String prompt, int min, int max) {
      while(true) {
         System.out.print(prompt);
         String line = sc.nextLine().trim();

         try {
            int value = Integer.parseInt(line);
            if (value >= min && value <= max) {
               return value;
            }

            System.out.println("  [Error] Enter a number between " + min + " and " + max + ".");
         } catch (NumberFormatException var5) {
            System.out.println("  [Error] Invalid input. Please enter digits only.");
         }
      }
   }

   static String readText(String prompt, boolean lettersOnly) {
      while(true) {
         System.out.print(prompt);
         String line = sc.nextLine().trim();
         if (line.isEmpty()) {
            System.out.println("  [Error] This field cannot be empty.");
         } else if (line.length() > 30) {
            System.out.println("  [Error] Maximum 30 characters allowed.");
         } else {
            if (!lettersOnly || line.matches("[A-Za-z ]+")) {
               return line;
            }

            System.out.println("  [Error] Use letters and spaces only.");
         }
      }
   }

   static String capitalizeWords(String text) {
      String[] words = text.toLowerCase().split("\\s+");
      StringBuilder result = new StringBuilder();

      for(int i = 0; i < words.length; ++i) {
         if (words[i].length() > 0) {
            result.append(Character.toUpperCase(words[i].charAt(0)));
            result.append(words[i].substring(1));
            if (i < words.length - 1) {
               result.append(" ");
            }
         }
      }

      return result.toString();
   }

   static boolean enqueue(Patient p) {
      if (queueSize == 10) {
         return false;
      } else {
         rear = (rear + 1) % 10;
         queue[rear] = p;
         ++queueSize;
         return true;
      }
   }

   static Patient dequeue() {
      if (queueSize == 0) {
         return null;
      } else {
         Patient p = queue[front];
         queue[front] = null;
         front = (front + 1) % 10;
         --queueSize;
         return p;
      }
   }

   static boolean enqueueFront(Patient p) {
      if (queueSize == 10) {
         return false;
      } else {
         front = (front - 1 + 10) % 10;
         queue[front] = p;
         ++queueSize;
         return true;
      }
   }

   static void addAdmitted(Patient p) {
      p.next = null;
      if (head == null) {
         head = p;
      } else {
         Patient cur;
         for(cur = head; cur.next != null; cur = cur.next) {
         }

         cur.next = p;
      }

      ++admittedCount;
   }

   static Patient removeAdmitted(int id) {
      Patient prev = null;

      for(Patient cur = head; cur != null; cur = cur.next) {
         if (cur.id == id) {
            if (prev == null) {
               head = cur.next;
            } else {
               prev.next = cur.next;
            }

            cur.next = null;
            --admittedCount;
            return cur;
         }

         prev = cur;
      }

      return null;
   }

   static void push(int type, Patient p) {
      if (top == 49) {
         for(int i = 1; i < 50; ++i) {
            undoType[i - 1] = undoType[i];
            undoPatient[i - 1] = undoPatient[i];
         }

         --top;
      }

      ++top;
      undoType[top] = type;
      undoPatient[top] = p;
   }

   static void registerPatient() {
      if (queueSize == 10) {
         System.out.println("[Error] Waiting room is full (10). Please try later.");
      } else if (recordCount == 100) {
         System.out.println("[Error] Hospital records are full (100).");
      } else {
         System.out.println("--- Register New Patient ---");
         String name = capitalizeWords(readText("Name: ", true));
         int age = readInt("Age (0-120): ", 0, 120);
         String diagnosis = readText("Complaint/Diagnosis: ", false);
         Patient p = new Patient(nextId++, name, age, diagnosis);
         enqueue(p);
         records[recordCount++] = p;
         System.out.println("Registered! Patient ID: " + p.id + " | Position in queue: " + queueSize);
      }
   }

   static void admitNextPatient() {
      if (queueSize == 0) {
         System.out.println("[Info] No patients are waiting.");
      } else {
         int doc = findFreeDoctor();
         if (doc == -1) {
            System.out.println("[Info] All doctors are busy. Discharge someone first.");
         } else {
            Patient p = dequeue();
            p.doctorIndex = doc;
            p.status = "Admitted";
            int var10002 = doctorLoad[doc]++;
            addAdmitted(p);
            push(1, p);
            System.out.println("Admitted: " + p.name + " (ID " + p.id + ") -> " + doctorNames[doc]);
         }
      }
   }

   static int findFreeDoctor() {
      for(int i = 0; i < doctorNames.length; ++i) {
         if (doctorLoad[i] < 2) {
            return i;
         }
      }

      return -1;
   }

   static void viewWaitingQueue() {
      System.out.println("--- Waiting Queue (" + queueSize + "/10) ---");
      if (queueSize == 0) {
         System.out.println("Queue is empty.");
      } else {
         printHeader();

         for(int i = 0; i < queueSize; ++i) {
            int index = (front + i) % 10;
            printRow(queue[index]);
         }

      }
   }

   static void viewAdmitted() {
      System.out.println("--- Admitted Patients (" + admittedCount + ") ---");
      if (head == null) {
         System.out.println("No admitted patients.");
      } else {
         printHeader();

         for(Patient cur = head; cur != null; cur = cur.next) {
            printRow(cur);
         }

      }
   }

   static void linearSearchByName() {
      System.out.println("--- Linear Search by Name ---");
      if (recordCount == 0) {
         System.out.println("[Info] No patient records yet.");
      } else {
         String key = readText("Enter name (or part of it): ", true).toLowerCase();
         int found = 0;
         int comparisons = 0;
         printRecordHeader();

         for(int i = 0; i < recordCount; ++i) {
            ++comparisons;
            if (records[i].name.toLowerCase().contains(key)) {
               printRecordRow(records[i]);
               ++found;
            }
         }

         if (found == 0) {
            System.out.println("No patient found with that name.");
         }

         System.out.println("(Linear search: " + found + " match(es), " + comparisons + " comparisons)");
      }
   }

   static void binarySearchMenu() {
      System.out.println("--- Binary Search by ID ---");
      if (recordCount == 0) {
         System.out.println("[Info] No patient records yet.");
      } else {
         if (!sortedById) {
            System.out.println("[Note] Records are not sorted by ID right now. Sorting by ID first (selection sort)...");
            selectionSortById();
         }

         int id = readInt("Enter patient ID to find: ", 1, 999999);
         int index = binarySearchById(id);
         if (index == -1) {
            System.out.println("No patient found with ID " + id + ".");
         } else {
            printRecordHeader();
            printRecordRow(records[index]);
         }

         System.out.println("(Binary search took " + lastSteps + " step(s) for " + recordCount + " records)");
      }
   }

   static int binarySearchById(int id) {
      int low = 0;
      int high = recordCount - 1;
      lastSteps = 0;

      while(low <= high) {
         int mid = (low + high) / 2;
         ++lastSteps;
         if (records[mid].id == id) {
            return mid;
         }

         if (records[mid].id < id) {
            low = mid + 1;
         } else {
            high = mid - 1;
         }
      }

      return -1;
   }

   static void sortRecordsMenu() {
      System.out.println("--- Sort Patient Records ---");
      if (recordCount < 2) {
         System.out.println("[Info] Need at least 2 patient records to sort.");
      } else {
         System.out.println("1. Bubble sort by name (A to Z)");
         System.out.println("2. Selection sort by age (youngest first)");
         System.out.println("3. Selection sort by ID (smallest first)");
         int option = readInt("Choose (1-3): ", 1, 3);
         switch (option) {
            case 1 -> bubbleSortByName();
            case 2 -> selectionSortByAge();
            case 3 -> selectionSortById();
         }

         System.out.println("Records sorted successfully.");
         viewAllRecords();
      }
   }

   static void bubbleSortByName() {
      for(int i = 0; i < recordCount - 1; ++i) {
         boolean swapped = false;

         for(int j = 0; j < recordCount - 1 - i; ++j) {
            if (records[j].name.compareToIgnoreCase(records[j + 1].name) > 0) {
               swapRecords(j, j + 1);
               swapped = true;
            }
         }

         if (!swapped) {
            break;
         }
      }

      sortedById = false;
   }

   static void selectionSortByAge() {
      for(int i = 0; i < recordCount - 1; ++i) {
         int minIndex = i;

         for(int j = i + 1; j < recordCount; ++j) {
            if (records[j].age < records[minIndex].age) {
               minIndex = j;
            }
         }

         if (minIndex != i) {
            swapRecords(i, minIndex);
         }
      }

      sortedById = false;
   }

   static void selectionSortById() {
      for(int i = 0; i < recordCount - 1; ++i) {
         int minIndex = i;

         for(int j = i + 1; j < recordCount; ++j) {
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

   static void swapRecords(int a, int b) {
      Patient temp = records[a];
      records[a] = records[b];
      records[b] = temp;
   }

   static void viewAllRecords() {
      System.out.println("--- All Patient Records (" + recordCount + ") ---");
      if (recordCount == 0) {
         System.out.println("No patient records yet.");
      } else {
         printRecordHeader();

         for(int i = 0; i < recordCount; ++i) {
            printRecordRow(records[i]);
         }

      }
   }

   static void dischargePatient() {
      if (head == null) {
         System.out.println("[Info] No admitted patients to discharge.");
      } else {
         viewAdmitted();
         int id = readInt("Enter ID of patient to discharge: ", 1, 999999);
         Patient p = removeAdmitted(id);
         if (p == null) {
            System.out.println("[Error] No admitted patient with ID " + id + ".");
         } else {
            int var10002 = doctorLoad[p.doctorIndex]--;
            p.status = "Discharged";
            push(2, p);
            System.out.println("Discharged: " + p.name + " (ID " + p.id + ")");
         }
      }
   }

   static void undoLastAction() {
      if (top == -1) {
         System.out.println("[Info] Nothing to undo.");
      } else {
         int type = undoType[top];
         Patient p = undoPatient[top];
         if (type == 1) {
            if (queueSize == 10) {
               System.out.println("[Error] Cannot undo: waiting room is full.");
               return;
            }

            removeAdmitted(p.id);
            int var10002 = doctorLoad[p.doctorIndex]--;
            p.doctorIndex = -1;
            p.status = "Waiting";
            enqueueFront(p);
            System.out.println("Undo done: " + p.name + " moved back to the front of the queue.");
         } else {
            int doc = p.doctorIndex;
            if (doctorLoad[doc] >= 2) {
               doc = findFreeDoctor();
            }

            if (doc == -1) {
               System.out.println("[Error] Cannot undo: all doctors are busy.");
               return;
            }

            p.doctorIndex = doc;
            p.status = "Admitted";
            int var3 = doctorLoad[doc]++;
            addAdmitted(p);
            System.out.println("Undo done: " + p.name + " re-admitted under " + doctorNames[doc] + ".");
         }

         undoPatient[top] = null;
         --top;
      }
   }

   static void viewDoctors() {
      System.out.println("--- Doctors ---");
      System.out.printf("%-4s %-20s %-20s %s%n", "No.", "Name", "Specialty", "Patients");

      for(int i = 0; i < doctorNames.length; ++i) {
         System.out.printf("%-4d %-20s %-20s %d/%d%n", i + 1, doctorNames[i], doctorSpecialty[i], doctorLoad[i], 2);
      }

   }

   static void printHeader() {
      System.out.printf("%-6s %-20s %-5s %-22s %s%n", "ID", "Name", "Age", "Complaint", "Doctor");
      System.out.println("--------------------------------------------------------------------------");
   }

   static void printRow(Patient p) {
      String doctor = p.doctorIndex == -1 ? "-" : doctorNames[p.doctorIndex];
      System.out.printf("%-6d %-20s %-5d %-22s %s%n", p.id, p.name, p.age, p.diagnosis, doctor);
   }

   static void printRecordHeader() {
      System.out.printf("%-6s %-20s %-5s %-22s %-11s %s%n", "ID", "Name", "Age", "Complaint", "Status", "Doctor");
      System.out.println("----------------------------------------------------------------------------------------");
   }

   static void printRecordRow(Patient p) {
      String doctor = p.doctorIndex == -1 ? "-" : doctorNames[p.doctorIndex];
      System.out.printf("%-6d %-20s %-5d %-22s %-11s %s%n", p.id, p.name, p.age, p.diagnosis, p.status, doctor);
   }

   static {
      doctorLoad = new int[doctorNames.length];
      records = new Patient[100];
      recordCount = 0;
      sortedById = true;
      lastSteps = 0;
      queue = new Patient[10];
      front = 0;
      rear = 9;
      queueSize = 0;
      head = null;
      admittedCount = 0;
      undoType = new int[50];
      undoPatient = new Patient[50];
      top = -1;
      nextId = 1001;
      sc = new Scanner(System.in);
   }


}

