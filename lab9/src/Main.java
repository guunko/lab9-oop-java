import java.io.*;
import java.util.*;

class MyByteStreamThread extends Thread {
    private int[] arr;
    private int size;
    private int min, max;

    public MyByteStreamThread(int size, int min, int max, String name) {
        super(name);
        this.size = size;
        this.min = min;
        this.max = max;
        this.arr = new int[size];
    }

    @Override
    public void run() {
        Random rand = new Random();
        for (int i = 0; i < size; i++) {
            arr[i] = min + rand.nextInt(max - min + 1);
        }

        synchronized(System.out) {
            System.out.println("────────────────────────────────────────────");
            System.out.println(getName() + " створив масив байтів:");
            for (int i = 0; i < arr.length; i++) {
                System.out.print(arr[i] + " ");
                if ((i + 1) % 10 == 0) System.out.println();
            }
            System.out.println("\n────────────────────────────────────────────\n");
        }
    }

    public ByteArrayInputStream getStream() {
        byte[] buf = new byte[size];
        for (int i = 0; i < size; i++) {
            buf[i] = (byte) arr[i];
        }
        return new ByteArrayInputStream(buf);
    }
}

public class Main {
    public static void main(String[] args) {
        int N = 12;
        int M = 6;
        int min = 5;
        int max = 10;

        MyByteStreamThread[] threads = new MyByteStreamThread[M];
        Vector<InputStream> streams = new Vector<>();

        System.out.println("=== Початок роботи потоків ===\n");

        for (int i = 0; i < M; i++) {
            threads[i] = new MyByteStreamThread(N, min, max, "Потік-" + (i + 1));
            threads[i].start();
        }

        for (int i = 0; i < M; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            streams.add(threads[i].getStream());
        }

        Enumeration<InputStream> en = streams.elements();
        SequenceInputStream seqIn = new SequenceInputStream(en);
        BufferedInputStream bufferedIn = new BufferedInputStream(seqIn);

        synchronized(System.out) {
            System.out.println("=== Об'єднаний потік ===");
        }

        int totalCount = 0;
        int x;
        try {
            while ((x = bufferedIn.read()) != -1) {
                System.out.print(x + " ");
                totalCount++;
                if (totalCount % 20 == 0) System.out.println();
            }
            bufferedIn.close();
            seqIn.close();
            for (InputStream s : streams) {
                s.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        synchronized(System.out) {
            System.out.println("\nЗагальна кількість елементів: " + totalCount);
            System.out.println("=== Кінець роботи програми ===");
        }
    }
}
