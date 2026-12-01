# Parakeet

Parakeet is an application that can send and receive messages to and from other clients using the parakeet application. 

We will be using MongoDB to serve as a backend database. 
The app will send messages and files to the cloud, and other users with the app will be able to see the messages appear on their app, and download the files that were sent. 
The app will be written in Java, via VSCode. We will be using maven as an implementation method and dependency management, as well. 

To run Parakeet, simply run the main function of Parakeet.java in an IDE. A window should open. Ensure you have Maven and a JRE installed. 

Parakeet.java                 - The main file, run to open Parakeet

ParakeetBackend.java          - The backend library for accessing the database

ParakeetChatroomListUI.java   - The implementation for the chatrooms list screen

ParakeetChatUI.java           - The implementation for the chat screen

ParakeetLoginUI.java          - The implementation for the login screen

