import java.lang.management.*;
import java.util.ArrayList;
import java.util.List;


public class MyPrimes {


    static class PrimeCheckerThread extends Thread {
        // ตัวแปรเก็บตัวเลขที่ต้องการตรวจสอบว่าเป็นเลขเฉพาะหรือไม่
        private int numberToCheck;
        // ตัวแปรเก็บสถานะว่าเป็นเลขเฉพาะหรือไม่ (true = เป็น, false = ไม่เป็น)
        private boolean isPrime;
        // ตัวแปรเก็บตัวเลขตัวแรกที่สามารถหารลงตัวได้ (กรณีที่ไม่ใช่เลขเฉพาะ)
        private int firstDivisor;
        // ตัวแปรเก็บเวลา CPU time ที่ใช้ไปของ Thread นี้ (หน่วยนาโนวินาที)
        private long cpuTimeUsed;


        public PrimeCheckerThread(int number) {
            this.numberToCheck = number;
            // กำหนดค่าเริ่มต้นสมมติว่าเป็นเลขเฉพาะไว้ก่อน
            this.isPrime = true;
            this.firstDivisor = 1;
            this.cpuTimeUsed = 0;
        }

        public long getCpuTime() {
            // ตัวแปร bean สำหรับเรียกใช้ ManagementFactory เพื่อจัดการ Thread
            ThreadMXBean bean = ManagementFactory.getThreadMXBean();
            return bean.isCurrentThreadCpuTimeSupported() ? bean.getCurrentThreadCpuTime() : 0L;
        }

        @Override
        public void run() {
            // ตัวแปรเก็บเวลา CPU ณ จุดเริ่มต้นก่อนตรวจสอบเลข
            long startCpuTime = getCpuTime();

            // เงื่อนไขตรวจสอบว่าตัวเลขน้อยกว่า 2 หรือไม่ (เนื่องจากเลขเฉพาะต้องเริ่มที่ 2)
            if (numberToCheck < 2) {
                this.isPrime = false;
                this.firstDivisor = numberToCheck;
            } else {
                // ลูป for เพื่อหาตัวหาร ตั้งแต่ 2 ไปจนถึงรากที่สองของตัวเลข
                for (int i = 2; i <= Math.sqrt(numberToCheck); i++) {
                    // เงื่อนไขตรวจสอบว่ามีตัวเลขใดที่หารลงตัวหรือไม่
                    if (numberToCheck % i == 0) {
                        this.isPrime = false; // ไม่ใช่เลขเฉพาะ
                        this.firstDivisor = i; // เก็บค่าตัวหารนั้นไว้
                        break; // หยุดลูปทันทีเมื่อพบว่าไม่ใช่เลขเฉพาะ
                    }
                }
            }

            // คำนวณและเก็บเวลา CPU ที่ใช้ไปในการประมวลผล (เวลาสิ้นสุด - เวลาเริ่มต้น)
            this.cpuTimeUsed = getCpuTime() - startCpuTime;
        }

        // Method getter สำหรับดึงค่าตัวเลขที่ถูกตรวจสอบ
        public int getNumberToCheck() { return numberToCheck; }
        // Method getter สำหรับดึงสถานะเลขเฉพาะ
        public boolean isPrime() { return isPrime; }
        // Method getter สำหรับดึงค่าตัวหาร
        public int getFirstDivisor() { return firstDivisor; }
        // Method getter สำหรับดึงเวลา CPU time
        public long getCpuTimeUsed() { return cpuTimeUsed; }
    }


    public static void main(String[] args) {
        // เงื่อนไขตรวจสอบว่าผู้ใช้ป้อน arguments มาครบ 2 ตัวหรือไม่
        if (args.length < 2) {
            System.out.println("Please Insert 2 numbers as arguments");
            return;
        }

        // ตัวแปรเก็บเวลา Wall Clock Time ณ จุดเริ่มต้นโปรแกรม
        long startTimeNano = System.nanoTime();

        // ตัวแปรรับค่าตัวเลขเริ่มต้นจาก Command Line
        int findFrom = Integer.parseInt(args[0]);
        // ตัวแปรรับค่าตัวเลขสิ้นสุดจาก Command Line
        int findTo = Integer.parseInt(args[1]);

        // ตัวแปร List สำหรับเก็บ Thread ทั้งหมดที่ถูกสร้างขึ้น
        List<PrimeCheckerThread> threadsList = new ArrayList<>();

        // ลูป for สร้าง Thread ทีละตัวเพื่อพิจารณาตัวเลขตั้งแต่ findFrom ถึง findTo
        for (int i = findFrom; i <= findTo; i++) {
            // สร้าง Thread ใหม่สำหรับตัวเลขแต่ละตัว
            PrimeCheckerThread t = new PrimeCheckerThread(i);
            threadsList.add(t); // เก็บ Thread ไว้ใน List เพื่อใช้ประมวลผลภายหลัง
            t.start(); // สั่งให้ Thread เริ่มทำงาน
        }

        // ตัวแปรสำหรับเก็บผลรวมของเวลา CPU time ของทุก Thread
        long totalCpuTime = 0;

        // ลูป for แบบ foreach เพื่อรอให้ทุก Thread ทำงานเสร็จ และแสดงผล
        for (PrimeCheckerThread t : threadsList) {
            try {
                // รอให้ Thread นี้ทำงานให้เสร็จก่อนรันบรรทัดถัดไป
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // แสดงผลว่าตัวเลขนั้นเป็นเลขเฉพาะหรือไม่
            // เงื่อนไขตรวจสอบว่าตัวเลขไม่ใช่เลขเฉพาะหรือไม่
            if (!t.isPrime()) {
                System.out.println(t.getNumberToCheck() + " is not a prime number (first divisor:" + t.getFirstDivisor() + ")");
            } else {
                // กรณีที่เป็นเลขเฉพาะ
                System.out.println( t.getNumberToCheck() + " is a prime number");
            }
            
            // แสดงเวลา CPU Time ของแต่ละ Thread
            System.out.println(" -> CPU time for this thread: " + t.getCpuTimeUsed() + " nanoseconds\n");

            // บวกสะสมเวลา CPU Time ของ Thread นี้เข้ากับตัวแปรรวม
            totalCpuTime += t.getCpuTimeUsed();
        }

        System.out.println("*************************************************");


        //แสดงผลรวมเวลา CPU time ของทุก threads
        System.out.println("b) Total CPU time for all threads: " + totalCpuTime + " nanoseconds");

        //คำนวณและแสดงเวลา Wall Clock Time ทั้งหมดที่ใช้
        // ตัวแปรเก็บระยะเวลาจริงที่ผ่านไปตั้งแต่เริ่มรันจนจบ (Wall Clock Time)
        long taskTimeNano = System.nanoTime() - startTimeNano;
        System.out.println("c) Total Wall Clock Time: " + taskTimeNano + " nanoseconds");
    }
}