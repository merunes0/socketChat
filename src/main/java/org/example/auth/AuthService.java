package org.example.auth;

import org.example.db.UserRecord;
import org.example.db.UserRepository;

import java.sql.SQLException;

public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserRecord login(String username, String password) throws SQLException {
        UserRecord user = userRepository.findByUsername(username);
        if (user == null) return null;
        if (!user.password().equals(password)) return null;
        return user;
    }

    public boolean register(String username, String password) throws SQLException {
        UserRecord user = userRepository.findByUsername(username);

        if(user != null){
            return false;
        }
        userRepository.save(username, password);
        return true;
    }
}