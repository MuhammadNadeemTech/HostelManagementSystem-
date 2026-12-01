/* =====================================================================
   HOSTEL MANAGEMENT SYSTEM
   File 3 of 4 : Sample data for testing
   All names, CNICs and phone numbers are fake.
   ===================================================================== */

USE HostelDB;
GO

/* ---------------------------------------------------------------------
   USERS
   PasswordHash = BCrypt hash of the password (Spring Security checks it).
     admin  / admin123   -> role Admin  (full access)
     warden / warden123  -> role Warden (can not manage employees)
   --------------------------------------------------------------------- */
INSERT INTO Users (Username, PasswordHash, FullName, Role) VALUES
('admin',  '$2a$10$cVY5t2kjECuQQ7aj73tc1.eNqcgJM4DsWK5qs2ey.5znwCSt2cnfW', 'System Administrator', 'Admin'),
('warden', '$2a$10$6CM3QQ.rH8leMdRpS/lEtuoR7PuUdM/rXsjDoLWwdLCQm/3ZBKsaa', 'Muhammad Aslam',       'Warden');
GO

/* ---------------------------------------------------------------------
   BLOCKS
   --------------------------------------------------------------------- */
INSERT INTO Blocks (BlockName, Gender) VALUES
('Block A', 'Male'),
('Block B', 'Female');
GO

/* ---------------------------------------------------------------------
   ROOMS
   We look up BlockID by name, so we never depend on IDENTITY numbers.
   Rent: Single = 15000, Double = 10000, Triple = 8000
   --------------------------------------------------------------------- */
INSERT INTO Rooms (RoomNumber, BlockID, Floor, RoomType, Capacity, MonthlyRent)
SELECT v.RoomNumber, b.BlockID, v.Floor, v.RoomType, v.Capacity, v.MonthlyRent
FROM (VALUES
    ('A-101', 'Block A', 1, 'Single', 1, 15000),
    ('A-102', 'Block A', 1, 'Double', 2, 10000),
    ('A-103', 'Block A', 1, 'Triple', 3,  8000),
    ('A-104', 'Block A', 1, 'Double', 2, 10000),
    ('A-201', 'Block A', 2, 'Triple', 3,  8000),
    ('A-202', 'Block A', 2, 'Single', 1, 15000),
    ('A-203', 'Block A', 2, 'Double', 2, 10000),
    ('B-101', 'Block B', 1, 'Single', 1, 15000),
    ('B-102', 'Block B', 1, 'Double', 2, 10000),
    ('B-103', 'Block B', 1, 'Triple', 3,  8000),
    ('B-201', 'Block B', 2, 'Double', 2, 10000),
    ('B-202', 'Block B', 2, 'Single', 1, 15000)
) AS v(RoomNumber, BlockName, Floor, RoomType, Capacity, MonthlyRent)
INNER JOIN Blocks b ON b.BlockName = v.BlockName;
GO

/* ---------------------------------------------------------------------
   STUDENTS (RoomNumber NULL = student has no room yet)
   --------------------------------------------------------------------- */
INSERT INTO Students (RollNo, FullName, Gender, CNIC, Phone, Email, Department,
                      GuardianName, GuardianPhone, Address, RoomID, AdmissionDate)
SELECT v.RollNo, v.FullName, v.Gender, v.CNIC, v.Phone, v.Email, v.Department,
       v.GuardianName, v.GuardianPhone, v.Address, r.RoomID, v.AdmissionDate
