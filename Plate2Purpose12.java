import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * PLATE 2 PURPOSE 12
 * Console-based Food Rescue and Distribution Management System.
 * Java 21 | Local object-file storage | Tracking ID | Chennai locality validation
 */
public class Plate2Purpose12 {
    private static final DateTimeFormatter TRACK_TIME =
            DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a");
    private static final DateTimeFormatter ARRIVAL_TIME =
            DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");

    private static String nowStamp() {
        return LocalDateTime.now().format(TRACK_TIME);
    }

    private static final String DATA_FILE =
            System.getProperty("user.home") + File.separator + "plate2purpose12-data.ser";

    private final Scanner sc = new Scanner(System.in);
    private AppData data;

    interface Identifiable extends Serializable {
        String getId();
    }

    static abstract class Person implements Identifiable {
        private static final long serialVersionUID = 1L;
        private final String id, name, phone, address, area;

        Person(String id, String name, String phone, String address, String area) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.address = address;
            this.area = area;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getArea() { return area; }
    }

    static class Hotel extends Person {
        private static final long serialVersionUID = 1L;
        private final String contactPerson;
        private final double serviceFee;

        Hotel(String id, String name, String phone, String address, String area,
        String contactPerson, double serviceFee) {
            super(id, name, phone, address, area);
            this.contactPerson = contactPerson;
            this.serviceFee = serviceFee;
        }

        public double getServiceFee() { return serviceFee; }
        public String getContactPerson() { return contactPerson; }
    }

    static class NGO extends Person {
        private static final long serialVersionUID = 1L;
        private final String type, foodPreference;
        private final int capacity;

        NGO(String id, String name, String phone, String address, String area,
            String type, String foodPreference, int capacity) {
            super(id, name, phone, address, area);
            this.type = type;
            this.foodPreference = foodPreference;
            this.capacity = capacity;
        }

        public String getType() { return type; }
        public String getFoodPreference() { return foodPreference; }
        public int getCapacity() { return capacity; }
    }

    static class Volunteer extends Person {
        private static final long serialVersionUID = 1L;
        private final String role;
        private boolean available = true;
        private double earnings;

        Volunteer(String id, String name, String phone, String address, String area, String role) {
            super(id, name, phone, address, area);
            this.role = role;
        }

