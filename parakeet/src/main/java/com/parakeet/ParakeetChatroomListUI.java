package com.parakeet;
import java.awt.*;
import javax.swing.*;
import java.util.*;
import java.util.List;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;
import com.mongodb.client.model.Sorts;

public class ParakeetChatroomListUI extends JFrame {
    //to connect to database
    private final ParakeetBackend.Session session;
    //to store ID of logged in user
    private final int userID;

    //ui componenents
    private final JLabel loggedInAs;
    private final JScrollPane scroll;
    private final JButton refreshButton;
    JPanel chatroomsPanel = new JPanel(null);
    JButton logoutButton = new JButton("Log out");
    JButton createChatroomButton = new JButton("Create chatroom");

    public ParakeetChatroomListUI(int userID) {
        //connects to database
        session = ParakeetBackend.Session.getSession();
        //stores ID of logged in user
        this.userID = userID;

        //finds username of logged in user
        Document user = session.findUser(userID);
        String username = user.getString("username");

        //window settings
        setTitle("Parakeet - Select Chatroom");
        setSize(500, 500);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        //creates panel to hold chatroom buttons
        chatroomsPanel.setBackground(new Color(227, 229, 232));
        chatroomsPanel.setPreferredSize(new Dimension(470, 400));

        //allows chatroom panel to scroll
        UIManager.put("ScrollBar.width", 20);
        scroll = new JScrollPane(chatroomsPanel);
        scroll.setBounds(0, 30, 487, 450);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(5);

        //position and size of button to log out
        logoutButton.setBounds(5, 5, 100, 25);

        //creates text to show who user is logged in as, position and size of it too
        loggedInAs = new JLabel("Username: " + username);
        loggedInAs.setBounds(260, 5, 150, 25);

        //position and size of button to create chatroom
        createChatroomButton.setBounds(115, 5, 130, 25);

        //creates button to refresh chatroom
        refreshButton = new JButton("\u27F3");
        refreshButton.setFont(refreshButton.getFont().deriveFont(20f));
        refreshButton.setBounds(421, 5, 65, 25);

        //adds components to screen
        add(logoutButton);
        add(loggedInAs);
        add(scroll);
        add(createChatroomButton);
        add(refreshButton);

        //calls method to load chatrooms logged in user is in
        loadChatrooms();

        //creates chatroom when create chatroom button is pressed
        createChatroomButton.addActionListener(e -> createChatroom());
        //logs out and sends user to login screen when log out button is pressed
        logoutButton.addActionListener(e -> logOutOfChatroomList());
        //refreshes chatrooms screen when button is pressed
        refreshButton.addActionListener(e -> loadChatrooms());
    }

    //loads chatrooms logged in user is in
    private void loadChatrooms() {
        //removes chatrooms displayed to refresh them all
        chatroomsPanel.removeAll();

        int nextButtonY = 10;

        //finds chatrooms that contains the logged in user's userID
        for (Document document : session.getChatroomsDB()
            .find(eq("userList", userID))
            .sort(Sorts.ascending("roomID"))) {

            //gets roomID
            int roomID = document.getInteger("roomID");

            //gets users in that chatroom
            List<Integer> userList = document.getList("userList", Integer.class);

            //to store username of other user, "[Unknown]" just in case user's name can't be displayed
            String otherUsername = "[Unknown]";

            //finds other user in chatroom, stores their userID
            for (int otherUserID : userList) {
                if (otherUserID != userID) {
                    Document otherUser = session.findUser(otherUserID);

                    //stores username of other user
                    if (otherUser != null) {
                        otherUsername = otherUser.getString("username");
                    }
                    //stops
                    break;
                }
            }

            //creates button for new chatroom
            JButton chatroomButton = new JButton("Chatroom with " + otherUsername);

            //position and size for new chatroom button
            chatroomButton.setBounds(20, nextButtonY, 420, 40);
            
            //opens that chatroom when pressed
            chatroomButton.addActionListener(e -> openChatroom(roomID));

            //adds new chatroom button when created to chatroom panel
            chatroomsPanel.add(chatroomButton);

            //moves next button lower
            nextButtonY += 50;
        }
        //makes panel taller with more chatrooms 
        chatroomsPanel.setPreferredSize(new Dimension(480, Math.max(400, nextButtonY + 20)));

        //updates panel so chatrooms are displayed
        chatroomsPanel.revalidate();
        chatroomsPanel.repaint();
    }

    //creates a chatroom
    private void createChatroom() {
        //stores username entered
        String enteredUsername = JOptionPane.showInputDialog(this, "Enter a username to message:");

        //stops if user cancels or blank field
        if (enteredUsername == null || enteredUsername.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a username.");
            return;
        }

        //removes extra spaces from username logged in user entered
        String username = enteredUsername.trim();

        //checks whether username exist, sends error message if it doesnt
        if (!session.userExists(username)) {
            JOptionPane.showMessageDialog(this, "That user does not exist.");
            return;
        }

        //finds uID of other user
        Document user = session.findUser(username);
        int otherUserID = user.getInteger("uID");

        //you can't message yourself!!!!
        if (otherUserID == userID) {
            JOptionPane.showMessageDialog(this, "You cannot create a chatroom with yourself.");
            return;
        }

        //creates set containing both users
        Set<Integer> users = new HashSet<>();
        users.add(userID);
        users.add(otherUserID);

        //stores ID of new room, creates it in Mongo
        int newRoomID = session.createChatroom(users);

        //opens new chatroom
        if (newRoomID != -1) {
            openChatroom(newRoomID);
        }
    }
    
    //opens chatroom
    private void openChatroom(int roomID) {
        ParakeetChatUI chatWindow = new ParakeetChatUI(roomID, userID);
        chatWindow.setVisible(true);
        dispose();
    }

    //logs out and returns to login screen
    private void logOutOfChatroomList() {
        ParakeetLoginUI loginWindow = new ParakeetLoginUI();
        loginWindow.setVisible(true);
        dispose();
    }
}
