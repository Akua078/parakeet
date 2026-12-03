package com.parakeet;
import java.awt.*;
import javax.swing.*;
import org.bson.Document;

public class ParakeetLoginUI extends JFrame {

    private final ParakeetBackend.Session session;

    private final JLabel lU;
    private final JLabel lP;
    private final JLabel sU;
    private final JLabel sP;

    //ui components, ignore how horrible this looks LOLL
    JButton loginButton = new JButton("Login");
    JButton signupButton = new JButton("Sign Up");
    JPanel intro = new JPanel();
    JPanel signup = new JPanel();
    JPanel login = new JPanel();
    CardLayout cl = new CardLayout();
    ImageIcon i = new ImageIcon(new ImageIcon("parakeetPeeps.jpg").getImage().getScaledInstance(400, 200, Image.SCALE_DEFAULT));
    JLabel image = new JLabel(i);
    JLabel title = new JLabel("Parakeet");
    JPanel screens = new JPanel(cl);
    JLabel loginTitle = new JLabel("Login", JLabel.CENTER);
    JButton loginEnterButton = new JButton("Login");
    JButton loginBackButton = new JButton("Back");
    JTextField loginUsername = new JTextField();
    JLabel signupTitle = new JLabel("Sign Up", JLabel.CENTER);
    JButton singupEnterButton = new JButton("Sign up");
    JButton signupBackButton = new JButton("Back");
    JPasswordField loginPassword = new JPasswordField();
    JTextField signupUsername = new JTextField();
    JPasswordField signupPassword = new JPasswordField();

    public ParakeetLoginUI() {

        session = ParakeetBackend.Session.getSession();

        //window settings
        setTitle("Parakeet");
        setSize(500,500);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //intro screen visuals
        intro.setBackground(new Color(227, 229, 232));
        intro.setLayout(null);

        //position and size of image
        image.setBounds(50, 100, i.getIconWidth(), i.getIconHeight());

        //position and size of text
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setBounds(150, 20, 200, 60);
        title.setFont(new Font("Verdana", Font.PLAIN, 40));
        
        //position and size of login and signup buttons
        loginButton.setBounds(50, 350, 150, 50);
        signupButton.setBounds(300, 350, 150, 50);
        
        //adds components to intro screen
        intro.add(image);
        intro.add(title);
        intro.add(loginButton);
        intro.add(signupButton);


        //login screen visuals
        login.setBackground(new Color(227, 229, 232));
        login.setLayout(null);
        
        //button, title text, and text field visuals for login
        loginTitle.setFont(new Font("Verdana", Font.BOLD, 30));
        loginTitle.setBounds(150, 100, 200, 50);
        loginEnterButton.setBounds(100, 275, 300, 50);
        loginBackButton.setBounds(175, 400, 150, 50);
        loginUsername.setBounds(150, 170, 200, 35);
        loginPassword.setBounds(150, 220, 200, 35);
        lU = new JLabel("Username");
        lU.setBounds(90, 170, 100, 35);
        lP = new JLabel("Password");
        lP.setBounds(90, 220, 100, 35);

        //adds components to login screen
        login.add(loginUsername);
        login.add(loginPassword);
        login.add(loginTitle);
        login.add(loginEnterButton);
        login.add(loginBackButton);
        login.add(lU);
        login.add(lP);

        //signup screen visuals
        signup.setBackground(new Color(227, 229, 232));
        signup.setLayout(null);

        //button, title text, and text field visuals for signup
        signupTitle.setFont(new Font("Verdana", Font.BOLD, 30));
        signupTitle.setBounds(150, 100, 200, 50);
        singupEnterButton.setBounds(100, 275, 300, 50);
        signupBackButton.setBounds(175, 400, 150, 50);
        signupUsername.setBounds(150, 170, 200, 35);
        signupPassword.setBounds(150, 220, 200, 35);
        sU = new JLabel("Username");
        sU.setBounds(90, 170, 100, 35);
        sP = new JLabel("Password");
        sP.setBounds(90, 220, 100, 35);

        //ads components to signup screen
        signup.add(signupUsername);
        signup.add(signupPassword);
        signup.add(signupTitle);
        signup.add(singupEnterButton);
        signup.add(signupBackButton);
        signup.add(sU);
        signup.add(sP);

        //adds screens with cardlayout
        screens.add(intro, "INTRO");
        screens.add(login, "LOGIN");
        screens.add(signup, "SIGNUP");

        add(screens);

        //switch screens
        loginButton.addActionListener(event -> cl.show(screens, "LOGIN"));
        signupButton.addActionListener(event -> cl.show(screens, "SIGNUP"));
        loginBackButton.addActionListener(event -> cl.show(screens, "INTRO"));
        signupBackButton.addActionListener(event -> cl.show(screens, "INTRO"));

        //start on intro
        cl.show(screens, "INTRO");

        //sends login or signup info to verify when clicking button
        loginEnterButton.addActionListener(e -> loginInfoSent());
        singupEnterButton.addActionListener(e -> signupInfoSent());
        loginUsername.addActionListener(event -> loginEnterButton.doClick());
        loginPassword.addActionListener(event -> loginEnterButton.doClick());
        signupUsername.addActionListener(event -> singupEnterButton.doClick());
        signupPassword.addActionListener(event -> singupEnterButton.doClick());
    }

    //sends login info to validate
    private void loginInfoSent() {
        //stores the user input from username and password text fields
        String un = loginUsername.getText();
        String pw = String.valueOf(loginPassword.getPassword());

        //if login does exist, userID of user is passed to open up the next screen as logged in user
        if (session.validateLogin(un, pw)) {
            Document user = session.findUser(un);
            int userID = user.getInteger("uID");

            //passes on userID to screen with co
            openChatroomList(userID);
        //if login doesn't exist, shows error message
        } else {
            JOptionPane.showMessageDialog(this, "Login info does not exist or is incorrect, try again.");
        }
    }

    //sends entered signup info to create
    private void signupInfoSent() {
        //stores user input from username and password text fields
        String un = signupUsername.getText();
        String pw = String.valueOf(signupPassword.getPassword());

        if (pw.isEmpty() || un.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ERROR: Username or password cannot be empty, try again.");
            return;
        }

        //if info isn't in use, shows success message
        if (session.createUser(un, pw)) {
            //asks user if they want to be taken to login screen
            int answer = JOptionPane.showOptionDialog(
                this, 
                "Would you like to login now?", 
                "Sign Up Succesful", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                null,  
                null);

            //takes user  to login screen if yes is pressed
            if (answer == JOptionPane.YES_OPTION) {
                cl.show(screens, "LOGIN");
            }
        // if info IS in use, shows error message
        } else {
            JOptionPane.showMessageDialog(this, "Username is already taken, try another.");
        }
    }

    //takes user to window with their chatrooms
    private void openChatroomList(int userID) {
        ParakeetChatroomListUI chatListWindow = new ParakeetChatroomListUI(userID);
        chatListWindow.setVisible(true);
        dispose();
    }
}