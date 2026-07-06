import java.util.*;
import java.security.MessageDigest;

public class GmailSecureSimulator {

    static Scanner sc = new Scanner(System.in);

    static HashMap<String, User> users = new HashMap<>();
    static User currentUser = null;

    static class Email {
        String from;
        String to;
        String subject;
        String message;
        boolean starred;
        boolean read;
        boolean spam;

        Email(String from, String to, String subject, String message) {
            this.from = from;
            this.to = to;
            this.subject = subject;
            this.message = message;
            this.starred = false;
            this.read = false;

            String text = (subject + " " + message).toLowerCase();
            spam = text.contains("lottery") ||
                   text.contains("free") ||
                   text.contains("win") ||
                   text.contains("money");
        }
    }

    static class User {
        String name;
        String email;
        String password;

        ArrayList<Email> inbox = new ArrayList<>();
        ArrayList<Email> sent = new ArrayList<>();

        User(String name,String email,String password){
            this.name=name;
            this.email=email;
            this.password=password;
        }
    }

    static String hashPassword(String password){
        try{
            MessageDigest md=MessageDigest.getInstance("SHA-256");
            byte[] hash=md.digest(password.getBytes());

            StringBuilder sb=new StringBuilder();

            for(byte b:hash){
                sb.append(String.format("%02x",b));
            }

            return sb.toString();

        }catch(Exception e){
            return password;
        }
    }

    static boolean validEmail(String email){

        return email.matches("^[A-Za-z0-9+_.-]+@gmail\\.com$");

    }

    static int generateOTP(){

        Random r=new Random();

        return 100000+r.nextInt(900000);

    }

    static void register(){

        System.out.println("\n===== Register =====");

        System.out.print("Name : ");
        String name=sc.nextLine();

        String email;

        while(true){

            System.out.print("Gmail : ");
            email=sc.nextLine();

            if(validEmail(email))
                break;

            System.out.println("Invalid Gmail.");
        }

        if(users.containsKey(email)){

            System.out.println("Account already exists.");
            return;

        }

        System.out.print("Password : ");

        String pass=sc.nextLine();

        users.put(email,new User(name,email,hashPassword(pass)));

        System.out.println("Registration Successful.");

    }

