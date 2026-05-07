# Namma-Yantra Share

A peer-to-peer agricultural machinery rental Android app built with Kotlin, Jetpack Compose, Material 3 and MVVM.

## What Is Included

- OTP simulation login. Use any 10 digit phone number and OTP `1234`.
- Nearby machine list with mocked distance, price and availability.
- Machine details with condition, service date and owner information.
- Booking flow with hourly and daily price calculation.
- Request status updates for Pending, Accepted and Declined.
- Owner dashboard for adding machines and accepting or rejecting requests.
- Local `StateFlow` repository that simulates real-time backend updates.
- Dummy data, loading states, snackbars and Compose previews.

## Project Structure

```text
app/src/main/java/com/nammayantra/share
├── data            # Models and dummy data
├── repository      # Repository contract and local simulated backend
├── ui
│   ├── components  # Reusable Compose UI pieces
│   ├── screens     # Login, home, details, booking, status, owner dashboard
│   └── theme       # Material 3 colors, type and shapes
├── viewmodel       # MVVM StateFlow ViewModel
└── MainActivity.kt # Navigation host
```

## Run Steps

1. Open Android Studio.
2. Choose **Open** and select the `NammaYantraShare` folder.
3. Let Gradle sync download the Android Gradle Plugin, Kotlin and Compose dependencies.
4. Select an emulator or Android device.
5. Press **Run**.

## Demo Flow

1. Login with phone number `9876543210` and OTP `1234`.
2. Tap an available machine.
3. Request a booking from the details screen.
4. Open the owner dashboard from the home screen.
5. Accept or reject the booking request.
6. Return to request status to see the updated state.
