import todo.model.User;
import todo.port.*;
import todo.service.AccountService;
import java.util.Optional;

public class Regression {
    public static void main(String[] args) {
        var account = new AccountService(new UserRepository() {
            public int nextId() { throw new AssertionError(); }
            public void save(User user) { throw new AssertionError(); }
            public Optional<User> findByName(String name) {
                if (name.equals("offline")) throw new StorageException("offline", null);
                return Optional.empty();
            }
        });
        try { account.login("unknown", "password"); throw new AssertionError(); }
        catch (IllegalArgumentException expected) { System.out.println("Empty lookup PASS"); }
        try { account.login("offline", "password"); throw new AssertionError(); }
        catch (StorageException expected) { System.out.println("Storage failure PASS"); }
    }
}
