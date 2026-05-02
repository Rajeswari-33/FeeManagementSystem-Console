import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

interface UserRole {
    void showRole();
}

abstract class Person {
    protected int id;
    protected String name;

    Person(int id, String name) {
        this.id = id;
        this.name = name;
    }

    abstract void display();
}

class Student extends Person {

    String dept, type, phone, city;
    boolean scholarship;
    int concession;
    String residence;

    // ── FEATURE 4: Track which fee type the concession applies to ────────────
    String concessionFeeType = ""; // e.g. "tuition", "lab", "exam", etc.

    static String collegeName = "ABC Engineering College";

    // ── College location anchor: KOVILPATTI ─────────────────────────────────
    // Bus fee applies ONLY to day scholars. Hostellers never reach this method.
    // Only nearby cities are listed — far-city students are always hostellers.
    //
    //   0–20  km → ₹2,000   Kovilpatti & surroundings
    //  21–40  km → ₹4,000   Thoothukudi, Tiruchendur, Kayalpatnam
    //  41–70  km → ₹6,000   Ambasamudram, Nanguneri, Cheranmahadevi
    static int getBusFeeForCity(String city) {
        if (city == null) return 5000; // default if unknown

        switch (city.trim().toLowerCase()) {

            // ── Very close (0–20 km from Kovilpatti) ───────────────────────
            case "kovilpatti":           // college town itself → lowest fee
            case "kalugumalai":          // ~15 km
            case "ettayapuram":          // ~18 km
                return 2000;

            // ── Close (21–40 km) ────────────────────────────────────────────
            case "thoothukudi":          // ~35 km
            case "tuticorin":            // alternate name for Thoothukudi
            case "tiruchendur":          // ~38 km
            case "kayalpatnam":          // ~40 km
                return 4000;

            // ── Medium (41–70 km) ───────────────────────────────────────────
            case "ambasamudram":         // ~55 km
            case "cheranmahadevi":       // ~60 km
            case "nanguneri":            // ~65 km
            case "kadayam":              // ~62 km
                return 6000;

            // ── Unknown / unlisted city ─────────────────────────────────────
            // Students from far cities (Madurai, Chennai, etc.) are always
            // hostellers and never reach this method. Default handles any
            // unknown nearby city with a mid-range fallback.
            default:
                return 5000;
        }
    }

    Student(int id, String name, String dept, String type,
            String phone, String city, boolean scholarship, int concession,
            String residence) {

        super(id, name);
        this.dept  = dept;
        this.type  = type;
        this.phone = phone;
        this.city  = city;
        this.scholarship = scholarship;
        this.concession  = concession;
        this.residence   = residence;
    }

    void display() {
        System.out.println("\n===== STUDENT DETAILS =====");
        System.out.println("College Name : " + collegeName);
        System.out.println("Student ID   : " + id);
        System.out.println("Name         : " + name);
        System.out.println("Department   : " + dept);
        System.out.println("Type         : " + type);
        System.out.println("Residence    : " + residence);
        System.out.println("Phone        : " + phone);
        System.out.println("City         : " + city);

        // ── FEATURE 1 & 5: Only show bus fee for day scholars who are not
        //    far-distance hostellers. Hostellers never see a bus fee line. ───
        if (!residence.equalsIgnoreCase("hosteller")) {
            System.out.println("Bus Fee      : ₹" + getBusFeeForCity(city)
                               + "  (distance-based)");
        }

        System.out.println("Scholarship  : " + (scholarship ? "YES" : "NO"));
        System.out.println("Concession   : " + concession);
    }
}

class FeeStructure {

    int group1Fee, group2Fee, group3Fee;
    int managementFee, counsellingFee;
    int lab, exam, hostel, mess;
    // NOTE: 'bus' field kept for backward compatibility but actual per-student
    //       bus fee is now derived from Student.getBusFeeForCity().
    int bus;
    String dueDate;

    // ── Tuition: department group → base + admission-type add-on ────────────
    int getTuition(String dept, String type) {
        int base = 0;
        dept = dept.toLowerCase();

        // Group 1 – CSE / IT / AIDS
        if (dept.equals("cse") || dept.equals("it") || dept.equals("aids"))
            base = group1Fee;
        // Group 2 – ECE / EEE
        else if (dept.equals("ece") || dept.equals("eee"))
            base = group2Fee;
        // Group 3 – Civil / Mech (and any unlisted dept)
        else
            base = group3Fee;

        if (type.equalsIgnoreCase("management"))
            return base + managementFee;
        else
            return base + counsellingFee;
    }

