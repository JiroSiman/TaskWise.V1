// User.java
// Model class for application users.
// Demonstrates ENCAPSULATION: all fields are private, accessed via getters and setters.

public class User {

    // ENCAPSULATION: private fields - cannot be accessed directly from outside this class.
    private int id;
    private String fullName;
    private String username;
    private String password;
    private int age;

    // Constructor - initializes a User object with all details.
    public User(int id, String fullName, String username, String password) {
        this(id, fullName, username, password, 0);
    }

    public User(int id, String fullName, String username, String password, int age) {
        this.id = id;
        this.fullName = fullName == null ? "" : fullName;
        this.username = username;
        this.password = password;
        this.age = age;
    }

    // Constructor without ID - used when creating a new user before saving to database.
    public User(String fullName, String username, String password) {
        this(0, fullName, username, password);
    }

    // ENCAPSULATION: Getter methods - provide read access to private fields.
    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName == null ? "" : fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public int getAge() {
        return age;
    }

    // ENCAPSULATION: Setter methods - provide controlled write access to private fields.
    public void setId(int id) {
        this.id = id;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName == null ? "" : fullName;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setAge(int age) {
        this.age = age;
    }

    // Returns only the first name extracted from the full name.
    // Used for the personalized dashboard greeting.
    public String getFirstName() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return username;
        }
        String[] parts = fullName.trim().split("\\s+");
        return parts[0];
    }

    @Override
    public String toString() {
        if (fullName != null && !fullName.trim().isEmpty()) {
            return fullName + " (" + username + ")";
        } else {
            return username;
        }
    }
}
