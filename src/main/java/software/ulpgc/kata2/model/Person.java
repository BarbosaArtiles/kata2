package software.ulpgc.kata2.model;

public record Person(int id, String name, int age, String city, String education) {
    public Person {
        if (id <= 0) {
            throw new IllegalArgumentException("Id must be positive: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age must not be negative: " + age);
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City must not be empty");
        }
        if (education == null || education.isBlank()) {
            throw new IllegalArgumentException("Education must not be empty");
        }
    }
}