    // ── Total fee per student (uses city-based bus fee) ─────────────────────
    int calculateTotal(Student s) {
        int tuition   = getTuition(s.dept, s.type);
        int studentBus = Student.getBusFeeForCity(s.city);

        // Hostellors pay hostel + mess but NOT bus.
        // Day scholars pay bus but NOT hostel / mess.
        // FEATURE 5: Far-distance hostellers also excluded from bus fee (already
        //            covered by the hosteller branch, no extra change needed).
        int total;
        if (s.residence.equalsIgnoreCase("hosteller")) {
            total = tuition + lab + exam + hostel + mess - s.concession;
        } else {
            total = tuition + lab + exam + studentBus - s.concession;
        }
        return Math.max(total, 0);
    }

    // ── Returns the fixed cap amount for a given fee type and student ────────
    // FEATURE 2: Used to enforce payment cap.
    int getFeeCap(String feeType, Student s) {
        switch (feeType.toLowerCase()) {
            case "tuition": return getTuition(s.dept, s.type);
            case "lab":     return lab;
            case "exam":    return exam;
            case "hostel":  return hostel;
            case "mess":    return mess;
            case "bus":     return Student.getBusFeeForCity(s.city);
            default:        return Integer.MAX_VALUE;
        }
    }

    // ── Show a full fee breakdown before payment ─────────────────────────────
    void displayFeeBreakdown(Student s) {
        int tuition    = getTuition(s.dept, s.type);
        int studentBus = Student.getBusFeeForCity(s.city);

        System.out.println("\n===== FEE BREAKDOWN =====");
        System.out.println("College    : " + Student.collegeName);
        System.out.println("Student    : " + s.name + "  (ID: " + s.id + ")");
        System.out.println("Department : " + s.dept + "  |  Type: " + s.type);
        System.out.println("Residence  : " + s.residence);
        System.out.println("City       : " + s.city);
        System.out.println("--------------------------");

        // ── FEATURE 4: Show concession label only against the applicable fee type ──
        System.out.println("Tuition Fee  : ₹" + tuition
                + "  (Group fee + " + s.type + " surcharge)"
                + (s.concessionFeeType.equalsIgnoreCase("tuition") && s.concession > 0
                   ? "  [Concession: -₹" + s.concession + "]" : ""));

        System.out.println("Lab Fee      : ₹" + lab
                + (s.concessionFeeType.equalsIgnoreCase("lab") && s.concession > 0
                   ? "  [Concession: -₹" + s.concession + "]" : ""));

        System.out.println("Exam Fee     : ₹" + exam
                + (s.concessionFeeType.equalsIgnoreCase("exam") && s.concession > 0
                   ? "  [Concession: -₹" + s.concession + "]" : ""));

        // ── FEATURE 1 & 5: Hostellers never see a bus fee entry ─────────────
        if (s.residence.equalsIgnoreCase("hosteller")) {
            System.out.println("Hostel Fee   : ₹" + hostel
                    + (s.concessionFeeType.equalsIgnoreCase("hostel") && s.concession > 0
                       ? "  [Concession: -₹" + s.concession + "]" : ""));
            System.out.println("Mess Fee     : ₹" + mess
                    + (s.concessionFeeType.equalsIgnoreCase("mess") && s.concession > 0
                       ? "  [Concession: -₹" + s.concession + "]" : ""));
            // FEATURE 1: No bus fee line shown for hostellers at all.
        } else {
            System.out.println("Hostel Fee   : N/A (Day Scholar)");
            System.out.println("Mess Fee     : N/A (Day Scholar)");
            System.out.println("Bus Fee      : ₹" + studentBus
                    + "  (city: " + s.city + ")"
                    + (s.concessionFeeType.equalsIgnoreCase("bus") && s.concession > 0
                       ? "  [Concession: -₹" + s.concession + "]" : ""));
        }

        // ── FEATURE 4: Only show concession summary row if fee type is set ──
        if (s.concession > 0 && !s.concessionFeeType.isEmpty()) {
            System.out.println("Concession   : -₹" + s.concession
                    + "  (applied on: " + s.concessionFeeType + ")");
        } else if (s.concession > 0) {
            // Legacy: concession fee type not specified, show as before
            System.out.println("Concession   : -₹" + s.concession);
        }

        System.out.println("--------------------------");
        System.out.println("TOTAL DUE    : ₹" + calculateTotal(s));
        System.out.println("==========================");
    }

