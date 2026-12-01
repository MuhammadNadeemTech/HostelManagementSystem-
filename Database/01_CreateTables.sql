/* =====================================================================
   HOSTEL MANAGEMENT SYSTEM - DATABASE SCHEMA
   File 1 of 4 : Create database and tables
   DBMS        : Microsoft SQL Server
   Run order   : 01_CreateTables.sql -> 02_ViewsProceduresTriggers.sql
                 -> 03_SampleData.sql -> 04_CreateAppLogin.sql
   ===================================================================== */

-- Create the database only if it does not exist
IF DB_ID('HostelDB') IS NULL
    CREATE DATABASE HostelDB;
GO

USE HostelDB;
GO

-- Drop old tables (child tables first, because of foreign keys)
IF OBJECT_ID('Fees', 'U')      IS NOT NULL DROP TABLE Fees;
IF OBJECT_ID('Students', 'U')  IS NOT NULL DROP TABLE Students;
IF OBJECT_ID('Employees', 'U') IS NOT NULL DROP TABLE Employees;
IF OBJECT_ID('Rooms', 'U')     IS NOT NULL DROP TABLE Rooms;
IF OBJECT_ID('Blocks', 'U')    IS NOT NULL DROP TABLE Blocks;
IF OBJECT_ID('Users', 'U')     IS NOT NULL DROP TABLE Users;
GO

/* ---------------------------------------------------------------------
   USERS : people who can log in to the system (admin / warden)
   Passwords are stored as BCrypt hashes (made by Spring Security),
   never as plain text. A BCrypt hash is 60 characters long.
   --------------------------------------------------------------------- */
CREATE TABLE Users
(
    UserID       INT IDENTITY(1,1) PRIMARY KEY,
    Username     VARCHAR(50)  NOT NULL,
    PasswordHash VARCHAR(100) NOT NULL,
    FullName     VARCHAR(100) NOT NULL,
    Role         VARCHAR(20)  NOT NULL,

    CONSTRAINT UQ_Users_Username UNIQUE (Username),
    CONSTRAINT CK_Users_Role CHECK (Role IN ('Admin', 'Warden'))
);
GO

/* ---------------------------------------------------------------------
   BLOCKS : hostel buildings (e.g. Block A for boys, Block B for girls)
   --------------------------------------------------------------------- */
CREATE TABLE Blocks
(
    BlockID   INT IDENTITY(1,1) PRIMARY KEY,
    BlockName VARCHAR(20) NOT NULL,
    Gender    VARCHAR(6)  NOT NULL,     -- which students can live here

    CONSTRAINT UQ_Blocks_Name UNIQUE (BlockName),
    CONSTRAINT CK_Blocks_Gender CHECK (Gender IN ('Male', 'Female'))
);
GO

/* ---------------------------------------------------------------------
   ROOMS : every room belongs to one block
   Relationship: Block (1) ---- (M) Room
   --------------------------------------------------------------------- */
CREATE TABLE Rooms
(
    RoomID      INT IDENTITY(1,1) PRIMARY KEY,
    RoomNumber  VARCHAR(10)   NOT NULL,
    BlockID     INT           NOT NULL,
    Floor       INT           NOT NULL,
    RoomType    VARCHAR(10)   NOT NULL,
    Capacity    INT           NOT NULL,
    MonthlyRent DECIMAL(10,2) NOT NULL,

    CONSTRAINT UQ_Rooms_Number UNIQUE (RoomNumber),
    CONSTRAINT FK_Rooms_Blocks FOREIGN KEY (BlockID) REFERENCES Blocks(BlockID),
    CONSTRAINT CK_Rooms_Floor CHECK (Floor BETWEEN 0 AND 10),
    CONSTRAINT CK_Rooms_Type CHECK (RoomType IN ('Single', 'Double', 'Triple')),
    CONSTRAINT CK_Rooms_Capacity CHECK (Capacity BETWEEN 1 AND 3),
    CONSTRAINT CK_Rooms_Rent CHECK (MonthlyRent > 0)
);
GO

/* ---------------------------------------------------------------------
   STUDENTS : a student lives in at most ONE room (RoomID can be NULL)
   Relationship: Room (1) ---- (M) Student
   If a room is deleted, its students are not deleted; they just
   become "no room" (ON DELETE SET NULL).
   --------------------------------------------------------------------- */
