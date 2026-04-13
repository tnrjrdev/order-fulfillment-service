package com.portfolio.orderfulfillment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.messaging")
public class MessagingProperties {

    private Topics topics = new Topics();

    public Topics getTopics() {
        return topics;
    }

    public void setTopics(Topics topics) {
        this.topics = topics;
    }

    public static class Topics {
        private String orderEvents;

        public String getOrderEvents() {
            return orderEvents;
        }

        public void setOrderEvents(String orderEvents) {
            this.orderEvents = orderEvents;
        }
    }
}
