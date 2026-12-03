import java.util.Arrays;
import java.util.Random;

public class SortingAlgorithms{
    static long quickComparisons;

  
    static void mergesort(int[] arr, int si, int ei, boolean trace) {
        if (si >= ei) return;
        int mid = (si + ei) / 2;
        mergesort(arr, si, mid, trace);
        mergesort(arr, mid + 1, ei, trace);
        merge(arr, si, mid, ei, trace);
    }

    static void merge(int[] arr, int si, int mid, int ei, boolean trace) {
        int[] merged = new int[ei - si + 1];
        int indx1 = si, indx2 = mid + 1, x = 0;
        if (trace) {
            System.out.print(Arrays.toString(Arrays.copyOfRange(arr, si, mid + 1))
                    + " + " + Arrays.toString(Arrays.copyOfRange(arr, mid + 1, ei + 1)) + " -> ");
        }
        while (indx1 <= mid && indx2 <= ei) {
            if (arr[indx1] <= arr[indx2]) merged[x++] = arr[indx1++];
            else merged[x++] = arr[indx2++];
        }
        while (indx1 <= mid) merged[x++] = arr[indx1++];
        while (indx2 <= ei) merged[x++] = arr[indx2++];
        for (int i = 0, j = si; i < merged.length; i++, j++) arr[j] = merged[i];
        if (trace) System.out.println(Arrays.toString(merged));
    }

   
    static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    static int partition(int[] arr, int si, int ei, boolean middle) {
        if (middle) swap(arr, (si + ei) / 2, ei);
        int pivot = arr[ei];
        int i = si - 1;
        for (int j = si; j < ei; j++) {
            quickComparisons++;
            if (arr[j] <= pivot) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, ei);
        return i + 1;
    }

    static void quicksort(int[] arr, int si, int ei, boolean middle) {
        if (si >= ei) return;
        int p = partition(arr, si, ei, middle);
        quicksort(arr, si, p - 1, middle);
        quicksort(arr, p + 1, ei, middle);
    }

    static int[] insertionSort(int[] arr) {
        int comparisons = 0, shifts = 0, writes = 0;
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= 0) {
                comparisons++;
                if (arr[j] <= key) break;
                arr[j + 1] = arr[j];
                shifts++;
                writes++;
                j--;
            }
            arr[j + 1] = key;
            writes++;
        }
        return new int[]{comparisons, shifts, writes};
    }

    static int[] bubbleSort(int[] arr) {
        int comparisons = 0, swaps = 0;
        for (int i = 0; i < arr.length - 1; i++) {
            for (int j = 0; j < arr.length - 1 - i; j++) {
                comparisons++;
                if (arr[j] > arr[j + 1]) {
                    swap(arr, j, j + 1);
                    swaps++;
                }
            }
        }
        return new int[]{comparisons, swaps, swaps * 2};
    }

    static int[] selectionSort(int[] arr) {
        int comparisons = 0, swaps = 0;
        for (int i = 0; i < arr.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < arr.length; j++) {
                comparisons++;
                if (arr[j] < arr[min]) min = j;
            }
            if (min != i) {
                swap(arr, i, min);
                swaps++;
            }
        }
        return new int[]{comparisons, swaps, swaps * 2};
    }

    static void printOperations(String name, int[] count) {
        System.out.println(name + ": comparisons=" + count[0]
                + ", swaps/shifts=" + count[1] + ", writes=" + count[2]
                + ", total=" + (count[0] + count[2]));
    }

    public static void main(String[] args) {
        System.out.println("Q1: Merge trace");
        int[] a = {8, 3, 5, 1, 7, 2, 6, 4};
        mergesort(a, 0, a.length - 1, true);

        System.out.println("\nQ2 and Q3: Quick sort");
        int[] sorted = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        int[] last = sorted.clone();
        int[] middle = sorted.clone();
        quickComparisons = 0;
        quicksort(last, 0, last.length - 1, false);
        System.out.println("Last pivot comparisons: " + quickComparisons);
        quickComparisons = 0;
        quicksort(middle, 0, middle.length - 1, true);
        System.out.println("Middle pivot comparisons: " + quickComparisons);

        System.out.println("\nQ4: Average execution time (ms)");
        Random random = new Random(42);
        // Warm up both methods before timing.
        for (int r = 0; r < 20; r++) {
            int[] warm = new int[1000];
            for (int i = 0; i < warm.length; i++) warm[i] = random.nextInt(100000);
            int[] copy = warm.clone();
            mergesort(warm, 0, warm.length - 1, false);
            quicksort(copy, 0, copy.length - 1, false);
        }
        int[] sizes = {100, 1000, 10000};
        for (int size : sizes) {
            int[] original = new int[size];
            for (int i = 0; i < size; i++) original[i] = random.nextInt(100000);
            long mergeTime = 0, quickTime = 0;
            for (int r = 0; r < 10; r++) {
                int[] m = original.clone();
                int[] q = original.clone();
                long start = System.nanoTime();
                mergesort(m, 0, m.length - 1, false);
                mergeTime += System.nanoTime() - start;
                quickComparisons = 0;
                start = System.nanoTime();
                quicksort(q, 0, q.length - 1, false);
                quickTime += System.nanoTime() - start;
                if (!Arrays.equals(m, q)) throw new AssertionError("Sort mismatch");
            }
            System.out.printf("%d: Merge %.4f ms, Quick %.4f ms%n",
                    size, mergeTime / 10000000.0, quickTime / 10000000.0);
        }

        System.out.println("\nQ5: Insertion sort on sorted array");
        int[] result = insertionSort(sorted.clone());
        System.out.println("Shifts: " + result[1]);
        System.out.println("Comparisons: " + result[0]);

        System.out.println("\nQ6: Operation comparison");
        int[] data = {9, 5, 1, 4, 3, 8, 2, 7, 6, 10};
        int[] b = data.clone(), s = data.clone(), in = data.clone();
        printOperations("Bubble", bubbleSort(b));
        printOperations("Selection", selectionSort(s));
        printOperations("Insertion", insertionSort(in));
        System.out.println("Bubble result: " + Arrays.toString(b));
        System.out.println("Selection result: " + Arrays.toString(s));
        System.out.println("Insertion result: " + Arrays.toString(in));
    }
}
