package software.ulpgc.kata2.control;

import software.ulpgc.kata2.model.Person;

import java.util.List;
import java.util.OptionalDouble;

public class AverageAgeCalculator {

    public OptionalDouble calculate(List<Person> people) {
        if (people == null) {
            throw new IllegalArgumentException("People list must not be null");
        }
        return people.stream()
                .mapToInt(Person::age)
                .average();
    }
}