CREATE TABLE Students
(
    StudentID     INT IDENTITY(1,1) PRIMARY KEY,
    RollNo        VARCHAR(20)  NOT NULL,
    FullName      VARCHAR(100) NOT NULL,
    Gender        VARCHAR(6)   NOT NULL,
    CNIC          CHAR(15)     NOT NULL,      -- format: 12345-1234567-1
    Phone         VARCHAR(15)  NOT NULL,
    Email         VARCHAR(100) NULL,
    Department    VARCHAR(50)  NOT NULL,
    GuardianName  VARCHAR(100) NOT NULL,
    GuardianPhone VARCHAR(15)  NOT NULL,
    Address       VARCHAR(200) NULL,
    RoomID        INT          NULL,
    AdmissionDate DATE         NOT NULL DEFAULT GETDATE(),

    CONSTRAINT UQ_Students_RollNo UNIQUE (RollNo),
    CONSTRAINT UQ_Students_CNIC UNIQUE (CNIC),
    CONSTRAINT CK_Students_Gender CHECK (Gender IN ('Male', 'Female')),
    CONSTRAINT FK_Students_Rooms FOREIGN KEY (RoomID)
        REFERENCES Rooms(RoomID) ON DELETE SET NULL
);
GO

/* ---------------------------------------------------------------------
   EMPLOYEES : hostel staff, each one works in one block
   Relationship: Block (1) ---- (M) Employee
   --------------------------------------------------------------------- */
CREATE TABLE Employees
(
    EmployeeID  INT IDENTITY(1,1) PRIMARY KEY,
    FullName    VARCHAR(100)  NOT NULL,
    CNIC        CHAR(15)      NOT NULL,
    Phone       VARCHAR(15)   NOT NULL,
    Designation VARCHAR(30)   NOT NULL,
    Shift       VARCHAR(10)   NOT NULL,
    BlockID     INT           NOT NULL,
    Salary      DECIMAL(10,2) NOT NULL,
    JoiningDate DATE          NOT NULL DEFAULT GETDATE(),

    CONSTRAINT UQ_Employees_CNIC UNIQUE (CNIC),
    CONSTRAINT FK_Employees_Blocks FOREIGN KEY (BlockID) REFERENCES Blocks(BlockID),
    CONSTRAINT CK_Employees_Designation CHECK (Designation IN
        ('Warden', 'Cook', 'Security Guard', 'Cleaner', 'Electrician', 'Accountant')),
    CONSTRAINT CK_Employees_Shift CHECK (Shift IN ('Morning', 'Evening', 'Night')),
    CONSTRAINT CK_Employees_Salary CHECK (Salary > 0)
);
GO

/* ---------------------------------------------------------------------
   FEES : one fee record per student per month
   Relationship: Student (1) ---- (M) Fee
   If a student is deleted, his fee records are also deleted (CASCADE).
   --------------------------------------------------------------------- */
CREATE TABLE Fees
(
    FeeID     INT IDENTITY(1,1) PRIMARY KEY,
    StudentID INT           NOT NULL,
    FeeMonth  DATE          NOT NULL,     -- always the 1st day of the month
    Amount    DECIMAL(10,2) NOT NULL,
    DueDate   DATE          NOT NULL,
    Status    VARCHAR(10)   NOT NULL DEFAULT 'Unpaid',
    PaidDate  DATE          NULL,

    CONSTRAINT FK_Fees_Students FOREIGN KEY (StudentID)
        REFERENCES Students(StudentID) ON DELETE CASCADE,
    CONSTRAINT UQ_Fees_StudentMonth UNIQUE (StudentID, FeeMonth),  -- no double fee
    CONSTRAINT CK_Fees_Amount CHECK (Amount > 0),
    CONSTRAINT CK_Fees_Status CHECK (Status IN ('Paid', 'Unpaid')),
    CONSTRAINT CK_Fees_Day CHECK (DAY(FeeMonth) = 1),
    -- a paid fee must have a paid date, an unpaid fee must not
    CONSTRAINT CK_Fees_PaidDate CHECK (
        (Status = 'Paid'   AND PaidDate IS NOT NULL) OR
        (Status = 'Unpaid' AND PaidDate IS NULL))
);
GO

-- Indexes on foreign keys make JOINs faster
CREATE INDEX IX_Rooms_BlockID     ON Rooms(BlockID);
CREATE INDEX IX_Students_RoomID   ON Students(RoomID);
CREATE INDEX IX_Employees_BlockID ON Employees(BlockID);
CREATE INDEX IX_Fees_Status       ON Fees(Status);
GO

PRINT 'Tables created successfully.';
