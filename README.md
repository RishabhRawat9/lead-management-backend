# Tally Capital - Lead Management Backend

A comprehensive lead management system backend built with Spring Boot for managing loan applications, TCP partners, and customer referrals.

## 🚀 Features

### Multi-Role Authentication System

- **Admin**: Complete oversight of all partners and customers
- **TCP Partners**: Manage assigned leads and track loan applications
- **Customers**: Create referrals and track their loan applications

### Core Functionality

- JWT-based authentication and authorization
- Customer lead management with TCP partner assignment
- Round-robin TCP partner allocation
- Customer referral system
- Loan application tracking and status management
- Partner performance dashboard
- Real-time lead status updates

### Key Capabilities

- Automated TCP partner assignment to new customers
- Lead status tracking (Connected, Follow Up, Sent to Lender, Approved, Rejected)
- Disbursement tracking with dates and amounts
- Customer referral chain management
- Partner statistics (total leads, connected leads, follow-ups, etc.)

## 🛠️ Tech Stack

- **Framework**: Spring Boot 3.5.0
- **Language**: Java 21
- **Database**: MySQL
- **Security**: Spring Security + JWT
- **ORM**: Spring Data JPA (Hibernate)
- **Build Tool**: Gradle
- **Additional Libraries**:
  - Lombok
  - JJWT (JWT handling)
