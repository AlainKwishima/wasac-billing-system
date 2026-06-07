```mermaid
flowchart TB
  %% Clients
  subgraph C["Client Layer"]
    Web["Frontend SPA<br/>React + Vite"]
    Postman["Postman / Swagger UI"]
  end

  %% API layer
  subgraph A["API Layer"]
    Gateway["Spring Boot REST API<br/>/api/v1"]
    AuthCtrl["AuthController"]
    ProfileCtrl["ProfileController"]
    UserCtrl["UserController"]
    RoleCtrl["RoleController"]
    CustomerCtrl["CustomerController"]
    MeterCtrl["MeterController"]
    ReadingCtrl["MeterReadingController"]
    TariffCtrl["TariffController"]
    ChargeCtrl["ChargeConfigController"]
    BillCtrl["BillController"]
    PaymentCtrl["PaymentController"]
    NotificationCtrl["NotificationController"]
    DashboardCtrl["DashboardController"]
  end

  %% Security
  subgraph S["Security Layer"]
    JwtFilter["JWT Authentication Filter"]
    JwtService["JWT Service"]
    SecurityConfig["Spring Security Config"]
    RBAC["Role-Based Access Control<br/>ADMIN / OPERATOR / FINANCE / CUSTOMER"]
  end

  %% Service layer
  subgraph V["Service Layer"]
    AuthSvc["AuthService"]
    ProfileSvc["ProfileService"]
    UserSvc["UserService"]
    RoleSvc["RoleService"]
    CustomerSvc["CustomerService"]
    MeterSvc["MeterService"]
    ReadingSvc["MeterReadingService"]
    TariffSvc["TariffService"]
    ChargeSvc["ChargeConfigService"]
    BillingSvc["BillingService"]
    PaymentSvc["PaymentService"]
    NotificationSvc["NotificationService"]
    DashboardSvc["DashboardService"]
    EmailSvc["EmailService"]
    PasswordResetSvc["PasswordResetService"]
    VerificationSvc["VerificationService"]
  end

  %% Utility / business rules
  subgraph U["Business Rules / Utilities"]
    Mapper["DTO Mapper / BillingMapper"]
    Calc["Tariff Calculator"]
    CurrentUser["CurrentUserService"]
    CurrentCustomer["CurrentCustomerService"]
    Validation["Validation + Exception Handling"]
    DBRoutine["Database Routines<br/>Triggers / Stored Procedures"]
  end

  %% Data layer
  subgraph D["Data Layer"]
    UserRepo["UserRepository"]
    RoleRepo["RoleRepository"]
    CustomerRepo["CustomerRepository"]
    MeterRepo["MeterRepository"]
    ReadingRepo["MeterReadingRepository"]
    TariffRepo["TariffPlanRepository"]
    ServiceChargeRepo["ServiceChargeConfigRepository"]
    TaxRepo["TaxConfigRepository"]
    PenaltyRepo["PenaltyConfigRepository"]
    BillRepo["BillRepository"]
    PaymentRepo["PaymentRepository"]
    NotificationRepo["NotificationRepository"]
  end

  %% Persistence
  subgraph P["Persistence"]
    DB["PostgreSQL Database<br/>WASAC Billing Schema"]
    Triggers["Billing Notification Triggers<br/>Bill Generated / Bill Paid"]
  end

  %% External services
  subgraph X["External Services"]
    Mail["Email Provider<br/>Brevo / SMTP"]
    OCR["Swagger / OpenAPI Docs"]
  end

  %% Request flow
  Web --> Gateway
  Postman --> Gateway

  Gateway --> JwtFilter
  JwtFilter --> SecurityConfig
  SecurityConfig --> RBAC
  JwtFilter --> JwtService

  Gateway --> AuthCtrl
  Gateway --> ProfileCtrl
  Gateway --> UserCtrl
  Gateway --> RoleCtrl
  Gateway --> CustomerCtrl
  Gateway --> MeterCtrl
  Gateway --> ReadingCtrl
  Gateway --> TariffCtrl
  Gateway --> ChargeCtrl
  Gateway --> BillCtrl
  Gateway --> PaymentCtrl
  Gateway --> NotificationCtrl
  Gateway --> DashboardCtrl

  AuthCtrl --> AuthSvc
  ProfileCtrl --> ProfileSvc
  UserCtrl --> UserSvc
  RoleCtrl --> RoleSvc
  CustomerCtrl --> CustomerSvc
  MeterCtrl --> MeterSvc
  ReadingCtrl --> ReadingSvc
  TariffCtrl --> TariffSvc
  ChargeCtrl --> ChargeSvc
  BillCtrl --> BillingSvc
  PaymentCtrl --> PaymentSvc
  NotificationCtrl --> NotificationSvc
  DashboardCtrl --> DashboardSvc

  AuthSvc --> UserRepo
  AuthSvc --> RoleRepo
  AuthSvc --> JwtService
  AuthSvc --> EmailSvc
  AuthSvc --> VerificationSvc

  ProfileSvc --> UserRepo
  ProfileSvc --> CurrentUser

  UserSvc --> UserRepo
  UserSvc --> RoleRepo
  UserSvc --> EmailSvc
  UserSvc --> NotificationSvc

  RoleSvc --> RoleRepo

  CustomerSvc --> CustomerRepo
  CustomerSvc --> UserRepo
  CustomerSvc --> RoleRepo
  CustomerSvc --> CurrentCustomer

  MeterSvc --> MeterRepo
  MeterSvc --> CustomerRepo
  MeterSvc --> CurrentCustomer

  ReadingSvc --> ReadingRepo
  ReadingSvc --> MeterRepo
  ReadingSvc --> CurrentUser
  ReadingSvc --> CurrentCustomer

  TariffSvc --> TariffRepo
  ChargeSvc --> ServiceChargeRepo
  ChargeSvc --> TaxRepo
  ChargeSvc --> PenaltyRepo

  BillingSvc --> BillRepo
  BillingSvc --> MeterRepo
  BillingSvc --> ReadingRepo
  BillingSvc --> TariffRepo
  BillingSvc --> ServiceChargeRepo
  BillingSvc --> TaxRepo
  BillingSvc --> PenaltyRepo
  BillingSvc --> CurrentUser
  BillingSvc --> CurrentCustomer
  BillingSvc --> Calc
  BillingSvc --> Mapper

  PaymentSvc --> PaymentRepo
  PaymentSvc --> BillRepo
  PaymentSvc --> CurrentUser
  PaymentSvc --> CurrentCustomer
  PaymentSvc --> NotificationSvc

  NotificationSvc --> NotificationRepo
  NotificationSvc --> UserRepo
  NotificationSvc --> CurrentUser

  DashboardSvc --> UserRepo
  DashboardSvc --> CustomerRepo
  DashboardSvc --> MeterRepo
  DashboardSvc --> ReadingRepo
  DashboardSvc --> BillRepo
  DashboardSvc --> PaymentRepo
  DashboardSvc --> NotificationRepo
  DashboardSvc --> CurrentUser
  DashboardSvc --> CurrentCustomer

  %% Persistence chain
  UserRepo --> DB
  RoleRepo --> DB
  CustomerRepo --> DB
  MeterRepo --> DB
  ReadingRepo --> DB
  TariffRepo --> DB
  ServiceChargeRepo --> DB
  TaxRepo --> DB
  PenaltyRepo --> DB
  BillRepo --> DB
  PaymentRepo --> DB
  NotificationRepo --> DB

  DB --> Triggers
  Triggers --> NotificationRepo

  %% External integrations
  EmailSvc --> Mail
  Gateway --> OCR

  %% Cross-cutting concerns
  Validation -.-> Gateway
  Validation -.-> V
  Validation -.-> U
  RBAC -.-> Gateway
  RBAC -.-> V
  Mapper -.-> V
```