    void fixDueDate(Scanner sc) {
        sc.nextLine();
        System.out.print("Enter Common Due Date (dd-MM-yyyy): ");
        dueDate = sc.nextLine();
        System.out.println(" Due Date Fixed!");
    }
}

class Payment {

    int tuitionPaid, labPaid, examPaid, hostelPaid, messPaid, busPaid;
    static int billCounter = 1000;

    boolean pay(String type, int amt, FeeStructure fee, Scanner sc, Student s) {

        // Residence-based restrictions
        // FEATURE 5: Any hosteller — near or far — must never pay bus fee.
        // Students from distant cities (Madurai, Ambasamudram, etc.) are
        // registered as hostellers, so this single check covers all cases.
        if (type.equals("bus") && s.residence.equalsIgnoreCase("hosteller")) {
            System.out.println("Hosteller cannot pay Bus Fee!");
            return false;
        }
        if ((type.equals("hostel") || type.equals("mess")) &&
                s.residence.equalsIgnoreCase("dayscholar")) {
            System.out.println("Dayscholar cannot pay Hostel/Mess Fee!");
            return false;
        }

        // ── FEATURE 2: Payment cap enforcement ──────────────────────────────
        // Determine how much has already been paid for this fee type.
        int alreadyPaid = 0;
        switch (type) {
            case "tuition": alreadyPaid = tuitionPaid; break;
            case "lab":     alreadyPaid = labPaid;     break;
            case "exam":    alreadyPaid = examPaid;    break;
            case "hostel":  alreadyPaid = hostelPaid;  break;
            case "mess":    alreadyPaid = messPaid;    break;
            case "bus":     alreadyPaid = busPaid;     break;
        }
        int cap       = fee.getFeeCap(type, s);
        int remaining = Math.max(cap - alreadyPaid, 0);

        if (amt > remaining) {
            System.out.println("Payment exceeds the allowed fee amount!");
            System.out.println("  Fixed fee for '" + type + "' : ₹" + cap);
            System.out.println("  Already paid              : ₹" + alreadyPaid);
            System.out.println("  Maximum you can pay now   : ₹" + remaining);
            return false;
        }
        // ── End FEATURE 2 ────────────────────────────────────────────────────

        sc.nextLine();
        System.out.print("Enter Payment Date (dd-MM-yyyy): ");
        String payDateStr = sc.nextLine();

        int fine = 0;

        try {
            SimpleDateFormat sdf  = new SimpleDateFormat("dd-MM-yyyy");
            Date due     = sdf.parse(fee.dueDate);
            Date payDate = sdf.parse(payDateStr);

            if (payDate.after(due)) {
                fine = 50;
                System.out.println(" Late Payment! Fine ₹50 added.");
            }
        } catch (Exception e) {
            System.out.println("Invalid Date!");
        }

        amt += fine;

        switch (type) {
            case "tuition": tuitionPaid += amt; break;
            case "lab":     labPaid     += amt; break;
            case "exam":    examPaid    += amt; break;
            case "hostel":  hostelPaid  += amt; break;
            case "mess":    messPaid    += amt; break;
            case "bus":     busPaid     += amt; break;
            default:
                System.out.println("Invalid Fee Type!");
                return false;
        }
        return true;
    }

    int totalPaid() {
        return tuitionPaid + labPaid + examPaid + hostelPaid + messPaid + busPaid;
    }

    // ── FEATURE 3: Helper — returns true if the given fee type is fully paid ─
    boolean isFeeTypePaid(String feeType, FeeStructure fee, Student s) {
        int cap  = fee.getFeeCap(feeType, s);
        int paid = 0;
        switch (feeType) {
            case "tuition": paid = tuitionPaid; break;
            case "lab":     paid = labPaid;     break;
            case "exam":    paid = examPaid;    break;
            case "hostel":  paid = hostelPaid;  break;
            case "mess":    paid = messPaid;    break;
            case "bus":     paid = busPaid;     break;
        }
        return paid >= cap;
    }

