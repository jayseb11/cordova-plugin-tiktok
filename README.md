# cordova-plugin-tiktok

Cordova plugin for TikTok App Events SDK supporting iOS and Android. Track app events for TikTok ad targeting and attribution.

## Installation

```bash
cordova plugin add cordova-plugin-tiktok
```

Or for local development:

```bash
cordova plugin add /path/to/cordova-plugin-tiktok --link
```

## Requirements

- **Cordova**: >= 9.0.0
- **iOS**: >= 13.0, Cordova iOS >= 6.0.0
- **Android**: >= API 21, Cordova Android >= 9.0.0
- **TikTok Events Manager Account**: Required for Access Token and TikTok App ID

## Setup

### 1. Get TikTok Credentials

1. Go to [TikTok Events Manager](https://ads.tiktok.com/events_manager)
2. Create or select your app
3. Navigate to **Settings** tab
4. Generate **Access Token** (App Secret)
5. Note your **TikTok App ID**

### 2. Initialize the SDK

```javascript
document.addEventListener('deviceready', function() {
    window.TikTok.initialize({
        accessToken: 'YOUR_ACCESS_TOKEN',
        appId: 'com.your.app',
        tiktokAppId: 'YOUR_TIKTOK_APP_ID'
    })
    .then(() => console.log('TikTok SDK initialized'))
    .catch(err => console.error('TikTok init error:', err));
});
```

## API Reference

### initialize(config)

Initialize the TikTok SDK. Must be called before tracking any events.

```javascript
window.TikTok.initialize({
    accessToken: string,  // From TikTok Events Manager
    appId: string,        // Your app's bundle ID
    tiktokAppId: string   // From TikTok Events Manager
}): Promise<string>
```

### trackEvent(eventName, properties)

Track a standard TikTok event.

```javascript
window.TikTok.trackEvent(
    eventName: string,
    properties?: object
): Promise<string>
```

**Supported Standard Events:**
- `LaunchAPP` (automatic)
- `InstallApp` (automatic)
- `Purchase` (automatic for in-app purchases)
- `CompleteRegistration`
- `Subscribe`
- `ViewContent`
- `AddToCart`
- `AddToWishlist`
- `Checkout`
- `Search`

**Example:**

```javascript
// Track registration
await window.TikTok.trackEvent('CompleteRegistration');

// Track purchase with properties
await window.TikTok.trackEvent('Purchase', {
    value: 9.99,
    currency: 'USD',
    content_id: 'product_123'
});

// Track subscription
await window.TikTok.trackEvent('Subscribe', {
    value: 29.99,
    currency: 'USD',
    subscription_plan: 'premium_monthly'
});
```

### trackCustomEvent(eventName, properties)

Track a custom event.

```javascript
window.TikTok.trackCustomEvent(
    eventName: string,
    properties?: object
): Promise<string>
```

**Example:**

```javascript
await window.TikTok.trackCustomEvent('card_created', {
    card_type: 'gratitude',
    has_image: true
});
```

### identify(userInfo)

Identify a user for advanced matching (improves attribution accuracy).

```javascript
window.TikTok.identify({
    externalId?: string,
    email?: string,
    phoneNumber?: string,
    externalUserName?: string
}): Promise<string>
```

**Example:**

```javascript
await window.TikTok.identify({
    externalId: 'user_123',
    email: 'user@example.com'
});
```

**Note:** Email and phone number are automatically hashed with SHA256 before transmission.

### logout()

Clear user identification data.

```javascript
window.TikTok.logout(): Promise<string>
```

**Example:**

```javascript
await window.TikTok.logout();
```

## Usage Examples

### Complete Integration Example

```javascript
class MyApp {
    async initializeTikTok() {
        try {
            await window.TikTok.initialize({
                accessToken: process.env.TIKTOK_ACCESS_TOKEN,
                appId: 'com.myapp',
                tiktokAppId: process.env.TIKTOK_APP_ID
            });
            console.log('TikTok ready');
        } catch (error) {
            console.error('TikTok init failed:', error);
        }
    }

    async onUserRegister(user) {
        // Track registration event
        await window.TikTok.trackEvent('CompleteRegistration');

        // Identify user for better attribution
        await window.TikTok.identify({
            externalId: user.id,
            email: user.email
        });
    }

    async onPurchase(purchase) {
        await window.TikTok.trackEvent('Purchase', {
            value: purchase.amount,
            currency: 'USD',
            content_id: purchase.productId
        });
    }

    async onSubscribe(subscription) {
        await window.TikTok.trackEvent('Subscribe', {
            value: subscription.price,
            currency: 'USD',
            subscription_plan: subscription.planId
        });
    }

    async onUserLogout() {
        await window.TikTok.logout();
    }
}
```

## Automatic Events

The SDK automatically tracks these events:

- **LaunchAPP**: When app opens
- **InstallApp**: First time app launches (install event)
- **Purchase**: Successful in-app purchases via StoreKit (iOS) or Google Play Billing (Android)

## Testing

### Enable Test Events

1. Go to TikTok Events Manager > **Test Events** tab
2. Click **Generate QR code**
3. Scan QR code with TikTok app on your test device
4. Click **Authorize** to bind device
5. Open your app and trigger events
6. Verify events appear in Test Events dashboard

### Debugging

Enable verbose logging during development:

```javascript
// iOS: Check Xcode console
// Android: Check logcat for "TikTokPlugin" tag
```

## Privacy & Permissions

### iOS

The plugin includes `NSUserTrackingUsageDescription` in Info.plist. Ensure you handle App Tracking Transparency (ATT) consent in your app:

```javascript
// Your app should request ATT permission
if (window.plugins && window.plugins.idfa) {
    window.plugins.idfa.getInfo()
        .then(info => {
            if (info.trackingPermission === 'authorized') {
                // Initialize TikTok SDK
            }
        });
}
```

### Android

Required permissions (automatically added):
- `INTERNET`
- `ACCESS_NETWORK_STATE`

## Platform-Specific Notes

### iOS

- **Minimum iOS Version**: 13.0
- **CocoaPods**: Automatically installs TikTokBusinessSDK via CocoaPods
- **App Tracking Transparency**: Handle ATT consent before initializing TikTok SDK
- **SKAdNetwork**: Configure SKAN mapping in TikTok Events Manager for attribution

### Android

- **Minimum API Level**: 21 (Android 5.0)
- **Gradle**: Automatically adds TikTok SDK dependency
- **ProGuard**: No additional configuration needed

## Troubleshooting

### Events not appearing in Events Manager

- ✓ Verify Access Token and TikTok App ID are correct
- ✓ Check console logs for initialization errors
- ✓ Ensure device is bound in Test Events mode
- ✓ Check network connectivity

### iOS Build Errors

```bash
# Run pod install
cd platforms/ios
pod install
```

### Android Build Errors

```bash
# Clean and rebuild
cordova clean
cordova build android
```

### Plugin not found

```bash
# List installed plugins
cordova plugin list

# Remove and re-add
cordova plugin remove cordova-plugin-tiktok
cordova plugin add cordova-plugin-tiktok
```

## Advanced Configuration

### Environment Variables

Store credentials securely using environment variables:

```javascript
// config.js
export const tiktokConfig = {
    accessToken: process.env.TIKTOK_ACCESS_TOKEN,
    appId: 'com.myapp',
    tiktokAppId: process.env.TIKTOK_APP_ID
};
```

### Event Properties

Common event properties:

| Property | Type | Description |
|----------|------|-------------|
| `value` | number | Monetary value (e.g., purchase amount) |
| `currency` | string | Currency code (e.g., "USD", "EUR") |
| `content_id` | string | Product/content identifier |
| `content_type` | string | Type of content |
| `subscription_plan` | string | Subscription plan identifier |

## Resources

- [TikTok iOS SDK](https://github.com/tiktok/tiktok-business-ios-sdk)
- [TikTok Android SDK](https://github.com/tiktok/tiktok-business-android-sdk)
- [TikTok Events Manager](https://ads.tiktok.com/events_manager)
- [TikTok For Business Help](https://ads.tiktok.com/help)

## License

MIT

## Support

For issues and questions:
- [GitHub Issues](https://github.com/gratitude/cordova-plugin-tiktok/issues)
- [TikTok For Business Support](https://ads.tiktok.com/help)

## Changelog

### 1.0.0
- Initial release
- Support for iOS and Android
- Standard event tracking
- Custom event tracking
- User identification (Advanced Matching)
- Automatic events (Launch, Install, Purchase)
