package com.example.meetingscheduler.config;

import com.example.meetingscheduler.entity.Booking;
import com.example.meetingscheduler.entity.Room;
import com.example.meetingscheduler.repository.BookingRepository;
import com.example.meetingscheduler.repository.RoomRepository;
import com.example.meetingscheduler.security.entity.User;
import com.example.meetingscheduler.security.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedData(RoomRepository roomRepository,
                                      BookingRepository bookingRepository,
                                      UserRepository userRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                userRepository.save(new User("admin", passwordEncoder.encode("password"), "ADMIN"));
            }
            if (userRepository.findByUsername("admin@company.com").isEmpty()) {
                userRepository.save(new User("admin@company.com", passwordEncoder.encode("password"), "ADMIN"));
            }
            if (userRepository.findByUsername("employee").isEmpty()) {
                userRepository.save(new User("employee", passwordEncoder.encode("password"), "EMPLOYEE"));
            }
            if (userRepository.findByUsername("employee@company.com").isEmpty()) {
                userRepository.save(new User("employee@company.com", passwordEncoder.encode("password"), "EMPLOYEE"));
            }

            if (roomRepository.count() == 0) {
                Room alpha = roomRepository.save(new Room("Alpha", 8));
                Room beta = roomRepository.save(new Room("Beta", 12));
                Room gamma = roomRepository.save(new Room("Gamma", 6));
                Room delta = roomRepository.save(new Room("Delta", 10));
                Room epsilon = roomRepository.save(new Room("Epsilon", 14));

                LocalDate today = LocalDate.now();
                bookingRepository.save(new Booking(alpha, "Sprint Planning", "Aisha", today.atTime(9, 0), today.atTime(10, 0)));
                bookingRepository.save(new Booking(alpha, "Design Review", "Noah", today.atTime(10, 30), today.atTime(11, 30)));
                bookingRepository.save(new Booking(beta, "Product Sync", "Mina", today.atTime(9, 30), today.atTime(10, 30)));
                bookingRepository.save(new Booking(beta, "Interview Panel", "Liam", today.atTime(11, 0), today.atTime(12, 0)));
                bookingRepository.save(new Booking(gamma, "Architecture Walkthrough", "Sage", today.atTime(8, 0), today.atTime(9, 0)));
                bookingRepository.save(new Booking(gamma, "Client Demo", "Emma", today.atTime(13, 0), today.atTime(14, 0)));
                bookingRepository.save(new Booking(delta, "Roadmap Review", "Owen", today.atTime(10, 0), today.atTime(11, 0)));
                bookingRepository.save(new Booking(delta, "Budget Check", "Zara", today.atTime(14, 0), today.atTime(15, 0)));
                bookingRepository.save(new Booking(epsilon, "Leadership Sync", "Leo", today.atTime(12, 0), today.atTime(13, 0)));
                bookingRepository.save(new Booking(epsilon, "Hiring Call", "Maya", today.atTime(15, 0), today.atTime(16, 0)));
                bookingRepository.save(new Booking(alpha, "Debug Session", "Ethan", today.plusDays(1).atTime(9, 0), today.plusDays(1).atTime(10, 0)));
                bookingRepository.save(new Booking(beta, "API Review", "Hana", today.plusDays(1).atTime(10, 0), today.plusDays(1).atTime(11, 0)));
                bookingRepository.save(new Booking(gamma, "Q&A", "Nora", today.plusDays(1).atTime(13, 0), today.plusDays(1).atTime(14, 0)));
                bookingRepository.save(new Booking(delta, "Training", "Kai", today.plusDays(1).atTime(14, 0), today.plusDays(1).atTime(15, 0)));
                bookingRepository.save(new Booking(epsilon, "Retrospective", "Dina", today.plusDays(1).atTime(15, 0), today.plusDays(1).atTime(16, 0)));
                bookingRepository.save(new Booking(alpha, "Planning", "Ava", today.plusDays(2).atTime(11, 0), today.plusDays(2).atTime(12, 0)));
                bookingRepository.save(new Booking(beta, "Sync", "Riley", today.plusDays(2).atTime(9, 0), today.plusDays(2).atTime(10, 0)));
                bookingRepository.save(new Booking(gamma, "Ops Review", "Jules", today.plusDays(2).atTime(12, 0), today.plusDays(2).atTime(13, 0)));
                bookingRepository.save(new Booking(delta, "Standup", "Selma", today.plusDays(2).atTime(13, 0), today.plusDays(2).atTime(14, 0)));
                bookingRepository.save(new Booking(epsilon, "Strategy", "Milo", today.plusDays(2).atTime(15, 0), today.plusDays(2).atTime(16, 0)));
            }
        };
    }
}