    void display(Student s, FeeStructure f) {

        int total   = f.calculateTotal(s);
        int paid    = totalPaid();
        int balance = Math.max(total - paid, 0);

        // ── Show full fee breakdown first ────────────────────────────────────
        f.displayFeeBreakdown(s);

        System.out.println("\n===== PAYMENT DETAILS =====");
        System.out.println("College Name : " + Student.collegeName);
        System.out.println("Student ID   : " + s.id);
        System.out.println("Student Name : " + s.name);

        System.out.println("\n--- Fee Breakdown Paid ---");
        System.out.println("Tuition : ₹" + tuitionPaid);
        System.out.println("Lab     : ₹" + labPaid);
        System.out.println("Exam    : ₹" + examPaid);
        System.out.println("Hostel  : ₹" + hostelPaid);
        System.out.println("Mess    : ₹" + messPaid);
        // ── FEATURE 1: Only show bus paid row for day scholars ───────────────
        if (!s.residence.equalsIgnoreCase("hosteller")) {
            System.out.println("Bus     : ₹" + busPaid);
        }

        System.out.println("----------------------------");
        System.out.println("Total Paid : ₹" + paid);
        System.out.println("Remaining  : ₹" + balance);
        System.out.println("Status     : " + (balance == 0 ? "PAID" : "PENDING"));
    }

    void generateReceipt(Student s, FeeStructure f) {
        billCounter++;
        System.out.println("\n===== PAYMENT RECEIPT =====");
        System.out.println("Bill Number : " + billCounter);
        display(s, f);
    }
}

class Admin implements UserRole {
    public void showRole() { System.out.println("\nLogged in as ADMIN"); }
}

class Staff implements UserRole {
    public void showRole() { System.out.println("\nLogged in as STAFF"); }
}

class StudentUser implements UserRole {
    public void showRole() { System.out.println("\nLogged in as STUDENT"); }
}

public class FinalisedFeeSystem {

    static int findStudent(ArrayList<Student> students, int id) {
        for (int i = 0; i < students.size(); i++)
            if (students.get(i).id == id)
                return i;
        return -1;
    }

