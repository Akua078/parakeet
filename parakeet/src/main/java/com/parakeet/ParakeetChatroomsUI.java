package com.parakeet;
import java.awt.*;
import javax.swing.*;
import java.util.*;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;
import com.mongodb.client.model.Sorts;

public class ParakeetChatroomsUI extends JFrame {
    
    private final ParakeetBackend.Session session;
    private final int userID = 78;

    JPanel chatroomsPanel = new JPanel(null);
    JScrollPane scroll = new JScrollPane(chatroomsPanel);
    JButton logoutButton = new JButton("Log out");
    JLabel loggedInAs = new JLabel("You are logged in as: user 78");
    JButton createChatroomButton = new JButton("Create chatroom");

    public ParakeetChatroomsUI() {

        session = ParakeetBackend.Session.getSession();


        setTitle("Parakeet - Select Chatroom!");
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
            JButton chatroomButton = new JButton("Chatroom " + roomID);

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
        String enteredID = JOptionPane.showInputDialog(this, "Enter a used ID to message: ");

        if (enteredID == null || enteredID.trim().isEmpty()) {
            return;
        }

        try {
            int otherUserID = Integer.parseInt(enteredID.trim());

            if (!session.userExists(otherUserID)) {
                JOptionPane.showMessageDialog(this, "That user does not exist.");
                return;
            }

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

        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Please enter a valid user ID.");
        }
    }
    
    private void openChatroom(int roomID) {
        ParakeetUI chatWindow = new ParakeetUI(roomID);
        chatWindow.setVisible(true);
        dispose();
    }

    private void logOutOfChatroomList() {
        ParakeetLoginUI loginWindow = new ParakeetLoginUI();
        loginWindow.setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ParakeetChatroomsUI window = new ParakeetChatroomsUI();
            window.setVisible(true);
        });
    }
}
