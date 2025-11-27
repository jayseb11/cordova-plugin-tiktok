#import "TikTokPlugin.h"
#import <TikTokBusinessSDK/TikTokBusinessSDK.h>

@implementation TikTokPlugin

- (void)initialize:(CDVInvokedUrlCommand*)command {
    NSDictionary* config = [command.arguments objectAtIndex:0];
    NSString* accessToken = config[@"accessToken"];
    NSString* appId = config[@"appId"];
    NSString* tiktokAppId = config[@"tiktokAppId"];

    [self.commandDelegate runInBackground:^{
        TikTokConfig *ttConfig = [TikTokConfig configWithAccessToken:accessToken
                                                               appId:appId
                                                          tiktokAppId:tiktokAppId];

        [TikTokBusiness initializeSdk:ttConfig completionHandler:^(BOOL success, NSError *error) {
            CDVPluginResult* pluginResult;
            if (success) {
                pluginResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK
                                                 messageAsString:@"TikTok SDK initialized"];
            } else {
                pluginResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_ERROR
                                                 messageAsString:error.localizedDescription];
            }
            [self.commandDelegate sendPluginResult:pluginResult callbackId:command.callbackId];
        }];
    }];
}

- (void)trackEvent:(CDVInvokedUrlCommand*)command {
    NSString* eventName = [command.arguments objectAtIndex:0];
    NSDictionary* properties = [command.arguments objectAtIndex:1];

    [self.commandDelegate runInBackground:^{
        TikTokBaseEvent *event = [[TikTokBaseEvent alloc] initWithEventName:eventName];

        // Add properties
        if (properties) {
            for (NSString *key in properties) {
                [event addPropertyWithKey:key value:properties[key]];
            }
        }

        [TikTokBusiness trackTTEvent:event];

        CDVPluginResult* pluginResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK
                                                         messageAsString:[NSString stringWithFormat:@"Event tracked: %@", eventName]];
        [self.commandDelegate sendPluginResult:pluginResult callbackId:command.callbackId];
    }];
}

- (void)trackCustomEvent:(CDVInvokedUrlCommand*)command {
    NSString* eventName = [command.arguments objectAtIndex:0];
    NSDictionary* properties = [command.arguments objectAtIndex:1];

    [self.commandDelegate runInBackground:^{
        TikTokBaseEvent *event = [[TikTokBaseEvent alloc] initWithEventName:eventName];

        // Add properties
        if (properties) {
            for (NSString *key in properties) {
                [event addPropertyWithKey:key value:properties[key]];
            }
        }

        [TikTokBusiness trackTTEvent:event];

        CDVPluginResult* pluginResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK
                                                         messageAsString:[NSString stringWithFormat:@"Custom event tracked: %@", eventName]];
        [self.commandDelegate sendPluginResult:pluginResult callbackId:command.callbackId];
    }];
}

- (void)identify:(CDVInvokedUrlCommand*)command {
    NSDictionary* userInfo = [command.arguments objectAtIndex:0];

    NSString* externalId = userInfo[@"externalId"];
    NSString* externalUserName = userInfo[@"externalUserName"];
    NSString* phoneNumber = userInfo[@"phoneNumber"];
    NSString* email = userInfo[@"email"];

    [TikTokBusiness identifyWithExternalID:externalId
                          externalUserName:externalUserName
                               phoneNumber:phoneNumber
                                     email:email];

    CDVPluginResult* pluginResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK
                                                     messageAsString:@"User identified"];
    [self.commandDelegate sendPluginResult:pluginResult callbackId:command.callbackId];
}

- (void)logout:(CDVInvokedUrlCommand*)command {
    [TikTokBusiness logout];

    CDVPluginResult* pluginResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK
                                                     messageAsString:@"User logged out"];
    [self.commandDelegate sendPluginResult:pluginResult callbackId:command.callbackId];
}

@end
