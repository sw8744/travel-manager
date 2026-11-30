package kr.ac.konkuk;

import kr.ac.konkuk.Exceptions.PasswordDoesNotMatchException;
import kr.ac.konkuk.Exceptions.UserNotFoundException;

import java.util.regex.Pattern;

public class UserManager {
    private static final Pattern PASSWORD_RULE = Pattern.compile(
            "(?=.*[A-Za-z])(?=.*[0-9])(?=.*[!@#$%^&*])[A-Za-z0-9!@#$%^&*]{8,20}");
    static Database db = new Database();

    public boolean login(User userInfo) {
        User searchUser = db.getUser(userInfo.getId());
        return searchUser != null && userInfo.getPassword() == searchUser.getPassword();
    }

    public User login(String id, int password) {
        User user = db.getUser(id);
        if (user == null) throw new UserNotFoundException();
        if (user.getPassword() != password) throw new PasswordDoesNotMatchException();
        return user;
    }

    public User login(String id, String password) {
        requireLoginFields(id, password);
        return login(id.trim(), password.hashCode());
    }

    public void register(String name, String id, String password) {
        requireLoginFields(id, password);
        if (name.isBlank()) {
            throw new IllegalArgumentException("필수 항목을 모두 입력하세요.");
        }
        if (!PASSWORD_RULE.matcher(password).matches()) {
            throw new IllegalArgumentException("비밀번호는 8~20자여야 합니다.\n"
                    + "영문, 숫자, 특수문자(!@#$%^&*)를 각각 하나 이상 포함해야 합니다.");
        }
        register(new User(name.trim(), id.trim(), password.hashCode()));
    }

    private static void requireLoginFields(String id, String password) {
        if (id.isBlank() || password.isEmpty()) {
            throw new IllegalArgumentException("필수 항목을 모두 입력하세요.");
        }
    }

    public void register(User user) {
        if (user.getName() == null || user.getName().isBlank() || user.getId() == null || user.getId().isBlank()) {
            throw new IllegalArgumentException("이름과 아이디를 모두 입력하세요.");
        }
        db.addUser(user);
    }
}
