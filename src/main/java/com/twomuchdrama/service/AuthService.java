package com.twomuchdrama.service;

import com.twomuchdrama.dao.UserDAO;
import com.twomuchdrama.exception.ValidationException;
import com.twomuchdrama.model.User;
import com.twomuchdrama.util.PasswordUtil;
import com.twomuchdrama.util.ValidationUtil;

import java.util.Optional;

public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this(new UserDAO());
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(String fullName, String username, String email,
                         String password, String confirmPassword) throws ValidationException {
        ValidationUtil.require(fullName, "Full name");
        ValidationUtil.require(username, "Username");
        ValidationUtil.require(email, "Email");
        ValidationUtil.require(password, "Password");

        if (fullName.trim().length() > 100) throw new ValidationException("Full name is too long (max 100 characters).");
        if (!ValidationUtil.isValidUsername(username)) {
            throw new ValidationException("Username must be 3–30 characters: letters, numbers, dots or underscores.");
        }
        if (!ValidationUtil.isValidEmail(email)) throw new ValidationException("Please enter a valid email address.");
        if (!ValidationUtil.isStrongPassword(password)) {
            throw new ValidationException("Password must be at least " + ValidationUtil.MIN_PASSWORD_LENGTH
                    + " characters and contain a letter and a number.");
        }
        if (!password.equals(confirmPassword)) throw new ValidationException("Passwords do not match.");
        if (userDAO.usernameExists(username, 0)) throw new ValidationException("That username is already taken.");
        if (userDAO.emailExists(email, 0)) throw new ValidationException("An account with that email already exists.");

        User user = new User(fullName, username, email, PasswordUtil.hash(password));
        return userDAO.create(user);
    }

    public User login(String usernameOrEmail, String password) throws ValidationException {
        ValidationUtil.require(usernameOrEmail, "Username or email");
        ValidationUtil.require(password, "Password");
        Optional<User> user = userDAO.findByUsernameOrEmail(usernameOrEmail);
        if (user.isEmpty() || !PasswordUtil.verify(password, user.get().getPasswordHash())) {
            throw new ValidationException("Incorrect username/email or password.");
        }
        Session.start(user.get());
        return user.get();
    }

    public void logout() {
        Session.end();
    }

    public void updateProfile(User user, String fullName, String username, String email) throws ValidationException {
        ValidationUtil.require(fullName, "Full name");
        if (!ValidationUtil.isValidUsername(username)) {
            throw new ValidationException("Username must be 3–30 characters: letters, numbers, dots or underscores.");
        }
        if (!ValidationUtil.isValidEmail(email)) throw new ValidationException("Please enter a valid email address.");
        if (userDAO.usernameExists(username, user.getId())) throw new ValidationException("That username is already taken.");
        if (userDAO.emailExists(email, user.getId())) throw new ValidationException("That email is used by another account.");
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        userDAO.updateProfile(user);
    }

    public void changePassword(User user, String current, String newPassword, String confirm) throws ValidationException {
        if (!PasswordUtil.verify(current, user.getPasswordHash())) throw new ValidationException("Your current password is incorrect.");
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            throw new ValidationException("New password must be at least " + ValidationUtil.MIN_PASSWORD_LENGTH
                    + " characters and contain a letter and a number.");
        }
        if (!newPassword.equals(confirm)) throw new ValidationException("New passwords do not match.");
        String hash = PasswordUtil.hash(newPassword);
        userDAO.updatePassword(user.getId(), hash);
        user.setPasswordHash(hash);
    }
}