FROM (VALUES
    ('22L-6501', 'Ali Hassan',     'Male',   '35202-1000001-1', '0300-1000001', 'ali.hassan@example.com',   'Computer Science',        'Hassan Mehmood', '0301-2000001', 'Sialkot',    'A-101', '2023-09-01'),
    ('22L-6502', 'Usman Tariq',    'Male',   '35202-1000002-3', '0300-1000002', 'usman.tariq@example.com',  'Software Engineering',    'Tariq Javed',    '0301-2000002', 'Multan',     'A-102', '2023-09-01'),
    ('22L-6503', 'Hamza Iqbal',    'Male',   '35202-1000003-5', '0300-1000003', 'hamza.iqbal@example.com',  'Artificial Intelligence', 'Iqbal Hussain',  '0301-2000003', 'Faisalabad', 'A-102', '2023-09-01'),
    ('22L-6504', 'Bilal Ahmed',    'Male',   '35202-1000004-7', '0300-1000004', 'bilal.ahmed@example.com',  'Computer Science',        'Ahmed Saleem',   '0301-2000004', 'Gujranwala', 'A-103', '2023-09-01'),
    ('22L-6505', 'Ahmed Raza',     'Male',   '35202-1000005-9', '0300-1000005', 'ahmed.raza@example.com',   'Data Science',            'Raza Ali',       '0301-2000005', 'Sahiwal',    'A-103', '2023-09-02'),
    ('22L-6506', 'Zain Abbas',     'Male',   '35202-1000006-1', '0300-1000006', 'zain.abbas@example.com',   'Electrical Engineering',  'Abbas Haider',   '0301-2000006', 'Okara',      'A-103', '2023-09-02'),
    ('23L-6001', 'Saad Malik',     'Male',   '35202-1000007-3', '0300-1000007', 'saad.malik@example.com',   'Cyber Security',          'Malik Nadeem',   '0301-2000007', 'Bahawalpur', 'A-104', '2024-01-15'),
    ('23L-6002', 'Hassan Shah',    'Male',   '35202-1000008-5', '0300-1000008', 'hassan.shah@example.com',  'Computer Science',        'Ali Shah',       '0301-2000008', 'Jhelum',     'A-201', '2024-01-15'),
    ('23L-6003', 'Fahad Nawaz',    'Male',   '35202-1000009-7', '0300-1000009', 'fahad.nawaz@example.com',  'Business Administration', 'Nawaz Ahmed',    '0301-2000009', 'Sargodha',   'A-201', '2024-01-16'),
    ('23L-6004', 'Talha Siddiqui', 'Male',   '35202-1000010-9', '0300-1000010', NULL,                       'Software Engineering',    'Siddiq Ahmed',   '0301-2000010', 'Rahim Yar Khan', NULL, '2024-04-20'),
    ('22L-7001', 'Ayesha Khan',    'Female', '35202-2000001-2', '0321-3000001', 'ayesha.khan@example.com',  'Computer Science',        'Imran Khan',     '0322-4000001', 'Lahore',     'B-101', '2023-09-01'),
    ('22L-7002', 'Fatima Noor',    'Female', '35202-2000002-4', '0321-3000002', 'fatima.noor@example.com',  'Data Science',            'Noor Ahmed',     '0322-4000002', 'Kasur',      'B-102', '2023-09-01'),
    ('22L-7003', 'Maryam Javed',   'Female', '35202-2000003-6', '0321-3000003', 'maryam.javed@example.com', 'Artificial Intelligence', 'Javed Iqbal',    '0322-4000003', 'Sheikhupura','B-102', '2023-09-02'),
    ('23L-7001', 'Hira Butt',      'Female', '35202-2000004-8', '0321-3000004', 'hira.butt@example.com',    'Software Engineering',    'Khalid Butt',    '0322-4000004', 'Gujrat',     'B-103', '2024-01-15'),
    ('23L-7002', 'Zainab Akhtar',  'Female', '35202-2000005-0', '0321-3000005', 'zainab.akhtar@example.com','Cyber Security',          'Akhtar Ali',     '0322-4000005', 'Chiniot',    'B-103', '2024-01-16'),
    ('23L-7003', 'Sana Riaz',      'Female', '35202-2000006-2', '0321-3000006', NULL,                       'Business Administration', 'Riaz Ahmed',     '0322-4000006', 'Narowal',    NULL,    '2024-04-22')
) AS v(RollNo, FullName, Gender, CNIC, Phone, Email, Department,
       GuardianName, GuardianPhone, Address, RoomNumber, AdmissionDate)
LEFT JOIN Rooms r ON r.RoomNumber = v.RoomNumber;
GO

/* ---------------------------------------------------------------------
   EMPLOYEES
   --------------------------------------------------------------------- */
INSERT INTO Employees (FullName, CNIC, Phone, Designation, Shift, BlockID, Salary, JoiningDate)
SELECT v.FullName, v.CNIC, v.Phone, v.Designation, v.Shift, b.BlockID, v.Salary, v.JoiningDate
FROM (VALUES
    ('Muhammad Aslam', '35202-5000001-1', '0333-5000001', 'Warden',         'Morning', 'Block A', 60000, '2021-08-01'),
    ('Shazia Parveen', '35202-5000002-2', '0333-5000002', 'Warden',         'Morning', 'Block B', 60000, '2021-08-01'),
    ('Abdul Rehman',   '35202-5000003-3', '0333-5000003', 'Cook',           'Morning', 'Block A', 35000, '2022-01-10'),
    ('Nasreen Bibi',   '35202-5000004-4', '0333-5000004', 'Cook',           'Morning', 'Block B', 35000, '2022-01-10'),
    ('Rashid Mehmood', '35202-5000005-5', '0333-5000005', 'Security Guard', 'Night',   'Block A', 32000, '2022-06-01'),
    ('Imran Ali',      '35202-5000006-6', '0333-5000006', 'Security Guard', 'Night',   'Block B', 32000, '2022-06-01'),
    ('Khalid Hussain', '35202-5000007-7', '0333-5000007', 'Electrician',    'Evening', 'Block A', 40000, '2023-03-15'),
    ('Saima Kausar',   '35202-5000008-8', '0333-5000008', 'Accountant',     'Morning', 'Block B', 55000, '2023-02-01')
) AS v(FullName, CNIC, Phone, Designation, Shift, BlockName, Salary, JoiningDate)
INNER JOIN Blocks b ON b.BlockName = v.BlockName;
GO

/* ---------------------------------------------------------------------
   FEES : generate fees for March, April and May 2024 using the
   stored procedure, then mark some of them as paid.
   --------------------------------------------------------------------- */
EXEC sp_GenerateMonthlyFees @FeeMonth = '2024-03-01';
EXEC sp_GenerateMonthlyFees @FeeMonth = '2024-04-01';
EXEC sp_GenerateMonthlyFees @FeeMonth = '2024-05-01';
GO

-- March and April: everyone paid on the 5th
UPDATE Fees
SET Status = 'Paid', PaidDate = DATEADD(DAY, 4, FeeMonth)
WHERE FeeMonth IN ('2024-03-01', '2024-04-01');

-- May: only some students paid
UPDATE Fees
SET Status = 'Paid', PaidDate = '2024-05-06'
WHERE FeeMonth = '2024-05-01'
  AND StudentID IN (SELECT StudentID FROM Students
                    WHERE RollNo IN ('22L-6501', '22L-6502', '22L-6504', '22L-7001', '22L-7002', '23L-7001'));
GO

PRINT 'Sample data inserted successfully.';

-- Quick check
SELECT * FROM vw_RoomOccupancy ORDER BY RoomNumber;
EXEC sp_GetDashboardStats;
