
public class Main {
    static void mergesort(int[] arr, int si, int ei) {
        if (si >= ei) {
            return;
        }
        //divdide
        int mid = (si + ei) / 2;
        mergesort(arr, si, mid);
        mergesort(arr, mid + 1, ei);
        merge(arr, si, mid, ei);
    }

    static void merge(int[] arr, int si, int mid, int ei) {
        int merged[] = new int[ei - si + 1];
        int indx1 = si;
        int indx2 = mid + 1;
        int x = 0;
        while (indx1 <= mid && indx2 <= ei) {
            if (arr[indx1] <= arr[indx2]) {
                merged[x] = arr[indx1];
                x++;
                indx1++;
            } else {
                merged[x] = arr[indx2];
                x++;
                indx2++;
            }
        }
        //jo rehgya at the end of the arry right and left
        while (indx1 <= mid) {
            merged[x] = arr[indx1];
            x++;
            indx1++;
        }
        while (indx2 <= ei) {
            merged[x] = arr[indx2];
            x++;
            indx2++;
        }
        for (int i = 0, j = si; i < merged.length; i++, j++) {
            arr[j] = merged[i];

        }
    }


    public static void main(String[] args) {
        int[] arr3 = {5, 3, 4, 1, 2};
        Main m1 = new Main();
        Main.mergesort(arr3, 5, 2);

        int[] arr = {5, 6, 3, 8, 1};
//5,3,6,8,1
        //3,5,6,1,8  2 swaps
        //3,5,1,6,8
        //3,1568
        //  13568
        int swaps = 0;

        for (int i = 0; i < arr.length - 1; i++) {
            for (int j = 0; j < arr.length - 1 - i; j++) {
                if (arr[j] > arr[j + 1]) {
                    int temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                    swaps++;
                }

            }

        }
        for (int i = 0; i < arr.length - 1; i++) {
            System.out.println(arr[i]);
        }
        System.out.println("number of swaps are " + swaps);
//selection sort
        int[] arr1 = {5, 3, 4, 1, 2};
        int comparison = 0;
        for (int i = 0; i < arr1.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < arr1.length; j++) {
                if (arr1[j] < arr1[min]) {
                    min = j;
                }


            }
            int temp = arr1[i];
            arr1[i] = arr1[min];
            arr1[min] = temp;
            comparison++;

        }
        for (int i = 0; i < arr1.length; i++) {
            System.out.println(arr1[i]);
        }
        System.out.println("comparisons are" + comparison);


        for (int i = 0; i < arr3.length; i++) {
            System.out.println(arr3[i]);
        }
    }
}
