#import <Cordova/CDVPlugin.h>

@interface TikTokPlugin : CDVPlugin

- (void)initialize:(CDVInvokedUrlCommand*)command;
- (void)trackEvent:(CDVInvokedUrlCommand*)command;
- (void)trackCustomEvent:(CDVInvokedUrlCommand*)command;
- (void)identify:(CDVInvokedUrlCommand*)command;
- (void)logout:(CDVInvokedUrlCommand*)command;

@end
