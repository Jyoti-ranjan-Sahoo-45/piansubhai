**Business Requirements Specification (BRS)**

**BioWaste Connect - Biomedical Waste Disposal System**

**Authors: Sambit Mohapatra , Piyansu Sahoo , Prabir Jena , Satyam Sinha , Sheetal Samantray**

**Date: 8th June 2026**

**Version: 1.0**

# **Version History**

| **Version** | **Date** | **Authors**                                                                                                 | **Description**                       |
| ----------- | -------- | ----------------------------------------------------------------------------------------------------------- | ------------------------------------- |
| 0.1         |          | Sambit Mohapatra,<br><br>Piyansu Sahoo ,<br><br>Prabir Jena,<br><br>Satyam Sinha ,<br><br>Sheetal Samantray | Initial draft done by **Piyansu**     |
| ---         | ---      | ---                                                                                                         | ---                                   |
| 0.2         |          | Sambit Mohapatra,<br><br>Piyansu Sahoo ,<br><br>Prabir Jena,<br><br>Satyam Sinha ,<br><br>Sheetal Samantray | Changes done suggested by **Prabir**  |
| ---         | ---      | ---                                                                                                         | ---                                   |
| 0.3         |          | Sambit Mohapatra,<br><br>Piyansu Sahoo ,<br><br>Prabir Jena,<br><br>Satyam Sinha ,<br><br>Sheetal Samantray | Changes done suggested by **Sambit**  |
| ---         | ---      | ---                                                                                                         | ---                                   |
| 0.4         |          | Sambit Mohapatra,<br><br>Piyansu Sahoo ,<br><br>Prabir Jena,<br><br>Satyam Sinha ,<br><br>Sheetal Samantray | Changes done suggested by **Sheetal** |
| ---         | ---      | ---                                                                                                         | ---                                   |
| 0.5         |          | Sambit Mohapatra,<br><br>Piyansu Sahoo ,<br><br>Prabir Jena,<br><br>Satyam Sinha ,<br><br>Sheetal Samantray | Changes done suggested by **Satyam**  |
| ---         | ---      | ---                                                                                                         | ---                                   |
|             |          |                                                                                                             |                                       |
| ---         | ---      | ---                                                                                                         | ---                                   |

# **Table of Contents**

- Business Objective……………………………………………………………………………………………04  
    1.1 Success Criteria
- Introduction……………………………………………………………………………………………………….05
- Background………………………………………………………………………………………………………..06
- Scope…………………………………………………………………………………………………………………..07  
    4.1 In Scope  
    4.2 Out of Scope
- Stakeholders………………………………………………………………………………………………………09
- Business Requirements……………………………………………………………………………………10  
    6.1 General Business Requirements  
    6.2 User-Specific Business Requirements  
    6.3 Vendor-Specific Business Requirements
- Functional Requirements…………………………………………………………………………………12

 7.1 Registration & Authentication Module  
  7.1.1 User Registration  
  7.1.2 Vendor Registration  
  7.1.3 Authentication

7.2 Dashboard Module  
  7.2.1 User Dashboard - KPIs  
  7.2.2 Vendor Dashboard - KPIs  
  7.2.3 User Dashboard - Analytics  
  7.2.4 Vendor Dashboard - Analytics  
  7.2.5 User Quick Actions  
  7.2.6 Vendor Quick Actions

7.3 User Module - Request Waste Pickup

7.4 Create Pickup Request

7.4.1 Waste Information

7.4.2 Core Fields

7.4.3 Additional Fields  
  7.4.4 Remarks  
  7.4.5 Submission

7.5 Vendor Module - Pickup Requests

7.6 Vendor Actions

7.6.1 Reject Request  
  7.6.2 Accept Request

      7.7 Cost Approval & Payment Workflow

  7.8 Pickup Completion Workflow

  7.9 Disposal Workflow

  7.10 Request Lifecycle - Status Model

  7.11 Disposal Reports Module  
  7.11.1 User Disposal Report - Contents  
  7.11.2 Vendor Disposal Report - Contents

  7.12 Notifications

- Dependencies……………………………………………………………………………………………………25
- Risks…………………………………………………………………………………………………………………….25
- Assumptions and Constraints……………………………………………………………………….26  
    10.1 Assumptions  
    10.2 Constraints
- Glossary……………………………………………………………………………………………………………..27

## **1\. Business Objective**

