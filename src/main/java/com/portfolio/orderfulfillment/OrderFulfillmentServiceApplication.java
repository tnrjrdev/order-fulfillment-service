package com.portfolio.orderfulfillment;

import com.portfolio.orderfulfillment.config.MessagingProperties;
import com.portfolio.orderfulfillment.config.SecurityProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableConfigurationProperties({SecurityProperties.class, MessagingProperties.class})
@EnableKafka
public class OrderFulfillmentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderFulfillmentServiceApplication.class, args);
    }
}
