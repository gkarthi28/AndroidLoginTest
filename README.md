# My Application

This is a sample Android application that demonstrates a basic login flow.

## Features

*   **Login Screen**: A simple login screen with username and password fields, and a "Remember Me" checkbox.
*   **Success Screen**: A screen that is displayed after a successful login.
*   **Logout**: A logout button on the success screen that navigates back to the login screen.
*   **Credential Caching**: When the "Remember Me" checkbox is checked, the username and password are saved locally and will be pre-filled the next time the app is opened.

## Technologies Used

*   **Jetpack Compose**: The entire UI of the application is built using Jetpack Compose, Android's modern toolkit for building native UI.
*   **Jetpack Navigation**: The navigation between screens is handled by the Jetpack Navigation component.
*   **Kotlin Coroutines**: All asynchronous operations, such as network requests and database access, are handled using Kotlin Coroutines.
*   **DataStore**: The "Remember Me" functionality is implemented using Jetpack DataStore, a data storage solution that allows you to store key-value pairs or typed objects with protocol buffers.
*   **Espresso**: The UI tests are written using Espresso, a testing framework for Android that allows you to write concise, beautiful, and reliable Android UI tests.

## How to Run the Tests

To run the tests from the command line, you can use the following Gradle commands from the root directory of the project:

*   To run all **unit tests**:

    ```
    ./gradlew test
    ```

*   To run all **instrumented tests** on a connected device or emulator:

    ```
    ./gradlew connectedCheck
    ```

## Login Credentials

To log in to the application, you can use the following credentials:

*   **Username**: `user`
*   **Password**: `pass`

For Tests : 
username :`karthik`
password : `1234`