    static void loadStudents(ArrayList<Student> students, ArrayList<Payment> payments) {
        try {
            BufferedReader br = new BufferedReader(new FileReader("students.csv"));
            String line;

            br.readLine(); // skip header

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                students.add(new Student(
                        Integer.parseInt(data[0].trim()),
                        data[1].trim(), data[2].trim(), data[3].trim(),
                        data[4].trim(), data[5].trim(),
                        Boolean.parseBoolean(data[6].trim()),
                        Integer.parseInt(data[7].trim()),
                        data[8].trim()
                ));

                // ── FEATURE 4: Load optional concession fee type from column 9 ──
                Student loaded = students.get(students.size() - 1);
                if (data.length > 9 && !data[9].trim().isEmpty()) {
                    loaded.concessionFeeType = data[9].trim().toLowerCase();
                }

                payments.add(new Payment());
            }

            br.close();
            System.out.println(" Students loaded from file successfully!");

        } catch (Exception e) {
            System.out.println(" No student file found! (" + e.getMessage() + ")");
        }
    }

    static void savePayment(Student s, Payment p, FeeStructure f, String feeType) {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter("payments.csv", true));

            int total   = f.calculateTotal(s);
            int paid    = p.totalPaid();
            int balance = Math.max(total - paid, 0);

            Payment.billCounter++;

            bw.write("BillNo:" + Payment.billCounter
                    + ",ID:"       + s.id
                    + ",Name:"     + s.name
                    + ",FeeType:"  + feeType
                    + ",City:"     + s.city
                    + ",BusFee:"   + Student.getBusFeeForCity(s.city)
                    + ",Paid:"     + paid
                    + ",Balance:"  + balance
                    + ",Status:"   + (balance == 0 ? "PAID" : "PENDING"));

            bw.newLine();
            bw.close();

        } catch (Exception e) {
            System.out.println("File Error! " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ArrayList<Student>  students = new ArrayList<>();
        ArrayList<Payment>  payments = new ArrayList<>();
        FeeStructure        fee      = new FeeStructure();

        loadStudents(students, payments);

        boolean feeInitialized = false;
        int role;

        do {

            System.out.println("\n===== LOGIN MENU =====");
            System.out.println("1. Admin");
            System.out.println("2. Student");
            System.out.println("3. Staff");
            System.out.println("4. Exit");

            System.out.print("Select Role: ");
            role = sc.nextInt();

            switch (role) {

                // ════════════════════════════════════════════════════════════
                case 1: // ADMIN
                // ════════════════════════════════════════════════════════════
                    new Admin().showRole();
                    int choice;

                    do {

                        System.out.println("\n===== ADMIN MENU =====");
                        System.out.println("1. Fix All Fees");
                        System.out.println("2. Fix Due Date");
                        System.out.println("3. View Student");
                        System.out.println("4. Reload Students");
                        System.out.println("5. View Fee Breakdown for Student");
                        System.out.println("6. Back");

                        choice = sc.nextInt();

                        switch (choice) {

                            case 1:
                                System.out.println("--- Group 1 (CSE/IT/AIDS) Base Fee:");
                                fee.group1Fee = sc.nextInt();

                                System.out.println("--- Group 2 (ECE/EEE) Base Fee:");
                                fee.group2Fee = sc.nextInt();

                                System.out.println("--- Group 3 (Civil/Mech) Base Fee:");
                                fee.group3Fee = sc.nextInt();

                                System.out.println("Enter Management Surcharge:");
                                fee.managementFee = sc.nextInt();

                                System.out.println("Enter Counselling Surcharge:");
                                fee.counsellingFee = sc.nextInt();

                                System.out.println("Enter Lab, Exam, Hostel, Mess fees:");
                                fee.lab    = sc.nextInt();
                                fee.exam   = sc.nextInt();
                                fee.hostel = sc.nextInt();
                                fee.mess   = sc.nextInt();

                                // Bus fee is now city-based; the global 'bus'
                                // field is kept for any legacy use.
                                System.out.println("(Bus fee is now city-based – no global bus fee needed.)");
                                System.out.println("Enter a default/fallback Bus Fee (used only if city is unknown):");
                                fee.bus = sc.nextInt();

                                feeInitialized = true;
                                System.out.println(" Fees Fixed!");
                                System.out.println(" Note: Bus fees are automatically calculated per student city.");
                                break;

                            case 2:
                                fee.fixDueDate(sc);
                                break;

                            case 3:
                                System.out.print("Enter ID: ");
                                int sid = sc.nextInt();
                                int idx = findStudent(students, sid);
                                if (idx != -1) students.get(idx).display();
                                else System.out.println("Student not found!");
                                break;

                            case 4:
                                students.clear();
                                payments.clear();
                                loadStudents(students, payments);
                                System.out.println(" Reloaded!");
                                break;

                            case 5:
                                if (!feeInitialized) {
                                    System.out.println("Fix fees first!");
                                    break;
                                }
                                System.out.print("Enter ID: ");
                                int fsid = sc.nextInt();
                                int fidx = findStudent(students, fsid);
                                if (fidx != -1)
                                    fee.displayFeeBreakdown(students.get(fidx));
                                else System.out.println("Student not found!");
                                break;
                        }

                    } while (choice != 6);
                    break;

                // ════════════════════════════════════════════════════════════
                case 2: // STUDENT
                // ════════════════════════════════════════════════════════════
                    if (!feeInitialized) {
                        System.out.println("Admin must fix fee structure first!");
                        break;
                    }

                    new StudentUser().showRole();
                    int ch;

                    do {

                        System.out.println("\n===== STUDENT MENU =====");
                        System.out.println("1. Pay Fee");
                        System.out.println("2. View Payment");
                        System.out.println("3. Receipt");
                        System.out.println("4. Back");

                        ch = sc.nextInt();

                        switch (ch) {

                            case 1:
                                System.out.print("Enter ID: ");
                                int sid   = sc.nextInt();
                                int index = findStudent(students, sid);

                                if (index == -1) {
                                    System.out.println("Student not found!");
                                    break;
                                }

                                // Show full breakdown BEFORE payment
                                fee.displayFeeBreakdown(students.get(index));
                                payments.get(index).display(students.get(index), fee);

                                sc.nextLine();
                                System.out.print("Fee Type (tuition/lab/exam/hostel/mess/bus): ");
                                String type = sc.nextLine().toLowerCase();

                                System.out.print("Amount: ");
                                int amt = sc.nextInt();

                                if (payments.get(index).pay(type, amt, fee, sc, students.get(index))) {
                                    savePayment(students.get(index), payments.get(index), fee, type);
                                    System.out.println(" Payment Done!");
                                }
                                break;

                            case 2:
                                System.out.print("Enter ID: ");
                                int id2 = sc.nextInt();
                                int i2  = findStudent(students, id2);
                                if (i2 != -1)
                                    payments.get(i2).display(students.get(i2), fee);
                                else System.out.println("Student not found!");
                                break;

                            case 3:
                                System.out.print("Enter ID: ");
                                int id3 = sc.nextInt();
                                int i3  = findStudent(students, id3);
                                if (i3 != -1)
                                    payments.get(i3).generateReceipt(students.get(i3), fee);
                                else System.out.println("Student not found!");
                                break;
                        }

                    } while (ch != 4);
                    break;

                // ════════════════════════════════════════════════════════════
                case 3: // STAFF
                // ════════════════════════════════════════════════════════════
                    if (!feeInitialized) {
                        System.out.println("Admin must fix fee structure first!");
                        break;
                    }

                    new Staff().showRole();
                    int staffChoice;

                    do {

                        System.out.println("\n===== STAFF MENU =====");
                        System.out.println("1. View Student");
                        System.out.println("2. View Payment");
                        System.out.println("3. Enter Payment");
                        System.out.println("4. View Pending Fees");
                        System.out.println("5. View Fee Breakdown");
                        System.out.println("6. Back");

                        staffChoice = sc.nextInt();

                        switch (staffChoice) {

                            case 1:
                                System.out.print("Enter ID: ");
                                int sid = sc.nextInt();
                                int idx = findStudent(students, sid);
                                if (idx != -1) students.get(idx).display();
                                else System.out.println("Student not found!");
                                break;

                            case 2:
                                System.out.print("Enter ID: ");
                                int id2 = sc.nextInt();
                                int i2  = findStudent(students, id2);
                                if (i2 != -1)
                                    payments.get(i2).display(students.get(i2), fee);
                                else System.out.println("Student not found!");
                                break;

                            case 3:
                                System.out.print("Enter ID: ");
                                int id     = sc.nextInt();
                                int index  = findStudent(students, id);

                                if (index == -1) {
                                    System.out.println("Student not found!");
                                    break;
                                }

                                // Show breakdown before staff enters payment
                                fee.displayFeeBreakdown(students.get(index));

                                sc.nextLine();
                                System.out.print("Fee Type (tuition/lab/exam/hostel/mess/bus): ");
                                String type = sc.nextLine().toLowerCase();

                                System.out.print("Amount: ");
                                int amt = sc.nextInt();

                                if (payments.get(index).pay(type, amt, fee, sc, students.get(index))) {
                                    savePayment(students.get(index), payments.get(index), fee, type);
                                    System.out.println(" Payment Done!");
                                }
                                break;

                            case 4:
                                System.out.print("Enter ID: ");
                                int pid    = sc.nextInt();
                                int pindex = findStudent(students, pid);

                                if (pindex != -1) {
                                    Student st  = students.get(pindex);
                                    Payment pay = payments.get(pindex);

                                    st.display();

                                    System.out.println("\nPending Fee Types:");

                                    // ── FEATURE 3: Only show fee type if NOT fully paid ──
                                    if (!pay.isFeeTypePaid("tuition", fee, st))
                                        System.out.println("  Tuition");
                                    if (!pay.isFeeTypePaid("lab", fee, st))
                                        System.out.println("  Lab");
                                    if (!pay.isFeeTypePaid("exam", fee, st))
                                        System.out.println("  Exam");

                                    if (st.residence.equalsIgnoreCase("hosteller")) {
                                        if (!pay.isFeeTypePaid("hostel", fee, st))
                                            System.out.println("  Hostel");
                                        if (!pay.isFeeTypePaid("mess", fee, st))
                                            System.out.println("  Mess");
                                    }

                                    // ── FEATURE 3 + 5: Bus only for day scholars, not far hostellers ──
                                    if (st.residence.equalsIgnoreCase("dayscholar")) {
                                        if (!pay.isFeeTypePaid("bus", fee, st))
                                            System.out.println("  Bus (₹"
                                                    + Student.getBusFeeForCity(st.city)
                                                    + " based on city: " + st.city + ")");
                                    }

                                    // If everything is paid, say so clearly
                                    int total   = fee.calculateTotal(st);
                                    int paid    = pay.totalPaid();
                                    if (paid >= total) {
                                        System.out.println("  (All fees fully paid — no pending items)");
                                    }

                                } else {
                                    System.out.println("Student not found!");
                                }
                                break;

                            case 5:
                                System.out.print("Enter ID: ");
                                int fsid = sc.nextInt();
                                int fidx = findStudent(students, fsid);
                                if (fidx != -1)
                                    fee.displayFeeBreakdown(students.get(fidx));
                                else System.out.println("Student not found!");
                                break;
                        }

                    } while (staffChoice != 6);
                    break;
            }

        } while (role != 4);

        System.out.println("System Closed!");
    }
}