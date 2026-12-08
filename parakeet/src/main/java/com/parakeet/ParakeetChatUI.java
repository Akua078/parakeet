package com.parakeet;
import java.awt.*;
import javax.swing.*;
import org.bson.Document;
import java.io.File;

public class ParakeetChatUI extends JFrame {

    private final ParakeetBackend.Session session;
    private ParakeetBackend.Chatroom chatroom;
    private final int userID;
    private final int roomID;

    // ui components
    private final JLabel loggedInAs;
    private final JPanel messagePanel;
    private final JScrollPane scrollPane;
    private final JTextField input;
    private final JButton sendButton;
    private final JButton backButton;
    private final JButton sendFileButton;
    private final JButton refreshButton;
    private final JButton switchInput;

    private int nextMessageY = 10;

    public ParakeetChatUI(int roomID, int userID) {

        // connects to database
        session = ParakeetBackend.Session.getSession();
        //loads chatroom from database
        chatroom = session.fetchChatroom(roomID);
        //stores logged in uID
        this.userID = userID;
        this.roomID = roomID;
        //finds username of logged in user
        Document user = session.findUser(userID);
        String username = user.getString("username");


        // settings for the window of app
        setTitle("Parakeet - Chatroom");
        setSize(500,500);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        // creates panel for messages to be in
        messagePanel = new JPanel(null);
        messagePanel.setBackground(new Color(227, 229, 232));
        messagePanel.setPreferredSize(new Dimension(480, 350));

        // allows to scroll panel
        scrollPane = new JScrollPane(messagePanel);
        scrollPane.setBounds(0, 25, 487, 390);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(5);

        // creates the section to type up new messages
        input = new JTextField();
        input.setBounds(0, 413, 285, 50);

        // creates the button to send messages
        sendButton = new JButton("Send!");
        sendButton.setBounds(385, 414, 100, 48);

        //creates button to send files
        sendFileButton = new JButton("Send file");
        sendFileButton.setBounds(285, 414, 100, 48);

        //creates button to leave chatroom
        backButton = new JButton("\u21A9");
        backButton.setBounds(0, 0, 75, 25);

        //creates button to refresh chatroom
        refreshButton = new JButton("\u27F3");
        refreshButton.setFont(refreshButton.getFont().deriveFont(20f));
        refreshButton.setBounds(421, 0, 65, 25);

        //NOT IMPLEMENTED, will overlay send file button over text input so users
        //know through the ui design they cant send text with a file
        switchInput = new JButton("\u02261");

        //creates text to show who user is logged in as, position and size of it too
        loggedInAs = new JLabel("Username: " + username);
        loggedInAs.setBounds(260, 5, 150, 25);
        
        // adds components to app window
        add(input);
        add(sendButton);
        add(scrollPane);
        add(backButton);
        add(sendFileButton);
        add(refreshButton);
        add(loggedInAs);

        // calls function that loads messages from MongoDB
        loadMessagesFromDatabase();

        // sends message when the send button is pressed
        sendButton.addActionListener((actionEvent) -> {
            String message = input.getText();

            // stores message in database if there is text in message
            if (!message.isEmpty()) {
                boolean stored = session.sendMessage(userID, chatroom, message);

                // displays error message if the message wasnt stored and leaves uh oh
                if (!stored) {
                    JOptionPane.showMessageDialog(this, "Error: MEssage could not be stored :(");
                    return;
                }

                // calls function to display after stored
                addMessageToScreen("You", message, true);

                //clears input box and the curso back into it
                input.setText("");
                input.requestFocusInWindow();
            }
        });

        //pressing enter clicks send button
        input.addActionListener(event -> sendButton.doClick());

        backButton.addActionListener(event -> openChatroomList());

        sendFileButton.addActionListener(e -> chooseAndSendFile());

        refreshButton.addActionListener(e -> loadMessagesFromDatabase());

        // puts cursor back into input box
        SwingUtilities.invokeLater(() -> {
            input.requestFocusInWindow();
        });
    }

    // loads past messages from mongodb
    private void loadMessagesFromDatabase() {
        //fetches chatroom to load new messages from database
        chatroom = session.fetchChatroom(roomID);
        
        // gets rid of messages that have already been displayed
        messagePanel.removeAll();
        nextMessageY = 10;

        // fetches messages starting from oldest from database
        for (String messageReference : chatroom.messageList) {
            //seperates uID and messageID    
            String[] parts = messageReference.split(":");
            
                //converts ID into integers
                int senderID = Integer.parseInt(parts[0]);
                int messageID = Integer.parseInt(parts[1]);

            //finds message in databse
            Document document = session.findMessage(senderID, messageID);

                if (document == null) {
                    continue;
                }

                String message = document.getString("msg");
                boolean sentByCurrentUser = senderID == userID;
                String senderName;

                // assigns name to sender of message
                if (sentByCurrentUser) {
                    senderName = "You";
                } else {
                    Document senderDocument = session.findUser(senderID);
                    senderName = senderDocument.getString("username");
                }
                
                //detects if message is a file send to add download button
                if (message != null && message.startsWith("File: ")) {
                    String filename = message.substring(6);

                    addFileButtonToScreen(
                        senderName, 
                        senderID, 
                        messageID, 
                        filename, 
                        sentByCurrentUser
                    );
                } else {
                // displays message that was stored
                addMessageToScreen(senderName, message, sentByCurrentUser);
                }
            }

            // moves scrollbar to bottom as newer messages come in
            SwingUtilities.invokeLater(() -> {
                JScrollBar scrollBar = scrollPane.getVerticalScrollBar();
                scrollBar.setValue(scrollBar.getMaximum());
            });
    }

