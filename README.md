# ClientServerMsgExample – Chat

A JavaFX app with real-time two-way chat over sockets on **localhost** only.

## Run

```
./mvnw clean javafx:run        (Windows: mvnw.cmd clean javafx:run)
```

or run `NetworkApplication` from IntelliJ.

## Using the chat

1. Open the **Chat** section at the bottom of the main window.
2. Click **User 2** to open the server window (listens on `localhost:1234`).
3. Click **User 1** to open the client window (connects to `localhost:1234`).
   If User 1 is opened first it keeps retrying until User 2 is up.
4. Type in either window and press **Send** or **Enter**. Messages appear instantly
   in the other window (sent = blue on the right, received = grey on the left).

## How it works

| File | Role |
|------|------|
| `ChatConnection.java` | Socket logic. Server binds to the loopback address only; client connects to it. A background thread reads incoming messages continuously, so both users can send and receive at any time. |
| `ServerView.java` | Controller for `server-view.fxml` (User 2). |
| `ClientView.java` | Controller for `client-view.fxml` (User 1). |
| `ChatBubbles.java` | Draws message bubbles on the JavaFX thread (`Platform.runLater`) and auto-scrolls. |
| `MainController.java` | `User 1` / `User 2` buttons open the chat windows; closing a window closes its socket. |
