package kr.ac.konkuk;

import kr.ac.konkuk.Exceptions.PasswordDoesNotMatchException;
import kr.ac.konkuk.Exceptions.UserAlreadyExistsExeption;
import kr.ac.konkuk.Exceptions.UserNotFoundException;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.function.Consumer;

final class AuthPanel extends JPanel {
    private final UserManager users;
    private final Consumer<User> onLogin;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JTextField loginId = new JTextField(20);
    private final JPasswordField loginPassword = new JPasswordField(20);
    private final JTextField name = new JTextField(20);
    private final JTextField registerId = new JTextField(20);
    private final JPasswordField registerPassword = new JPasswordField(20);

    AuthPanel(UserManager users, Consumer<User> onLogin) {
        super(new BorderLayout());
        this.users = users;
        this.onLogin = onLogin;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        tabs.addTab("로그인", form("로그인", this::login, loginPassword,
                field("아이디", loginId), field("비밀번호", loginPassword)));
        tabs.addTab("회원가입", form("회원가입", this::register, registerPassword,
                field("이름", name), field("아이디", registerId), field("비밀번호", registerPassword)));
        add(tabs, BorderLayout.CENTER);
    }

    private void login() {
        char[] password = loginPassword.getPassword();
        User user;
        try {
            user = users.login(loginId.getText(), new String(password));
        } catch (UserNotFoundException | PasswordDoesNotMatchException e) {
            showError("로그인에 실패했습니다. 아이디와 비밀번호를 확인하세요.");
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            showError(e.getMessage());
            return;
        } finally {
            Arrays.fill(password, '\0');
            loginPassword.setText("");
        }
        onLogin.accept(user);
    }

    private void register() {
        char[] password = registerPassword.getPassword();
        String id = registerId.getText().trim();
        try {
            users.register(name.getText(), id, new String(password));
        } catch (UserAlreadyExistsExeption e) {
            showError("이미 사용 중인 아이디입니다.");
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            showError(e.getMessage());
            return;
        } finally {
            Arrays.fill(password, '\0');
            registerPassword.setText("");
        }

        name.setText("");
        registerId.setText("");
        loginId.setText(id);
        loginPassword.setText("");
        tabs.setSelectedIndex(0);
        JOptionPane.showMessageDialog(this, "회원가입이 완료되었습니다. 로그인하세요.",
                "회원가입", JOptionPane.INFORMATION_MESSAGE);
        loginPassword.requestFocusInWindow();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "여행 관리", JOptionPane.ERROR_MESSAGE);
    }

    private static JPanel form(String action, Runnable submit, JPasswordField password, JPanel... fields) {
        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JPanel inputs = new JPanel(new GridLayout(0, 1, 0, 8));
        for (JPanel field : fields) {
            inputs.add(field);
        }
        JButton button = new JButton(action);
        button.addActionListener(event -> submit.run());
        password.addActionListener(event -> submit.run());
        form.add(inputs, BorderLayout.NORTH);
        form.add(button, BorderLayout.SOUTH);
        return form;
    }

    private static JPanel field(String label, JTextField input) {
        JPanel field = new JPanel(new BorderLayout(0, 4));
        JLabel caption = new JLabel(label);
        caption.setLabelFor(input);
        field.add(caption, BorderLayout.NORTH);
        field.add(input, BorderLayout.CENTER);
        return field;
    }
}
