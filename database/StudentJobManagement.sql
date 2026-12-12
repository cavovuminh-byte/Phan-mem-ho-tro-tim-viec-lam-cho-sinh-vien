-- ============================================================================
-- CƠ SỞ DỮ LIỆU: StudentJobManagement
-- Đề tài: Quản lý hỗ trợ và tìm việc làm cho sinh viên
-- Hệ quản trị CSDL: Microsoft SQL Server (chạy trực tiếp trên SSMS)
-- ============================================================================

USE master;
GO

IF DB_ID(N'StudentJobManagement') IS NOT NULL
BEGIN
    ALTER DATABASE StudentJobManagement SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE StudentJobManagement;
END
GO

CREATE DATABASE StudentJobManagement
COLLATE Vietnamese_CI_AS;
GO

USE StudentJobManagement;
GO

-- ============================================================================
-- 1. BẢNG Users: Lưu tài khoản đăng nhập (ADMIN và STUDENT)
-- ============================================================================
CREATE TABLE Users (
    userId       INT IDENTITY(1,1) PRIMARY KEY,
    username     NVARCHAR(50)  NOT NULL UNIQUE,
    passwordHash NVARCHAR(255) NOT NULL,
    role         VARCHAR(10)   NOT NULL,
    status       BIT           NOT NULL DEFAULT 1,
    createdAt    DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT CK_Users_Role CHECK (role IN ('ADMIN', 'STUDENT'))
);
GO

-- ============================================================================
-- 2. BẢNG Students: Lưu thông tin hồ sơ sinh viên
-- ============================================================================
CREATE TABLE Students (
    studentId   INT IDENTITY(1,1) PRIMARY KEY,
    userId      INT           NOT NULL UNIQUE,
    studentCode VARCHAR(20)   NOT NULL UNIQUE,
    fullName    NVARCHAR(100) NOT NULL,
    gender      NVARCHAR(10)  NOT NULL DEFAULT N'Nam',
    dateOfBirth DATE          NULL,
    email       VARCHAR(100)  NOT NULL,
    phone       VARCHAR(15)   NOT NULL,
    major       NVARCHAR(100) NOT NULL,
    skills      NVARCHAR(500) NULL,
    address     NVARCHAR(255) NULL,
    CONSTRAINT FK_Students_Users FOREIGN KEY (userId) REFERENCES Users(userId) ON DELETE NO ACTION,
    CONSTRAINT CK_Students_Gender CHECK (gender IN (N'Nam', N'Nữ', N'Khác'))
);
GO

-- ============================================================================
-- 3. BẢNG Companies: Lưu thông tin doanh nghiệp tuyển dụng
-- ============================================================================
CREATE TABLE Companies (
    companyId   INT IDENTITY(1,1) PRIMARY KEY,
    companyName NVARCHAR(150)  NOT NULL,
    address     NVARCHAR(255)  NOT NULL,
    email       VARCHAR(100)   NOT NULL,
    phone       VARCHAR(15)    NOT NULL,
    description NVARCHAR(1000) NULL
);
GO

-- ============================================================================
-- 4. BẢNG JobCategories: Lưu danh mục ngành nghề
-- ============================================================================
CREATE TABLE JobCategories (
    categoryId   INT IDENTITY(1,1) PRIMARY KEY,
    categoryName NVARCHAR(100) NOT NULL UNIQUE,
    description  NVARCHAR(255) NULL
);
GO

-- ============================================================================
-- 5. BẢNG Jobs: Lưu thông tin việc làm
-- ============================================================================
CREATE TABLE Jobs (
    jobId        INT IDENTITY(1,1) PRIMARY KEY,
    companyId    INT            NOT NULL,
    categoryId   INT            NOT NULL,
    jobTitle     NVARCHAR(150)  NOT NULL,
    description  NVARCHAR(MAX)  NOT NULL,
    requirements NVARCHAR(MAX)  NOT NULL,
    salary       DECIMAL(18,2)  NOT NULL DEFAULT 0,
    location     NVARCHAR(255)  NOT NULL,
    jobType      NVARCHAR(50)   NOT NULL,
    quantity     INT            NOT NULL DEFAULT 1,
    postedDate   DATE           NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    deadline     DATE           NOT NULL,
    status       NVARCHAR(30)   NOT NULL DEFAULT N'Đang tuyển',
    CONSTRAINT FK_Jobs_Companies     FOREIGN KEY (companyId)  REFERENCES Companies(companyId)     ON DELETE NO ACTION,
    CONSTRAINT FK_Jobs_JobCategories FOREIGN KEY (categoryId) REFERENCES JobCategories(categoryId) ON DELETE NO ACTION,
    CONSTRAINT CK_Jobs_Salary   CHECK (salary >= 0),
    CONSTRAINT CK_Jobs_Quantity CHECK (quantity > 0),
    CONSTRAINT CK_Jobs_Date     CHECK (deadline >= postedDate),
    CONSTRAINT CK_Jobs_JobType  CHECK (jobType IN (N'Toàn thời gian', N'Bán thời gian', N'Thực tập', N'Remote')),
    CONSTRAINT CK_Jobs_Status   CHECK (status IN (N'Đang tuyển', N'Ngừng tuyển', N'Hết hạn'))
);
GO

-- ============================================================================
-- 6. BẢNG Applications: Lưu hồ sơ ứng tuyển của sinh viên
-- ============================================================================
CREATE TABLE Applications (
    applicationId INT IDENTITY(1,1) PRIMARY KEY,
    studentId     INT            NOT NULL,
    jobId         INT            NOT NULL,
    appliedDate   DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    introduction  NVARCHAR(1000) NULL,
    status        NVARCHAR(30)   NOT NULL DEFAULT N'Chờ xử lý',
    note          NVARCHAR(500)  NULL,
    CONSTRAINT FK_Applications_Students FOREIGN KEY (studentId) REFERENCES Students(studentId) ON DELETE NO ACTION,
    CONSTRAINT FK_Applications_Jobs     FOREIGN KEY (jobId)     REFERENCES Jobs(jobId)         ON DELETE NO ACTION,
    CONSTRAINT UQ_Applications_Student_Job UNIQUE (studentId, jobId),
    CONSTRAINT CK_Applications_Status CHECK (status IN (N'Chờ xử lý', N'Đang xem xét', N'Đã chấp nhận', N'Đã từ chối'))
);
GO

-- ============================================================================
-- 7. BẢNG SupportRequests: Lưu yêu cầu hỗ trợ tìm việc của sinh viên
-- ============================================================================
CREATE TABLE SupportRequests (
    requestId   INT IDENTITY(1,1) PRIMARY KEY,
    studentId   INT           NOT NULL,
    title       NVARCHAR(150) NOT NULL,
    content     NVARCHAR(MAX) NOT NULL,
    response    NVARCHAR(MAX) NULL,
    createdAt   DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
    respondedAt DATETIME2     NULL,
    status      NVARCHAR(30)  NOT NULL DEFAULT N'Chờ xử lý',
    CONSTRAINT FK_SupportRequests_Students FOREIGN KEY (studentId) REFERENCES Students(studentId) ON DELETE NO ACTION,
    CONSTRAINT CK_SupportRequests_Status CHECK (status IN (N'Chờ xử lý', N'Đang xử lý', N'Đã giải quyết'))
);
GO
