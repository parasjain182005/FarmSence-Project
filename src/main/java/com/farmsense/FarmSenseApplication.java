package com.farmsense;

// ─────────────────────────────────────────────────────────────
//  FarmSenseApplication.java — The Main Class
//
//  WHAT DOES THIS DO?
//  This is the entry point of our Spring Boot application.
//  Think of it like "server.js" in Node.js — it starts everything.
//
//  KEY ANNOTATION:
//  @SpringBootApplication = combines 3 annotations:
//    1. @Configuration    — this class can define beans (objects)
//    2. @EnableAutoConfiguration — Spring Boot auto-configures things
//    3. @ComponentScan    — scans for @Controller, @Service, etc.
// ─────────────────────────────────────────────────────────────

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication  // This one annotation does all the magic!
public class FarmSenseApplication {

    // The main method — Java programs always start here
    public static void main(String[] args) {

        // This single line starts the entire Spring Boot server
        SpringApplication.run(FarmSenseApplication.class, args);

        // Print a startup message (like the Node.js console.log)
        System.out.println("\n🌿 FarmSense Spring Boot Backend Started!");
        System.out.println("   → http://localhost:3000");
        System.out.println("   ✅ Data stored in ./data/\n");
    }
}
