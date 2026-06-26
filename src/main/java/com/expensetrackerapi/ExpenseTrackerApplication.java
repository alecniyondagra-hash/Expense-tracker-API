// Author: iradukunda emmanuel
// Registration: 23317/2023

package com.expensetrackerapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class ExpenseTrackerApplication {
    public static void main(String[] args) {
        new SpringApplicationBuilder(ExpenseTrackerApplication.class)
                .properties(
                        "spring.datasource.url=jdbc:mysql://localhost:3306/expense_tracker_db?createDatabaseIfNotExist=true",
                        "spring.datasource.username=root",
                        "spring.datasource.password=Andymaxy@123!",
                        "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver",
                        "spring.jpa.hibernate.ddl-auto=update",
                        "spring.jpa.show-sql=true",
                        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect",
                        "server.port=8080",
                        "server.servlet.context-path=/api/v1",
                        "spring.mail.host=smtp.gmail.com",
                        "spring.mail.port=587",
                        "spring.mail.username=your_email@gmail.com",
                        "spring.mail.password=your_app_password",
                        "spring.mail.properties.mail.smtp.auth=true",
                        "spring.mail.properties.mail.smtp.starttls.enable=true"
                )
                .run(args);
    }
}