The Waste Pickup and Disposal Management Platform (hereafter referred to as "the

Platform") is conceived as a digital intermediary that connects waste generators with waste

collection and disposal service providers within a single, transparent, and accountable

ecosystem. The platform addresses the persistent inefficiencies of the unorganized waste-

handling sector; fragmented communication, opaque pricing, lack of disposal traceability,

and the absence of verifiable compliance documentation.

The principal business objectives that this initiative seeks to achieve are detailed below.

| **Ref**   | **Business Objective**                                | **Description and Justification**                                                                                                                                                                                                                                                              |
| --------- | ----------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **BO-01** | Establish a two-sided digital marketplace             | Create a reliable channel where Users (waste generators) can raise pickup requests and Vendors (collection/disposal providers) can respond, quote, and fulfil those requests. A structured marketplace eliminates informal, untraceable transactions and creates measurable economic activity. |
| ---       | ---                                                   | ---                                                                                                                                                                                                                                                                                            |
| BO-02     | Improve transparency in pricing and transactions      | Provide clear visibility of vendor-quoted costs, the platform service fee, and the total payable amount before any commitment. Transparent pricing builds user trust and reduces disputes.                                                                                                     |
| ---       | ---                                                   | ---                                                                                                                                                                                                                                                                                            |
| BO-03     | Enable end-to-end traceability of the waste lifecycle | Track every request from creation through pickup, payment, completion, and final disposal. Traceability supports environmental accountability and regulatory compliance.                                                                                                                       |
| ---       | ---                                                   | ---                                                                                                                                                                                                                                                                                            |
| BO-04     | Generate a recurring, scalable revenue stream         | Monetize the platform through a 5% service fee levied on each successful transaction. This commission-based model scales directly with transaction volume.                                                                                                                                     |
| ---       | ---                                                   | ---                                                                                                                                                                                                                                                                                            |
| BO-05     | Provide verifiable disposal compliance documentation  | Issue professional, downloadable disposal reports for every completed request, enabling Users and Vendors to demonstrate responsible waste handling to auditors, regulators, and corporate ESG programs.                                                                                       |
| ---       | ---                                                   | ---                                                                                                                                                                                                                                                                                            |
| BO-06     | Deliver actionable analytics to both roles            | Equip Users and Vendors with dashboards, KPIs, and analytics that support better decision-making, operational planning, and sustainability reporting.                                                                                                                                          |
| ---       | ---                                                   | ---                                                                                                                                                                                                                                                                                            |
| BO-07     | Promote environmentally responsible disposal          | Encourage proper segregation and category-based handling of waste, contributing to recycling and circular-economy goals and supporting national/regional sustainability targets.                                                                                                               |
| ---       | ---                                                   | ---                                                                                                                                                                                                                                                                                            |
| BO-08     | Reduce operational friction and turnaround time       | Streamline the request-to-disposal cycle through automation, notifications, and structured workflows, reducing manual coordination effort for both parties.                                                                                                                                    |
| ---       | ---                                                   | ---                                                                                                                                                                                                                                                                                            |

### 1.1 Success Criteria

The achievement of the above objectives will be measured by the following indicative success criteria:

- Reduction in average request-to-pickup turnaround time.
- Growth in the number of registered active Users and Vendors.
- Volume and value of successfully completed and disposed transactions.
- Percentage of requests with successfully generated disposal certificates.
- User and Vendor satisfaction scores (CSAT).
- Platform fee revenue growth quarter-over-quarter.

## **2\. Introduction**

This Business Requirements Specification (BRS) document defines, in business terms, the complete set of requirements for the Waste Pickup and Disposal Management Platform. It serves as the authoritative reference that bridges the business vision and the subsequent technical design, development, testing, and deployment activities.

The purpose of this document is to:

- Articulate the business problem and the value proposition of the proposed solution.
- Define the scope of the system, distinguishing what is included from what is deliberately excluded.
- Identify all stakeholders and their interests.
- Describe the business and functional requirements in sufficient detail to enable solution architecture and development.
- Establish the workflows, statuses, and business rules governing platform operations.
- Define dashboard KPIs, analytics, and report structures for each user role.
- Capture dependencies, risks, assumptions, and constraints relevant to successful delivery.

This document deliberately focuses on the what and why of the system from a business perspective rather than the how of implementation. Technical decisions (technology stack, database design, infrastructure, etc.) will be elaborated in subsequent System Requirements Specification (SRS) and design artifacts that derive from this BRS.

The intended readership includes ILP/Talent Development faculty and Team members.

## **3\. Background**

The collection, transportation, and disposal of waste remains a significant operational and environmental challenge across both urban and semi-urban regions. A large proportion of waste-handling activity is conducted through informal, fragmented arrangements characterized by the following pain points:

- **Lack of structured discovery:** Waste generators (Hospitals, factories, offices, institutions, research centres) struggle to identify reliable collection vendors operating in their locality.
- **Opaque and inconsistent pricing:** Costs are negotiated informally, with no standardized quoting mechanism, leading to disputes and mistrust.
- **No traceability or accountability:** Once waste leaves the generator, there is rarely any verifiable record of where and how it was disposed, raising concerns about illegal dumping and improper handling.
- **Absence of compliance documentation:** Businesses and institutions increasingly require proof of responsible disposal for regulatory, audit, or ESG (Environmental, Social, and Governance) purposes, yet such documentation is seldom available.
- **Inefficient coordination:** Scheduling, confirmation, and payment are handled through phone calls and cash, with no centralized tracking or analytics.

Simultaneously, several macro-level trends create a strong case for a digital intervention:

- Rising regulatory emphasis on waste segregation, recycling, and responsible disposal.
- Growing corporate and institutional demand for ESG and sustainability reporting.
- Widespread smartphone and internet penetration enabling digital service adoption.
- A growing population of organized and semi-organized waste vendors seeking a steady stream of business.

The proposed Platform responds directly to these conditions by digitizing the entire waste pickup and disposal value chain. It introduces structured registration, transparent quoting, secure digital payments, status-driven workflow tracking, and certificate-grade disposal reporting. In doing so, it transforms an informal, opaque activity into a transparent, measurable, and accountable digital service.

## **4\. Scope**

This section defines the boundaries of the Platform. It establishes which capabilities are included in the current initiative (In Scope) and which are explicitly excluded (Out of Scope) to manage stakeholder expectations and prevent scope creep.

### 4.1 In Scope

The following capabilities are within the scope of the Platform as defined by this BRS:

| **Ref** | **In-Scope Capability**                                 | **Description**                                                                                                                                                                                                        |
| ------- | ------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| IS-01   | Dual-role registration and authentication               | Separate registration and login mechanisms for Users (waste generators) and Vendors (service providers), with role-specific data capture.                                                                              |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-02   | Role-based dashboards                                   | Distinct main dashboards for Users and Vendors, each presenting role-relevant KPIs, analytical graphs, quick actions, recent activity, and notifications.                                                              |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-03   | Detailed analytics pages                                | A dedicated analytics view per role, accessible via a top navigation switch, offering deeper trend analysis.                                                                                                           |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-04   | Waste pickup request management (User)                  | Creation, listing, filtering, sorting, searching, and tracking of pickup requests by Users.                                                                                                                            |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-05   | Pickup request handling (Vendor)                        | Listing, filtering, accepting, rejecting, quoting, and status management of assigned requests by Vendors.                                                                                                              |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-06   | Cost approval, payment workflow and vendor subscription | Vendor quoting, transparent display of vendor amount, platform fee (5%), and total payable, plus user acceptance and digital payment. Vendors will have to pay a periodic subscription cost to access the application. |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-07   | Pickup completion and confirmation workflow             | Vendor-initiated completion followed by mandatory User confirmation before finalization.                                                                                                                               |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-08   | Disposal lifecycle tracking                             | Vendor-updated disposal status closing the operational lifecycle.                                                                                                                                                      |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-09   | Disposal report generation                              | Downloadable PDF disposal/compliance reports for both Users and Vendors.                                                                                                                                               |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-10   | Notifications                                           | In-application and supporting notifications across key lifecycle events.                                                                                                                                               |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-11   | Vendor discovery and selection                          | Searchable, filterable vendor selection during request creation.                                                                                                                                                       |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |
| IS-12   | Audit trail and status history                          | Recording of key state transitions for traceability.                                                                                                                                                                   |
| ---     | ---                                                     | ---                                                                                                                                                                                                                    |

### **4.2 Out of Scope**

The following are explicitly excluded from the current scope and may be considered for future phases:

| **Ref** | **Out-of-Scope Item**                                | **Rationale / Future Consideration**                                                                    |
| ------- | ---------------------------------------------------- | ------------------------------------------------------------------------------------------------------- |
| OS-01   | Logistics fleet management / GPS vehicle tracking    | Real-time vehicle routing and tracking is a distinct logistics capability reserved for a later phase.   |
| ---     | ---                                                  | ---                                                                                                     |
| OS-02   | IoT-based smart bin integration                      | Sensor-driven automated pickup triggers are outside current scope.                                      |
| ---     | ---                                                  | ---                                                                                                     |
| OS-03   | Government / municipal regulatory portal integration | Direct integration with regulatory bodies is deferred pending compliance frameworks.                    |
| ---     | ---                                                  | ---                                                                                                     |
| OS-04   | Inventory / weighbridge hardware integration         | Physical weighing equipment integration is excluded; quantities are self-declared and vendor-validated. |
| ---     | ---                                                  | ---                                                                                                     |
| OS-05   | Marketplace for recycled material resale             | Secondary trading of recovered materials is a separate business line.                                   |
| ---     | ---                                                  | ---                                                                                                     |
| OS-06   | Multi-language / multi-currency support beyond INR   | The initial release operates in INR and a single primary language.                                      |
| ---     | ---                                                  | ---                                                                                                     |
| OS-07   | Native mobile applications                           | The initial delivery is a responsive web application; native apps are a future enhancement.             |
| ---     | ---                                                  | ---                                                                                                     |

## **5\. Stakeholders**

The following stakeholders have a vested interest in the successful delivery and operation of the Platform. Each is described together with their role and primary interests.

| **Ref** | **Stakeholder**           | **Type**             | **Primary Interest / Responsibility**                                                                                      |
| ------- | ------------------------- | -------------------- | -------------------------------------------------------------------------------------------------------------------------- |
| SH-01   | User (Waste Generator)    | Primary External     | Raise pickup requests, choose vendors, pay transparently, obtain disposal proof. Households, shops, offices, institutions. |
| ---     | ---                       | ---                  | ---                                                                                                                        |
| SH-02   | Vendor (Service Provider) | Primary External     | Receive, accept, quote, and fulfil requests; grow business; obtain settlement and operational analytics.                   |
| ---     | ---                       | ---                  | ---                                                                                                                        |
| SH-03   | Platform Administrator    | Internal Operational | Manages users, vendors, master data, dispute resolution, and platform health.                                              |
| ---     | ---                       | ---                  | ---                                                                                                                        |

## **6\. Business Requirements**

This section captures high-level business requirements (BR) that express what the business needs the Platform to deliver. These requirements are role-distinguished where applicable and are subsequently decomposed into functional requirements in Section 7.

### 6.1 General Business Requirements

| **Ref** | **Business Requirement**                                                                                                             | **Description**                                                                                      |
| ------- | ------------------------------------------------------------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------- |
| BR-01   | The Platform shall support two distinct primary roles; User and Vendor; with separate registration, authentication, and dashboards.  | Clear role separation ensures each party receives a tailored experience and appropriate data access. |
| ---     | ---                                                                                                                                  | ---                                                                                                  |
| BR-02   | The Platform shall provide transparent pricing that clearly shows the vendor amount, platform fee, and total payable before payment. | Transparency is central to trust and dispute avoidance.                                              |
| ---     | ---                                                                                                                                  | ---                                                                                                  |
| BR-03   | The Platform shall levy a service fee equal to 5% of the vendor-quoted amount on each transaction.                                   | This is the primary revenue mechanism.                                                               |
| ---     | ---                                                                                                                                  | ---                                                                                                  |
| BR-04   | The Platform shall maintain full traceability of each request across its entire lifecycle.                                           | Required for accountability, dispute resolution, and compliance.                                     |
| ---     | ---                                                                                                                                  | ---                                                                                                  |
| BR-05   | The Platform shall require explicit user confirmation of pickup completion before a request is finalized.                            | Protects the user and prevents premature closure or fraud.                                           |
| ---     | ---                                                                                                                                  | ---                                                                                                  |
| BR-06   | The Platform shall generate downloadable, certificate-grade disposal reports for completed requests.                                 | Provides verifiable proof of responsible disposal.                                                   |
| ---     | ---                                                                                                                                  | ---                                                                                                  |
| BR-07   | The Platform shall present role-specific KPIs, analytics, and notifications.                                                         | Supports informed decision-making and engagement.                                                    |
| ---     | ---                                                                                                                                  | ---                                                                                                  |
| BR-08   | The Platform shall enforce secure handling of personal, transactional, and payment data.                                             | Protects stakeholders and meets data-protection expectations.                                        |
| ---     | ---                                                                                                                                  | ---                                                                                                  |

### 6.2 User-Specific Business Requirements

| **Ref** | **Business Requirement**                                                                                               |
| ------- | ---------------------------------------------------------------------------------------------------------------------- |
| BR-U-01 | Users shall be able to register with personal and location details and authenticate securely.                          |
| ---     | ---                                                                                                                    |
| BR-U-02 | Users shall be able to create waste pickup requests specifying waste details, location, schedule, and a chosen vendor. |
| ---     | ---                                                                                                                    |
| BR-U-03 | Users shall be able to view, filter, sort, and search all their requests in a consolidated list.                       |
| ---     | ---                                                                                                                    |
| BR-U-04 | Users shall be able to review vendor quotes, accept them, and complete payment digitally.                              |
| ---     | ---                                                                                                                    |
| BR-U-05 | Users shall be able to confirm successful pickup before a request is finalized.                                        |
| ---     | ---                                                                                                                    |
| BR-U-06 | Users shall be able to download a disposal report for completed requests.                                              |
| ---     | ---                                                                                                                    |

### 6.3 Vendor-Specific Business Requirements

| **Ref** | **Business Requirement**                                                                                                                |
| ------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| BR-V-01 | Vendors shall be able to register with business and location details, including preferred waste categories, and authenticate securely.  |
| ---     | ---                                                                                                                                     |
| BR-V-02 | Vendors shall be able to go through the subscription module and make period payments which will allow the vendors to access the system. |
| ---     | ---                                                                                                                                     |
| BR-V-03 | Vendors shall be able to view all assigned pickup requests with full details.                                                           |
| ---     | ---                                                                                                                                     |
| BR-V-04 | Vendors shall be able to accept requests, provide a pickup cost and method of disposal, or reject requests with optional remarks.       |
| ---     | ---                                                                                                                                     |
| BR-V-05 | Vendors shall be able to view payment confirmation and update pickup and disposal statuses.                                             |
| ---     | ---                                                                                                                                     |
| BR-V-06 | Vendors shall be able to download disposal reports for completed requests.                                                              |
| ---     | ---                                                                                                                                     |

## **7\. Functional Requirements**

This section details the functional requirements (FR) of the Platform, organized by module. Each module describes the behavior, fields, business rules, workflows, and - where requested - recommended enhancements with business justification.

### 7.1 Registration & Authentication Module

#### 7.1.1 User Registration

The system shall provide a User registration form capturing the following information:

| **Field**          | **Type**        | **Mandatory** | **Validation / Notes**                                  |
| ------------------ | --------------- | ------------- | ------------------------------------------------------- |
| Full Name          | Text            | Yes           | Alphabetic, reasonable length.                          |
| ---                | ---             | ---           | ---                                                     |
| Mobile Number      | Numeric         | Yes           | Valid mobile format; used for OTP and notifications.    |
| ---                | ---             | ---           | ---                                                     |
| Email Address      | Email           | Yes           | Valid format; unique; used for login and communication. |
| ---                | ---             | ---           | ---                                                     |
| Company Associated | Text            | No            | Alphanumeric, reasonable length.                        |
| ---                | ---             | ---           | ---                                                     |
| State              | Dropdown        | Yes           | From a master list.                                     |
| ---                | ---             | ---           | ---                                                     |
| District           | Dropdown        | Yes           | Dependent on selected State.                            |
| ---                | ---             | ---           | ---                                                     |
| City               | Dropdown / Text | Yes           | Dependent on District where available.                  |
| ---                | ---             | ---           | ---                                                     |
| Pincode            | Numeric         | Yes           | Valid postal code format.                               |
| ---                | ---             | ---           | ---                                                     |
| Password           | Password        | Yes           | Strong-password policy enforced.                        |
| ---                | ---             | ---           | ---                                                     |

#### 7.1.2 Vendor Registration

The system shall provide a Vendor registration form capturing the following information:

| **Field**                  | **Type**        | **Mandatory** | **Validation / Notes**                                                       |
| -------------------------- | --------------- | ------------- | ---------------------------------------------------------------------------- |
| Vendor Name                | Text            | Yes           | Business identity.                                                           |
| ---                        | ---             | ---           | ---                                                                          |
| Contact Number             | Numeric         | Yes           | Valid mobile format.                                                         |
| ---                        | ---             | ---           | ---                                                                          |
| Company Associated         | Text            | No            | Alphanumeric, reasonable length.                                             |
| ---                        | ---             | ---           | ---                                                                          |
| Email Address              | Email           | Yes           | Valid format; unique.                                                        |
| ---                        | ---             | ---           | ---                                                                          |
| State                      | Dropdown        | Yes           | From master list.                                                            |
| ---                        | ---             | ---           | ---                                                                          |
| District                   | Dropdown        | Yes           | Dependent on State.                                                          |
| ---                        | ---             | ---           | ---                                                                          |
| City                       | Dropdown / Text | Yes           | Dependent on District.                                                       |
| ---                        | ---             | ---           | ---                                                                          |
| Pincode                    | Numeric         | Yes           | Valid postal code.                                                           |
| ---                        | ---             | ---           | ---                                                                          |
| Preferred Waste Categories | Multi-select    | No            | One or more of Plastic, Glass, Paper, Metal, E-Waste, Organic Waste, Others. |
| ---                        | ---             | ---           | ---                                                                          |
| Password                   | Password        | Yes           | Strong-password policy.                                                      |
| ---                        | ---             | ---           | ---                                                                          |

**Business Rule BR-REG-01:** Preferred Waste Categories represent vendor preferences only and do not restrict the vendor from receiving or accepting requests belonging to other categories. They are used to improve discovery relevance and ranking during vendor selection, not as a hard filter.

#### 7.1.3 Authentication

| **Ref**    | **Functional Requirement**                                                                                           |
| ---------- | -------------------------------------------------------------------------------------------------------------------- |
| FR-AUTH-01 | The system shall provide separate login interfaces (or a role-selectable login) for Users and Vendors.               |
| ---        | ---                                                                                                                  |
| FR-AUTH-02 | The system shall authenticate credentials securely and reject invalid attempts with appropriate messaging.           |
| ---        | ---                                                                                                                  |
| FR-AUTH-03 | Upon successful login, the system shall redirect each role to its respective dashboard.                              |
| ---        | ---                                                                                                                  |
| FR-AUTH-04 | The system shall support password reset / recovery via the registered email or mobile number.                        |
| ---        | ---                                                                                                                  |
| FR-AUTH-05 | The system shall enforce session management with secure timeout and logout.                                          |
| ---        | ---                                                                                                                  |
| FR-AUTH-06 | The system should support OTP-based verification of mobile/email during registration to ensure contact authenticity. |
| ---        | ---                                                                                                                  |

### 7.2 Dashboard Module

Both User and Vendor dashboards shall comprise a Main Dashboard and a Detailed Analytics Page accessible via a top navigation switch/tab. Each dashboard presents role-relevant KPIs, analytical graphs, quick action shortcuts, a recent activity summary, and notifications.

#### 7.2.1 User Dashboard - KPIs

| **KPI**                                   | **Definition**                                      | **Business Justification**                                     |
| ----------------------------------------- | --------------------------------------------------- | -------------------------------------------------------------- |
| Total Requests Raised                     | Count of all pickup requests created.               | Gives the user a sense of overall engagement and waste output. |
| ---                                       | ---                                                 | ---                                                            |
| Active / In-Progress Requests             | Requests not yet finalized.                         | Highlights what needs attention and tracking.                  |
| ---                                       | ---                                                 | ---                                                            |
| Completed & Disposed Requests             | Requests that reached "Disposed Off".               | Demonstrates responsible disposal accomplished.                |
| ---                                       | ---                                                 | ---                                                            |
| Total Quantity of Waste Disposed          | Aggregate quantity (by unit/category).              | Core sustainability metric for the user.                       |
| ---                                       | ---                                                 | ---                                                            |
| Total Amount Spent                        | Sum of all payments (vendor amount + platform fee). | Financial transparency and budgeting.                          |
| ---                                       | ---                                                 | ---                                                            |
| Pending Payments / Quotes Awaiting Action | Requests awaiting user acceptance/payment.          | Drives timely action and reduces stalled requests.             |
| ---                                       | ---                                                 | ---                                                            |
| Average Pickup Turnaround Time            | Mean time from request to successful pickup.        | Indicates service efficiency experienced.                      |
| ---                                       | ---                                                 | ---                                                            |

#### 7.2.2 Vendor Dashboard - KPIs

| **KPI**                          | **Definition**                                        | **Business Justification**                                    |
| -------------------------------- | ----------------------------------------------------- | ------------------------------------------------------------- |
| Total Requests Received          | Count of all requests assigned to the vendor.         | Measures inbound demand.                                      |
| ---                              | ---                                                   | ---                                                           |
| Pending Requests Awaiting Action | New requests needing to be accepted/rejected.         | Drives prompt response and SLA adherence.                     |
| ---                              | ---                                                   | ---                                                           |
| Pending payment Requests         | Payment requests sent back to the User for approval.  | Shows if the price range is acceptable to your customer base. |
| ---                              | ---                                                   | ---                                                           |
| Accepted / In-Progress Requests  | Active engagements.                                   | Operational workload visibility.                              |
| ---                              | ---                                                   | ---                                                           |
| Completed & Disposed Requests    | Successfully closed engagements.                      | Reflects fulfillment performance.                             |
| ---                              | ---                                                   | ---                                                           |
| Total Earnings                   | Sum of vendor amounts received (net of platform fee). | Core financial metric for the vendor.                         |
| ---                              | ---                                                   | ---                                                           |
| Total Quantity Collected         | Aggregate quantity collected/disposed of.             | Operational throughput and capacity insight.                  |
| ---                              | ---                                                   | ---                                                           |
| Acceptance Rate                  | Accepted ÷ total received.                            | Indicates responsiveness and selectivity.                     |
| ---                              | ---                                                   | ---                                                           |
| Average Response Time            | Mean time to accept/reject a request.                 | Service-quality and SLA indicator.                            |
| ---                              | ---                                                   | ---                                                           |

#### 7.2.3 User Dashboard - Analytics

| **Analytic**                       | **Visualization**    | **Business Justification**                                                   |
| ---------------------------------- | -------------------- | ---------------------------------------------------------------------------- |
| Waste disposed by category         | Pie / donut chart    | Reveals the user's waste composition and recycling profile.                  |
| ---                                | ---                  | ---                                                                          |
| Monthly / quarterly disposal trend | Line / bar chart     | Shows volume trends over time for planning and sustainability tracking.      |
| ---                                | ---                  | ---                                                                          |
| Spend trend over time              | Line chart           | Helps the user understand and forecast disposal expenditure.                 |
| ---                                | ---                  | ---                                                                          |
| Request status distribution        | Stacked bar / funnel | Visualizes where requests stand across the lifecycle.                        |
| ---                                | ---                  | ---                                                                          |
| Vendor usage distribution          | Bar chart            | Shows reliance on particular vendors and supports diversification decisions. |
| ---                                | ---                  | ---                                                                          |

#### 7.2.4 Vendor Dashboard - Analytics

| **Analytic**                          | **Visualization** | **Business Justification**                               |
| ------------------------------------- | ----------------- | -------------------------------------------------------- |
| Earnings trend over time              | Line / bar chart  | Tracks revenue performance and seasonality.              |
| ---                                   | ---               | ---                                                      |
| Requests by waste category            | Pie / bar chart   | Reveals demand mix to guide capacity and specialization. |
| ---                                   | ---               | ---                                                      |
| Requests by geography (district/city) | Bar / heat map    | Identifies high-demand service areas for expansion.      |
| ---                                   | ---               | ---                                                      |
| Acceptance vs rejection trend         | Stacked bar       | Monitors responsiveness and business capture.            |
| ---                                   | ---               | ---                                                      |
| Completion / disposal cycle time      | Line chart        | Highlights operational efficiency and bottlenecks.       |
| ---                                   | ---               | ---                                                      |
| Quantity collected by category        | Bar chart         | Supports throughput planning and recycling reporting.    |
| ---                                   | ---               | ---                                                      |

#### 7.2.5 User Quick Actions

| **Quick Action**         | **Justification**                                                          |
| ------------------------ | -------------------------------------------------------------------------- |
| Request Pickup           | Primary action; immediate access reduces friction in raising new requests. |
| ---                      | ---                                                                        |
| View My Requests         | Fast navigation to track ongoing requests.                                 |
| ---                      | ---                                                                        |
| Pending Payments         | Surfaces actions requiring payment to keep requests moving.                |
| ---                      | ---                                                                        |
| Download Disposal Report | Quick access to compliance documentation.                                  |
| ---                      | ---                                                                        |

#### 7.2.6 Vendor Quick Actions

| **Quick Action**         | **Justification**                                     |
| ------------------------ | ----------------------------------------------------- |
| View Pending Requests    | Prioritizes new requests needing response.            |
| ---                      | ---                                                   |
| Update Request Status    | Rapid status progression (accept, complete, dispose). |
| ---                      | ---                                                   |
| View Earnings            | Immediate financial visibility.                       |
| ---                      | ---                                                   |
| Download Disposal Report | Quick access to documentation for records.            |
| ---                      | ---                                                   |

### 7.3 User Module - Request Waste Pickup

The system shall provide a sidebar menu option named "Request Waste Pickup". On selection, the system shall display all pickup requests submitted by the logged-in user in a tabular format with the following fields:

| **Column**      | **Description**                                                         |
| --------------- | ----------------------------------------------------------------------- |
| Request ID      | Unique system-generated identifier.                                     |
| ---             | ---                                                                     |
| Waste Category  | Selected category (or custom value if "Others").                        |
| ---             | ---                                                                     |
| Sub Category    | Free-text sub-classification.                                           |
| ---             | ---                                                                     |
| Quantity        | Declared quantity.                                                      |
| ---             | ---                                                                     |
| Unit            | Kilograms / Litres / Pieces.                                            |
| ---             | ---                                                                     |
| Pickup Location | Address of pickup.                                                      |
| ---             | ---                                                                     |
| Vendor          | Selected vendor name.                                                   |
| ---             | ---                                                                     |
| Requested Date  | Date the request was created.                                           |
| ---             | ---                                                                     |
| Pickup Date     | Scheduled pickup date.                                                  |
| ---             | ---                                                                     |
| Status          | Current lifecycle status.                                               |
| ---             | ---                                                                     |
| Cost            | Vendor-quoted cost (where available).                                   |
| ---             | ---                                                                     |
| Payment Status  | Pending / Paid / Refunded.                                              |
| ---             | ---                                                                     |
| Disposal Status | Not Started / Disposed Off.                                             |
| ---             | ---                                                                     |
| Actions         | Contextual actions (view, accept quote, pay, confirm, download report). |
| ---             | ---                                                                     |

| **Ref**   | **Functional Requirement**                                                                        |
| --------- | ------------------------------------------------------------------------------------------------- |
| FR-URP-01 | The list shall support filtering (e.g., by status, category, vendor, date range, payment status). |
| ---       | ---                                                                                               |
| FR-URP-02 | The list shall support sorting on key columns (date, status, cost).                               |
| ---       | ---                                                                                               |
| FR-URP-03 | The list shall support keyword search (e.g., Request ID, vendor, category).                       |
| ---       | ---                                                                                               |
| FR-URP-04 | The list shall support pagination for large data volumes.                                         |
| ---       | ---                                                                                               |
| FR-URP-05 | Action availability shall be contextual to the current request status.                            |
| ---       | ---                                                                                               |

### 7.4 Create Pickup Request

The system shall provide a "Request Pickup" button that opens a modal/form. The form shall be organized into the following sections.

### 7.4.1 Waste Information

- Waste Category (Dropdown) - predefined values: Plastic, Glass, Paper, Metal, E-Waste, Organic Waste, Others.
- Business Rule BR-CPR-01: If "Others" is selected, the system shall display an additional custom category text field, which becomes mandatory.

#### 7.4.2 Core Fields

| **Field**        | **Type**       | **Mandatory** | **Notes**                                                  |
| ---------------- | -------------- | ------------- | ---------------------------------------------------------- |
| Sub Category     | Text           | Optional      | Finer classification of the waste.                         |
| ---              | ---            | ---           | ---                                                        |
| Quantity         | Numeric        | Yes           | Positive number.                                           |
| ---              | ---            | ---           | ---                                                        |
| Unit Selector    | Dropdown       | Yes           | Kilograms / Litres / Pieces.                               |
| ---              | ---            | ---           | ---                                                        |
| Pickup Location  | Text / Address | Yes           | Full address; may default to registered address.           |
| ---              | ---            | ---           | ---                                                        |
| Pickup Date      | Date           | Yes           | Must be a current/future date.                             |
| ---              | ---            | ---           | ---                                                        |
| Pickup Time      | Time / Slot    | Yes           | Preferred time or slot.                                    |
| ---              | ---            | ---           | ---                                                        |
| Vendor Selection | Modal Table    | Yes           | Opens a searchable, filterable table of available vendors. |
| ---              | ---            | ---           | ---                                                        |

**Vendor Selection (FR-CPR-02):** The vendor selection control shall open a searchable and filterable table showing available vendors with relevant information to support selection, including: Vendor Name, Location (District/City), Preferred Waste Categories, and (recommended) Rating, Completed Pickups, and Average Response Time.

#### 7.4.3 Additional Fields

The following additional fields are rendered only when the User clicks on "Open additional information", it will be a collapsible section, these inputs will improve operational efficiency, safety, and traceability. Each is accompanied by its business justification.

| **Additional Field**          | **Type**       | **Business Justification**                                                                                                     |
| ----------------------------- | -------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| Waste Images                  | Image Upload   | Allows the vendor to assess type, condition, and volume before pickup, improving quote accuracy and reducing on-site disputes. |
| ---                           | ---            | ---                                                                                                                            |
| Special Handling Instructions | Text           | Communicates safety or handling needs (e.g., fragile, sharp, leaking) to protect personnel and equipment.                      |
| ---                           | ---            | ---                                                                                                                            |
| Hazardous Indicator           | Boolean / Flag | Flags hazardous waste requiring specialized handling and compliance, reducing risk and liability.                              |
| ---                           | ---            | ---                                                                                                                            |
| Contact Person                | Text           | Identifies the on-site person for coordination, improving pickup success rate.                                                 |
| ---                           | ---            | ---                                                                                                                            |
| Alternate Contact Number      | Numeric        | Provides a fallback contact to avoid failed pickups.                                                                           |
| ---                           | ---            | ---                                                                                                                            |

#### 7.4.4 Remarks

- **Remarks (FR-CPR-03):** A free-text remarks field shall be provided for any additional information.

#### 7.4.5 Submission

- **FR-CPR-04:** The user shall be able to submit the completed request. Upon submission, the system shall create the request with status "Pending" (awaiting vendor action) and notify the selected vendor.

### 7.5 Vendor Module - Pickup Requests

The system shall provide a sidebar menu option named "Pickup Requests". The page shall display all pickup requests assigned or submitted to the vendor.

| **Ref**   | **Functional Requirement**                                                                                                     |
| --------- | ------------------------------------------------------------------------------------------------------------------------------ |
| FR-VPR-01 | The page shall display complete request details (all fields submitted by the user, including images and special instructions). |
| ---       | ---                                                                                                                            |
| FR-VPR-02 | The page shall provide status tracking for each request.                                                                       |
| ---       | ---                                                                                                                            |
| FR-VPR-03 | The page shall support filtering (status, category, date range, location).                                                     |
| ---       | ---                                                                                                                            |
| FR-VPR-04 | The page shall support search (Request ID, user, category).                                                                    |
| ---       | ---                                                                                                                            |
| FR-VPR-05 | The page shall support sorting on key columns.                                                                                 |
| ---       | ---                                                                                                                            |

### 7.6 Vendor Actions

#### 7.6.1 Reject Request

| **Ref**  | **Functional Requirement**                                                                    |
| -------- | --------------------------------------------------------------------------------------------- |
| FR-VA-01 | The vendor shall be able to reject a request.                                                 |
| ---      | ---                                                                                           |
| FR-VA-02 | The vendor may provide optional rejection remarks.                                            |
| ---      | ---                                                                                           |
| FR-VA-03 | The rejection reason shall be visible to the user.                                            |
| ---      | ---                                                                                           |
| FR-VA-04 | Upon rejection, the request status shall change to "Rejected" and the user shall be notified. |
| ---      | ---                                                                                           |

#### 7.6.2 Accept Request

| **Ref**  | **Functional Requirement**                                                                                                      |
| -------- | ------------------------------------------------------------------------------------------------------------------------------- |
| FR-VA-05 | The vendor shall be able to accept a request.                                                                                   |
| ---      | ---                                                                                                                             |
| FR-VA-06 | Upon acceptance, the vendor must provide a Pickup Cost (in INR).                                                                |
| ---      | ---                                                                                                                             |
| FR-VA-07 | The quoted cost shall be sent back to the user for approval.                                                                    |
| ---      | ---                                                                                                                             |
| FR-VA-08 | Upon acceptance, the request status shall change to "Quote Provided" / "Awaiting User Approval" and the user shall be notified. |
| ---      | ---                                                                                                                             |

### 7.7 Cost Approval & Payment Workflow

Once the vendor submits the cost, the user shall be able to view the quote and proceed through approval and payment.

Platform Fee Rule (BR-PAY-01): The platform fee = 5% of the vendor-quoted amount. The system shall clearly display:

| **Line Item**        | **Example (Vendor Amount ₹1,000)** |
| -------------------- | ---------------------------------- |
| Vendor Amount        | ₹1,000.00                          |
| ---                  | ---                                |
| Platform Fee (5%)    | ₹50.00                             |
| ---                  | ---                                |
| Total Payable Amount | ₹1,050.00                          |
| ---                  | ---                                |

| **Ref**   | **Functional Requirement**                                                                                    |
| --------- | ------------------------------------------------------------------------------------------------------------- |
| FR-PAY-01 | The user shall be able to view the quoted vendor amount and the platform fee.                                 |
| ---       | ---                                                                                                           |
| FR-PAY-02 | The system shall compute and display Vendor Amount, Platform Fee, and Total Payable Amount transparently.     |
| ---       | ---                                                                                                           |
| FR-PAY-03 | The user shall be able to Accept Quotes.                                                                      |
| ---       | ---                                                                                                           |
| FR-PAY-04 | The user shall be able to Proceed to Payment via a secure payment mechanism.                                  |
| ---       | ---                                                                                                           |
| FR-PAY-05 | Upon successful payment, the vendor shall see a payment confirmation.                                         |
| ---       | ---                                                                                                           |
| FR-PAY-06 | Upon successful payment, the request status shall change to "Pickup Scheduled".                               |
| ---       | ---                                                                                                           |
| FR-PAY-07 | The system shall record payment details (amount, fee, timestamp, reference) for reconciliation and reporting. |
| ---       | ---                                                                                                           |

### 7.8 Pickup Completion Workflow

After collecting the waste, the vendor updates the status; however, this does not finalize the request until the user confirms.

| **Ref**  | **Functional Requirement**                                                         |
| -------- | ---------------------------------------------------------------------------------- |
| FR-PC-01 | The vendor shall be able to set the status to "Pickup Completed" after collection. |
| ---      | ---                                                                                |
| FR-PC-02 | Setting "Pickup Completed" shall not immediately finalize the request.             |
| ---      | ---                                                                                |
| FR-PC-03 | The user shall receive a confirmation request to verify the pickup.                |
| ---      | ---                                                                                |
| FR-PC-04 | The user shall verify whether the pickup was completed successfully.               |
| ---      | ---                                                                                |
| FR-PC-05 | Only after user confirmation, the status shall become "Pickup Successful".         |
| ---      | ---                                                                                |

### 7.9 Disposal Workflow

| **Ref**    | **Functional Requirement**                                                                                                                                             |
| ---------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| FR-DISP-01 | After waste disposal, the vendor shall update the status to "Disposed Off".                                                                                            |
| ---        | ---                                                                                                                                                                    |
| FR-DISP-02 | The "Disposed Off" status shall complete the operational lifecycle of the request.                                                                                     |
| ---        | ---                                                                                                                                                                    |
| FR-DISP-03 | (Recommended) The vendor should be able to attach disposal evidence (e.g., disposal facility name, disposal date, evidence image) to strengthen the compliance record. |
| ---        | ---                                                                                                                                                                    |

### 7.10 Request Lifecycle - Status Model

The following table consolidates the complete status model and the actor responsible for each transition.

| **Sequence** | **Status**                              | **Triggered By**       | **Description**                                             |
| ------------ | --------------------------------------- | ---------------------- | ----------------------------------------------------------- |
| 1            | Pending                                 | User (on submission)   | Request created, awaiting vendor action.                    |
| ---          | ---                                     | ---                    | ---                                                         |
| 2a           | Rejected                                | Vendor                 | Vendor declines; reason visible to user.                    |
| ---          | ---                                     | ---                    | ---                                                         |
| 2b           | Quote Provided / Awaiting User Approval | Vendor                 | Vendor accepts and provides cost.                           |
| ---          | ---                                     | ---                    | ---                                                         |
| 3            | Pickup Scheduled                        | System (after payment) | User accepted quote and paid; vendor sees confirmation.     |
| ---          | ---                                     | ---                    | ---                                                         |
| 4            | Pickup Completed                        | Vendor                 | Vendor reports collection done; awaiting user confirmation. |
| ---          | ---                                     | ---                    | ---                                                         |
| 5            | Pickup Successful                       | User (confirmation)    | The User verifies successful pickup.                        |
| ---          | ---                                     | ---                    | ---                                                         |
| 6            | Disposed Off                            | Vendor                 | Waste disposed; lifecycle complete; report available.       |
| ---          | ---                                     | ---                    | ---                                                         |

\[Pending\]  
│ vendor rejects ───────────────► \[Rejected\]  
│ vendor accepts + quotes  
▼  
\[Quote Provided / Awaiting User Approval\]  
│ user accepts quote + pays  
▼  
\[Pickup Scheduled\]  
│ vendor collects waste  
▼  
\[Pickup Completed\] ── (NOT final) ──► user confirmation requested  
│ user confirms success  
▼  
\[Pickup Successful\]  
│ vendor disposes waste  
▼  
\[Disposed Off\] ──► Disposal Report available

### 7.11 Disposal Reports Module

Both Users and Vendors shall have access to a "Download Disposal Report" action that generates a PDF report for each completed request. The report shall resemble a professional disposal/compliance certificate.

#### 7.11.1 User Disposal Report - Contents

| **Section**            | **Contents**                                                                         | **Business Rationale**                             |
| ---------------------- | ------------------------------------------------------------------------------------ | -------------------------------------------------- |
| Report Header          | Platform name, logo, "Disposal Report" title, unique report number, generation date. | Establishes authenticity and uniqueness.           |
| ---                    | ---                                                                                  | ---                                                |
| Request Identification | Request ID, request date, status, pickup date.                                       | Links the certificate to a verifiable transaction. |
| ---                    | ---                                                                                  | ---                                                |
| User Details           | User name, contact, pickup location.                                                 | Identifies the waste generator.                    |
| ---                    | ---                                                                                  | ---                                                |
| Vendor Details         | Vendor/business name, contact, location.                                             | Identifies the responsible service provider.       |
| ---                    | ---                                                                                  | ---                                                |
| Waste Details          | Category, sub-category, quantity, unit, hazardous indicator.                         | Documents what was disposed.                       |
| ---                    | ---                                                                                  | ---                                                |
| Disposal Details       | Disposal status, disposal date, disposal facility/evidence (if available).           | Provides proof of responsible disposal.            |
| ---                    | ---                                                                                  | ---                                                |
| Financial Summary      | Vendor amount, platform fee, total paid, payment reference.                          | Financial record for the user.                     |
| ---                    | ---                                                                                  | ---                                                |
| Sustainability Note    | Quantity diverted from improper disposal; category recycling note.                   | Supports the user's environmental records/ESG.     |
| ---                    | ---                                                                                  | ---                                                |
| Authentication Footer  | System-generated stamp, QR/verification code, disclaimer.                            | Enables verification and prevents forgery.         |
| ---                    | ---                                                                                  | ---                                                |

#### 7.11.2 Vendor Disposal Report - Contents

| **Section**                   | **Contents**                                                                         | **Business Rationale**                       |
| ----------------------------- | ------------------------------------------------------------------------------------ | -------------------------------------------- |
| Report Header                 | Platform name, logo, "Disposal Report" title, unique report number, generation date. | Authenticity.                                |
| ---                           | ---                                                                                  | ---                                          |
| Request Identification        | Request ID, dates, status.                                                           | Traceable transaction reference.             |
| ---                           | ---                                                                                  | ---                                          |
| Vendor Details                | Vendor/business name, contact, location, (registration ID if any).                   | Establishes the servicing entity.            |
| ---                           | ---                                                                                  | ---                                          |
| User / Generator Details      | Generator name, location.                                                            | Records the source of waste.                 |
| ---                           | ---                                                                                  | ---                                          |
| Waste Details                 | Category, sub-category, quantity, unit, hazardous indicator.                         | Operational and compliance record.           |
| ---                           | ---                                                                                  | ---                                          |
| Collection & Disposal Details | Pickup date, completion confirmation, disposal date, facility/method.                | Demonstrates fulfilment and proper disposal. |
| ---                           | ---                                                                                  | ---                                          |
| Financial Summary             | Vendor amount earned, platform fee deducted, net settlement, payment reference.      | Vendor's financial record.                   |
| ---                           | ---                                                                                  | ---                                          |
| Performance Note              | Turnaround time; cumulative quantity handled (optional).                             | Supports vendor's operational records.       |
| ---                           | ---                                                                                  | ---                                          |
| Authentication Footer         | System stamp, verification code, disclaimer.                                         | Verification and integrity.                  |
| ---                           | ---                                                                                  | ---                                          |

| **Ref**   | **Functional Requirement**                                                                                                            |
| --------- | ------------------------------------------------------------------------------------------------------------------------------------- |
| FR-REP-01 | The system shall generate a PDF report only for requests that have reached "Disposed Off" (or as configured for completed lifecycle). |
| ---       | ---                                                                                                                                   |
| FR-REP-02 | The report shall include a unique report number.                                                                                      |
| ---       | ---                                                                                                                                   |
| FR-REP-03 | The report shall be downloadable by both the relevant User and Vendor.                                                                |
| ---       | ---                                                                                                                                   |
| FR-REP-04 | The report content shall be role-appropriate as specified above.                                                                      |
| ---       | ---                                                                                                                                   |

### 7.12 Notifications

| **Notification Event**                        | **Value**                                     |
| --------------------------------------------- | --------------------------------------------- |
| New request received (Vendor)                 | Prompts timely vendor response.               |
| ---                                           | ---                                           |
| Quote provided (User)                         | Drives user action and payment.               |
| ---                                           | ---                                           |
| Payment received (Vendor)                     | Confirms readiness to schedule pickup.        |
| ---                                           | ---                                           |
| Pickup completed / confirmation needed (User) | Ensures user verification step is not missed. |
| ---                                           | ---                                           |
| Disposal completed (User)                     | Signals report availability.                  |
| ---                                           | ---                                           |

Notifications should be delivered via in-app channels, with email/SMS recommended for critical events.

## **8\. Dependencies**

The successful delivery and operation of the Platform depends on the following internal and external factors.

| **Ref** | **Dependency**            | **Description**                                                                                                 | **Type**   |
| ------- | ------------------------- | --------------------------------------------------------------------------------------------------------------- | ---------- |
| DEP-01  | Payment Gateway           | A secure, reliable third-party payment gateway is required to process digital payments and the 5% platform fee. | External   |
| ---     | ---                       | ---                                                                                                             | ---        |
| DEP-02  | PDF Generation Capability | A reliable mechanism/library to render certificate-grade PDF disposal reports.                                  | Technical  |
| ---     | ---                       | ---                                                                                                             | ---        |
| DEP-03  | Notification Channels     | Email/SMS service providers for critical notifications.                                                         | External   |
| ---     | ---                       | ---                                                                                                             | ---        |
| DEP-04  | Geographic Master Data    | Accurate State / District / City / Pincode master data for cascading dropdowns.                                 | Data       |
| ---     | ---                       | ---                                                                                                             | ---        |
| DEP-05  | Hosting & Infrastructure  | Stable hosting environment with adequate availability and security.                                             | Technical  |
| ---     | ---                       | ---                                                                                                             | ---        |
| DEP-06  | User Adoption             | A sufficient base of users raising requests for transaction volume.                                             | Business   |
| ---     | ---                       | ---                                                                                                             | ---        |
| DEP-07  | Regulatory Reference      | Awareness of applicable waste-handling and data-protection regulations to align documentation.                  | Compliance |
| ---     | ---                       | ---                                                                                                             | ---        |

## **9\. Risks**

The following risks have been identified along with their potential impact and recommended mitigation.

| **Ref** | **Risk**                          | **Impact**                                                     | **Likelihood** | **Mitigation**                                                      |
| ------- | --------------------------------- | -------------------------------------------------------------- | -------------- | ------------------------------------------------------------------- |
| RK-01   | Insufficient vendor participation | Users cannot find vendors; marketplace fails to gain traction. | Medium         | Targeted vendor onboarding campaigns; incentives for early vendors. |
| ---     | ---                               | ---                                                            | ---            | ---                                                                 |
| RK-02   | Low user adoption                 | Inadequate transaction volume and revenue.                     | Medium         | Marketing, ease-of-use, recurring pickups, referral programs.       |
| ---     | ---                               | ---                                                            | ---            | ---                                                                 |
| RK-03   | Payment failures or disputes      | User dissatisfaction; revenue leakage.                         | Medium         | Reliable gateway; clear fee display; refund and dispute workflows.  |
| ---     | ---                               | ---                                                            | ---            | ---                                                                 |
| RK-04   | Disputes over pickup completion   | Conflicts between users and vendors.                           | Medium         | Mandatory user confirmation; administrator escalation; audit trail. |
| ---     | ---                               | ---                                                            | ---            | ---                                                                 |
| RK-05   | Fraudulent or misdeclared waste   | Quote inaccuracy; safety/compliance issues.                    | Medium         | Mandatory hazardous indicator, images, vendor validation, KYC.      |
| ---     | ---                               | ---                                                            | ---            | ---                                                                 |

## **10\. Assumptions and Constraints**

### 10.1 Assumptions

| **Ref** | **Assumption**                                                                                                                      |
| ------- | ----------------------------------------------------------------------------------------------------------------------------------- |
| AS-01   | Users and Vendors have access to the internet and a compatible web browser.                                                         |
| ---     | ---                                                                                                                                 |
| AS-02   | All monetary transactions are conducted in Indian Rupees (INR).                                                                     |
| ---     | ---                                                                                                                                 |
| AS-03   | Quantities declared by users are self-reported and subsequently validated by vendors; no automated weighing hardware is integrated. |
| ---     | ---                                                                                                                                 |
| AS-04   | A third-party payment gateway will be available and integrable for digital payments.                                                |
| ---     | ---                                                                                                                                 |
| AS-05   | Vendors are willing and able to provide disposal information to populate compliance reports.                                        |
| ---     | ---                                                                                                                                 |
| AS-06   | The platform fee is fixed at 5% of the vendor-quoted amount unless changed by the Platform Administrator via configuration.         |
| ---     | ---                                                                                                                                 |
| AS-07   | Geographic master data (State/District/City/Pincode) is available and reasonably accurate.                                          |
| ---     | ---                                                                                                                                 |
| AS-08   | Both roles are responsible for providing accurate registration and request information.                                             |
| ---     | ---                                                                                                                                 |

### 10.2 Constraints

| **Ref** | **Constraint**                                                                                    |
| ------- | ------------------------------------------------------------------------------------------------- |
| CN-01   | The initial release is a responsive web application; native mobile apps are out of scope.         |
| ---     | ---                                                                                               |
| CN-02   | The platform fee is exactly 5% of the vendor-quoted amount as a business rule.                    |
| ---     | ---                                                                                               |
| CN-03   | A request cannot be finalized as "Pickup Successful" without explicit user confirmation.          |
| ---     | ---                                                                                               |
| CN-04   | Preferred Waste Categories must not restrict the requests a vendor can receive or accept.         |
| ---     | ---                                                                                               |
| CN-05   | The system supports a single currency (INR) and a single primary language in the initial release. |
| ---     | ---                                                                                               |
| CN-06   | Disposal reports are generated only for requests that have completed the defined lifecycle.       |
| ---     | ---                                                                                               |

## **11\. Glossary**

| **Term**                   | **Definition**                                                                                       |
| -------------------------- | ---------------------------------------------------------------------------------------------------- |
| BRS                        | Business Requirements Specification - this document.                                                 |
| ---                        | ---                                                                                                  |
| User                       | A waste generator who registers to raise waste pickup requests.                                      |
| ---                        | ---                                                                                                  |
| Vendor                     | A waste collection and disposal service provider who fulfills requests.                              |
| ---                        | ---                                                                                                  |
| Pickup Request             | A formal request raised by a user for waste to be collected and disposed of.                         |
| ---                        | ---                                                                                                  |
| Waste Category             | The primary classification of waste (Plastic, Glass, Paper, Metal, E-Waste, Organic Waste, Others).  |
| ---                        | ---                                                                                                  |
| Sub Category               | A finer classification of waste within a category.                                                   |
| ---                        | ---                                                                                                  |
| Preferred Waste Categories | Vendor preference indicators that aid discovery but do not restrict accepted requests.               |
| ---                        | ---                                                                                                  |
| Platform Fee               | A service charge equal to 5% of the vendor-quoted amount, levied by the platform.                    |
| ---                        | ---                                                                                                  |
| Vendor Amount              | The cost quoted by the vendor for performing the pickup/disposal.                                    |
| ---                        | ---                                                                                                  |
| Total Payable Amount       | Vendor Amount + Platform Fee, payable by the user.                                                   |
| ---                        | ---                                                                                                  |
| Quote                      | The vendor-provided pickup cost awaiting user approval.                                              |
| ---                        | ---                                                                                                  |
| KPI                        | Key Performance Indicator - a measurable value indicating performance.                               |
| ---                        | ---                                                                                                  |
| Disposal Report            | A certificate-grade PDF documenting the completed disposal of waste.                                 |
| ---                        | ---                                                                                                  |
| Status                     | The current state of a request within its lifecycle.                                                 |
| ---                        | ---                                                                                                  |
| ESG                        | Environmental, Social, and Governance - a framework for sustainability and responsibility reporting. |
| ---                        | ---                                                                                                  |
| SLA                        | Service Level Agreement - a commitment to a defined level of service.                                |
| ---                        | ---                                                                                                  |
| OTP                        | One-Time Password used for verification.                                                             |
| ---                        | ---                                                                                                  |
| INR                        | Indian Rupee, the currency used by the platform.                                                     |
| ---                        | ---                                                                                                  |

_End of Business Requirements Specification - Biomedical Waste Disposal System (v1.0)._