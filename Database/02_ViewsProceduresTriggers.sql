/* =====================================================================
   HOSTEL MANAGEMENT SYSTEM
   File 2 of 4 : Views, Stored Procedures and Trigger
   ===================================================================== */

USE HostelDB;
GO

/* =====================================================================
   VIEWS
   A view is a saved SELECT query. The C# app reads from these views,
   so the JOIN logic stays in the database.
   ===================================================================== */

-- 1) Room list with how many students live in each room
CREATE OR ALTER VIEW vw_RoomOccupancy
AS
SELECT
    r.RoomID,
    r.RoomNumber,
    b.BlockName,
    b.Gender,
    r.Floor,
    r.RoomType,
    r.Capacity,
    COUNT(s.StudentID)              AS Occupied,
    r.Capacity - COUNT(s.StudentID) AS Available,
    r.MonthlyRent,
    CASE
        WHEN COUNT(s.StudentID) = 0          THEN 'Empty'
        WHEN COUNT(s.StudentID) < r.Capacity THEN 'Partially Filled'
        ELSE 'Full'
    END AS RoomStatus,
    r.BlockID
FROM Rooms r
INNER JOIN Blocks b ON r.BlockID = b.BlockID
LEFT JOIN Students s ON s.RoomID = r.RoomID      -- LEFT JOIN keeps empty rooms
GROUP BY r.RoomID, r.RoomNumber, b.BlockName, b.Gender, r.Floor,
         r.RoomType, r.Capacity, r.MonthlyRent, r.BlockID;
GO

-- 2) Students with their room and block name
CREATE OR ALTER VIEW vw_StudentDetails
AS
SELECT
    s.StudentID,
    s.RollNo,
    s.FullName,
    s.Gender,
    s.CNIC,
    s.Phone,
    s.Email,
    s.Department,
    s.GuardianName,
    s.GuardianPhone,
    s.Address,
    s.RoomID,
    ISNULL(r.RoomNumber, 'Not Allocated') AS RoomNumber,
    ISNULL(b.BlockName, '-')              AS BlockName,
    s.AdmissionDate
FROM Students s
LEFT JOIN Rooms r  ON s.RoomID = r.RoomID
LEFT JOIN Blocks b ON r.BlockID = b.BlockID;
GO

-- 3) Employees with their block name
CREATE OR ALTER VIEW vw_EmployeeDetails
AS
SELECT
    e.EmployeeID,
    e.FullName,
    e.CNIC,
    e.Phone,
    e.Designation,
    e.Shift,
    e.BlockID,
    b.BlockName,
    e.Salary,
    e.JoiningDate
FROM Employees e
INNER JOIN Blocks b ON e.BlockID = b.BlockID;
GO

-- 4) Fee records with student info. "Overdue" = unpaid and due date passed.
CREATE OR ALTER VIEW vw_FeeDetails
AS
SELECT
    f.FeeID,
    f.StudentID,
    s.RollNo,
    s.FullName,
    ISNULL(r.RoomNumber, '-') AS RoomNumber,
    f.FeeMonth,
    f.Amount,
    f.DueDate,
    f.Status,
    f.PaidDate,
    CASE
        WHEN f.Status = 'Unpaid' AND f.DueDate < CAST(GETDATE() AS DATE) THEN 'Yes'
        ELSE 'No'
    END AS IsOverdue
FROM Fees f
INNER JOIN Students s ON f.StudentID = s.StudentID
LEFT JOIN Rooms r     ON s.RoomID = r.RoomID;
GO

/* =====================================================================
   STORED PROCEDURES
   ===================================================================== */

-- 1) Numbers for the dashboard (one row, many columns)
CREATE OR ALTER PROCEDURE sp_GetDashboardStats
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        (SELECT COUNT(*) FROM Students)                         AS TotalStudents,
        (SELECT COUNT(*) FROM Rooms)                            AS TotalRooms,
        (SELECT ISNULL(SUM(Capacity), 0) FROM Rooms)            AS TotalBeds,
        (SELECT ISNULL(SUM(Available), 0) FROM vw_RoomOccupancy) AS AvailableBeds,
        (SELECT COUNT(*) FROM Employees)                        AS TotalEmployees,
        (SELECT COUNT(*) FROM Fees WHERE Status = 'Unpaid')     AS UnpaidFees,
        (SELECT ISNULL(SUM(Amount), 0) FROM Fees WHERE Status = 'Unpaid') AS PendingAmount,
        (SELECT ISNULL(SUM(Amount), 0) FROM Fees WHERE Status = 'Paid')   AS CollectedAmount;
END;
GO

-- 2) Create an "Unpaid" fee for every student who has a room,
--    for the given month. Amount = the room's monthly rent.
--    Students who already have a fee for that month are skipped.
CREATE OR ALTER PROCEDURE sp_GenerateMonthlyFees
    @FeeMonth DATE
AS
BEGIN
    SET NOCOUNT ON;

    -- always use the 1st day of the month
    SET @FeeMonth = DATEFROMPARTS(YEAR(@FeeMonth), MONTH(@FeeMonth), 1);

    INSERT INTO Fees (StudentID, FeeMonth, Amount, DueDate, Status, PaidDate)
    SELECT
        s.StudentID,
        @FeeMonth,
        r.MonthlyRent,
        DATEADD(DAY, 9, @FeeMonth),     -- due on the 10th of the month
        'Unpaid',
        NULL
    FROM Students s
    INNER JOIN Rooms r ON s.RoomID = r.RoomID
    WHERE NOT EXISTS (SELECT 1 FROM Fees f
                      WHERE f.StudentID = s.StudentID AND f.FeeMonth = @FeeMonth);

    -- send back how many fees were created
    SELECT @@ROWCOUNT AS FeesGenerated;
END;
GO

-- 3) Mark a fee as paid (today's date)
CREATE OR ALTER PROCEDURE sp_MarkFeePaid
    @FeeID INT
AS
BEGIN
    SET NOCOUNT ON;

    UPDATE Fees
    SET Status = 'Paid', PaidDate = CAST(GETDATE() AS DATE)
    WHERE FeeID = @FeeID AND Status = 'Unpaid';

    SELECT @@ROWCOUNT AS RowsUpdated;
END;
GO

/* =====================================================================
   TRIGGER
   Runs automatically after a student is added or updated.
   Rule 1: a room can not have more students than its capacity.
   Rule 2: a student can only live in a block of his/her own gender.
   If a rule is broken, the whole INSERT/UPDATE is cancelled (ROLLBACK).
   ===================================================================== */
CREATE OR ALTER TRIGGER trg_Students_CheckRoom
ON Students
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    -- Rule 1: capacity
    IF EXISTS (
        SELECT 1
        FROM Rooms r
        WHERE r.RoomID IN (SELECT RoomID FROM inserted WHERE RoomID IS NOT NULL)
          AND (SELECT COUNT(*) FROM Students s WHERE s.RoomID = r.RoomID) > r.Capacity
    )
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50001, 'This room is already full. Please choose another room.', 1;
    END;

    -- Rule 2: gender must match the block
    IF EXISTS (
        SELECT 1
        FROM inserted i
        INNER JOIN Rooms r  ON i.RoomID = r.RoomID
        INNER JOIN Blocks b ON r.BlockID = b.BlockID
        WHERE i.Gender <> b.Gender
    )
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50002, 'Student gender does not match the block of this room.', 1;
    END;
END;
GO

PRINT 'Views, procedures and trigger created successfully.';