    static void login(){

        System.out.println("\n===== Login =====");

        System.out.print("Gmail : ");

        String email=sc.nextLine();

        System.out.print("Password : ");

        String pass=sc.nextLine();

        User user=users.get(email);

        if(user==null){

            System.out.println("User Not Found.");
            return;

        }

        if(!user.password.equals(hashPassword(pass))){

            System.out.println("Wrong Password.");
            return;

        }

        int otp=generateOTP();

        System.out.println("OTP : "+otp);

        System.out.print("Enter OTP : ");

        int userOtp=sc.nextInt();
        sc.nextLine();

        if(userOtp==otp){

            currentUser=user;

            System.out.println("Login Successful.");

            gmailMenu();

        }else{

            System.out.println("Incorrect OTP.");

        }

    }
        // ---------------- Gmail Menu ----------------
    static void gmailMenu() {

        while (true) {

            System.out.println("\n========== Gmail ==========");
            System.out.println("1. Compose Mail");
            System.out.println("2. Inbox");
            System.out.println("3. Sent Mail");
            System.out.println("4. Search by Subject");
            System.out.println("5. Star / Unstar Mail");
            System.out.println("6. Mark Read / Unread");
            System.out.println("7. Delete Mail");
            System.out.println("8. Logout");

            System.out.print("Enter Choice : ");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid Input.");
                continue;
            }

            switch (choice) {

                case 1:
                    composeMail();
                    break;

                case 2:
                    viewInbox();
                    break;

                case 3:
                    viewSent();
                    break;

                case 4:
                    searchMail();
                    break;

                case 5:
                    starMail();
                    break;

                case 6:
                    markReadUnread();
                    break;

                case 7:
                    deleteMail();
                    break;

                case 8:
                    currentUser = null;
                    System.out.println("Logged Out Successfully.");
                    return;

                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }

    // ---------------- Compose ----------------

    static void composeMail() {

        System.out.print("To : ");
        String to = sc.nextLine();

        if (!validEmail(to)) {
            System.out.println("Invalid Gmail.");
            return;
        }

        System.out.print("Subject : ");
        String subject = sc.nextLine();

        System.out.print("Message : ");
        String message = sc.nextLine();

        Email mail = new Email(currentUser.email, to, subject, message);

        currentUser.sent.add(mail);

        if (users.containsKey(to)) {
            users.get(to).inbox.add(mail);
        }

        if (mail.spam)
            System.out.println("Warning : Spam keywords detected.");

        System.out.println("Mail Sent Successfully.");
    }

    // ---------------- Inbox ----------------

    static void viewInbox() {

        if (currentUser.inbox.isEmpty()) {

            System.out.println("Inbox Empty.");
            return;
        }

        for (int i = 0; i < currentUser.inbox.size(); i++) {

            Email e = currentUser.inbox.get(i);

            System.out.println("\nMail " + (i + 1));

            System.out.println("From : " + e.from);
            System.out.println("Subject : " + e.subject);
            System.out.println("Message : " + e.message);
            System.out.println("Read : " + e.read);
            System.out.println("Starred : " + e.starred);

            if (e.spam)
                System.out.println("Spam Mail");
        }
    }

    // ---------------- Sent ----------------

    static void viewSent() {

        if (currentUser.sent.isEmpty()) {

            System.out.println("No Sent Mails.");
            return;
        }

        for (Email e : currentUser.sent) {

            System.out.println("--------------------");
            System.out.println("To : " + e.to);
            System.out.println("Subject : " + e.subject);
            System.out.println("Message : " + e.message);
        }
    }

    // ---------------- Search ----------------

    static void searchMail() {

        System.out.print("Enter Subject : ");

        String key = sc.nextLine().toLowerCase();

        boolean found = false;

        for (Email e : currentUser.inbox) {

            if (e.subject.toLowerCase().contains(key)) {

                found = true;

                System.out.println("\nFrom : " + e.from);
                System.out.println("Subject : " + e.subject);
                System.out.println("Message : " + e.message);
            }
        }

        if (!found)
            System.out.println("No Mail Found.");
    }
        // ---------------- Star / Unstar ----------------

    static void starMail() {

        if (currentUser.inbox.isEmpty()) {
            System.out.println("Inbox Empty.");
            return;
        }

        viewInbox();

        System.out.print("Enter Mail Number : ");
        int n = Integer.parseInt(sc.nextLine());

        if (n < 1 || n > currentUser.inbox.size()) {
            System.out.println("Invalid Mail.");
            return;
        }

        Email e = currentUser.inbox.get(n - 1);

        e.starred = !e.starred;

        System.out.println(e.starred ?
                "Mail Starred." :
                "Mail Unstarred.");
    }

    // ---------------- Read / Unread ----------------

    static void markReadUnread() {

        if (currentUser.inbox.isEmpty()) {
            System.out.println("Inbox Empty.");
            return;
        }

        viewInbox();

        System.out.print("Enter Mail Number : ");
        int n = Integer.parseInt(sc.nextLine());

        if (n < 1 || n > currentUser.inbox.size()) {
            System.out.println("Invalid Mail.");
            return;
        }

        Email e = currentUser.inbox.get(n - 1);

        e.read = !e.read;

        System.out.println(e.read ?
                "Marked as Read." :
                "Marked as Unread.");
    }

    // ---------------- Delete ----------------

    static void deleteMail() {

        if (currentUser.inbox.isEmpty()) {
            System.out.println("Inbox Empty.");
            return;
        }

        viewInbox();

        System.out.print("Enter Mail Number : ");
        int n = Integer.parseInt(sc.nextLine());

        if (n < 1 || n > currentUser.inbox.size()) {
            System.out.println("Invalid Mail.");
            return;
        }

        currentUser.inbox.remove(n - 1);

        System.out.println("Mail Deleted Successfully.");
    }

    // ---------------- Main ----------------

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n===== Gmail Secure Simulator =====");

            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            System.out.print("Enter Choice : ");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            }
            catch (Exception e) {
                System.out.println("Invalid Input.");
                continue;
            }

            switch (choice) {

                case 1:
                    register();
                    break;

                case 2:
                    login();
                    break;

                case 3:
                    System.out.println("Thank You!");
                    System.exit(0);

                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }
}