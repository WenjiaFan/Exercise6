import java.time.LocalDate;
import java.time.Period;
import java.util.Scanner;

public class UserRegistration {
    public static final double VIP_DISCOUNT_UNDER_18_BIRTHDAY = 25.0;
    public static final double VIP_DISCOUNT_UNDER_18 = 20.0;
    public static final double VIP_BASE_FEE = 100.0;

    private String fullName;
    private String emailAddress;
    private String dateOfBirth;
    private long cardNumber;
    private String cardProvider;
    private String cardExpiryDate;
    private double feeToCharge;
    private int cvv;

    private String userType;
    private boolean emailValid;
    private boolean minorAndBirthday;
    private boolean minor;
    private boolean ageValid;
    private boolean cardNumberValid;
    private boolean cardStillValid;
    private boolean validCVV;

    private Scanner scanner;

    public UserRegistration() {
        this.scanner = new Scanner(System.in);
    }

    public void registration() {
        System.out.println("Welcome to the ERyder Registration.");
        System.out.println("Here are your two options:");
        System.out.println("1. Register as a Regular User");
        System.out.println("2. Register as a VIP User");
        System.out.print("Please enter your choice (1 or 2): ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();

        this.userType = (choice == 1) ? "Regular User" : "VIP User";

        System.out.print("Please enter your full name: ");
        this.fullName = scanner.nextLine();

        System.out.print("Please enter your email address: ");
        this.emailAddress = scanner.nextLine();
        this.emailValid = analyseEmail();

        System.out.print("Please enter your date of birth (YYYY-MM-DD): ");
        this.dateOfBirth = scanner.nextLine();
        LocalDate dob = LocalDate.parse(this.dateOfBirth);
        this.ageValid = analyseAge(dob);

        if (!this.ageValid) {
            System.out.println("Registration aborted due to invalid age.");
            scanner.close();
            System.exit(0);
        }

        System.out.println("Only Visa, MasterCard, and American Express cards are accepted.");
        System.out.print("Please enter your card number: ");
        this.cardNumber = scanner.nextLong();
        this.cardNumberValid = analyseCardNumber(this.cardNumber);

        if (!this.cardNumberValid) {
            System.out.println("Invalid card provider. Restarting registration...");
            registration();
            return;
        }

        System.out.print("Please enter your card expiry date (MM/YY): ");
        this.cardExpiryDate = scanner.next();
        this.cardStillValid = analyseCardExpiryDate(this.cardExpiryDate);

        if (!this.cardStillValid) {
            System.out.println("Card has expired. Restarting registration...");
            registration();
            return;
        }

        System.out.print("Please enter your card CVV: ");
        this.cvv = scanner.nextInt();
        this.validCVV = analyseCVV(this.cvv);

        if (!this.validCVV) {
            System.out.println("Invalid CVV. Restarting registration...");
            registration();
            return;
        }
        finalCheckpoint();
        scanner.close();
    }

    private boolean analyseEmail() {
        boolean hasAt = this.emailAddress.contains("@");
        boolean hasDot = this.emailAddress.contains(".");

        if (hasAt && hasDot) {
            System.out.println("Email is valid");
            return true;
        } else {
            System.out.println("Invalid email address. Going back to the start of the registration");
            registration();
            return false;
        }
    }

    private boolean analyseAge(LocalDate dob) {
        LocalDate currentDate = LocalDate.now();
        int age = Period.between(dob, currentDate).getYears();
        boolean isBirthday = dob.getMonth() == currentDate.getMonth() && dob.getDayOfMonth() == currentDate.getDayOfMonth();

        if (age <= 12 || age >= 120) {
            System.out.println("Looks like you are either too young or already dead. Sorry, you can't be our user. Have a nice day");
            return false;
        }

        this.minor = (age < 18);

        if (this.userType.equals("VIP User")) {
            if (isBirthday && this.minor) {
                System.out.println("Happy Birthday! You get 25% discount on the VIP subscription fee for being born today and being under 18!");
                this.minorAndBirthday = true;
            } else if (this.minor) {
                System.out.println("You get 20% discount on the VIP subscription fee for being under 18!");
            }
        }

        return true;
    }

    private boolean analyseCardNumber(long cardNumber) {
        String cardNumStr = Long.toString(cardNumber);
        int length = cardNumStr.length();
        int firstTwo = Integer.parseInt(cardNumStr.substring(0, 2));
        int firstFour = Integer.parseInt(cardNumStr.substring(0, 4));

        if ((length == 13 || length == 16) && cardNumStr.startsWith("4")) {
            this.cardProvider = "VISA";
            return true;
        }
        else if (length == 16) {
            if ((firstTwo >= 51 && firstTwo <= 55) || (firstFour >= 2221 && firstFour <= 2720)) {
                this.cardProvider = "MasterCard";
                return true;
            }
        }
        else if (length == 15 && (cardNumStr.startsWith("34") || cardNumStr.startsWith("37"))) {
            this.cardProvider = "American Express";
            return true;
        }

        return false;
    }

    private boolean analyseCardExpiryDate(String cardExpiryDate) {
        int month = Integer.parseInt(cardExpiryDate.substring(0, 2));
        int year = 2000 + Integer.parseInt(cardExpiryDate.substring(3));

        LocalDate current = LocalDate.now();
        int currentYear = current.getYear();
        int currentMonth = current.getMonthValue();
        return year > currentYear || (year == currentYear && month >= currentMonth);
    }

    private boolean analyseCVV(int cvv) {
        String cvvStr = Integer.toString(cvv);
        int length = cvvStr.length();

        return (this.cardProvider.equals("American Express") && length == 4) ||
               ((this.cardProvider.equals("VISA") || this.cardProvider.equals("MasterCard")) && length == 3);
    }

    private void finalCheckpoint() {
        boolean allValid = emailValid && ageValid && cardNumberValid && cardStillValid && validCVV;

        if (allValid) {
            chargeFees();
            System.out.println("\n" + this.toString());
        } else {
            System.out.println("Sorry, your registration was unsuccessful due to the following reason(s):");
            if (!emailValid) System.out.println("- Invalid email address");
            if (!ageValid) System.out.println("- Invalid age");
            if (!cardNumberValid) System.out.println("- Invalid card number");
            if (!cardStillValid) System.out.println("- Card has expired");
            if (!validCVV) System.out.println("- Invalid CVV");
            
            System.out.println("Restarting registration...");
            registration();
        }
    }

    private void chargeFees() {
        if (this.userType.equals("VIP User")) {
            if (this.minorAndBirthday) {
                this.feeToCharge = VIP_BASE_FEE * (1 - VIP_DISCOUNT_UNDER_18_BIRTHDAY / 100);
            } else if (this.minor) {
                this.feeToCharge = VIP_BASE_FEE * (1 - VIP_DISCOUNT_UNDER_18 / 100);
            } else {
                this.feeToCharge = VIP_BASE_FEE;
            }
        } else {
            this.feeToCharge = 0.0;
        }

        String cardNumStr = Long.toString(this.cardNumber);
        String lastFour = cardNumStr.substring(cardNumStr.length() - 4);
        System.out.printf("Thank you for your payment. A fee of %.2f has been charged to your card ending with ****%s%n", feeToCharge, lastFour);
    }


    @Override
    public String toString() {
        String cardNumStr = Long.toString(this.cardNumber);
        String censoredPart = cardNumStr.substring(0, cardNumStr.length() - 4).replaceAll(".", "*");
        String censoredNumber = censoredPart + cardNumStr.substring(cardNumStr.length() - 4);

        return String.format(
            "Registration successful! Here are your details:%n" +
            "User Type: %s%n" +
            "Full Name: %s%n" +
            "Email Address: %s%n" +
            "Date of Birth: %s%n" +
            "Card Number: %s%n" +
            "Card Provider: %s%n" +
            "Card Expiry Date: %s",
            userType, fullName, emailAddress, dateOfBirth, censoredNumber, cardProvider, cardExpiryDate
        );
    }
}