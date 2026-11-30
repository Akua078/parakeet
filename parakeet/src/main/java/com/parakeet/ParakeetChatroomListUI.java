package com.parakeet;
import java.awt.*;
import javax.swing.*;
import java.util.*;
import java.util.List;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;
import com.mongodb.client.model.Sorts;

//ParakeetChatroomsUI
public class ParakeetChatroomListUI extends JFrame {
    
    private final ParakeetBackend.Session session;
    private final int userID;
    private final JLabel loggedInAs;

    JPanel chatroomsPanel = new JPanel(null);
    JScrollPane scroll = new JScrollPane(chatroomsPanel);
    JButton logoutButton = new JButton("Log out");
    JButton createChatroomButton = new JButton("Create chatroom");

    public ParakeetChatroomListUI(int userID) {

        session = ParakeetBackend.Session.getSession();
        this.userID = userID;

        Document user = session.findUser(userID);
        String username = user.getString("username");

        setTitle("Parakeet - Select Chatroom");
        setSize(500, 500);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setAlwaysOnTop(true);
        setLayout(null);
        setLocationRelativeTo(null);

        chatroomsPanel.setBackground(new Color(227, 229, 232));
        chatroomsPanel.setPreferredSize(new Dimension(480, 400));

        scroll.setBounds(0, 30, 486, 470);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(5);


        logoutButton.setBounds(5, 5, 100, 25);

        loggedInAs = new JLabel("Username: " + username);
        loggedInAs.setBounds(275, 5, 210, 25);

        createChatroomButton.setBounds(115, 5, 130, 25);

        add(logoutButton);
        add(loggedInAs);
        add(scroll);
        add(createChatroomButton);

        loadChatrooms();

        createChatroomButton.addActionListener(e -> createChatroom());
        logoutButton.addActionListener(e -> logOutOfChatroomList());
    }

    private void loadChatrooms() {
        chatroomsPanel.removeAll();

        int nextButtonY = 10;

        for (Document document : session.getChatroomsDB()
            .find(eq("userList", userID))
            .sort(Sorts.ascending("roomID"))) {

            int roomID = document.getInteger("roomID");

            List<Integer> userList = document.getList("userList", Integer.class);

            String otherUsername = "[Unknown]";

            for (int otherUserID : userList) {
                if (otherUserID != userID) {
                    Document otherUser = session.findUser(otherUserID);

                    if (otherUser != null) {
                        otherUsername = otherUser.getString("username");
                    }
                    
                    break;
                }
            }

            JButton chatroomButton = new JButton("Chatroom with " + otherUsername);

            chatroomButton.setBounds(20, nextButtonY, 420, 40);

            chatroomButton.addActionListener(e -> openChatroom(roomID));

            chatroomsPanel.add(chatroomButton);

            nextButtonY += 50;
        }

        chatroomsPanel.setPreferredSize(new Dimension(480, Math.max(400, nextButtonY + 20)));

        chatroomsPanel.revalidate();
        chatroomsPanel.repaint();
    }

    private void createChatroom() {
        String enteredUsername = JOptionPane.showInputDialog(this, "Enter a username to message: ");

        if (enteredUsername == null || enteredUsername.trim().isEmpty()) {
            return;
        }

        
            String username = enteredUsername.trim();

            if (!session.userExists(username)) {
                JOptionPane.showMessageDialog(this, "That user does not exist.");
                return;
            }

            Document user = session.findUser(username);
            int otherUserID = user.getInteger("uID");

            if (otherUserID == userID) {
                JOptionPane.showMessageDialog(this, "You cannot create a chatroom with yourself.");
                return;
            }

            Set<Integer> users = new HashSet<>();

            users.add(userID);
            users.add(otherUserID);

            int newRoomID = session.createChatroom(users);

            if (newRoomID != -1) {
                openChatroom(newRoomID);
            }
    }
    
    private void openChatroom(int roomID) {
        ParakeetChatUI chatWindow = new ParakeetChatUI(roomID, userID);
        chatWindow.setVisible(true);
        dispose();
    }

    private void logOutOfChatroomList() {
        ParakeetLoginUI loginWindow = new ParakeetLoginUI();
        loginWindow.setVisible(true);
        dispose();
    }
}
