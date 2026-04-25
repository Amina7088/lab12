package mn.csm311.lab12.task2;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * ДААЛГАВАР 2a: Энэ repository нь null-аар "олдоогүй" гэж илэрхийлдэг.
 */
public class UserRepository {

    private final Map<String, User> byEmail = new HashMap<>();

    public void save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }
        byEmail.put(user.email(), user);
    }

    /**
     * Email-ээр хэрэглэгчийг олох.
     *
     * TODO 2.1: Буцах төрлийг User-ээс Optional<User> болгож өөрчлөх.
     */
    public Optional<User> findByEmail(String email) {
        // Optional.ofNullable() нь:
        // - Хэрэв утга байвал (not null) -> Optional.of(user)
        // - Хэрэв утга байхгүй бол (null) -> Optional.empty()
        // гэсэн үйлдлүүдийг автоматаар хийнэ.
        return Optional.ofNullable(byEmail.get(email));
    }
}