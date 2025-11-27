const exec = require('cordova/exec');
const SERVICE_NAME = 'TikTok';

class TikTokPlugin {
    /**
     * Initialize TikTok SDK
     * @param {Object} config - { accessToken, appId, tiktokAppId }
     * @returns {Promise}
     */
    initialize(config) {
        return new Promise((resolve, reject) => {
            exec(resolve, reject, SERVICE_NAME, 'initialize', [config]);
        });
    }

    /**
     * Track standard event
     * @param {string} eventName - Standard event name (e.g., 'Purchase', 'ViewContent')
     * @param {Object} properties - Event properties (optional)
     * @returns {Promise}
     */
    trackEvent(eventName, properties = {}) {
        return new Promise((resolve, reject) => {
            exec(resolve, reject, SERVICE_NAME, 'trackEvent', [eventName, properties]);
        });
    }

    /**
     * Track custom event
     * @param {string} eventName - Custom event name
     * @param {Object} properties - Event properties (optional)
     * @returns {Promise}
     */
    trackCustomEvent(eventName, properties = {}) {
        return new Promise((resolve, reject) => {
            exec(resolve, reject, SERVICE_NAME, 'trackCustomEvent', [eventName, properties]);
        });
    }

    /**
     * Identify user (Advanced Matching)
     * @param {Object} userInfo - { externalId, email, phoneNumber, externalUserName }
     * @returns {Promise}
     */
    identify(userInfo) {
        return new Promise((resolve, reject) => {
            exec(resolve, reject, SERVICE_NAME, 'identify', [userInfo]);
        });
    }

    /**
     * Logout user
     * @returns {Promise}
     */
    logout() {
        return new Promise((resolve, reject) => {
            exec(resolve, reject, SERVICE_NAME, 'logout', []);
        });
    }
}

module.exports = new TikTokPlugin();
