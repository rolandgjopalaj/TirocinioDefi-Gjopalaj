package tirocinio;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class UserCollection {
    private final List<User> users;
    private final DataBase db;

    public UserCollection(DataBase db) throws IOException {
        this.db = db;
        this.users = new CopyOnWriteArrayList<>(this.db.readUsers());
    }

    public List<User> getUsers() {
        return users;
    }

    public void saveNewUserById(Long id) throws IOException {
        User newUser = new User(id, "");
        users.add(newUser);
        db.writeUsers(users);
    }

    public void deleteUserById(Long id) throws IOException {
        User u = getUserById(id);
        if (u != null){
            users.remove(u);
            db.writeUsers(users);
        }
    }

    private User getUserById(Long id) throws IOException {
        for (User u : users){
            if (u.getTelegramID().equals(id)) {
                return u;
            }
        }
        return null;
    }

    // Restituisce l'utente o lancia un'eccezione esplicita — mai null
    public User requireUserById(Long id) throws IOException {
        User user = getUserById(id);
        if (user == null) {
            throw new IllegalStateException("User not found for ID: " + id);
        }
        return user;
    }

    public boolean isRegistered(Long id) throws IOException {
        User u = getUserById(id);
        return u != null;
    }

    public void saveChangesInDb() throws IOException {
        db.writeUsers(users);
    }
}
