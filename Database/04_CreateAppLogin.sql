/* =====================================================================
   HOSTEL MANAGEMENT SYSTEM
   File 4 of 4 : Create a SQL login for the Spring Boot application

   Why? The app should NOT connect as "sa" (the super admin).
   This login can only read/write data and run our procedures
   (principle of least privilege).

   NOTE: SQL Server must allow "SQL Server and Windows Authentication mode".
   (SSMS -> right-click server -> Properties -> Security)
   If you change the password here, also change it in
   src/main/resources/application.properties
   ===================================================================== */

USE master;
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'hostel_app')
    CREATE LOGIN hostel_app WITH PASSWORD = 'Hostel@12345', CHECK_POLICY = ON;
GO

USE HostelDB;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'hostel_app')
    CREATE USER hostel_app FOR LOGIN hostel_app;
GO

-- read and write data in all tables / views
ALTER ROLE db_datareader ADD MEMBER hostel_app;
ALTER ROLE db_datawriter ADD MEMBER hostel_app;

-- run our stored procedures
GRANT EXECUTE ON SCHEMA::dbo TO hostel_app;
GO

PRINT 'Login hostel_app created successfully.';