        public String getRole() { return role; }
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean value) { available = value; }
        public double getEarnings() { return earnings; }
        public void setEarnings(double value) { earnings = value; }
    }

    static class OrderItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String name;
        private final String category;
        private final int quantity;

        OrderItem(String name, String category, int quantity) {
            this.name = name;
            this.category = category;
            this.quantity = quantity;
        }

        public String getName() { return name; }
        public String getCategory() { return category; }
        public int getQuantity() { return quantity; }
    }

    enum FoodStatus { AVAILABLE, ALLOCATED, DELIVERED, EXPIRED }

    static class FoodDonation implements Identifiable {
        private static final long serialVersionUID = 2L;
        private final String id, hotelId, foodName, category, area, preparedAt, deadline;
        private final String createdAt = nowStamp();
        private final int quantity;
        private String deliveryId;
        private FoodStatus status = FoodStatus.AVAILABLE;
        private List<OrderItem> orderItems = new ArrayList<>();

        FoodDonation(String id, String hotelId, String foodName, String category, int quantity,
                    String area, String preparedAt, String deadline) {
            this.id = id;
            this.hotelId = hotelId;
            this.foodName = foodName;
            this.category = category;
            this.quantity = quantity;
            this.area = area;
            this.preparedAt = preparedAt;
            this.deadline = deadline;
        }

        public String getId() { return id; }
        public String getHotelId() { return hotelId; }
        public String getDeliveryId() { return deliveryId; }
        public void setDeliveryId(String value) { deliveryId = value; }
        public String getFoodName() { return foodName; }
        public String getCategory() { return category; }
        public int getQuantity() { return quantity; }
        public String getArea() { return area; }
        public String getPreparedAt() { return preparedAt; }
        public String getDeadline() { return deadline; }
        public String getCreatedAt() {
            return createdAt == null ? "Timestamp unavailable (older record)" : createdAt;
        }
        public FoodStatus getStatus() { return status; }
        public void setStatus(FoodStatus value) { status = value; }

        public List<OrderItem> getOrderItems() {
            if (orderItems == null) orderItems = new ArrayList<>();
            return orderItems;
        }

        public void setOrderItems(List<OrderItem> items) {
            orderItems = new ArrayList<>(items);
        }
    }

    enum DeliveryStatus { VOLUNTEER_ASSIGNED, PICKED_UP, IN_TRANSIT, DELIVERED }

    static class Delivery implements Identifiable {
        private static final long serialVersionUID = 2L;
        private final String id, donationId, ngoId, volunteerId;
        private final int quantity;
        private DeliveryStatus status = DeliveryStatus.VOLUNTEER_ASSIGNED;
        private List<String> trackingUpdates = new ArrayList<>();
        private LocalDateTime expectedArrival;

        Delivery(String id, String donationId, String ngoId, String volunteerId, int quantity) {
            this.id = id;
            this.donationId = donationId;
            this.ngoId = ngoId;
            this.volunteerId = volunteerId;
            this.quantity = quantity;
        }

        public String getId() { return id; }
        public String getDonationId() { return donationId; }
        public String getNgoId() { return ngoId; }
        public String getVolunteerId() { return volunteerId; }
        public int getQuantity() { return quantity; }
        public DeliveryStatus getStatus() { return status; }
        public void setStatus(DeliveryStatus value) { status = value; }
        public LocalDateTime getExpectedArrival() { return expectedArrival; }
        public void setExpectedArrival(LocalDateTime value) { expectedArrival = value; }

        public List<String> getTrackingUpdates() {
            if (trackingUpdates == null) trackingUpdates = new ArrayList<>();
            return trackingUpdates;
        }

        public void addTrackingUpdate(String message) {
            getTrackingUpdates().add(nowStamp() + " | " + message);
        }
    }

    static class AppData implements Serializable {
        private static final long serialVersionUID = 2L;
        List<Hotel> hotels = new ArrayList<>();
        List<NGO> ngos = new ArrayList<>();
        List<Volunteer> volunteers = new ArrayList<>();
        List<FoodDonation> donations = new ArrayList<>();
        List<Delivery> deliveries = new ArrayList<>();
        Set<String> usedIds = new HashSet<>();
        List<String> activity = new ArrayList<>();
    }

    static class Storage {
        static AppData load() {
            File file = new File(DATA_FILE);
            if (!file.exists()) return new AppData();

            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                Object obj = in.readObject();
                if (obj instanceof AppData appData) return appData;
            } catch (Exception ex) {
                System.out.println("Saved data could not be loaded. Starting with fresh data.");
            }
            return new AppData();
        }

        static void save(AppData data) {
            File file = new File(DATA_FILE);
            File parent = file.getParentFile();

            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                System.out.println("Could not create the data folder: " + parent.getAbsolutePath());
                return;
            }

            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
                out.writeObject(data);
            } catch (IOException ex) {
                System.out.println("Could not save data: " + ex.getMessage());
            }
        }
    }

    private static final String[] CHENNAI_AREAS = {
        "Adyar", "Anna Nagar", "Ashok Nagar", "Avadi", "Chromepet", "Egmore",
        "Guindy", "Kelambakkam", "Kilpauk", "Kodambakkam", "Kolathur", "Madhavaram",
        "Medavakkam", "Mylapore", "Nanganallur", "Pallavaram", "Perambur", "Porur",
        "Royapettah", "Saidapet", "Sholinganallur", "Tambaram", "T Nagar",
        "Thoraipakkam", "Triplicane", "Velachery"
    };

    private static final String[][] MENU_ITEMS = {
        {"1", "Idli", "V"},
        {"2", "Pongal", "V"},
        {"3", "Poori Masala", "V"},
        {"4", "Vegetarian Meals", "V"},
        {"5", "Sambar Rice", "V"},
        {"6", "Curd Rice", "V"},
        {"7", "Lemon Rice", "V"},
        {"8", "Tomato Rice", "V"},
        {"9", "Chapati and Kurma", "V"},
        {"10", "Vegetable Biryani", "V"},
        {"11", "Egg Rice", "NV"},
        {"12", "Chicken Biryani", "NV"},
        {"13", "Chicken Meals", "NV"},
        {"14", "Fish Curry Meals", "NV"},
        {"15", "Chicken Fried Rice", "NV"}
    };

    private String newId(String prefix) {
        String id;
        do {
            id = prefix + String.format("%04d", new Random().nextInt(10000));
        } while (data.usedIds.contains(id));
        data.usedIds.add(id);
        return id;
    }

    private void save() {
        Storage.save(data);
    }

    private String input(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private String required(String prompt) {
        while (true) {
            String value = input(prompt);
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty. Try again.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(input(prompt));
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
                // Re-prompt below.
            }
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    private double readDouble(String prompt, double min, double max) {
        while (true) {
            try {
                double value = Double.parseDouble(input(prompt));
                if (Double.isFinite(value) && value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
                // Re-prompt below.
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    private void line() {
        System.out.println("================================================================================");
    }

    /* Prints complete cell values and calculates column widths automatically.
       Long names such as "Community kitchen" are never cut off. */
    private void printTable(String[] headers, List<String[]> rows) {
        int[] widths = new int[headers.length];
        for (int c = 0; c < headers.length; c++) widths[c] = headers[c].length();
        for (String[] row : rows) {
            for (int c = 0; c < headers.length; c++) {
                String value = c < row.length && row[c] != null ? row[c] : "";
                widths[c] = Math.max(widths[c], value.length());
            }
        }

        StringBuilder format = new StringBuilder();
        for (int width : widths) format.append("%-").append(width).append("s | ");
        String rowFormat = format.substring(0, format.length() - 3) + "%n";
        StringBuilder separator = new StringBuilder();
        for (int width : widths) {
            separator.append("-".repeat(width)).append("-+-");
        }
        String divider = separator.substring(0, separator.length() - 3);

        System.out.printf(rowFormat, (Object[]) headers);
        System.out.println(divider);
        for (String[] row : rows) System.out.printf(rowFormat, (Object[]) row);
    }

    private void pause() {
        System.out.println();
        input("Press ENTER to continue...");
    }

    private void seedDataIfNeeded() {
        if (!data.hotels.isEmpty() || !data.ngos.isEmpty() || !data.volunteers.isEmpty()
                || !data.donations.isEmpty() || !data.deliveries.isEmpty()) return;

        String[] hotelNames = {
            "Saravana Bhavan", "Sangeetha Veg Restaurant", "Murugan Idli Shop",
            "Adyar Ananda Bhavan", "Ratna Cafe", "Buhari Hotel",
            "Anjappar Chettinad Restaurant", "Junior Kuppanna", "Ponnusamy Hotel",
            "Dindigul Thalappakatti", "Hotel Crescent", "Palmshore Restaurant",
            "The Grand Sweets and Snacks", "A2B", "Geetham Veg Restaurant",
            "Hotel Sri Krishna", "Kumarakom Restaurant", "Mathsya",
            "Cream Centre", "Wangs Kitchen", "Coal Barbecues", "Barbeque Nation",
            "Nair Mess", "Ammi's Biryani", "Kakada Ramprasad"
        };

        String[] recipientNames = {
            "Anbu Illam", "Nambikkai Children Centre", "Udhavum Karangal",
            "Chennai Community Kitchen", "Makkal Nala Maiyam", "New Life Shelter",
            "Annai Home", "Little Stars Care Centre", "Hope for All Foundation",
            "Vetri Senior Care Home", "Karunai Illam", "Pasumai Community Centre",
            "Nesam Welfare Centre", "Thunai Food Support Centre", "Aarudhal Shelter",
            "Pudhu Vazhvu Centre", "Siragugal Children Home", "Iniya Illam",
            "Uyir Trust", "Nanbargal Community Kitchen", "Aram Welfare Home",
            "Anandham Senior Home", "Vazhkai Foundation", "Thendral Care Centre",
            "Oli Children Support Centre"
        };

        String[] volunteerNames = {
            "Arun Kumar", "Priya S", "Karthik R", "Divya M", "Sathish K",
            "Meena R", "Vignesh P", "Kavitha T", "Naveen S", "Aishwarya G",
            "Bala Murugan", "Harini V", "Suresh B", "Nithya R", "Praveen M",
            "Deepa K", "Manoj A", "Janani P", "Rahul S", "Swetha N",
            "Gokul R", "Monisha D", "Dinesh V", "Keerthana S", "Surya K"
        };

        String[] recipientTypes = {
            "NGO", "Orphanage", "Old-age home", "Community kitchen", "Shelter"
        };

        for (int i = 0; i < 25; i++) {
            String area = CHENNAI_AREAS[i % CHENNAI_AREAS.length];
            data.hotels.add(new Hotel(newId("HOT"), hotelNames[i],
                    "-PHONE-HOT-" + String.format("%02d", i + 1),
                    "Address to be verified, " + area + ", Chennai",
                    area, "Contact " + (i + 1), 0));

            String ngoArea = CHENNAI_AREAS[(i + 3) % CHENNAI_AREAS.length];
            data.ngos.add(new NGO(newId("NGO"), recipientNames[i],
                    "-PHONE-NGO-" + String.format("%02d", i + 1),
                    "Recipient address to be verified, " + ngoArea + ", Chennai",
                    ngoArea, recipientTypes[i % recipientTypes.length],
                    i % 3 == 0 ? "V" : "Any", 100 + i * 20));

            String volunteerArea = CHENNAI_AREAS[(i + 6) % CHENNAI_AREAS.length];
            String[] roles = {"Food collection", "Delivery", "Coordinator"};
            data.volunteers.add(new Volunteer(newId("VOL"), volunteerNames[i],
                    "-PHONE-VOL-" + String.format("%02d", i + 1),
                    "Volunteer address, " + volunteerArea + ", Chennai",
                    volunteerArea, roles[i % roles.length]));
        }

        for (int i = 0; i < 25; i++) {
            Hotel hotel = data.hotels.get(i);
            FoodDonation donation = new FoodDonation(newId("FD"), hotel.getId(),
                    i % 2 == 0 ? "Cooked rice and sambar" : "Variety rice meal packs",
                    i % 2 == 0 ? "V" : "NV", 40 + i * 5, hotel.getArea(),
                    "12:00 PM", "Today 6:00 PM");
            donation.setDeliveryId(newId("DL"));
            data.donations.add(donation);
        }

        for (int i = 0; i < 25; i++) {
            FoodDonation donation = data.donations.get(i);
            NGO ngo = data.ngos.get(i);
            Volunteer volunteer = data.volunteers.get(i);
            int quantity = Math.min(donation.getQuantity(), ngo.getCapacity());

            Delivery delivery = new Delivery(donation.getDeliveryId(), donation.getId(),
                    ngo.getId(), volunteer.getId(), quantity);
            delivery.addTrackingUpdate("Order assigned to a volunteer; awaiting pickup.");
            delivery.setExpectedArrival(LocalDateTime.now().plusMinutes(60 + (i % 4) * 15));
            data.deliveries.add(delivery);
            donation.setStatus(FoodStatus.ALLOCATED);
            volunteer.setAvailable(false);
        }

        data.activity.add("Initial records loaded in the main modules.");
    }

    private void dashboard() {
        int delivered = 0;
        int pending = 0;

        for (Delivery d : data.deliveries) {
            if (d.getStatus() == DeliveryStatus.DELIVERED) delivered++;
            else pending++;
        }

        line();
        System.out.println("                         PLATE 2 PURPOSE 12 - DASHBOARD");
        line();
        System.out.printf("%-28s : %d%n", "Hotels registered", data.hotels.size());
        System.out.printf("%-28s : %d%n", "Recipients registered", data.ngos.size());
        System.out.printf("%-28s : %d%n", "Volunteers registered", data.volunteers.size());
        System.out.printf("%-28s : %d%n", "Food donations", data.donations.size());
        System.out.printf("%-28s : %d%n", "Deliveries completed", delivered);
        System.out.printf("%-28s : %d%n", "Pending deliveries", pending);
        line();
    }

    private void listHotels() {
        line();
        System.out.println("HOTEL / RESTAURANT RECORDS");
        line();
        List<String[]> rows = new ArrayList<>();
        for (Hotel h : data.hotels) {
            rows.add(new String[]{h.getId(), h.getName(), h.getPhone(), h.getArea(),
                    String.format("%.2f", h.getServiceFee())});
        }
        printTable(new String[]{"HOTEL ID", "HOTEL NAME", "CONTACT", "AREA", "FEE (Rs.)"}, rows);
        if (rows.isEmpty()) System.out.println("No hotel records found.");
        line();
    }

    private void listNGOs() {
        line();
        System.out.println("NGO / RECIPIENT RECORDS");
        line();
        List<String[]> rows = new ArrayList<>();
        for (NGO n : data.ngos) {
            rows.add(new String[]{n.getId(), n.getName(), n.getType(), n.getArea(),
                    n.getFoodPreference(), String.valueOf(n.getCapacity())});
        }
        printTable(new String[]{"NGO ID", "RECIPIENT NAME", "TYPE", "AREA", "FOOD PREFERENCE", "CAPACITY"}, rows);
        if (rows.isEmpty()) System.out.println("No recipient records found.");
        line();
    }

    private void listVolunteers() {
        line();
        System.out.println("VOLUNTEER RECORDS");
        line();
        List<String[]> rows = new ArrayList<>();
        for (Volunteer v : data.volunteers) {
            rows.add(new String[]{v.getId(), v.getName(), v.getPhone(), v.getArea(), v.getRole(),
                    v.isAvailable() ? "Available" : "Assigned"});
        }
        printTable(new String[]{"VOL ID", "VOLUNTEER NAME", "CONTACT", "AREA", "ROLE", "AVAILABILITY"}, rows);
        if (rows.isEmpty()) System.out.println("No volunteer records found.");
        line();
    }

    private void listDonations() {
        line();
        System.out.println("FOOD DONATIONS / ORDERS");
        line();
        List<String[]> rows = new ArrayList<>();
        for (FoodDonation d : data.donations) {
            rows.add(new String[]{d.getId(), d.getDeliveryId() == null ? "Pending" : d.getDeliveryId(),
                    d.getHotelId(), d.getFoodName(), d.getCategory(), d.getStatus().toString()});
        }
        printTable(new String[]{"DONATION ID", "TRACKING ID", "HOTEL ID", "FOOD ITEMS", "CATEGORY", "STATUS"}, rows);
        if (rows.isEmpty()) System.out.println("No donations found.");
        line();
    }

    private void listDeliveries() {
        line();
        System.out.println("DELIVERY RECORDS");
        line();
        List<String[]> rows = new ArrayList<>();
        for (Delivery d : data.deliveries) {
            rows.add(new String[]{d.getId(), d.getDonationId(), d.getNgoId(), d.getVolunteerId(),
                    String.valueOf(d.getQuantity()), d.getStatus().toString()});
        }
        printTable(new String[]{"TRACKING ID", "DONATION ID", "RECIPIENT ID", "VOLUNTEER ID", "MEALS", "STATUS"}, rows);
        if (rows.isEmpty()) System.out.println("No deliveries found.");
        line();
    }

    private void addHotel() {
        System.out.println("\nREGISTER A HOTEL / RESTAURANT");
        String name = required("Hotel name: ");
        String phone = required("Contact number: ");
        String area = chooseChennaiArea("Select hotel locality");
        String address = required("Full address: ");
        String contact = required("Contact person: ");
        double fee = readDouble("Service fee per successful rescue (Rs.): ", 0, 1000000);

        data.hotels.add(new Hotel(newId("HOT"), name, phone, address, area, contact, fee));
        System.out.println("Hotel registered successfully.");
    }

    private void addNGO() {
        System.out.println("\nREGISTER A RECIPIENT");
        String name = required("Organisation name: ");
        String type = required("Type (NGO / Orphanage / Old-age home / Community kitchen / Shelter): ");
        String phone = required("Contact number: ");
        String area = chooseChennaiArea("Select recipient locality");
        String address = required("Full address: ");
        String preferenceInput = required("Food preference (V / NV / Any): ");
        String preference = preferenceInput.equalsIgnoreCase("Any")
                ? "Any" : normalizeFoodCode(preferenceInput);

        if (preference == null) {
            System.out.println("Enter V, NV or Any.");
            return;
        }

        int capacity = readInt("Maximum meal capacity: ", 1, 100000);
        data.ngos.add(new NGO(newId("NGO"), name, phone, address, area,
                type, preference, capacity));
        System.out.println("Recipient registered successfully.");
    }

    private void addVolunteer() {
        System.out.println("\nREGISTER A VOLUNTEER");
        String name = required("Volunteer name: ");
        String phone = required("Contact number: ");
        String area = chooseChennaiArea("Select volunteer home locality");
        String address = required("Full address: ");
        String role = required("Role (Food collection / Delivery / Coordinator): ");

        data.volunteers.add(new Volunteer(newId("VOL"), name, phone, address, area, role));
        System.out.println("Volunteer registered successfully.");
    }

    private Hotel findHotel(String id) {
        for (Hotel h : data.hotels)
            if (h.getId().equalsIgnoreCase(id)) return h;
        return null;
    }

    private NGO findNGO(String id) {
        for (NGO n : data.ngos)
            if (n.getId().equalsIgnoreCase(id)) return n;
        return null;
    }

    private Volunteer findVolunteer(String id) {
        for (Volunteer v : data.volunteers)
            if (v.getId().equalsIgnoreCase(id)) return v;
        return null;
    }

    private FoodDonation findDonation(String id) {
        for (FoodDonation d : data.donations)
            if (d.getId().equalsIgnoreCase(id)) return d;
        return null;
    }

    private Delivery findDelivery(String id) {
        for (Delivery d : data.deliveries)
            if (d.getId().equalsIgnoreCase(id)) return d;
        return null;
    }

    private String normalizeFoodCode(String value) {
        if (value == null) return null;
        String code = value.trim().toUpperCase(Locale.ROOT);

        if (code.equals("V") || code.equals("VEG") || code.equals("VEGETARIAN")) return "V";
        if (code.equals("NV") || code.equals("NON-VEG") || code.equals("NONVEG")
                || code.equals("NON-VEGETARIAN")) return "NV";

        return null;
    }

    private void showMenuItems() {
        line();
        System.out.println("AVAILABLE FOOD MENU");
        line();
        System.out.printf("%-5s | %-32s | %-15s%n", "NO.", "FOOD ITEM", "CATEGORY");
        line();

        for (String[] item : MENU_ITEMS) {
            System.out.printf("%-5s | %-32s | %-15s%n",
                    item[0], item[1], item[2].equals("V") ? "Vegetarian" : "Non-Vegetarian");
            System.out.println();
        }

        line();
    }

    private void addDonation() {
        if (data.hotels.isEmpty()) {
            System.out.println("Register a hotel first.");
            return;
        }

        listHotels();
        Hotel hotel = findHotel(required("Enter the Hotel ID: "));

        if (hotel == null) {
            System.out.println("Invalid Hotel ID. Order was not placed.");
            return;
        }

        System.out.println("\nHOTEL SELECTED: " + hotel.getName());
        System.out.println("LOCALITY       : " + hotel.getArea() + ", Chennai");

        List<OrderItem> selectedItems = new ArrayList<>();
        int totalMeals = 0;
        boolean addMore = true;

        while (addMore) {
            showMenuItems();
            int itemNumber = readInt("Choose food item number: ", 1, MENU_ITEMS.length);
            String[] chosen = MENU_ITEMS[itemNumber - 1];

            boolean alreadyAdded = false;
            for (OrderItem item : selectedItems) {
                if (item.getName().equalsIgnoreCase(chosen[1])) {
                    alreadyAdded = true;
                    break;
                }
            }

            if (alreadyAdded) {
                System.out.println("This item is already in the order. Choose another item.");
                continue;
            }

            int quantity = readInt("Enter quantity for " + chosen[1] + ": ", 1, 100000);
            selectedItems.add(new OrderItem(chosen[1], chosen[2], quantity));
            totalMeals += quantity;

            String more = input("Would you like to add another menu item? (Y/N): ");
            addMore = more.equalsIgnoreCase("Y") || more.equalsIgnoreCase("YES");
        }

        if (selectedItems.isEmpty()) {
            System.out.println("No menu items selected. Order cancelled.");
            return;
        }

        StringBuilder foodNames = new StringBuilder();
        boolean hasVeg = false;
        boolean hasNonVeg = false;

        for (OrderItem item : selectedItems) {
            if (foodNames.length() > 0) foodNames.append(", ");
            foodNames.append(item.getName()).append(" x ").append(item.getQuantity());
            if (item.getCategory().equals("V")) hasVeg = true;
            else hasNonVeg = true;
        }

        String category = hasVeg && hasNonVeg ? "MIXED" : (hasVeg ? "V" : "NV");
        String availableFrom = required("Food availability FROM time (e.g., 2:00 PM): ");
        String availableUntil = required("Food availability UNTIL time (e.g., 5:30 PM): ");

        FoodDonation donation = new FoodDonation(newId("FD"), hotel.getId(),
                foodNames.toString(), category, totalMeals, hotel.getArea(),
                availableFrom, availableUntil);
        donation.setOrderItems(selectedItems);
        donation.setDeliveryId(newId("DL"));
        data.donations.add(donation);
        data.activity.add(nowStamp() + " | Order " + donation.getDeliveryId()
                + " placed by " + hotel.getName());

        line();
        System.out.println("                  ORDER PLACED SUCCESSFULLY");
        line();
        System.out.printf("%-22s : %s%n", "Hotel name", hotel.getName());
        System.out.printf("%-22s : %s%n", "Hotel ID", hotel.getId());
        System.out.printf("%-22s : %s%n", "Order / Tracking ID", donation.getDeliveryId());
        System.out.printf("%-22s : %s%n", "Donation ID", donation.getId());
        System.out.println("\nSELECTED FOOD ITEMS");

        for (OrderItem item : selectedItems) {
            System.out.printf("  %-27s | %-15s | %5d meals%n",
                    item.getName(),
                    item.getCategory().equals("V") ? "Vegetarian" : "Non-Vegetarian",
                    item.getQuantity());
        }

        line();
        System.out.printf("%-22s : %d meals%n", "Total quantity", totalMeals);
        System.out.printf("%-22s : %s%n", "Available from", availableFrom);
        System.out.printf("%-22s : %s%n", "Available until", availableUntil);
        System.out.printf("%-22s : %s%n", "Order placed at", donation.getCreatedAt());
        line();
        System.out.println("Keep your Order / Tracking ID to view progress in Option 7.");
        System.out.println("Expected delivery time will appear after a recipient and volunteer are assigned.");
    }

    private List<NGO> findMatches(FoodDonation donation) {
        List<NGO> matches = new ArrayList<>();

        for (NGO ngo : data.ngos) {
            String preference = ngo.getFoodPreference();
            boolean compatible;

            if (preference.equalsIgnoreCase("Any")) {
                compatible = true;
            } else if (donation.getCategory().equals("MIXED")) {
                compatible = false;
            } else {
                compatible = normalizeFoodCode(preference) != null
                        && normalizeFoodCode(preference).equals(donation.getCategory());
            }

            if (ngo.getCapacity() > 0 && compatible) matches.add(ngo);
        }

        matches.sort((a, b) -> Integer.compare(
                matchScore(donation, b), matchScore(donation, a)));
        return matches;
    }

    private int matchScore(FoodDonation donation, NGO ngo) {
        return (donation.getArea().equalsIgnoreCase(ngo.getArea()) ? 50 : 0)
                + Math.min(50, ngo.getCapacity());
    }

    private void showMatches() {
        listDonations();
        FoodDonation donation = findDonation(required("Enter Donation ID to find matches: "));

        if (donation == null) {
            System.out.println("Invalid Donation ID.");
            return;
        }

        List<NGO> matches = findMatches(donation);
        line();
        System.out.println("SUGGESTED RECIPIENTS");
        line();

        if (matches.isEmpty()) {
            System.out.println("No suitable recipients found.");
            return;
        }

        for (NGO n : matches) {
            System.out.printf("%-9s | %-28.28s | %-15s | Capacity: %-6d | Score: %d%n",
                    n.getId(), n.getName(), n.getArea(), n.getCapacity(),
                    matchScore(donation, n));
            System.out.println();
        }
    }

    private long estimatedTravelMinutes(String fromArea, String toArea) {
        if (fromArea.equalsIgnoreCase(toArea)) return 30;

        int from = areaIndex(fromArea);
        int to = areaIndex(toArea);

        if (from < 0 || to < 0) return 75;

        int difference = Math.abs(from - to);
        return Math.min(120, 40 + difference * 3L);
    }

    private int areaIndex(String area) {
        for (int i = 0; i < CHENNAI_AREAS.length; i++) {
            if (CHENNAI_AREAS[i].equalsIgnoreCase(area)) return i;
        }
        return -1;
    }

    private void allocateDelivery() {
        listDonations();
        FoodDonation donation = findDonation(required("Enter Donation ID to allocate: "));

        if (donation == null) {
            System.out.println("Invalid Donation ID.");
            return;
        }

        if (donation.getStatus() != FoodStatus.AVAILABLE) {
            System.out.println("This donation is not available for allocation.");
            return;
        }

        List<NGO> matches = findMatches(donation);

        if (matches.isEmpty()) {
            System.out.println("No compatible recipient found.");
            return;
        }

        System.out.println("\nMATCHING RECIPIENTS");
        for (NGO n : matches) {
            System.out.printf("%-9s | %-28.28s | %-15s | Capacity: %d%n",
                    n.getId(), n.getName(), n.getArea(), n.getCapacity());
        }

        NGO ngo = findNGO(required("Enter Recipient ID: "));

        if (ngo == null || !matches.contains(ngo)) {
            System.out.println("Invalid or incompatible recipient.");
            return;
        }

        int max = Math.min(donation.getQuantity(), ngo.getCapacity());
        int quantity = readInt("Meals to allocate (1-" + max + "): ", 1, max);

        List<Volunteer> available = new ArrayList<>();
        for (Volunteer v : data.volunteers) {
            if (v.isAvailable()) available.add(v);
        }

        if (available.isEmpty()) {
            System.out.println("No volunteers are currently available.");
            return;
        }

        System.out.println("\nAVAILABLE VOLUNTEERS");
        for (Volunteer v : available) {
            System.out.printf("%-9s | %-22.22s | %-16s | %-15s%n",
                    v.getId(), v.getName(), v.getRole(), v.getArea());
            System.out.println();
        }

        Volunteer volunteer = findVolunteer(required("Enter Volunteer ID: "));

        if (volunteer == null || !volunteer.isAvailable()) {
            System.out.println("Invalid or unavailable volunteer.");
            return;
        }

        if (donation.getDeliveryId() == null || donation.getDeliveryId().isBlank()) {
            donation.setDeliveryId(newId("DL"));
        }

        Delivery delivery = new Delivery(donation.getDeliveryId(), donation.getId(),
                ngo.getId(), volunteer.getId(), quantity);

        long travelMinutes = estimatedTravelMinutes(donation.getArea(), ngo.getArea());
        delivery.setExpectedArrival(LocalDateTime.now().plusMinutes(travelMinutes));
        delivery.addTrackingUpdate("Order matched with recipient; volunteer assigned.");
        delivery.addTrackingUpdate("Expected travel duration calculated as approximately "
                + travelMinutes + " minutes using the locality estimate.");

        data.deliveries.add(delivery);
        donation.setStatus(FoodStatus.ALLOCATED);
        volunteer.setAvailable(false);
        data.activity.add(nowStamp() + " | Created delivery " + delivery.getId()
                + " for " + quantity + " meals.");

        line();
        System.out.println("                  DELIVERY ALLOCATED SUCCESSFULLY");
        line();
        System.out.printf("%-24s : %s%n", "Order / Tracking ID", delivery.getId());
        System.out.printf("%-24s : %s%n", "Recipient", ngo.getName());
        System.out.printf("%-24s : %s%n", "Recipient type", ngo.getType());
        System.out.printf("%-24s : %s%n", "Recipient locality", ngo.getArea());
        System.out.printf("%-24s : %s%n", "Assigned volunteer", volunteer.getName());
        System.out.printf("%-24s : %d meals%n", "Quantity allocated", quantity);
        System.out.printf("%-24s : %s%n", "Expected delivery time",
                delivery.getExpectedArrival().format(ARRIVAL_TIME));
        line();
        System.out.println("Share the Order / Tracking ID with the hotel manager.");
        System.out.println("The displayed time is an estimate based on locality, not live traffic.");
    }

    private void updateDelivery() {
        listDeliveries();
        Delivery delivery = findDelivery(required("Enter Tracking ID to update: "));

        if (delivery == null) {
            System.out.println("Invalid Tracking ID.");
            return;
        }

        DeliveryStatus nextStatus;
        String message;

        switch (delivery.getStatus()) {
            case VOLUNTEER_ASSIGNED -> {
                nextStatus = DeliveryStatus.PICKED_UP;
                message = "Food picked up from the hotel by the assigned volunteer.";
            }
            case PICKED_UP -> {
                nextStatus = DeliveryStatus.IN_TRANSIT;
                message = "Volunteer is on the way; food is in transit to the recipient.";
            }
            case IN_TRANSIT -> {
                nextStatus = DeliveryStatus.DELIVERED;
                message = "Food successfully handed over to the recipient; delivery completed.";
            }
            case DELIVERED -> {
                System.out.println("This delivery is already completed.");
                return;
            }
            default -> throw new IllegalStateException("Unknown delivery status.");
        }

        delivery.setStatus(nextStatus);

        if (nextStatus == DeliveryStatus.DELIVERED) {
            Volunteer volunteer = findVolunteer(delivery.getVolunteerId());
            if (volunteer != null) volunteer.setAvailable(true);

            FoodDonation donation = findDonation(delivery.getDonationId());
            if (donation != null) donation.setStatus(FoodStatus.DELIVERED);
        }

        delivery.addTrackingUpdate(message);
        data.activity.add(nowStamp() + " | Delivery " + delivery.getId()
                + " status changed to " + delivery.getStatus());

        System.out.println("\nSTATUS UPDATE SAVED: " + delivery.getStatus());
        System.out.println("The latest timestamped update can be viewed using Option 7.");
        System.out.println("Order / Tracking ID: " + delivery.getId());
    }

    private void expireDonation() {
        listDonations();
        FoodDonation donation = findDonation(required("Enter Donation ID to mark expired: "));

        if (donation == null) {
            System.out.println("Invalid Donation ID.");
            return;
        }

        donation.setStatus(FoodStatus.EXPIRED);
        data.activity.add(nowStamp() + " | Donation " + donation.getId() + " marked expired.");
        System.out.println("Donation marked as EXPIRED.");
    }

    private void trackOrder() {
        line();
        System.out.println("                         ORDER TRACKING / TIMELINE");
        line();
        System.out.println("Enter the Order / Tracking ID provided when the order was placed.");
        String trackingId = required("Order / Tracking ID: ");

        FoodDonation donation = null;
        for (FoodDonation item : data.donations) {
            if (item.getDeliveryId() != null
                    && item.getDeliveryId().equalsIgnoreCase(trackingId)) {
                donation = item;
                break;
            }
        }

        if (donation == null) {
            System.out.println("No order found for Tracking ID: " + trackingId);
            return;
        }

        Hotel hotel = findHotel(donation.getHotelId());
        Delivery linked = findDelivery(trackingId);

        line();
        System.out.println("                         PLATE 2 PURPOSE 12 - ORDER DETAILS");
        line();
        System.out.printf("%-25s : %s%n", "Order / Tracking ID", trackingId);
        System.out.printf("%-25s : %s%n", "Donation ID", donation.getId());
        System.out.printf("%-25s : %s%n", "Hotel name",
                hotel == null ? "Not available" : hotel.getName());
        System.out.printf("%-25s : %s%n", "Hotel ID", donation.getHotelId());
        System.out.printf("%-25s : %s%n", "Food items", donation.getFoodName());
        System.out.printf("%-25s : %d meals%n", "Total quantity", donation.getQuantity());
        System.out.printf("%-25s : %s%n", "Food category", donation.getCategory());
        System.out.printf("%-25s : %s to %s%n", "Food availability",
                donation.getPreparedAt(), donation.getDeadline());
        System.out.printf("%-25s : %s%n", "Order status", donation.getStatus());
        System.out.printf("%-25s : %s%n", "Order placed at", donation.getCreatedAt());

        if (!donation.getOrderItems().isEmpty()) {
            System.out.println("\nSELECTED MENU ITEMS");
            line();
            System.out.printf("%-30s | %-16s | %8s%n", "FOOD ITEM", "CATEGORY", "QUANTITY");
            line();

            for (OrderItem item : donation.getOrderItems()) {
                System.out.printf("%-30.30s | %-16s | %8d%n",
                        item.getName(),
                        item.getCategory().equals("V") ? "Vegetarian" : "Non-Vegetarian",
                        item.getQuantity());
            }
        }

        if (linked == null) {
            System.out.println("\nCURRENT PROGRESS : ORDER RECEIVED");
            System.out.println("Recipient matching and volunteer assignment are pending.");
            System.out.println("Expected delivery time will be available after allocation.");
        } else {
            NGO ngo = findNGO(linked.getNgoId());
            Volunteer volunteer = findVolunteer(linked.getVolunteerId());

            System.out.printf("%-25s : %s%n", "Recipient",
                    ngo == null ? "Not available" : ngo.getName());
            System.out.printf("%-25s : %s%n", "Recipient type",
                    ngo == null ? "Not available" : ngo.getType());
            System.out.printf("%-25s : %s%n", "Delivery locality",
                    ngo == null ? "Not available" : ngo.getArea());
            System.out.printf("%-25s : %s%n", "Volunteer",
                    volunteer == null ? "Not available" : volunteer.getName());
            System.out.printf("%-25s : %s%n", "Delivery status", linked.getStatus());
            System.out.printf("%-25s : %s%n", "Expected delivery time",
                    linked.getExpectedArrival() == null ? "Not recorded"
                    : linked.getExpectedArrival().format(ARRIVAL_TIME));

            System.out.println("\nTIME-STAMPED ORDER UPDATES");
            line();
            List<String> updates = linked.getTrackingUpdates();

            if (updates.isEmpty()) {
                System.out.println("No tracking events recorded yet.");
            } else {
                for (int i = 0; i < updates.size(); i++) {
                    System.out.printf("%2d. %s%n", i + 1, updates.get(i));
                }
            }

            System.out.println("\nLatest status: " + linked.getStatus());
        }

        line();
        System.out.println("STATUS FLOW: ORDER RECEIVED -> VOLUNTEER ASSIGNED -> PICKED UP");
        System.out.println("             -> IN TRANSIT -> DELIVERED");
        System.out.println("Updates shown here are the latest updates saved by the coordinator.");
        line();
    }

    private String chooseChennaiArea(String heading) {
        System.out.println("\n" + heading + " (Chennai only)");

        for (int i = 0; i < CHENNAI_AREAS.length; i++) {
            System.out.printf("%2d. %s%n", i + 1, CHENNAI_AREAS[i]);
        }

        int choice = readInt("Choose a Chennai locality: ", 1, CHENNAI_AREAS.length);
        String selected = CHENNAI_AREAS[choice - 1];
        System.out.println("Locality verified and stored: " + selected + ", Chennai");
        return selected;
    }

    private void showChennaiLocalities() {
        line();
        System.out.println("REGISTERED SERVICE RANGE: CHENNAI");
        line();

        for (String area : CHENNAI_AREAS) {
            System.out.println("- " + area);
        }

        System.out.println("New hotel, recipient and volunteer localities are selected from this list.");
        line();
    }

    private int completedDeliveries(String volunteerId) {
        int count = 0;

        for (Delivery delivery : data.deliveries) {
            if (delivery.getVolunteerId().equals(volunteerId)
                    && delivery.getStatus() == DeliveryStatus.DELIVERED) {
                count++;
            }
        }

        return count;
    }

    private void reports() {
        int delivered = 0;
        int pending = 0;
        int meals = 0;

        for (Delivery delivery : data.deliveries) {
            if (delivery.getStatus() == DeliveryStatus.DELIVERED) {
                delivered++;
                meals += delivery.getQuantity();
            } else {
                pending++;
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("\n================================================================================\n")
            .append("                         PLATE 2 PURPOSE 12 - REPORT\n")
            .append("================================================================================\n\n")
            .append(String.format("  %-30s : %s%n", "Generated on",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a"))))
            .append("\n  SUMMARY\n")
            .append("  ----------------------------------------\n")
            .append(String.format("  %-30s : %10d%n", "Hotels registered", data.hotels.size()))
            .append(String.format("  %-30s : %10d%n", "Recipients registered", data.ngos.size()))
            .append(String.format("  %-30s : %10d%n", "Volunteers registered", data.volunteers.size()))
            .append(String.format("  %-30s : %10d%n", "Food donations", data.donations.size()))
            .append(String.format("  %-30s : %10d%n", "Deliveries completed", delivered))
            .append(String.format("  %-30s : %10d%n", "Pending deliveries", pending))
            .append(String.format("  %-30s : %10d%n", "Meals delivered", meals));

        report.append("\n  DONATION DETAILS\n");
        appendReportTable(report,
                new String[]{"DONATION ID", "TRACKING ID", "FOOD ITEMS", "MEALS", "STATUS"},
                donationRows());

        report.append("\n  DELIVERY DETAILS\n");
        List<String[]> deliveryRows = new ArrayList<>();
        for (Delivery delivery : data.deliveries) {
            deliveryRows.add(new String[]{delivery.getId(), delivery.getDonationId(),
                    delivery.getNgoId(), delivery.getVolunteerId(),
                    String.valueOf(delivery.getQuantity()), delivery.getStatus().toString()});
        }
        appendReportTable(report,
                new String[]{"TRACKING ID", "DONATION ID", "RECIPIENT ID", "VOLUNTEER ID", "MEALS", "DELIVERY STATUS"},
                deliveryRows);

        report.append("\n  VOLUNTEER PAYMENT SUMMARY\n")
              .append("  Payment rate: Rs. 150 per completed delivery\n");
        List<String[]> paymentRows = new ArrayList<>();
        for (Volunteer volunteer : data.volunteers) {
            int completed = completedDeliveries(volunteer.getId());
            double payment = completed * 150.0;
            volunteer.setEarnings(payment);
            paymentRows.add(new String[]{volunteer.getName(), String.valueOf(completed),
                    String.format("%.2f", payment)});
        }
        appendReportTable(report,
                new String[]{"VOLUNTEER NAME", "COMPLETED", "PAYMENT (Rs.)"}, paymentRows);

        report.append("\n  RECENT ACTIVITY (LATEST 10)\n")
            .append("  ----------------------------------------\n");
        int start = Math.max(0, data.activity.size() - 10);
        if (data.activity.isEmpty()) {
            report.append("  No activity has been recorded yet.\n");
        } else {
            for (int i = data.activity.size() - 1; i >= start; i--) {
                report.append("  ").append(data.activity.get(i)).append('\n');
            }
        }
        report.append("\n================================================================================\n");

        System.out.println(report);
        String export = input("Export this report to a text file? (Y/N): ");
        if (export.equalsIgnoreCase("Y") || export.equalsIgnoreCase("YES")) {
            File file = new File(System.getProperty("user.home"), "Plate2Purpose12-Report.txt");
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(report.toString());
                System.out.println("Report saved to: " + file.getAbsolutePath());
            } catch (IOException ex) {
                System.out.println("Report export failed: " + ex.getMessage());
            }
        }
    }

    private List<String[]> donationRows() {
        List<String[]> rows = new ArrayList<>();
        for (FoodDonation donation : data.donations) {
            rows.add(new String[]{donation.getId(),
                    donation.getDeliveryId() == null ? "Pending" : donation.getDeliveryId(),
                    donation.getFoodName(), String.valueOf(donation.getQuantity()),
                    donation.getStatus().toString()});
        }
        return rows;
    }

    private void appendReportTable(StringBuilder output, String[] headers, List<String[]> rows) {
        int[] widths = new int[headers.length];
        for (int c = 0; c < headers.length; c++) widths[c] = headers[c].length();
        for (String[] row : rows) {
            for (int c = 0; c < headers.length; c++) {
                widths[c] = Math.max(widths[c], row[c] == null ? 0 : row[c].length());
            }
        }
        StringBuilder divider = new StringBuilder("  ");
        StringBuilder format = new StringBuilder("  ");
        for (int width : widths) {
            divider.append("-".repeat(width)).append("-+-");
            format.append("%-").append(width).append("s | ");
        }
        String line = divider.substring(0, divider.length() - 3);
        String rowFormat = format.substring(0, format.length() - 3) + "%n";
        output.append(line).append('\n');
        output.append(String.format(rowFormat, (Object[]) headers));
        output.append(line).append('\n');
        for (String[] row : rows) output.append(String.format(rowFormat, (Object[]) row));
    }

    private void deleteRecord() {
        line();
        System.out.println("                         DELETE RECORD");
        line();
        printMenuOption("1.", "Hotel");
        printMenuOption("2.", "Recipient");
        printMenuOption("3.", "Volunteer");
        printMenuOption("4.", "Donation");
        printMenuOption("5.", "Delivery");
        int type = readInt("Choose record type: ", 1, 5);
        String id = required("Enter record ID: ");
        boolean removed = false;

        switch (type) {
            case 1 -> removed = data.hotels.removeIf(x -> x.getId().equalsIgnoreCase(id));
            case 2 -> removed = data.ngos.removeIf(x -> x.getId().equalsIgnoreCase(id));
            case 3 -> removed = data.volunteers.removeIf(x -> x.getId().equalsIgnoreCase(id));
            case 4 -> removed = data.donations.removeIf(x -> x.getId().equalsIgnoreCase(id));
            case 5 -> removed = data.deliveries.removeIf(x -> x.getId().equalsIgnoreCase(id));
            default -> { }
        }

        if (removed) {
            data.activity.add(nowStamp() + " | Deleted record " + id);
            System.out.println("Record deleted.");
        } else {
            System.out.println("Record ID not found.");
        }
    }

    private void printMenuOption(String number, String description) {
        System.out.printf("    %-5s  %s%n", number, description);
    }

    private void hotelsMenu() {
        line();
        System.out.println("                 HOTELS / RESTAURANTS");
        line();
        printMenuOption("1.", "View hotels");
        printMenuOption("2.", "Register hotel");
        int choice = readInt("Choose an option: ", 1, 2);

        if (choice == 1) listHotels();
        else addHotel();
    }

    private void recipientsMenu() {
        line();
        System.out.println("                    NGOs / RECIPIENTS");
        line();
        printMenuOption("1.", "View recipients");
        printMenuOption("2.", "Register recipient");
        int choice = readInt("Choose an option: ", 1, 2);

        if (choice == 1) listNGOs();
        else addNGO();
    }

    private void volunteersMenu() {
        line();
        System.out.println("                       VOLUNTEERS");
        line();
        printMenuOption("1.", "View volunteers");
        printMenuOption("2.", "Register volunteer");
        int choice = readInt("Choose an option: ", 1, 2);

        if (choice == 1) listVolunteers();
        else addVolunteer();
    }

    private void donationsMenu() {
        line();
        System.out.println("                  FOOD DONATIONS / ORDERS");
        line();
        printMenuOption("1.", "View donations / orders");
        printMenuOption("2.", "Place a food order");
        printMenuOption("3.", "Mark donation expired");
        int choice = readInt("Choose an option: ", 1, 3);

        switch (choice) {
            case 1 -> listDonations();
            case 2 -> addDonation();
            case 3 -> expireDonation();
            default -> { }
        }
    }

    private void deliveryMenu() {
        line();
        System.out.println("                   MATCHING AND DELIVERY");
        line();
        printMenuOption("1.", "View deliveries");
        printMenuOption("2.", "Find recipient matches");
        printMenuOption("3.", "Allocate donation and assign volunteer");
        printMenuOption("4.", "Update delivery status");
        int choice = readInt("Choose an option: ", 1, 4);

        switch (choice) {
            case 1 -> listDeliveries();
            case 2 -> showMatches();
            case 3 -> allocateDelivery();
            case 4 -> updateDelivery();
            default -> { }
        }
    }

    private void showMainMenu() {
        line();
        System.out.println("                                  MAIN MENU");
        line();
        printMenuOption("1.", "View Dashboard");
        printMenuOption("2.", "Hotels / Restaurants");
        printMenuOption("3.", "NGOs / Recipients");
        printMenuOption("4.", "Volunteers");
        printMenuOption("5.", "Food Donations / Place Order");
        printMenuOption("6.", "Matching and Delivery");
        printMenuOption("7.", "Hotel Order Tracking / Timeline");
        printMenuOption("8.", "Verify Chennai Service Areas");
        printMenuOption("9.", "Payments and Reports");
        printMenuOption("10.", "Delete a Record");
        printMenuOption("11.", "Save Data");
        line();
    }

    private void run() {
        data = Storage.load();
        seedDataIfNeeded();

        System.out.println();
        line();
        System.out.println("                         WELCOME TO PLATE 2 PURPOSE 12");
        System.out.println("                 FOOD RESCUE AND DISTRIBUTION MANAGEMENT SYSTEM");
        line();
        System.out.println("                 \"From surplus to service, from waste to worth.\"");
        System.out.println();

        showMainMenu();
        int choice = readInt("Enter your choice: ", 1, 11);
        System.out.println();

        switch (choice) {
            case 1 -> dashboard();
            case 2 -> hotelsMenu();
            case 3 -> recipientsMenu();
            case 4 -> volunteersMenu();
            case 5 -> donationsMenu();
            case 6 -> deliveryMenu();
            case 7 -> trackOrder();
            case 8 -> showChennaiLocalities();
            case 9 -> reports();
            case 10 -> deleteRecord();
            case 11 -> {
                save();
                System.out.println("Data saved successfully.");
            }
            default -> System.out.println("Invalid choice.");
        }

        System.out.println();
        line();
        System.out.println("Your selected operation is complete.");
        String keep = input("Save this data safely for the next run? (Y/N): ");

        if (keep.equalsIgnoreCase("Y") || keep.equalsIgnoreCase("YES")) {
            save();
            System.out.println("Data saved. It will be loaded automatically next time.");
        } else {
            System.out.println("This run's changes will not be saved for the next run.");
            System.out.println("Any previously saved data file will remain unchanged.");
        }

        System.out.println("PLATE 2 PURPOSE 12 is now closing.");
        line();
    }

    public static void main(String[] args) {
        new Plate2Purpose12().run();
    }
}