    //creates and display a message box
    private void addMessageToScreen(String sender, String message, boolean sentByCurrentUser) {
        int minimumWidth = 200;
        int minimumHeight = 50;
        int maximumWidth = 400;

        // displays name of sender before message contents
        String fullMessage = sender + ": " + message;

        // allows long messages to become multiple lines
        JTextArea messageBox = new JTextArea(fullMessage);
        messageBox.setEditable(false);
        messageBox.setLineWrap(true);
        messageBox.setWrapStyleWord(true);
        messageBox.setForeground(Color.WHITE);

        // assigns blue to messages you send, green to anyone not you
        if (sentByCurrentUser) {
            messageBox.setBackground(new Color(3, 162, 233));
        } else {
            messageBox.setBackground(new Color(20, 186, 23));
        }

        //adds space between text and box
        messageBox.setMargin(new Insets(8, 10, 8, 10));

        // measures the pixel width of text and makes sure the width of message is within limits
        FontMetrics fontMetrics = messageBox.getFontMetrics(messageBox.getFont());
        int textWidth = fontMetrics.stringWidth(fullMessage) + 20;
        int messageWidth = Math.max(minimumWidth, Math.min(maximumWidth, textWidth));

        // calculates height for message box
        messageBox.setSize(messageWidth, Short.MAX_VALUE);

        //stores how much space message box needs
        Dimension preferredSize = messageBox.getPreferredSize();
        int messageHeight = Math.max(minimumHeight, preferredSize.height);
        
        // for calculating position of mbox
        int panelWidth = 475;
        int margin = 25;
        int messageX;

        // messages sent show on right, received on left
        if (sentByCurrentUser) {
            messageX = panelWidth - margin - messageWidth;
        } else {
            messageX= margin;
        }

        // sets positions and size of mbox, adds it to screen
        messageBox.setBounds(messageX, nextMessageY, messageWidth, messageHeight);
        messagePanel.add(messageBox);

        //mpoves next message lower
        nextMessageY += messageHeight + 5;

        //increases height to be scrolled
        messagePanel.setPreferredSize(new Dimension(480, Math.max(350, nextMessageY + 20)));

        // recalculates panel and re-displays
        messagePanel.revalidate();
        messagePanel.repaint();
    }

    //window to choose file pops up, sends to backend, and then adds download button to chatroom
    private void chooseAndSendFile() {
        JFileChooser fileChooser = new JFileChooser();
        
        //exits if user cancels
        int result = fileChooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        String fileName = selectedFile.getName();

        //stores file message in backend
        Boolean stored = session.sendMessage(
            userID, 
            chatroom, 
            "File: " + fileName, 
            selectedFile.getAbsolutePath()
        );

        //if not stored, error message
        if (!stored) {
            JOptionPane.showMessageDialog(null, "ERROR: File couldn't be sent.");
            return;
        }

        //stores latest message ID of user so downloading actually downloads specific file
        int fileMessageID = session.getMaxMID(userID);

        addFileButtonToScreen(
            "You",
            userID,
            fileMessageID,
            fileName,
            true
        );
    }

    //adds download button for file to screen
    private void addFileButtonToScreen(
        String sender,
        int senderID,
        int messageID,
        String filename,
        boolean sentByCurrentUser
    ) {
        //creates button component
        JButton fileButton = new JButton(sender + ": Download " + filename);
        fileButton.setForeground(Color.BLACK);
        
        int messageWidth = 300;
        int messageHeight = 50;
        int panelWidth = 475;
        int margin = 25;
        int messageX;

        //sets position of button depending on who sends file
        if (sentByCurrentUser) {
            messageX = panelWidth - margin - messageWidth;
        } else {
            messageX = margin;
        }

        //size and position of button
        fileButton.setBounds(
            messageX,
            nextMessageY,
            messageWidth,
            messageHeight
        );

        //when button is pressed, opens window to save file
        fileButton.addActionListener(e -> {
            JFileChooser saveChooser = new JFileChooser();

            saveChooser.setSelectedFile(new File(filename));

            int result = saveChooser.showSaveDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {
                File saveLocation = saveChooser.getSelectedFile();

                session.downloadFile(
                    senderID, 
                    messageID, 
                    saveLocation.getAbsolutePath()
                );
            }
        });

        messagePanel.add(fileButton);

        //moves next message lower and increases height to be scrolled
        nextMessageY += messageHeight + 5;
        messagePanel.setPreferredSize(new Dimension(480, Math.max(350, nextMessageY + 20)));

        //refreshes window to show changes
        messagePanel.revalidate();
        messagePanel.repaint();
    }

    //opens chatroom list window, closes chatroom window
    private void openChatroomList() {
        ParakeetChatroomListUI chatListWindow = new ParakeetChatroomListUI(userID);
        chatListWindow.setVisible(true);
        dispose();
    }
}
