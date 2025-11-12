# Chatroom

[start](#where-it-starts) |
[setup](#setup-the-program) |
[assumption](#assumption) |
[description](#description-of-key-classes-and-methods)

**Author: Kai-Yu Lu**

This program builds up a simple chatroom. It contains two runnable applications, one for the `server` and one for the `clients`.

The `server` will be responsible for managing the client connections (up to 10 clients can be connected and in a chat room at one time), accepting messages from one client and sending the messages to all attached clients.

`Clients` will be able to either send a message that is public in the chat room, or that goes directly to a single, specified client.

**We use colors to distinguish messages print out for different purposes.**
*As a surprise, please explore by yourself, no spoiler here!*

## Where It Starts

The program consists three packages. One package `server` contains the code for server, the other one `client` has the client's, and the last one `utils` with all shared constants.

## Setup the Program

1. Clone this from GitHub

2. Open up terminal

3. Navigate to the project root

4. Use the following commands to compile for different packages:

   ### **Server**

   ```
   javac src/main/java/server/*.java src/main/java/utils/*.java
   ```

   ### **Client**

   ```
   javac src/main/java/client/*.java src/main/java/utils/*.java
   ```

5. Then use the following commands to run the program:

   ### **Server**

   Replace `<portNumber>` with a positive integer greater than `1000` to initiate the server by listening to that specific port

   ```
   java -cp src/main/java server.ChatServer <portNumber>
   ```

   ### **Client**

   ```
   java -cp src/main/java client.Main
   ```

6. To login as client successfully, please first run the server, then the client properly. **Success!**

## Assumption

To the nature of this problem we tackled here, we assume:

1. All users only type in English which is included in `UTF-8`, unlike using Chinese would result `?` marks in replace of the unrecognized characters, which should be in more advanced `UTF-16`.
2. Though in most of the chat services online allow users to have the same usernames since it is not in use to identify a user (they use `id`), but to this project, their usernames identify each of the client socket, which means no duplicated usernames login to the server at the same time.
3. Since we use `localhost` as the socket host, we expect all users are connected to the same local network.

## Description of key classes and methods

### Server

![Server-design](server.jpg)

The server consists of multiple `Client Handlers` mapped to each `client` socket connection after login with a valid username and an `Insult Generator`.

Each `Client Handler` works as a Thread, contains methods that handle all-types of server-wide protocols (`who`, `@all`, `@<user>`, `!<user>`, `logoff`), first read-in what the assigned client sent inside to the `DataInputStream`, then forward the response to the correct recipient(s) though `DataOutputStream`. Up to 10 Client Handlers may run at the same time.

The `Insult Generator` is called when `Client Handler` reads an insult message. It randomly picks an insult then send back to all clients as a broadcast message.

### Client

![Client-design](client.jpg)

The client consists of an interface, a driver, and other classes that read from / write to the server.

`Interface` works as a login page that asks users to input the port number of the server they try to connect.

Once succeeded, `Driver` will handle the entering of `username` and kept the client on the server until one of the conditions happen:

1. User sent a Disconnect message to the server and the client received the correct response of disconnection.
2. The server shuts down while the clients are still on.

`Driver` will also start a runnable thread with `Server Listener`. The `Server Listener`, as the name describes, listen to the response from server. It prints out the message in **different colors** indicating various status.

`Message Reader` does many jobs. First it interprets user input to a protocol the server understands, then once `Server Listener` received any message, it forwards the protocol to `Message Reader` to interpret to a more organized form, in this case, we have a class `Message` that is used only to store the organized information from the protocols. At last the user will see message print out from the Command Line.
